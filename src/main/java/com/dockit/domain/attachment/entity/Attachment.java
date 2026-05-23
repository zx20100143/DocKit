package com.dockit.domain.attachment.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/** 附件 - 对应 Go md_attachment */
@Data
@TableName("md_attachment")
public class Attachment {
    @TableId(value = "attachment_id", type = IdType.AUTO)
    private Integer attachmentId;
    private Integer bookId;
    private Integer documentId;
    private String fileName;
    private String filePath;
    private Double fileSize;
    private String httpPath;
    private String fileExt;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    private Integer createAt;

    @TableField(exist = false)
    private String bookName;

    @TableField(exist = false)
    private String fileShortSize;

    @TableField(exist = false)
    private Boolean isExist;

    // ===== 兼容别名 =====
    public Long getId() { return attachmentId == null ? null : attachmentId.longValue(); }
    public Long getBookId() { return bookId == null ? null : bookId.longValue(); }
    public void setBookId(Long id) { this.bookId = id == null ? null : id.intValue(); }
    public Long getDocumentId() { return documentId == null ? null : documentId.longValue(); }
    public void setDocumentId(Long id) { this.documentId = id == null ? null : id.intValue(); }
    public Long getUploaderId() { return createAt == null ? null : createAt.longValue(); }
    public void setUploaderId(Long id) { this.createAt = id == null ? null : id.intValue(); }
    public Long getFileSize() { return fileSize == null ? null : fileSize.longValue(); }
    public void setFileSize(Long size) { this.fileSize = size == null ? null : size.doubleValue(); }
    public Integer getIsDeleted() { return 0; }
    public void setIsDeleted(Integer v) {}
}