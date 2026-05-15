package com.dockit.domain.template.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/** 模板 - 对应 Go md_templates */
@Data
@TableName("md_templates")
public class MdTemplate {
    @TableId(value = "template_id", type = IdType.AUTO)
    private Integer templateId;
    private String templateName;
    private Integer memberId;
    private Integer bookId;
    private Integer isGlobal;
    private String templateContent;
    private LocalDateTime createTime;
    private LocalDateTime modifyTime;
    private Integer modifyAt;
    private Long version;

    public Long getId() { return templateId == null ? null : templateId.longValue(); }
}