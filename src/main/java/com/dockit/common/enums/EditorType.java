package com.dockit.common.enums;

import lombok.Getter;

/**
 * 文档编辑器类型 - 对应 Go conf/enumerate.go
 */
@Getter
public enum EditorType {
    MARKDOWN("markdown", "Markdown 编辑器"),
    CHERRY("cherry", "Cherry Markdown"),
    VDITOR("vditor", "Vditor 编辑器（所见即所得/即时渲染/分屏）"),
    QUILL("quill", "富文本 Quill 编辑器");

    private final String code;
    private final String label;

    EditorType(String code, String label) {
        this.code = code;
        this.label = label;
    }
}
