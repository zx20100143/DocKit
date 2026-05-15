package com.dockit.common.enums;

import lombok.Getter;

/**
 * 认证方式枚举 - 对应 Go conf/enumerate.go 中的 AuthMethod 定义
 */
@Getter
public enum AuthMethod {

    LOCAL("local", "本地认证"),
    LDAP("ldap", "LDAP/AD 认证"),
    HTTP("http", "HTTP 接口认证"),
    OAUTH2_DINGTALK("dingtalk", "钉钉 OAuth2"),
    OAUTH2_WECOM("wecom", "企业微信 OAuth2"),
    OAUTH2_GENERIC("oauth2", "通用 OAuth2");

    private final String code;
    private final String label;

    AuthMethod(String code, String label) {
        this.code = code;
        this.label = label;
    }

    public static AuthMethod of(String code) {
        for (AuthMethod m : values()) {
            if (m.code.equalsIgnoreCase(code)) return m;
        }
        return LOCAL;
    }
}
