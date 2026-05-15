package com.dockit.common.result;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.io.Serializable;

/**
 * 统一响应体 - 对应 Go 版本 BaseController 的 JSON 响应格式
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class R<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 响应码：0=成功，非0=失败 */
    private int errcode;

    /** 响应信息 */
    private String message;

    /** 响应数据 */
    private T data;

    private R() {}

    // ==================== 成功 ====================

    public static <T> R<T> ok() {
        R<T> r = new R<>();
        r.errcode = ResultCode.SUCCESS.getCode();
        r.message = ResultCode.SUCCESS.getMessage();
        return r;
    }

    public static <T> R<T> ok(T data) {
        R<T> r = ok();
        r.data = data;
        return r;
    }

    public static <T> R<T> ok(String message, T data) {
        R<T> r = new R<>();
        r.errcode = ResultCode.SUCCESS.getCode();
        r.message = message;
        r.data = data;
        return r;
    }

    // ==================== 失败 ====================

    public static <T> R<T> fail(ResultCode code) {
        R<T> r = new R<>();
        r.errcode = code.getCode();
        r.message = code.getMessage();
        return r;
    }

    public static <T> R<T> fail(int code, String message) {
        R<T> r = new R<>();
        r.errcode = code;
        r.message = message;
        return r;
    }

    public static <T> R<T> fail(String message) {
        return fail(ResultCode.INTERNAL_SERVER_ERROR.getCode(), message);
    }

    public static <T> R<T> unauthorized(String message) {
        return fail(ResultCode.UNAUTHORIZED.getCode(), message);
    }

    public static <T> R<T> forbidden(String message) {
        return fail(ResultCode.FORBIDDEN.getCode(), message);
    }

    public boolean isOk() {
        return this.errcode == ResultCode.SUCCESS.getCode();
    }
}
