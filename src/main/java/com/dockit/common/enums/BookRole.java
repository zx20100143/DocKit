package com.dockit.common.enums;

import lombok.Getter;

/**
 * 知识库成员角色枚举 - 对应 Go conf/enumerate.go 中知识库权限定义
 * 知识库级别权限：创建者 > 管理员 > 编辑者 > 观察者
 */
@Getter
public enum BookRole {

    FOUNDER(0, "创建者"),
    ADMIN(1, "管理员"),
    EDITOR(2, "编辑者"),
    OBSERVER(3, "观察者");

    private final int value;
    private final String label;

    BookRole(int value, String label) {
        this.value = value;
        this.label = label;
    }

    public static BookRole of(int value) {
        for (BookRole role : values()) {
            if (role.value == value) return role;
        }
        return OBSERVER;
    }

    /**
     * 是否有编辑权限（编辑者及以上）
     */
    public boolean canEdit() {
        return this.value <= EDITOR.value;
    }

    /**
     * 是否有管理权限（管理员及以上）
     */
    public boolean canManage() {
        return this.value <= ADMIN.value;
    }
}
