package com.dockit.domain.document.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/** 文档 - 对应 Go md_documents */
@Data
@TableName("md_documents")
public class Document {
    @TableId(value = "document_id", type = IdType.AUTO)
    private Integer documentId;
    private String documentName;
    private String identify;
    private Integer bookId;
    private Integer parentId;
    private Integer orderSort;
    private String markdown;
    private String markdownTheme;
    @TableField(value = "`release`")
    private String release;
    private String content;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    private Integer memberId;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime modifyTime;
    private Integer modifyAt;
    private Long version;
    private Integer isOpen;
    private Integer viewCount;

    // ===== 兼容别名 =====
    public Long getId() { return documentId == null ? null : documentId.longValue(); }
    public void setId(Long id) { this.documentId = id == null ? null : id.intValue(); }
    public Long getAuthorId() { return memberId == null ? null : memberId.longValue(); }
    public void setAuthorId(Long authorId) { this.memberId = authorId == null ? null : authorId.intValue(); }
    public String getDocName() { return documentName; }
    public void setDocName(String docName) { this.documentName = docName; }
    public Long getBookId() { return bookId == null ? null : bookId.longValue(); }
    public void setBookId(Long bookId) { this.bookId = bookId == null ? null : bookId.intValue(); }
    public Long getParentId() { return parentId == null ? null : parentId.longValue(); }
    public void setParentId(Long parentId) { this.parentId = parentId == null ? null : parentId.intValue(); }
    public Integer getIsDeleted() { return 0; }
    public void setIsDeleted(Integer v) { /* Go版无此字段，忽略 */ }
}