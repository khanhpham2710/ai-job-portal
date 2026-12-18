package com.khanh.job.user_service.service.impl;

import com.khanh.job.user_service.service.EmailService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@Slf4j
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    @Async
    @Override
    public void sendOtpEmail(String toEmail, @Nullable String username, String otp, String purpose) {
        try {
            MimeMessage message = mailSender.createMimeMessage();

            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(toEmail);
            helper.setSubject("Your verification code: " + otp);
            helper.setText(buildOtpEmail(username, purpose, otp), true);

            mailSender.send(message);
            log.info("OTP email sent to: {}", toEmail);
        } catch (MessagingException e) {
            log.error("Failed to send OTP email to {}: {}", toEmail, e.getMessage());
        }
    }

    @Async
    @Override
    public void sendWelcomeEmail(String toEmail, @Nullable String username) {
        try {
            MimeMessage message = mailSender.createMimeMessage();

            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(toEmail);
            helper.setSubject("Welcome, " + username + "!");
            helper.setText(buildWelcomeEmail(username), true);

            mailSender.send(message);
            log.info("Welcome email sent to: {}", toEmail);
        } catch (MessagingException e) {
            log.error("Failed to send welcome email to {}: {}", toEmail, e.getMessage());
        }
    }

    private String buildOtpEmail(@Nullable String username, String purpose, String otp) {
        String userName = StringUtils.hasText(username) ? username : "";

        return """
                <!DOCTYPE html>
                <html>
                <body style="font-family: Arial, sans-serif; background: #fafafa; padding: 20px;">
                  <div style="max-width: 400px; margin: auto; background: #fff; border: 1px solid #dbdbdb; border-radius: 8px; padding: 40px 30px; text-align: center;">
                    <p style="color: #262626;">Hi <strong>%s</strong>,</p>
                    <p style="color: #8e8e8e;">%s</p>
                    <div style="font-size: 32px; font-weight: bold; letter-spacing: 12px; color: #262626; margin: 24px 0;">%s</div>
                    <p style="color: #8e8e8e; font-size: 13px;">This code expires in 10 minutes. Do not share it with anyone.</p>
                  </div>
                </body>
                </html>
                """.formatted(userName, purpose, otp);
    }

    private String buildWelcomeEmail(@Nullable String username) {
        String userName = StringUtils.hasText(username) ? username : "";

        return """
                <!DOCTYPE html>
                <html>
                <body style="font-family: Arial, sans-serif; background: #fafafa; padding: 20px;">
                  <div style="max-width: 400px; margin: auto; background: #fff; border: 1px solid #dbdbdb; border-radius: 8px; padding: 40px 30px; text-align: center;">
                    <p style="color: #262626;">Hi <strong>%s</strong>, your account is ready.</p>
                    <p style="color: #8e8e8e;">Start sharing your moments with the world.</p>
                  </div>
                </body>
                </html>
                """.formatted(userName);
    }
}
