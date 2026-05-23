package com.dockit.domain.itemset.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/** 项目空间 - 对应 Go md_itemsets */
@Data
@TableName("md_itemsets")
public class Itemset {
    @TableId(value = "item_id", type = IdType.AUTO)
    private Integer itemId;
    private String itemName;
    private String itemKey;
    private String description;
    private Integer memberId;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime modifyTime;
    private Integer modifyAt;

    /** 项目数量（非DB字段，查询后填充） */
    @TableField(exist = false)
    private Integer bookNumber;

    /** 创建人名称（非DB字段，查询后填充） */
    @TableField(exist = false)
    private String createName;

    // ===== 兼容别名 =====
    public Long getId() { return itemId == null ? null : itemId.longValue(); }
    public Long getMemberId() { return memberId == null ? null : memberId.longValue(); }
    public void setMemberId(Long memberId) { this.memberId = memberId == null ? null : memberId.intValue(); }
    public Long getOwnerId() { return getMemberId(); }
    public void setOwnerId(Long ownerId) { setMemberId(ownerId); }
    public Integer getIsDeleted() { return 0; }
    public void setIsDeleted(Integer v) {}
}