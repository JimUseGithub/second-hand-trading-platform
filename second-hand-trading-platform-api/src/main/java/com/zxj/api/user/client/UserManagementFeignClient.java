package com.zxj.api.user.client;

import com.zxj.api.user.dto.UserAdminQueryDTO;
import com.zxj.api.user.dto.UserCertificationAuditDTO;
import com.zxj.api.user.dto.UserStatusUpdateDTO;
import com.zxj.api.user.vo.UserAdminListVO;
import com.zxj.api.user.vo.UserCertificationVO;
import com.zxj.api.user.vo.UserStatsOverviewVO;
import com.zxj.common.core.contains.HttpConstants;
import com.zxj.common.core.domain.R;
import com.zxj.common.core.domain.vo.PageVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.cloud.openfeign.SpringQueryMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

/**
 * user-service 管理端内部接口聚合（供 system-service）。
 */
@FeignClient(name = "user-service", contextId = "userManagementFeignClient", path = "/inner/user")
public interface UserManagementFeignClient {

    @GetMapping("/stats/overview")
    R<UserStatsOverviewVO> statsOverview(@RequestHeader(HttpConstants.AUTHENTICATION) String authorization);

    @GetMapping("/page")
    R<PageVO<UserAdminListVO>> page(@RequestHeader(HttpConstants.AUTHENTICATION) String authorization,
                                    @SpringQueryMap UserAdminQueryDTO query);

    @GetMapping("/certification/{userId}")
    R<UserCertificationVO> certificationDetail(@RequestHeader(HttpConstants.AUTHENTICATION) String authorization,
                                               @PathVariable("userId") Long userId);

    @PutMapping("/status")
    R<Void> updateStatus(@RequestHeader(HttpConstants.AUTHENTICATION) String authorization,
                         @RequestBody UserStatusUpdateDTO dto);

    @PutMapping("/certification/audit")
    R<Void> auditCertification(@RequestHeader(HttpConstants.AUTHENTICATION) String authorization,
                               @RequestBody UserCertificationAuditDTO dto);
}
