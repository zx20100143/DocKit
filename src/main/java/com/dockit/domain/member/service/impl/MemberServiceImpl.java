package com.dockit.domain.member.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dockit.common.constant.DocKitConst;
import com.dockit.common.exception.BusinessException;
import com.dockit.common.result.ResultCode;
import com.dockit.domain.member.entity.Member;
import com.dockit.domain.member.mapper.MemberMapper;
import com.dockit.domain.member.service.MemberService;
import com.dockit.infra.mail.IMailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class MemberServiceImpl extends ServiceImpl<MemberMapper, Member> implements MemberService {

    private final PasswordEncoder passwordEncoder;
    private final CacheManager cacheManager;
    private final IMailService mailService;

    private static final String PWD_RESET_PREFIX = "pwd:reset:";
    private static final String PWD_RESET_CACHE  = "pwdReset";

    @Override
    public Member login(String accountOrEmail, String password) {
        Member member = baseMapper.findByAccountOrEmail(accountOrEmail);
        if (member == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        if (member.getStatus() == 1) {
            throw new BusinessException(ResultCode.USER_DISABLED);
        }
        String authMethod = member.getAuthMethod();
        if (authMethod == null || authMethod.equals("local")) {
            if (!passwordEncoder.matches(password, member.getPassword())) {
                throw new BusinessException(ResultCode.USER_PASSWORD_ERROR);
            }
        }
        // LDAP/HTTP 认证在 AccountController 中处理
        // 更新最后登录时间
        member.setLastLoginTime(LocalDateTime.now());
        this.updateById(member);
        return member;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Member register(String account, String password, String email, String confirmPassword) {
        if (!password.equals(confirmPassword)) {
            throw new BusinessException("两次密码不一致");
        }
        if (password.length() < 6 || password.length() > 50) {
            throw new BusinessException("密码长度需在6-50位之间");
        }
        // 账号唯一性检查
        if (this.count(new LambdaQueryWrapper<Member>().eq(Member::getAccount, account)) > 0) {
            throw new BusinessException(ResultCode.USER_ACCOUNT_EXISTS);
        }
        // 邮箱唯一性检查
        if (StringUtils.hasText(email)) {
            if (this.count(new LambdaQueryWrapper<Member>().eq(Member::getEmail, email)) > 0) {
                throw new BusinessException(ResultCode.USER_EMAIL_EXISTS);
            }
        }
        Member member = new Member();
        member.setAccount(account);
        member.setPassword(passwordEncoder.encode(password));
        member.setEmail(email != null ? email : "");
        member.setRole(DocKitConst.ROLE_GENERAL);
        member.setStatus(0);
        member.setAuthMethod("local");
        member.setDescription("");
        member.setRealName(account);
        member.setAvatar("");
        member.setPhone("");
        member.setCreateTime(LocalDateTime.now());
        this.save(member);
        return member;
    }

    @Override
    public void changePassword(Long memberId, String oldPassword, String newPassword) {
        Member member = this.getById(memberId);
        if (member == null) throw new BusinessException(ResultCode.USER_NOT_FOUND);
        if ("ldap".equals(member.getAuthMethod())) {
            throw new BusinessException("LDAP 用户不支持修改密码");
        }
        if (!passwordEncoder.matches(oldPassword, member.getPassword())) {
            throw new BusinessException(ResultCode.USER_OLD_PASSWORD_ERROR);
        }
        member.setPassword(passwordEncoder.encode(newPassword));
        this.updateById(member);
    }

    @Override
    public void updateProfile(Long memberId, String email, String phone, String realName, String description) {
        Member member = this.getById(memberId);
        if (member == null) throw new BusinessException(ResultCode.USER_NOT_FOUND);
        member.setEmail(email != null ? email : member.getEmail());
        member.setPhone(phone != null ? phone : member.getPhone());
        member.setRealName(realName != null ? realName : member.getRealName());
        member.setDescription(description != null ? description : member.getDescription());
        this.updateById(member);
    }

    @Override
    public void updateAvatar(Long memberId, String avatarPath) {
        Member member = this.getById(memberId);
        if (member == null) throw new BusinessException(ResultCode.USER_NOT_FOUND);
        member.setAvatar(avatarPath);
        this.updateById(member);
    }

    @Override
    public Member findByAccount(String account) {
        return this.getOne(new LambdaQueryWrapper<Member>().eq(Member::getAccount, account));
    }

    @Override
    public Member findByEmail(String email) {
        return this.getOne(new LambdaQueryWrapper<Member>().eq(Member::getEmail, email));
    }

    @Override
    public IPage<Member> listMembers(int page, int size, String keyword) {
        LambdaQueryWrapper<Member> q = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            q.like(Member::getAccount, keyword).or().like(Member::getEmail, keyword)
             .or().like(Member::getRealName, keyword);
        }
        q.orderByDesc(Member::getCreateTime);
        return this.page(new Page<>(page, size), q);
    }

    @Override
    public void updateRoleAndStatus(Long memberId, Integer role, Integer status) {
        Member member = this.getById(memberId);
        if (member == null) throw new BusinessException(ResultCode.USER_NOT_FOUND);
        if (role != null) member.setRole(role);
        if (status != null) member.setStatus(status);
        this.updateById(member);
    }

    @Override
    public void resetPassword(Long memberId, String newPassword) {
        Member member = this.getById(memberId);
        if (member == null) throw new BusinessException(ResultCode.USER_NOT_FOUND);
        member.setPassword(passwordEncoder.encode(newPassword));
        this.updateById(member);
    }

    @Override
    public void sendPasswordResetEmail(String email, String siteUrl) {
        Member member = findByEmail(email);
        if (member == null) throw new BusinessException(ResultCode.USER_NOT_FOUND);
        String token = UUID.randomUUID().toString().replace("-", "");
        Cache cache = cacheManager.getCache(PWD_RESET_CACHE);
        if (cache != null) cache.put(PWD_RESET_PREFIX + token, member.getId());
        String resetLink = siteUrl + "/reset_password?token=" + token;
        String nickname = member.getRealName() != null && !member.getRealName().isBlank()
                ? member.getRealName() : member.getAccount();
        mailService.sendPasswordReset(email, nickname, resetLink);
        log.info("[密码重置] email={}, token={}", email, token);
    }

    @Override
    public void resetPasswordByToken(String token, String newPassword) {
        Cache cache = cacheManager.getCache(PWD_RESET_CACHE);
        Cache.ValueWrapper wrapper = cache != null ? cache.get(PWD_RESET_PREFIX + token) : null;
        if (wrapper == null) throw new BusinessException("重置链接已过期或无效");
        resetPassword(Long.parseLong(wrapper.get().toString()), newPassword);
        cache.evict(PWD_RESET_PREFIX + token);
    }
}
