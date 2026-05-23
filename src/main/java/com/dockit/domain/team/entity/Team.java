package com.dockit.domain.team.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/** 团队 - 对应 Go md_teams */
@Data
@TableName("md_teams")
public class Team {
    @TableId(value = "team_id", type = IdType.AUTO)
    private Integer teamId;
    private String teamName;
    private Integer memberId;
    private Integer isDelete;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    // ===== 兼容别名 =====
    public Long getId() { return teamId == null ? null : teamId.longValue(); }
    public Long getOwnerId() { return memberId == null ? null : memberId.longValue(); }
    public void setOwnerId(Long ownerId) { this.memberId = ownerId == null ? null : ownerId.intValue(); }
    public Integer getIsDeleted() { return isDelete; }
    public void setIsDeleted(Integer v) { this.isDelete = v; }

    /** 成员数量（非DB字段，查询后填充） */
    @TableField(exist = false)
    private Integer memberCount = 0;
    /** 项目数量（非DB字段，查询后填充） */
    @TableField(exist = false)
    private Integer bookCount = 0;
}