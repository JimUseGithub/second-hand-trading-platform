package com.zxj.system.service.audit;

import com.zxj.common.core.utils.ThreadLocalUtil;
import com.zxj.system.domain.audit.SysOperation;
import com.zxj.system.mapper.audit.SysOperationMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class SysOperationRecorder {

    private static final int REMARK_MAX = 255;

    private final SysOperationMapper sysOperationMapper;

    public void record(String operation, String remark) {
        Long sysUserId = ThreadLocalUtil.getUserId();
        if (sysUserId == null) {
            log.warn("SysOperationRecorder.skip: no sysUserId in context, op={}", operation);
            return;
        }
        if (operation == null) {
            return;
        }
        String rm = remark == null ? null : remark.trim();
        if (rm != null && rm.length() > REMARK_MAX) {
            rm = rm.substring(0, REMARK_MAX);
        }
        SysOperation row = new SysOperation();
        row.setSysUserId(sysUserId);
        row.setOperation(operation);
        row.setRemark(rm);
        sysOperationMapper.insert(row);
    }
}
