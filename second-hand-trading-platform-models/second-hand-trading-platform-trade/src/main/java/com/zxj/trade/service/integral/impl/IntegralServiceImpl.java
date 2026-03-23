package com.zxj.trade.service.integral.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.zxj.trade.domain.integral.IntegralRecordType;
import com.zxj.trade.domain.integral.entity.IntegralRecord;
import com.zxj.trade.domain.integral.entity.UserIntegral;
import com.zxj.trade.mapper.integral.IntegralRecordMapper;
import com.zxj.trade.mapper.integral.UserIntegralMapper;
import com.zxj.trade.service.integral.IIntegralService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class IntegralServiceImpl implements IIntegralService {

    private static final int CERTIFICATION_REWARD_AMOUNT = 1000;

    private final UserIntegralMapper userIntegralMapper;
    private final IntegralRecordMapper integralRecordMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean grantCertificationReward(Long userId) {
        if (userId == null) {
            return false;
        }

        Long rewarded = integralRecordMapper.selectCount(
                Wrappers.<IntegralRecord>lambdaQuery()
                        .eq(IntegralRecord::getUserId, userId)
                        .eq(IntegralRecord::getType, IntegralRecordType.CERTIFICATION_REWARD)
        );
        if (rewarded != null && rewarded > 0) {
            return true;
        }

        UserIntegral account = userIntegralMapper.selectOne(
                Wrappers.<UserIntegral>lambdaQuery()
                        .eq(UserIntegral::getUserId, userId)
        );

        int newBalance;
        if (account == null) {
            account = new UserIntegral();
            account.setUserId(userId);
            account.setBalance(CERTIFICATION_REWARD_AMOUNT);
            account.setFrozenBalance(0);
            if (userIntegralMapper.insert(account) <= 0) {
                return false;
            }
            newBalance = CERTIFICATION_REWARD_AMOUNT;
        } else {
            int currentBalance = account.getBalance() == null ? 0 : account.getBalance();
            newBalance = currentBalance + CERTIFICATION_REWARD_AMOUNT;
            account.setBalance(newBalance);
            if (userIntegralMapper.updateById(account) <= 0) {
                return false;
            }
        }

        IntegralRecord record = new IntegralRecord();
        record.setUserId(userId);
        record.setType(IntegralRecordType.CERTIFICATION_REWARD);
        record.setAmount(CERTIFICATION_REWARD_AMOUNT);
        record.setBalance(newBalance);
        record.setRemark("实名认证赠送");
        return integralRecordMapper.insert(record) > 0;
    }
}
