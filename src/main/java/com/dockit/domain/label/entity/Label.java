package com.dockit.domain.label.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

/** 标签 - 对应 Go md_label */
@Data
@TableName("md_label")
public class Label {
    @TableId(value = "label_id", type = IdType.AUTO)
    private Integer labelId;
    private String labelName;
    private Integer bookNumber;

    // ===== 兼容别名 =====
    @JsonIgnore
    public Long getId() { return labelId == null ? null : labelId.longValue(); }
    @JsonIgnore
    public Integer getBookCount() { return bookNumber; }
    public void setBookCount(Integer n) { this.bookNumber = n; }
}