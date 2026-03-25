package com.zxj.system.integration.user;

import cn.hutool.core.util.StrUtil;
import com.zxj.api.user.client.UserManagementFeignClient;
import com.zxj.api.user.vo.UserStatsOverviewVO;
import com.zxj.common.core.contains.HttpConstants;
import com.zxj.common.core.domain.R;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Slf4j
@Component
@RequiredArgsConstructor
public class UserCenterServiceClient {

    private final UserManagementFeignClient userManagementFeignClient;

    private String resolveAuthorization(String authorizationHeader) {
        if (StrUtil.isNotBlank(authorizationHeader)) {
            return authorizationHeader;
        }
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs == null) {
            return null;
        }
        return attrs.getRequest().getHeader(HttpConstants.AUTHENTICATION);
    }

    public R<UserStatsOverviewVO> statsOverview(String authorizationHeader) {
        return userManagementFeignClient.statsOverview(resolveAuthorization(authorizationHeader));
    }
}
