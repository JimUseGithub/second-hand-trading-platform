package com.zxj.trade.service.integral;

public interface IIntegralService {

    boolean grantCertificationReward(Long userId);

    /**
     * 管理端手动调整可用积分，并写入 type=4 流水。
     */
    void manualAdjust(Long userId, int amount, String remark);
}
