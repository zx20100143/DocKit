package com.dockit.domain.document.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/** 文档历史 - 对应 Go md_document_history */
@Data
@TableName("md_document_history")
public class DocumentHistory {
    @TableId(value = "history_id", type = IdType.AUTO)
    private Integer historyId;
    private String action;
    private String actionName;
    private Integer documentId;
    private String documentName;
    private Integer parentId;
    private String markdown;
    private String content;
    private Integer memberId;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime modifyTime;
    private Integer modifyAt;
    private Long version;
    private Integer isOpen;

    // ===== 兼容别名 =====
    public Long getId() { return historyId == null ? null : historyId.longValue(); }
    public Long getDocumentId() { return documentId == null ? null : documentId.longValue(); }
    public void setDocumentId(Long id) { this.documentId = id == null ? null : id.intValue(); }
    public Long getOperatorId() { return memberId == null ? null : memberId.longValue(); }
    public void setOperatorId(Long id) { this.memberId = id == null ? null : id.intValue(); }
    public Long getBookId() { return null; }
    public void setBookId(Long id) {}
}