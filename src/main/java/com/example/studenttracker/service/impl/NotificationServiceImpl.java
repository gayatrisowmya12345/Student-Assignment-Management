package com.example.studenttracker.service.impl;

import com.example.studenttracker.service.NotificationService;
import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class NotificationServiceImpl implements NotificationService {

    private final JavaMailSender mailSender;

    @Value("${app.notification.email-enabled:false}")
    private boolean emailEnabled;

    @Value("${app.notification.sms-enabled:false}")
    private boolean smsEnabled;

    @Value("${spring.mail.username:}")
    private String fromEmail;

    @Value("${app.twilio.account-sid:}")
    private String twilioAccountSid;

    @Value("${app.twilio.auth-token:}")
    private String twilioAuthToken;

    @Value("${app.twilio.from-number:}")
    private String twilioFromNumber;

    public NotificationServiceImpl(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Override
    public void notifyUser(String email, String phone, String subject, String message) {
        sendEmail(email, subject, message);
        sendSms(phone, message);
    }

    private void sendEmail(String email, String subject, String message) {
        if (!emailEnabled || email == null || email.isBlank()) {
            return;
        }
        try {
            SimpleMailMessage mail = new SimpleMailMessage();
            mail.setFrom(fromEmail);
            mail.setTo(email);
            mail.setSubject(subject);
            mail.setText(message);
            mailSender.send(mail);
        } catch (Exception ex) {
            log.warn("Email notification failed: {}", ex.getMessage());
        }
    }

    private void sendSms(String phone, String message) {
        if (!smsEnabled || phone == null || phone.isBlank() || twilioAccountSid.isBlank()) {
            return;
        }
        try {
            Twilio.init(twilioAccountSid, twilioAuthToken);
            Message.creator(new PhoneNumber(phone), new PhoneNumber(twilioFromNumber), message).create();
        } catch (Exception ex) {
            log.warn("SMS notification failed: {}", ex.getMessage());
        }
    }
}
