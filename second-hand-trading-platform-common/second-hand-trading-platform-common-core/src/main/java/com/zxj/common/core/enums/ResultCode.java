package com.zxj.common.core.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum ResultCode {

    /** 定义状态码 */

    //操作唱功
    SUCCESS(1000, "操作成功"),

    //服务器内部错误，友好提示
    ERROR(2000, "服务繁忙请稍后重试"),

    //操作失败，但是服务器不存在异常
    FAILED(3000, "操作失败"),
    FAILED_UNAUTHORIZED(3001, "未授权"),
    FAILED_PARAMS_VALIDATE(3002, "参数校验失败"),
    FAILED_NOT_EXISTS(3003, "资源不存在"),
    FAILED_ALREADY_EXISTS(3004, "资源已存在"),

    AILED_USER_EXISTS(3101, "用户已存在"),
    FAILED_USER_NOT_EXISTS(3102, "用户不存在"),
    FAILED_LOGIN(3103, "账号或密码错误"),
    FAILED_USER_BANNED(3104, "您已被列入黑名单, 请联系管理员."),

    /** 内部/跨服务：用户未提交实名或尚在审核中（非已通过） */
    FAILED_USER_NOT_CERTIFIED(3105, "未实名"),

    /** 内部/跨服务：管理员审核驳回 */
    FAILED_USER_CERTIFICATION_REJECTED(3106, "实名审核失败"),

    /**
     * 对前端/调用方统一展示：未实名或未通过审核（勿将 3105/3106 的文案直接透出给 C 端时，应映射为本码）
     */
    FAILED_USER_CERTIFICATION_BLOCKED(3107, "账号未实名或者实名未通过，请重新进行实名认证"),

    FAILED_FILE_UPLOAD(3401, "文件上传失败"),
    FAILED_FILE_UPLOAD_TIME_LIMIT(3402, "当天上传图片数量超过上限"),

    /** 分类下仍存在上架或已下单商品，禁止删除分类 */
    FAILED_CATEGORY_HAS_ACTIVE_GOODS(3201, "该分类下存在上架或已下单商品，无法删除"),

    /** 商品当前状态不允许执行该操作 */
    FAILED_GOODS_STATUS_CONFLICT(3202, "当前商品状态不允许该操作"),

    /** 积分不足（下单时可用余额） */
    FAILED_INTEGRAL_INSUFFICIENT(3203, "积分不足"),

    /** 订单状态不允许该操作 */
    FAILED_ORDER_STATUS_CONFLICT(3204, "当前订单状态不允许该操作"),

    /** 不能购买自己发布的商品 */
    FAILED_CANNOT_BUY_OWN_GOODS(3205, "不能购买自己的商品"),

    /** 同一订单不允许重复评价 */
    FAILED_CREDIT_ALREADY_RATED(3301, "您已经评价过该订单");

    private final int code;

    private final String msg;

    /**
     * 按数值反查枚举（用于解析跨服务 {@code R} 的 code）。
     */
    public static ResultCode fromCodeOrNull(int code) {
        for (ResultCode c : values()) {
            if (c.code == code) {
                return c;
            }
        }
        return null;
    }
}
