package com.dockit.infra.mail;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import jakarta.mail.internet.MimeMessage;

/**
 * 邮件发送服务
 * 仅在 Spring 容器中存在 JavaMailSender Bean 时激活（即配置了 spring.mail.host）。
 * 未配置 SMTP 时由 NoopMailService 接管，服务不会因此无法启动。
 */
@Slf4j
@Service
@ConditionalOnBean(JavaMailSender.class)
@RequiredArgsConstructor
public class MailService implements IMailService {

    private final JavaMailSender mailSender;

    /**
     * 异步发送 HTML 邮件
     */
    @Async("mailExecutor")
    public void sendHtml(String to, String subject, String htmlBody) {
        try {
            MimeMessage msg = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(msg, true, "UTF-8");
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlBody, true);
            mailSender.send(msg);
            log.info("[邮件发送成功] to={}, subject={}", to, subject);
        } catch (Exception e) {
            log.error("[邮件发送失败] to={}, subject={}", to, subject, e);
        }
    }

    /**
     * 发送密码重置邮件
     */
    @Async("mailExecutor")
    public void sendPasswordReset(String to, String nickname, String resetLink) {
        String subject = "DocKit 密码重置";
        String body = String.format("""
                <p>您好 %s，</p>
                <p>我们收到了您的密码重置请求，请点击下方链接完成重置（链接1小时内有效）：</p>
                <p><a href="%s">%s</a></p>
                <p>如果您没有发起此请求，请忽略本邮件。</p>
                <p>DocKit 团队</p>
                """, nickname, resetLink, resetLink);
        sendHtml(to, subject, body);
    }

    /**
     * 发送注册欢迎邮件
     */
    @Async("mailExecutor")
    public void sendWelcome(String to, String nickname) {
        String subject = "欢迎注册 DocKit";
        String body = String.format("""
                <p>您好 %s，</p>
                <p>欢迎加入 DocKit！您的账号已注册成功。</p>
                <p>DocKit 团队</p>
                """, nickname);
        sendHtml(to, subject, body);
    }
}
