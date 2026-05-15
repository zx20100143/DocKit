package com.dockit.domain.book.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

/** 知识库成员关系 - 对应 Go md_relationship */
@Data
@TableName("md_relationship")
public class BookMember {
    @TableId(value = "relationship_id", type = IdType.AUTO)
    private Integer relationshipId;
    private Integer memberId;
    private Integer bookId;
    private Integer roleId;

    // ===== 兼容别名 =====
    public Long getId() { return relationshipId == null ? null : relationshipId.longValue(); }
    public Long getBookId() { return bookId == null ? null : bookId.longValue(); }
    public void setBookId(Long bookId) { this.bookId = bookId == null ? null : bookId.intValue(); }
    public Long getMemberId() { return memberId == null ? null : memberId.longValue(); }
    public void setMemberId(Long memberId) { this.memberId = memberId == null ? null : memberId.intValue(); }
}