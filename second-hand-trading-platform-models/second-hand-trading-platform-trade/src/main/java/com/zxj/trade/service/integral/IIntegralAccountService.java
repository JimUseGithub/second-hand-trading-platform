package com.zxj.trade.service.integral;

import com.zxj.api.trade.vo.IntegralBalanceVO;
import com.zxj.api.trade.vo.IntegralRecordItemVO;

import java.util.List;

/**
 * C 端积分账户查询（余额、流水）。
 */
public interface IIntegralAccountService {

    /**
     * 当前用户积分余额；无账户时返回 0。
     */
    IntegralBalanceVO getBalance(long userId);

    /**
     * 积分流水，按时间倒序，最多 100 条（与 TRD 一致）。
     */
    List<IntegralRecordItemVO> listRecentRecords(long userId);

    int MAX_RECORDS = 100;
}
