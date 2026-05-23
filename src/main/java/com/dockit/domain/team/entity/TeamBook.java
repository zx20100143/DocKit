package com.dockit.domain.team.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/** 团队-知识库关系 - 对应 Go md_team_relationship */
@Data
@TableName("md_team_relationship")
public class TeamBook {
    @TableId(value = "team_relationship_id", type = IdType.AUTO)
    private Integer teamRelationshipId;
    private Integer bookId;
    private Integer teamId;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    // ===== 兼容别名 =====
    public Long getId() { return teamRelationshipId == null ? null : teamRelationshipId.longValue(); }
    public Long getBookId() { return bookId == null ? null : bookId.longValue(); }
    public void setBookId(Long id) { this.bookId = id == null ? null : id.intValue(); }
    public Long getTeamId() { return teamId == null ? null : teamId.longValue(); }
    public void setTeamId(Long id) { this.teamId = id == null ? null : id.intValue(); }
}