package com.dockit.domain.team.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dockit.domain.team.entity.Team;
import com.dockit.domain.team.entity.TeamMember;

import java.util.List;

public interface TeamService extends IService<Team> {
    Team createTeam(Long memberId, String teamName, String description);
    void deleteTeam(Long memberId, Long teamId);
    void addTeamMember(Long memberId, Long teamId, Long targetMemberId, Integer roleId);
    void removeTeamMember(Long memberId, Long teamId, Long targetMemberId);
    void addTeamBook(Long memberId, Long teamId, Long bookId, Integer roleId);
    void removeTeamBook(Long memberId, Long teamId, Long bookId);
    List<Team> listByMember(Long memberId);
    List<TeamMember> getTeamMembers(Long teamId);
    /** 列出所有团队并填充成员数量和项目数量 */
    List<Team> listAllEnriched();
}
