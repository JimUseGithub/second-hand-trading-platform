package com.zxj.usercenter.service.credit;

import com.zxj.usercenter.domain.credit.dto.CreditSubmitDTO;
import com.zxj.usercenter.domain.credit.vo.CreditRecordVO;
import com.zxj.usercenter.domain.credit.vo.CreditScoreVO;

import java.util.List;

public interface ICreditService {

    CreditScoreVO score(String token);

    boolean submit(String token, CreditSubmitDTO dto);

    List<CreditRecordVO> records(String token);
}
