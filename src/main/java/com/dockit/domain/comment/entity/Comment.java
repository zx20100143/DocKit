package com.dockit.domain.comment.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/** 评论 - 对应 Go md_comments */
@Data
@TableName("md_comments")
public class Comment {
    @TableId(value = "comment_id", type = IdType.AUTO)
    private Integer commentId;
    private Integer floor;
    private Integer bookId;
    private Integer documentId;
    private String author;
    private Integer memberId;
    private String ipAddress;
    private LocalDateTime commentDate;
    private String content;
    private Integer approved;
    private String userAgent;
    private Integer parentId;
    private Integer agreeCount;
    private Integer againstCount;

    // ===== 兼容别名 =====
    public Long getId() { return commentId == null ? null : commentId.longValue(); }
    public Long getDocumentId() { return documentId == null ? null : documentId.longValue(); }
    public void setDocumentId(Long id) { this.documentId = id == null ? null : id.intValue(); }
    public Long getBookId() { return bookId == null ? null : bookId.longValue(); }
    public void setBookId(Long id) { this.bookId = id == null ? null : id.intValue(); }
    public Long getMemberId() { return memberId == null ? null : memberId.longValue(); }
    public void setMemberId(Long id) { this.memberId = id == null ? null : id.intValue(); }
    public Long getParentId() { return parentId == null ? null : parentId.longValue(); }
    public void setParentId(Long id) { this.parentId = id == null ? null : id.intValue(); }
    public Integer getIsDeleted() { return 0; }
    public void setIsDeleted(Integer v) {}
}