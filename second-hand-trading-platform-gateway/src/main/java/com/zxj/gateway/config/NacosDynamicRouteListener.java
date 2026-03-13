package com.zxj.gateway.config;

import com.alibaba.cloud.nacos.NacosConfigManager;
import com.alibaba.nacos.api.config.listener.AbstractListener;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.event.RefreshRoutesEvent;
import org.springframework.cloud.gateway.route.RouteDefinition;
import org.springframework.cloud.gateway.route.RouteDefinitionRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class NacosDynamicRouteListener {

    private final NacosConfigManager nacosConfigManager;
    private final RouteDefinitionRepository routeDefinitionWriter;
    private final ApplicationEventPublisher publisher;

    private final ObjectMapper objectMapper = new ObjectMapper(new YAMLFactory());

    private static final String DATA_ID = "gateway-router.yaml";
    private static final String GROUP = "DEFAULT_GROUP";

    // 构造注入
    public NacosDynamicRouteListener(
            NacosConfigManager nacosConfigManager,
            RouteDefinitionRepository routeDefinitionWriter,
            ApplicationEventPublisher publisher) {
        this.nacosConfigManager = nacosConfigManager;
        this.routeDefinitionWriter = routeDefinitionWriter;
        this.publisher = publisher;
    }

    @PostConstruct
    public void init() {
        try {
            nacosConfigManager.getConfigService().addListener(DATA_ID, GROUP, new AbstractListener() {
                @Override
                public void receiveConfigInfo(String configInfo) {
                    try {
                        log.info("======================================");
                        log.info("Nacos 路由配置已变更");
                        log.info("DataId: {}", DATA_ID);
                        log.info("Group: {}", GROUP);

                        // ✅ 正确清空所有路由（你要求的标准写法）
                        clearAllRoutes();

                        // 解析 YAML
                        Map<String, Object> yamlMap = objectMapper.readValue(configInfo, Map.class);
                        Map<String, Object> spring = (Map<String, Object>) yamlMap.get("spring");
                        Map<String, Object> cloud = (Map<String, Object>) spring.get("cloud");
                        Map<String, Object> gateway = (Map<String, Object>) cloud.get("gateway");

                        @SuppressWarnings("unchecked")
                        List<Map<String, Object>> routesRaw = (List<Map<String, Object>>) gateway.get("routes");
                        if (routesRaw == null || routesRaw.isEmpty()) {
                            log.warn("Nacos 路由配置为空，不更新");
                            return;
                        }
                        // 将 Map 转换为 RouteDefinition 对象
                        List<RouteDefinition> routes = routesRaw.stream()
                                .map(routeMap -> objectMapper.convertValue(routeMap, RouteDefinition.class))
                                .toList();

                        // 保存新路由
                        for (RouteDefinition route : routes) {
                            routeDefinitionWriter.save(Mono.just(route)).subscribe();
                            log.info("加载路由：{}", route.getId());
                        }

                        // 发布刷新事件
                        publisher.publishEvent(new RefreshRoutesEvent(this));
                        log.info("动态路由更新完成，共 {} 条路由", routes.size());
                        log.info("======================================");

                    } catch (Exception e) {
                        log.error("路由更新失败", e);
                    }
                }
            });

            log.info("Nacos 动态路由监听初始化成功，DataId: {}", DATA_ID);

        } catch (Exception e) {
            log.error("Nacos 监听器初始化失败", e);
        }
    }

    /**
     * ✅ 正确清空所有路由（按你的要求实现：获取 -> 遍历 -> 删除）
     */
    private void clearAllRoutes() {
        try {
            List<RouteDefinition> existingRoutes = routeDefinitionWriter.getRouteDefinitions()
                    .collectList()
                    .block(Duration.ofSeconds(3));

            if (existingRoutes == null || existingRoutes.isEmpty()) {
                log.info("暂无旧路由需要清空");
                return;
            }

            for (RouteDefinition route : existingRoutes) {
                routeDefinitionWriter.delete(Mono.just(route.getId())).block(Duration.ofSeconds(1));
                log.info("删除旧路由：{}", route.getId());
            }
            log.info("旧路由清空完成，共删除 {} 条", existingRoutes.size());

        } catch (Exception e) {
            log.warn("清空旧路由时出现异常（可忽略）", e);
        }
    }
}