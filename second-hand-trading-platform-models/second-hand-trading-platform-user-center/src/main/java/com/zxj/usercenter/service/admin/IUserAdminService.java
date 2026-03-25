package com.zxj.usercenter.service.admin;

import com.zxj.api.user.dto.UserAdminQueryDTO;
import com.zxj.api.user.dto.UserCertificationAuditDTO;
import com.zxj.api.user.dto.UserStatusUpdateDTO;
import com.zxj.api.user.vo.UserAdminListVO;
import com.zxj.api.user.vo.UserCertificationVO;
import com.zxj.api.user.vo.UserStatsOverviewVO;
import com.zxj.common.core.domain.vo.PageVO;

public interface IUserAdminService {

    PageVO<UserAdminListVO> page(UserAdminQueryDTO queryDTO);

    UserStatsOverviewVO statsOverview();

    UserCertificationVO certificationDetail(Long userId);

    boolean updateStatus(UserStatusUpdateDTO dto);

    boolean auditCertification(UserCertificationAuditDTO dto);
}

