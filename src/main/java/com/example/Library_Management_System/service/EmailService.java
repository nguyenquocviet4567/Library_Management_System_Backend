package com.example.Library_Management_System.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class EmailService {
    private final JavaMailSender mailSender;

    public void sendEmail(String to, String subject, String content) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject(subject);
        message.setText(content);
        mailSender.send(message);
    }

    public void sendOtpEmail(String toEmail, String otpCode) {
        String subject = "[Hệ thống Thư viện] Mã xác thực đặt lại mật khẩu";
        String content = "Xin chào,\n\n"
                         + "Bạn đã yêu cầu đặt lại mật khẩu cho tài khoản tại Hệ thống Quản lý Thư viện.\n"
                         + "Mã xác thực (OTP) của bạn là: " + otpCode + "\n\n"
                         + "Mã này có hiệu lực trong vòng 5 phút. Vui lòng không chia sẻ mã này cho bất kỳ ai.\n"
                         + "Trân trọng!";
        sendEmail(toEmail, subject, content);
    }
}
