package com.zxj.usercenter.service.certification;

import com.zxj.usercenter.domain.certification.dto.UserCertificationSubmitDTO;
import com.zxj.usercenter.domain.certification.vo.UserCertificationDetailVO;
import com.zxj.usercenter.domain.certification.vo.UserCertificationStatusVO;

public interface IUserCertificationService {

    boolean submit(String token, UserCertificationSubmitDTO dto);

    UserCertificationStatusVO status(String token);

    UserCertificationDetailVO detail(String token);

    boolean validateUserStatusAndCertified(String token);
}

