package com.zxj.usercenter.service.admin;

import com.zxj.common.core.domain.vo.PageVO;
import com.zxj.usercenter.domain.admin.dto.UserAdminQueryDTO;
import com.zxj.usercenter.domain.admin.dto.UserCertificationAuditDTO;
import com.zxj.usercenter.domain.admin.dto.UserStatusUpdateDTO;
import com.zxj.api.user.vo.UserStatsOverviewVO;
import com.zxj.usercenter.domain.admin.vo.UserAdminListVO;
import com.zxj.usercenter.domain.admin.vo.UserCertificationVO;

public interface IUserAdminService {

    PageVO<UserAdminListVO> page(UserAdminQueryDTO queryDTO);

    UserStatsOverviewVO statsOverview();

    UserCertificationVO certificationDetail(Long userId);

    boolean updateStatus(UserStatusUpdateDTO dto);

    boolean auditCertification(UserCertificationAuditDTO dto);
}

