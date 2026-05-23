package com.dockit.domain.book.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/** 知识库 - 对应 Go md_books (字段完全对齐，额外提供兼容别名方法) */
@Data
@TableName("md_books")
public class Book {
    @TableId(value = "book_id", type = IdType.AUTO)
    private Integer bookId;
    private String bookName;
    private Integer itemId;
    private String identify;
    private Integer autoRelease;
    private Integer isDownload;
    private Integer orderIndex;
    private String description;
    private String publisher;
    private String label;
    private Integer privatelyOwned;
    private String privateToken;
    private String bookPassword;
    /** 0正常/1已删除 */
    private Integer status;
    private String editor;
    private Integer docCount;
    private String commentStatus;
    private Integer commentCount;
    private String cover;
    private String theme;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    private Integer historyCount;
    private Integer isEnableShare;
    /** 作者/创建者id */
    private Integer memberId;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime modifyTime;
    private Long version;
    private Integer isUseFirstDocument;
    private Integer autoSave;
    private Integer printState;

    @TableField(exist = false)
    private String createName;

    /** 当前用户在此知识库的角色（仅查询时填充） */
    @TableField(exist = false)
    private Integer roleId;

    // ===== 兼容别名：供 Service 层调用 =====
    public Long getId() { return bookId == null ? null : bookId.longValue(); }
    public void setId(Long id) { this.bookId = id == null ? null : id.intValue(); }
    public Long getOwnerId() { return memberId == null ? null : memberId.longValue(); }
    public void setOwnerId(Long ownerId) { this.memberId = ownerId == null ? null : ownerId.intValue(); }
    public Integer getIsDeleted() { return status; }
    public void setIsDeleted(Integer v) { this.status = v; }
}