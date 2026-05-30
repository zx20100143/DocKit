package com.dockit.infra.mail;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * 邮件发送降级实现：未配置 SMTP（无 JavaMailSender Bean）时自动启用。
 * 所有调用只记录日志，不会真正发送邮件，服务正常运行不受影响。
 */
@Slf4j
@Service
@ConditionalOnMissingBean(JavaMailSender.class)
public class NoopMailService implements IMailService {

    @Override
    public void sendHtml(String to, String subject, String htmlBody) {
        log.warn("[邮件未发送-SMTP未配置] to={}, subject={}", to, subject);
    }

    @Override
    public void sendPasswordReset(String to, String nickname, String resetLink) {
        log.warn("[密码重置邮件未发送-SMTP未配置] to={}, resetLink={}", to, resetLink);
    }

    @Override
    public void sendWelcome(String to, String nickname) {
        log.warn("[欢迎邮件未发送-SMTP未配置] to={}", to);
    }
}
