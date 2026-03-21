package com.zxj.common.security.audit;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zxj.common.core.utils.ThreadLocalUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.lang.NonNull;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerMapping;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.net.URLDecoder;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Collections;
import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 最高优先级 Servlet Filter：记录请求进入至响应结束的全链路信息。
 * <p>
 * 日志使用 {@code 【章节名】} 前缀与分隔线，便于检索；各章节内容为 JSON 字符串。
 * 执行顺序：{@code Ordered.HIGHEST_PRECEDENCE}。
 * </p>
 */
@Slf4j
@RequiredArgsConstructor
public class HttpAuditLoggingFilter extends OncePerRequestFilter {

    public static final String LOGGER_NAME = "com.zxj.audit.http";
    public static final String HEADER_TRACE_ID = "X-Trace-Id";
    public static final String HEADER_REQUEST_ID = "X-Request-Id";

    private final HttpAuditLoggingProperties properties;
    private final ObjectMapper objectMapper;

    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    @Override
    protected boolean shouldNotFilter(@NonNull HttpServletRequest request) {
        String path = request.getRequestURI();
        for (String pattern : properties.getExcludePatterns()) {
            if (pathMatcher.match(pattern, path)) {
                return true;
            }
        }
        return false;
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                      @NonNull HttpServletResponse response,
                                      @NonNull FilterChain filterChain) throws ServletException, IOException {
        long startNanos = System.nanoTime();
        long startMillis = System.currentTimeMillis();
        String traceId = resolveTraceId(request);

        ContentCachingRequestWrapper reqWrapper = request instanceof ContentCachingRequestWrapper w
                ? w
                : new ContentCachingRequestWrapper(request);
        ContentCachingResponseWrapper respWrapper = new ContentCachingResponseWrapper(response);

        Throwable dispatchError = null;

        try {
            filterChain.doFilter(reqWrapper, respWrapper);
        } catch (Throwable ex) {
            dispatchError = ex;
            if (ex instanceof IOException e) {
                throw e;
            }
            if (ex instanceof ServletException e) {
                throw e;
            }
            if (ex instanceof RuntimeException e) {
                throw e;
            }
            throw new ServletException(ex);
        } finally {
            long costMs = (System.nanoTime() - startNanos) / 1_000_000L;
            Map<String, Object> requestSection = buildRequestSection(reqWrapper);
            byte[] respBody = respWrapper.getContentAsByteArray();
            String respCt = respWrapper.getContentType();
            Map<String, Object> responseSection = new LinkedHashMap<>();
            responseSection.put("status", respWrapper.getStatus());
            responseSection.put("headers", collectResponseHeaders(respWrapper));
            responseSection.put("body", describeBody(respBody, respCt, properties.getMaxBodyBytes()));

            Map<String, Object> summary = new LinkedHashMap<>();
            summary.put("timestamp", Instant.ofEpochMilli(startMillis).toString());
            summary.put("traceId", traceId);
            summary.put("thread", Thread.currentThread().getName());
            summary.put("threadId", getCurrentThreadId());
            summary.put("method", reqWrapper.getMethod());
            summary.put("url", buildFullUrl(reqWrapper));
            summary.put("httpStatus", respWrapper.getStatus());
            summary.put("costMs", costMs);
            Long userId = ThreadLocalUtil.getUserId();
            if (userId != null) {
                summary.put("userId", userId);
            }

            Map<String, Object> errorSection = null;
            if (dispatchError != null) {
                errorSection = new LinkedHashMap<>();
                errorSection.put("type", dispatchError.getClass().getName());
                errorSection.put("message", dispatchError.getMessage());
                errorSection.put("phase", "before_or_during_dispatch");
            }

            emitStructuredAudit(traceId, summary, collectRequestHeaders(reqWrapper), requestSection,
                    responseSection, errorSection, null);

            try {
                respWrapper.copyBodyToResponse();
            } catch (IOException ioe) {
                Map<String, Object> copyErr = new LinkedHashMap<>();
                copyErr.put("type", ioe.getClass().getName());
                copyErr.put("message", ioe.getMessage());
                copyErr.put("phase", "response_copy");
                copyErr.put("responseBytesCached", respBody != null ? respBody.length : 0);
                copyErr.put("stackTrace", stackTraceToString(ioe));
                emitStructuredAudit(traceId, summary, collectRequestHeaders(reqWrapper), requestSection,
                        responseSection, errorSection, copyErr);
                log.error("【响应写入异常】cachedBytes={}", respBody != null ? respBody.length : 0, ioe);
            }
        }
    }

