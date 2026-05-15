package com.dockit.domain.member.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.dockit.domain.member.entity.Member;

public interface MemberService extends IService<Member> {
    /** 本地/LDAP/HTTP 多方式登录，对应 Go Member.Login() */
    Member login(String accountOrEmail, String password);

    /** 注册新用户 */
    Member register(String account, String password, String email, String confirmPassword);

    /** 修改密码 */
    void changePassword(Long memberId, String oldPassword, String newPassword);

    /** 更新基本信息 */
    void updateProfile(Long memberId, String email, String phone, String realName, String description);

    /** 更新头像 */
    void updateAvatar(Long memberId, String avatarPath);

    /** 根据账号查找 */
    Member findByAccount(String account);

    /** 根据邮箱查找 */
    Member findByEmail(String email);

    /** 管理员分页列表 */
    IPage<Member> listMembers(int page, int size, String keyword);

    /** 管理员修改用户状态/角色 */
    void updateRoleAndStatus(Long memberId, Integer role, Integer status);

    /** 管理员重置密码 */
    void resetPassword(Long memberId, String newPassword);

    /** 生成密码重置 token，发送邮件 */
    void sendPasswordResetEmail(String email, String siteUrl);

    /** 通过 token 重置密码 */
    void resetPasswordByToken(String token, String newPassword);
}
