package com.example.SmartMathProjectBackend.services;

import org.springframework.stereotype.Service;

@Service
public interface EmailService {

    void sendVerificationCode(String toEmail, String verificationCode);

    void sendSimpleMessage(String toEmail, String subject, String text);

    void sendAdminAlert(String subject, String text);
}