    /**
     * 分节输出审计日志：分隔线 + 【章节】前缀，便于检索与阅读。
     */
    private void emitStructuredAudit(String traceId,
                                     Map<String, Object> summary,
                                     Map<String, String> requestHeaders,
                                     Map<String, Object> requestSection,
                                     Map<String, Object> responseSection,
                                     Map<String, Object> errorSection,
                                     Map<String, Object> responseCopyError) {
        Logger auditLog = LoggerFactory.getLogger(LOGGER_NAME);
        String top = "========== 【HTTP 请求审计】 traceId=" + traceId + " ==========";
        String bottom = "========== 【HTTP 请求审计结束】 traceId=" + traceId + " ==========";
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
            if (responseCopyError != null) {
                auditLog.error("【响应写入异常】 {}", objectMapper.writeValueAsString(responseCopyError));
            }
            auditLog.info(bottom);
        } catch (Exception jsonEx) {
            log.warn("http audit: failed to serialize structured audit log traceId={}", traceId, jsonEx);
        }
    }

    private static String resolveTraceId(HttpServletRequest request) {
        String t = request.getHeader(HEADER_TRACE_ID);
        if (t == null || t.isBlank()) {
            t = request.getHeader(HEADER_REQUEST_ID);
        }
        if (t == null || t.isBlank()) {
            t = "gen-" + UUID.randomUUID();
        }
        return t.trim();
    }

    private String buildFullUrl(HttpServletRequest req) {
        StringBuffer url = req.getRequestURL();
        String query = req.getQueryString();
        if (query != null && !query.isEmpty()) {
            url.append('?').append(query);
        }
        return url.toString();
    }

    private Map<String, String> collectRequestHeaders(HttpServletRequest req) {
        Map<String, String> map = new LinkedHashMap<>();
        Enumeration<String> names = req.getHeaderNames();
        if (names == null) {
            return map;
        }
        while (names.hasMoreElements()) {
            String name = names.nextElement();
            String value = req.getHeader(name);
            map.put(name, maskHeader(name, value));
        }
        return map;
    }

    private Map<String, String> collectResponseHeaders(HttpServletResponse resp) {
        Map<String, String> map = new LinkedHashMap<>();
        for (String name : resp.getHeaderNames()) {
            map.put(name, resp.getHeader(name));
        }
        return map;
    }

    private String maskHeader(String name, String value) {
        if (value == null) {
            return null;
        }
        for (String s : properties.getSensitiveHeaders()) {
            if (s != null && s.equalsIgnoreCase(name)) {
                if (value.length() <= 12) {
                    return "***";
                }
                return value.substring(0, 6) + "***" + value.substring(value.length() - 4);
            }
        }
        return value;
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> buildRequestSection(ContentCachingRequestWrapper req) {
        Map<String, Object> section = new LinkedHashMap<>();
        section.put("query", parseQueryString(req.getQueryString()));

        Object pathVars = req.getAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE);
        section.put("pathVariables", pathVars instanceof Map ? pathVars : Collections.emptyMap());

        section.put("contentType", req.getContentType());
        section.put("contentLength", req.getContentLengthLong());

        byte[] body = req.getContentAsByteArray();
        String ct = req.getContentType();
        if (ct != null && ct.toLowerCase().contains("multipart/form-data")) {
            Map<String, String[]> pm = req.getParameterMap();
            section.put("formParameters", pm);
            section.put("body", "[multipart/form-data; parameter names above, raw stream length=" + body.length + "]");
        } else {
            section.put("body", describeBody(body, ct, properties.getMaxBodyBytes()));
        }
        return section;
    }

    private static String describeBody(byte[] content, String contentType, int maxBytes) {
        if (content == null || content.length == 0) {
            return "";
        }
        String ct = contentType == null ? "" : contentType.toLowerCase();
        if (ct.contains(MediaType.APPLICATION_OCTET_STREAM_VALUE)
                || ct.startsWith("image/")
                || ct.startsWith("video/")
                || ct.startsWith("audio/")
                || ct.contains("application/pdf")) {
            return "[binary stream length=" + content.length + " mime=" + contentType + "]";
        }
        Charset charset = StandardCharsets.UTF_8;
        int n = Math.min(content.length, maxBytes);
        String text = new String(content, 0, n, charset);
        if (content.length > maxBytes) {
            return text + "...[truncated totalBytes=" + content.length + "]";
        }
        return text;
    }

    private static String stackTraceToString(Throwable t) {
        StringWriter sw = new StringWriter();
        t.printStackTrace(new PrintWriter(sw));
        String s = sw.toString();
        return s.length() > 4000 ? s.substring(0, 4000) + "...[truncated]" : s;
    }

    private static Map<String, String> parseQueryString(String qs) {
        if (qs == null || qs.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<String, String> m = new LinkedHashMap<>();
        for (String part : qs.split("&")) {
            if (part.isEmpty()) {
                continue;
            }
            int i = part.indexOf('=');
            try {
                if (i < 0) {
                    m.put(URLDecoder.decode(part, StandardCharsets.UTF_8), "");
                } else {
                    m.put(URLDecoder.decode(part.substring(0, i), StandardCharsets.UTF_8),
                            URLDecoder.decode(part.substring(i + 1), StandardCharsets.UTF_8));
                }
            } catch (Exception e) {
                m.put(part, "");
            }
        }
        return m;
    }

    @SuppressWarnings("deprecation")
    private static long getCurrentThreadId() {
        return Thread.currentThread().getId();
    }
}
