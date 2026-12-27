package com.store.services;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import com.store.entities.enums.OtpPurpose;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EmailService {
    private final JavaMailSender mailSender;
    @Value("${spring.mail.username}") private String senderEmail;

    public void sendOtp(String recipient, String otp, OtpPurpose purpose) {
        boolean registration = purpose == OtpPurpose.REGISTRATION;
        String subject = registration ? "Mini Store POS - Email Verification" : "Mini Store POS - Password Reset";
        String heading = registration ? "Verify your email address" : "Reset your password";
        String intro = registration
            ? "Thanks for registering with Mini Store POS. Enter the verification code below to confirm your email address."
            : "We received a request to reset your Mini Store POS password. Use the code below to continue.";
        String html = """
            <!doctype html><html><body style="margin:0;padding:0;background:#f4f6f8;font-family:Arial,Helvetica,sans-serif;color:#253044">
            <table role="presentation" width="100%%" cellspacing="0" cellpadding="0" style="background:#f4f6f8;padding:36px 12px"><tr><td align="center">
            <table role="presentation" width="100%%" cellspacing="0" cellpadding="0" style="max-width:560px;background:#ffffff;border-radius:16px;overflow:hidden;border:1px solid #e7ebf0">
            <tr><td style="background:#172b4d;padding:26px 34px;color:#ffffff"><div style="font-size:12px;letter-spacing:2px;font-weight:bold;color:#b9c8df">OJT MINI MART</div><div style="font-size:22px;font-weight:700;margin-top:8px">Mini Store POS</div></td></tr>
            <tr><td style="padding:34px"><h1 style="font-size:23px;margin:0 0 14px;color:#172b4d">%s</h1>
            <p style="font-size:15px;line-height:1.7;color:#586579;margin:0 0 24px">%s</p>
            <div style="background:#f3f6fb;border:1px solid #e0e7f1;border-radius:12px;padding:22px;text-align:center">
            <div style="font-size:11px;letter-spacing:1.6px;color:#738198;font-weight:bold">YOUR ONE-TIME PASSWORD</div>
            <div style="font-size:34px;letter-spacing:9px;font-weight:700;color:#172b4d;margin-top:12px">%s</div>
            </div>
            <p style="font-size:13px;line-height:1.6;color:#69778b;margin:22px 0 0">This code expires in <strong>10 minutes</strong>. For your security, do not share it with anyone.</p>
            <p style="font-size:13px;line-height:1.6;color:#69778b;margin:12px 0 0">If you did not request this, you can safely ignore this email.</p>
            </td></tr><tr><td style="padding:18px 34px;background:#fafbfc;border-top:1px solid #edf0f3;color:#8792a2;font-size:12px">© Mini Store POS · Automated account security email</td></tr>
            </table></td></tr></table></body></html>
            """.formatted(heading, intro, otp);
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(senderEmail);
            helper.setTo(recipient);
            helper.setSubject(subject);
            helper.setText(heading + "\n\n" + intro + "\n\nOTP: " + otp + "\n\nThis code expires in 10 minutes.", html);
            mailSender.send(message);
        } catch (MessagingException e) {
            throw new IllegalStateException("Unable to prepare OTP email.", e);
        }
    }
}
