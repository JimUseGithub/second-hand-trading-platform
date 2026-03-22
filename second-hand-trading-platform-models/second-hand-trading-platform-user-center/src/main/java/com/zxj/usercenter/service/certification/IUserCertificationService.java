package com.zxj.usercenter.service.certification;

import com.zxj.usercenter.domain.certification.dto.UserCertificationSubmitDTO;
import com.zxj.usercenter.domain.certification.vo.UserCertificationDetailVO;
import com.zxj.usercenter.domain.certification.vo.UserCertificationStatusVO;

public interface IUserCertificationService {

    boolean submit(String token, UserCertificationSubmitDTO dto);

    UserCertificationStatusVO status(String token);

    UserCertificationDetailVO detail(String token);

    /**
     * 校验用户状态与实名已通过；不通过时抛出业务异常（码 3105「未实名」或 3106「实名审核失败」）。
     */
    void validateUserStatusAndCertified(String token);
}

