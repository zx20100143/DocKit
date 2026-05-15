package com.dockit.domain.team.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dockit.domain.team.entity.Team;
import com.dockit.domain.team.entity.TeamBook;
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

    /** 获取团队的知识库列表 */
    List<TeamBook> getTeamBooks(Long teamId);

    /** 搜索未加入某书的团队（用于 select2） */
    List<Team> findTeamsNotInBook(Long bookId, String keyword, int limit);

    /** 获取书籍所属团队列表（带 teamRelationshipId） */
    List<TeamBook> getBookTeams(Long bookId);
}
