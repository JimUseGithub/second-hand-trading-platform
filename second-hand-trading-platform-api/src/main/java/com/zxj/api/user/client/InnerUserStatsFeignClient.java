package com.zxj.api.user.client;

import com.zxj.api.user.vo.UserStatsOverviewVO;
import com.zxj.common.core.contains.HttpConstants;
import com.zxj.common.core.domain.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

/**
 * user-service：管理端数据统计（内部接口）。
 */
@FeignClient(name = "user-service", contextId = "innerUserStatsFeignClient", path = "/inner/user")
public interface InnerUserStatsFeignClient {

    @GetMapping("/stats/overview")
    R<UserStatsOverviewVO> overview(@RequestHeader(HttpConstants.AUTHENTICATION) String authorization);
}
