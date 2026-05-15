package com.dockit.domain.team.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

/** 团队成员 - 对应 Go md_team_member */
@Data
@TableName("md_team_member")
public class TeamMember {
    @TableId(value = "team_member_id", type = IdType.AUTO)
    private Integer teamMemberId;
    private Integer teamId;
    private Integer memberId;
    private Integer roleId;

    // ===== 兼容别名 =====
    public Long getId() { return teamMemberId == null ? null : teamMemberId.longValue(); }
    public Long getTeamId() { return teamId == null ? null : teamId.longValue(); }
    public void setTeamId(Long id) { this.teamId = id == null ? null : id.intValue(); }
    public Long getMemberId() { return memberId == null ? null : memberId.longValue(); }
    public void setMemberId(Long id) { this.memberId = id == null ? null : id.intValue(); }
}