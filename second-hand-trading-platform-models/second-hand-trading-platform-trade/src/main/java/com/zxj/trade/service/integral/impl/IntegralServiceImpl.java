package com.zxj.trade.service.integral.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.zxj.common.core.enums.ResultCode;
import com.zxj.common.security.exception.ServiceException;
import com.zxj.trade.domain.integral.IntegralRecordType;
import com.zxj.trade.domain.integral.entity.IntegralRecord;
import com.zxj.trade.domain.integral.entity.UserIntegral;
import com.zxj.trade.mapper.integral.IntegralRecordMapper;
import com.zxj.trade.mapper.integral.UserIntegralMapper;
import com.zxj.trade.service.integral.IIntegralService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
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

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void manualAdjust(Long userId, int amount, String remark) {
        if (userId == null || StrUtil.isBlank(remark)) {
            throw new ServiceException(ResultCode.FAILED_PARAMS_VALIDATE);
        }
        String rm = remark.trim();
        if (rm.length() > 100) {
            rm = rm.substring(0, 100);
        }
        ensureAccount(userId);
        UserIntegral acc = lockAccount(userId);
        int bal = nz(acc.getBalance());
        int newBal = bal + amount;
        if (newBal < 0) {
            throw new ServiceException(ResultCode.FAILED_INTEGRAL_INSUFFICIENT);
        }
        acc.setBalance(newBal);
        if (userIntegralMapper.updateById(acc) <= 0) {
            throw new ServiceException(ResultCode.ERROR);
        }
        IntegralRecord record = new IntegralRecord();
        record.setUserId(userId);
        record.setType(IntegralRecordType.MANUAL_ADJUST);
        record.setAmount(amount);
        record.setBalance(newBal);
        record.setRemark(rm);
        if (integralRecordMapper.insert(record) <= 0) {
            throw new ServiceException(ResultCode.ERROR);
        }
    }

    private void ensureAccount(long userId) {
        UserIntegral exist = userIntegralMapper.selectOne(
                Wrappers.<UserIntegral>lambdaQuery().eq(UserIntegral::getUserId, userId)
        );
        if (exist != null) {
            return;
        }
        UserIntegral row = new UserIntegral();
        row.setUserId(userId);
        row.setBalance(0);
        row.setFrozenBalance(0);
        try {
            userIntegralMapper.insert(row);
        } catch (DuplicateKeyException ignored) {
            // concurrent insert
        }
    }

    private UserIntegral lockAccount(long userId) {
        UserIntegral acc = userIntegralMapper.selectOne(
                Wrappers.<UserIntegral>lambdaQuery()
                        .eq(UserIntegral::getUserId, userId)
                        .last("FOR UPDATE")
        );
        if (acc == null) {
            throw new ServiceException(ResultCode.ERROR);
        }
        return acc;
    }

    private static int nz(Integer v) {
        return v == null ? 0 : v;
    }
}
