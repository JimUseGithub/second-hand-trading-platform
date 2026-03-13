package com.zxj.gateway.config;

import com.zxj.gateway.filter.AuthFilter;
import com.zxj.gateway.properties.IgnoreWhiteProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.context.scope.refresh.RefreshScopeRefreshedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@Slf4j
@RequiredArgsConstructor
public class ConfigChangeLogger {
    private List<String> previousWhites = new ArrayList<>();

    private final IgnoreWhiteProperties ignoreWhiteProperties;

    private final AuthFilter authFilter;

    @EventListener(RefreshScopeRefreshedEvent.class)
    public void onRefresh(RefreshScopeRefreshedEvent event) {
        List<String> currentWhites = ignoreWhiteProperties.getWhites();

        // 计算差异
        List<String> added = new ArrayList<>(currentWhites);
        added.removeAll(previousWhites);
        List<String> removed = new ArrayList<>(previousWhites);
        removed.removeAll(currentWhites);

        if (!added.isEmpty() || !removed.isEmpty()) {
            log.debug("白名单配置变化：新增 = {}, 移除 = {}", added, removed);
        }
        log.debug("当前完整白名单列表：{}", currentWhites);


        log.debug("密码更新为：{}", authFilter.getSecret());

        // 更新缓存
        previousWhites = new ArrayList<>(currentWhites);
    }
}