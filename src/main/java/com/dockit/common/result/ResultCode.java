package com.dockit.common.result;

import lombok.Getter;

/**
 * 业务响应码 - 对应 Go 版本 conf/enumerate.go 中的错误码定义
 */
@Getter
public enum ResultCode {

    // 通用
    SUCCESS(0, "操作成功"),
    INTERNAL_SERVER_ERROR(5001, "服务器内部错误"),
    BAD_REQUEST(4000, "请求参数错误"),
    UNAUTHORIZED(4001, "未登录或登录已过期"),
    FORBIDDEN(4003, "无权限访问"),
    NOT_FOUND(4004, "资源不存在"),
    METHOD_NOT_ALLOWED(4005, "请求方法不支持"),
    TOO_MANY_REQUESTS(4029, "请求过于频繁，请稍后再试"),

    // 用户模块
    USER_NOT_FOUND(10001, "用户不存在"),
    USER_ACCOUNT_EXISTS(10002, "账号已存在"),
    USER_EMAIL_EXISTS(10003, "邮箱已被注册"),
    USER_PASSWORD_ERROR(10004, "账号或密码错误"),
    USER_DISABLED(10005, "账号已被禁用"),
    USER_CAPTCHA_ERROR(10006, "验证码错误或已过期"),
    USER_OLD_PASSWORD_ERROR(10007, "原密码不正确"),

    // 知识库模块
    BOOK_NOT_FOUND(20001, "知识库不存在"),
    BOOK_IDENTIFY_EXISTS(20002, "知识库标识已存在"),
    BOOK_PASSWORD_ERROR(20003, "访问密码错误"),
    BOOK_ACCESS_DENIED(20004, "无权访问该知识库"),
    BOOK_MEMBER_EXISTS(20005, "成员已在该知识库中"),

    // 文档模块
    DOC_NOT_FOUND(30001, "文档不存在"),
    DOC_IDENTIFY_EXISTS(30002, "文档标识在当前知识库中已存在"),
    DOC_EXPORT_FAILED(30003, "文档导出失败"),

    // 团队模块
    TEAM_NOT_FOUND(40001, "团队不存在"),
    TEAM_MEMBER_EXISTS(40002, "成员已在该团队中"),

    // 文件上传
    FILE_TYPE_NOT_ALLOWED(50001, "不支持的文件类型"),
    FILE_SIZE_EXCEEDED(50002, "文件大小超出限制"),
    FILE_UPLOAD_FAILED(50003, "文件上传失败");

    private final int code;
    private final String message;

    ResultCode(int code, String message) {
        this.code = code;
        this.message = message;
    }
}
