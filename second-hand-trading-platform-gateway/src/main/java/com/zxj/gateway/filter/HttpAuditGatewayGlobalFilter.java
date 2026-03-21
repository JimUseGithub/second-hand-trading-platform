package com.zxj.gateway.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

/**
 * 网关层（WebFlux）全链路审计：与业务服务 Servlet Filter 使用同一日志名前缀，便于统一采集。
 * <p>
 * 响应式链路下完整响应体需额外装饰 {@link ServerHttpResponse}，实现成本高；此处记录 URL、方法、请求头、状态码与耗时。
 * 日志格式与业务服务一致：分隔线 + {@code 【章节名】} 前缀，各节为 JSON 字符串。
 * 业务服务上由 common-security 模块的 {@code com.zxj.common.security.audit.HttpAuditLoggingFilter} 负责完整 body
 * （需依赖 second-hand-trading-platform-common-security）。
 * </p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "zxj.http-audit.gateway", name = "enabled", havingValue = "true", matchIfMissing = true)
public class HttpAuditGatewayGlobalFilter implements GlobalFilter, Ordered {

    public static final String LOGGER_NAME = "com.zxj.audit.http";

    private final ObjectMapper objectMapper;

    /**
     * 逗号分隔的 header 名称，日志中脱敏。
     */
    @Value("${zxj.http-audit.gateway.mask-headers:Authorization,cookie,set-cookie}")
    private String maskHeaderNamesConfig;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        long startMs = System.currentTimeMillis();
        ServerHttpRequest req = exchange.getRequest();
        String traceId = resolveTraceId(req);
        AtomicReference<Throwable> errorRef = new AtomicReference<>();

        return chain.filter(exchange)
                .doOnError(errorRef::set)
                .doFinally(signal -> logGatewayLine(exchange, req, startMs, traceId, errorRef.get()));
    }

    private void logGatewayLine(ServerWebExchange exchange, ServerHttpRequest req, long startMs,
                                String traceId, Throwable error) {
        long cost = System.currentTimeMillis() - startMs;
        ServerHttpResponse resp = exchange.getResponse();
        Integer status = resp.getStatusCode() != null ? resp.getStatusCode().value() : null;

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("layer", "gateway");
        summary.put("timestamp", Instant.ofEpochMilli(startMs).toString());
        summary.put("traceId", traceId);
        summary.put("thread", Thread.currentThread().getName());
        summary.put("method", req.getMethod() != null ? req.getMethod().name() : null);
        summary.put("url", req.getURI().toString());
        summary.put("httpStatus", status);
        summary.put("costMs", cost);

        Map<String, String> reqHeaders = applyHeaderMasking(req.getHeaders().toSingleValueMap());
        Map<String, Object> requestSection = new LinkedHashMap<>();
        requestSection.put("query", req.getQueryParams().toSingleValueMap());
        requestSection.put("body", "[gateway: request body not materialized in this filter]");

        Map<String, Object> responseSection = new LinkedHashMap<>();
        responseSection.put("status", status);
        responseSection.put("headers", resp.getHeaders().toSingleValueMap());
        responseSection.put("body", "[gateway: response body not captured]");

        Map<String, Object> errorSection = null;
        if (error != null) {
            errorSection = new LinkedHashMap<>();
            errorSection.put("type", error.getClass().getName());
            errorSection.put("message", error.getMessage());
            errorSection.put("phase", "gateway_chain");
        }

        emitGatewayStructuredAudit(traceId, summary, reqHeaders, requestSection, responseSection, errorSection);
    }

    private void emitGatewayStructuredAudit(String traceId,
                                          Map<String, Object> summary,
                                          Map<String, String> requestHeaders,
                                          Map<String, Object> requestSection,
                                          Map<String, Object> responseSection,
                                          Map<String, Object> errorSection) {
        Logger auditLog = LoggerFactory.getLogger(LOGGER_NAME);
        String top = "========== 【网关 HTTP 审计】 traceId=" + traceId + " ==========";
        String bottom = "========== 【网关 HTTP 审计结束】 traceId=" + traceId + " ==========";
        try {
            Map<String, Object> respHeadersPart = new LinkedHashMap<>();
            respHeadersPart.put("status", responseSection.get("status"));
            respHeadersPart.put("headers", responseSection.get("headers"));
            Map<String, Object> respBodyPart = new LinkedHashMap<>();
            respBodyPart.put("body", responseSection.get("body"));

            auditLog.info(top);
            auditLog.info("【请求概要】 {}", objectMapper.writeValueAsString(summary));
            auditLog.info("【请求头】 {}", objectMapper.writeValueAsString(requestHeaders));
            auditLog.info("【请求参数】 {}", objectMapper.writeValueAsString(requestSection));
            auditLog.info("【响应头】 {}", objectMapper.writeValueAsString(respHeadersPart));
            auditLog.info("【响应体】 {}", objectMapper.writeValueAsString(respBodyPart));
            if (errorSection != null) {
                auditLog.warn("【调度异常】 {}", objectMapper.writeValueAsString(errorSection));
            }
            auditLog.info(bottom);
        } catch (Exception e) {
            log.warn("gateway http audit serialize failed traceId={}", traceId, e);
        }
    }

    private Map<String, String> applyHeaderMasking(Map<String, String> headers) {
        List<String> maskList = Arrays.stream(maskHeaderNamesConfig.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
        Map<String, String> out = new LinkedHashMap<>();
        for (Map.Entry<String, String> e : headers.entrySet()) {
            String name = e.getKey();
            String v = e.getValue();
            boolean mask = maskList.stream().anyMatch(m -> m.equalsIgnoreCase(name));
            if (mask && v != null && v.length() > 12) {
                v = v.substring(0, 6) + "***" + v.substring(v.length() - 4);
            } else if (mask) {
                v = "***";
            }
            out.put(name, v);
        }
        return out;
    }

    private static String resolveTraceId(ServerHttpRequest req) {
        String t = req.getHeaders().getFirst("X-Trace-Id");
        if (t == null || t.isBlank()) {
            t = req.getHeaders().getFirst("X-Request-Id");
        }
        if (t == null || t.isBlank()) {
            t = "gen-" + UUID.randomUUID();
        }
        return t.trim();
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }
}
