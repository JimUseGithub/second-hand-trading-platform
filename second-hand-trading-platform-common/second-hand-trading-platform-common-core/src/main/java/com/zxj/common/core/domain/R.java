package com.zxj.common.core.domain;


import com.zxj.common.core.enums.ResultCode;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(name = "R", description = "通用返回对象")
public class R<T> {

    /** 定义一些固定的code，前后端商量好的   0  1  请求成功  常量  2  3  枚举*/
    @Schema(name = "code", description = "状态码, 1000 表示操作成功, 2000 表示服务繁忙请稍后重试, 3000 表示操作失败")
    private int code;

    /** 返回的消息 */
    @Schema(name = "msg", description = "状态码说明")
    private String msg;

    /** 返回的数据 */
    @Schema(name = "data", description = "返回数据")
    private T data;


    /**
     * 通用返回成功, 不带数据
     * @return
     * @param <T>
     */
    public static <T> R<T> ok() {
        return assembleResult(null, ResultCode.SUCCESS);
    }

    /**
     * 通用返回成功, 带数据
     * @param data
     * @param <T>
     * @return
     */
    public static <T> R<T> ok(T data) {
        return assembleResult(data, ResultCode.SUCCESS);
    }

    /**
     * 通用返回失败, 不带数据
     * @param <T>
     * @return
     */
    public static <T> R<T> fail() {
        return assembleResult(null, ResultCode.FAILED);
    }

    /**
     * 通用返回失败, 带错误消息
     */
    public static <T> R<T> fail(int code, String msg) {
        return assembleResult(code, msg, null);
    }

    /**
     * 指定错误码
     *
     * @param resultCode 指定错误码
     * @param <T>
     * @return
     */
    public static <T> R<T> fail(ResultCode resultCode) {
        return assembleResult(null, resultCode);
    }

    private static <T> R<T> assembleResult(T data, ResultCode resultCode) {
        R<T> r = new R<>();
        r.setCode(resultCode.getCode());
        r.setData(data);
        r.setMsg(resultCode.getMsg());
        return r;
    }

    private static <T> R<T> assembleResult(int code, String msg, T data) {
        R<T> r = new R<>();
        r.setCode(code);
        r.setData(data);
        r.setMsg(msg);
        return r;
    }
}
