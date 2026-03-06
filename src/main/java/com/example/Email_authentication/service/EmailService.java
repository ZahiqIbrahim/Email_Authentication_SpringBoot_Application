package com.example.Email_authentication.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
    
    @Autowired
    private JavaMailSender mailSender;
    
    @Value("${spring.mail.username}")
    private String fromEmail;
    
    @Value("${app.url}")
    private String appUrl;
    
    public void sendVerificationEmail(String toEmail, String otp) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(toEmail);
        message.setSubject("Email Verification - OTP");
        message.setText("Your email verification OTP is:\n\n" +
                otp + "\n\n" +
                "This OTP will expire in 24 hours.\n\n" +
                "If you didn't request this, please ignore this email.");
        
        mailSender.send(message);
    }
    
    public void sendPasswordResetEmail(String toEmail, String otp) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(toEmail);
        message.setSubject("Password Reset - OTP");
        message.setText("Your password reset OTP is:\n\n" +
                otp + "\n\n" +
                "This OTP will expire in 1 hour.\n\n" +
                "If you didn't request this, please ignore this email.");
        
        mailSender.send(message);
    }
}
