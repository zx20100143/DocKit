package com.dockit.infra.mail;

/**
 * 邮件发送抽象接口，支持两种实现：
 * - MailService：SMTP 已配置时激活（正常发送）
 * - NoopMailService：未配置 SMTP 时激活（仅打印日志）
 */
public interface IMailService {

    void sendHtml(String to, String subject, String htmlBody);

    void sendPasswordReset(String to, String nickname, String resetLink);

    void sendWelcome(String to, String nickname);
}
