package com.dockit.common.enums;

import lombok.Getter;

/**
 * 成员角色枚举 - 对应 Go conf/enumerate.go 中的角色定义
 * 系统级别权限：超级管理员 > 管理员 > 普通用户 > 只读用户
 */
@Getter
public enum MemberRole {

    SUPER_ADMIN(0, "超级管理员"),
    ADMIN(1, "管理员"),
    GENERAL(2, "普通用户"),
    READONLY(3, "只读用户");

    private final int value;
    private final String label;

    MemberRole(int value, String label) {
        this.value = value;
        this.label = label;
    }

    public static MemberRole of(int value) {
        for (MemberRole role : values()) {
            if (role.value == value) return role;
        }
        return READONLY;
    }

    /**
     * 是否拥有管理员及以上权限
     */
    public boolean isAdmin() {
        return this.value <= ADMIN.value;
    }
}
