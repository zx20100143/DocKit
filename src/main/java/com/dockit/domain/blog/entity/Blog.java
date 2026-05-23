package com.dockit.domain.blog.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/** 博文 - 对应 Go md_blogs */
@Data
@TableName("md_blogs")
public class Blog {
    @TableId(value = "blog_id", type = IdType.AUTO)
    private Integer blogId;
    private String blogTitle;
    private String blogIdentify;
    private Integer orderIndex;
    private Integer memberId;
    private Integer blogType;
    private Integer documentId;
    private String blogExcerpt;
    private String blogContent;
    private String blogRelease;
    private String blogStatus;
    private String password;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime modifyTime;
    private Integer modifyAt;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    private Long version;

    /** 作者名（非DB字段，查询后填充） */
    @TableField(exist = false)
    private String createName;

    // ===== 兼容别名 =====
    public Long getId() { return blogId == null ? null : blogId.longValue(); }
    public void setId(Long id) { this.blogId = id == null ? null : id.intValue(); }
    public Long getMemberId() { return memberId == null ? null : memberId.longValue(); }
    public void setMemberId(Long memberId) { this.memberId = memberId == null ? null : memberId.intValue(); }
    public String getStatus() { return blogStatus; }
    public void setStatus(String s) { this.blogStatus = s; }
    public String getContent() { return blogContent; }
    public void setContent(String c) { this.blogContent = c; }
    public String getReleaseContent() { return blogRelease; }
    public void setReleaseContent(String r) { this.blogRelease = r; }
    public Integer getIsDeleted() { return 0; }
    public void setIsDeleted(Integer v) {}
}