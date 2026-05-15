package com.dockit.domain.team.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dockit.common.exception.BusinessException;
import com.dockit.common.result.ResultCode;
import com.dockit.domain.team.entity.Team;
import com.dockit.domain.team.entity.TeamBook;
import com.dockit.domain.team.entity.TeamMember;
import com.dockit.domain.team.mapper.TeamBookMapper;
import com.dockit.domain.team.mapper.TeamMapper;
import com.dockit.domain.team.mapper.TeamMemberMapper;
import com.dockit.domain.team.service.TeamService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TeamServiceImpl extends ServiceImpl<TeamMapper, Team> implements TeamService {

    private final TeamMemberMapper teamMemberMapper;
    private final TeamBookMapper teamBookMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Team createTeam(Long memberId, String teamName, String description) {
        Team team = new Team();
        team.setTeamName(teamName);
        team.setOwnerId(memberId);
        team.setCreateTime(java.time.LocalDateTime.now());
        this.save(team);
        // 创建者加入
        TeamMember tm = new TeamMember();
        tm.setTeamId(team.getId());
        tm.setMemberId(memberId);
        tm.setRoleId(0);
        teamMemberMapper.insert(tm);
        return team;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteTeam(Long memberId, Long teamId) {
        Team team = this.getById(teamId);
        if (team == null || !team.getOwnerId().equals(memberId)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
        this.removeById(teamId);
        teamMemberMapper.delete(new LambdaQueryWrapper<TeamMember>().eq(TeamMember::getTeamId, teamId));
        teamBookMapper.delete(new LambdaQueryWrapper<TeamBook>().eq(TeamBook::getTeamId, teamId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addTeamMember(Long memberId, Long teamId, Long targetMemberId, Integer roleId) {
        checkOwner(memberId, teamId);
        TeamMember tm = new TeamMember();
        tm.setTeamId(teamId);
        tm.setMemberId(targetMemberId);
        tm.setRoleId(roleId != null ? roleId : 1);
        teamMemberMapper.insert(tm);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeTeamMember(Long memberId, Long teamId, Long targetMemberId) {
        checkOwner(memberId, teamId);
        teamMemberMapper.delete(new LambdaQueryWrapper<TeamMember>()
                .eq(TeamMember::getTeamId, teamId)
                .eq(TeamMember::getMemberId, targetMemberId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addTeamBook(Long memberId, Long teamId, Long bookId, Integer roleId) {
        checkOwner(memberId, teamId);
        TeamBook tb = new TeamBook();
        tb.setTeamId(teamId);
        tb.setBookId(bookId);
        tb.setCreateTime(java.time.LocalDateTime.now());
        teamBookMapper.insert(tb);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeTeamBook(Long memberId, Long teamId, Long bookId) {
        checkOwner(memberId, teamId);
        teamBookMapper.delete(new LambdaQueryWrapper<TeamBook>()
                .eq(TeamBook::getTeamId, teamId)
                .eq(TeamBook::getBookId, bookId));
    }

    @Override
    public List<Team> listByMember(Long memberId) {
        List<TeamMember> tms = teamMemberMapper.selectList(
                new LambdaQueryWrapper<TeamMember>().eq(TeamMember::getMemberId, memberId));
        if (tms.isEmpty()) return List.of();
        List<Long> teamIds = tms.stream().map(TeamMember::getTeamId).toList();
        return this.listByIds(teamIds);
    }

    @Override
    public List<TeamMember> getTeamMembers(Long teamId) {
        return teamMemberMapper.selectList(
                new LambdaQueryWrapper<TeamMember>().eq(TeamMember::getTeamId, teamId));
    }

    @Override
    public List<Team> listAllEnriched() {
        List<Team> teams = this.list();
        if (teams.isEmpty()) return teams;
        for (Team team : teams) {
            long mc = teamMemberMapper.selectCount(
                    new LambdaQueryWrapper<TeamMember>().eq(TeamMember::getTeamId, team.getId()));
            long bc = teamBookMapper.selectCount(
                    new LambdaQueryWrapper<TeamBook>().eq(TeamBook::getTeamId, team.getId()));
            team.setMemberCount((int) mc);
            team.setBookCount((int) bc);
        }
        return teams;
    }

    @Override
    public List<TeamBook> getTeamBooks(Long teamId) {
        int tid = teamId.intValue();
        return teamBookMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<TeamBook>()
                        .eq("team_id", tid));
    }

    @Override
    public List<TeamBook> getBookTeams(Long bookId) {
        int bid = bookId.intValue();
        return teamBookMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<TeamBook>()
                        .eq("book_id", bid));
    }

    @Override
    public List<Team> findTeamsNotInBook(Long bookId, String keyword, int limit) {
        List<TeamBook> joined = teamBookMapper.selectList(
                new LambdaQueryWrapper<TeamBook>().eq(TeamBook::getBookId, bookId));
        List<Integer> joinedIds = joined.stream()
                .map(tb -> tb.getTeamId() == null ? null : tb.getTeamId().intValue())
                .filter(id -> id != null).toList();

        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Team> qw =
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Team>()
                        .like(keyword != null && !keyword.isEmpty(), "team_name", keyword)
                        .last("LIMIT " + limit);
        if (!joinedIds.isEmpty()) {
            qw.notIn("team_id", joinedIds);
        }
        return this.list(qw);
    }

    private void checkOwner(Long memberId, Long teamId) {
        Team team = this.getById(teamId);
        if (team == null || !team.getOwnerId().equals(memberId)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
    }
}
