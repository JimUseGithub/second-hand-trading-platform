package com.zxj.system.service.audit;

/**
 * 写入 tb_sys_operation.operation 的取值（简短常量，便于检索）。
 */
public final class SysAuditOperation {

    private SysAuditOperation() {
    }

    /** 启用/禁用 C 端用户 */
    public static final String USER_STATUS = "USER_STATUS";

    /** 实名认证审核 */
    public static final String CERTIFICATION_AUDIT = "CERTIFICATION_AUDIT";

    /** 积分手动调整 */
    public static final String INTEGRAL_MANUAL = "INTEGRAL_MANUAL";
}
