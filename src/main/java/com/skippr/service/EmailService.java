package com.skippr.service;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;

    @Value("${app.mail.from}")
    private String fromEmail;

    @Async
    public void sendOtpEmail(String toEmail, String otp) {
        sendEmail(toEmail, "Verify your Skippr account",
                "Your OTP for email verification is: " + otp + "\n\nThis OTP expires in 10 minutes.");
    }

    @Async
    public void sendBookingConfirmation(String toEmail, String userName, String serviceName, String slotTime, String date) {
        sendEmail(toEmail, "Booking Confirmed – Skippr",
                "Hi " + userName + ",\n\nYour booking for " + serviceName +
                " on " + date + " at " + slotTime + " has been confirmed.\n\nThanks,\nThe Skippr Team");
    }

    @Async
    public void sendBookingRejection(String toEmail, String userName, String serviceName) {
        sendEmail(toEmail, "Booking Update – Skippr",
                "Hi " + userName + ",\n\nUnfortunately your booking for " + serviceName +
                " could not be approved.\n\nPlease try booking a different slot.\n\nThanks,\nThe Skippr Team");
    }

    @Async
    public void sendRegistrationApproval(String toEmail, String userName) {
        sendEmail(toEmail, "Account Approved – Skippr",
                "Hi " + userName + ",\n\nYour Skippr account has been approved! You can now log in and book services.\n\nWelcome aboard!");
    }

    @Async
    public void sendRegistrationRejection(String toEmail, String userName) {
        sendEmail(toEmail, "Account Update – Skippr",
                "Hi " + userName + ",\n\nWe were unable to approve your Skippr account registration.\n\nPlease contact support if you believe this is an error.");
    }

    private void sendEmail(String to, String subject, String body) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
        } catch (Exception e) {
            log.error("Failed to send email to {}: {}", to, e.getMessage());
        }
    }
}
