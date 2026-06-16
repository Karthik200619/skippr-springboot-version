package com.skippr.service;

import com.skippr.entity.Otp;
import com.skippr.repository.OtpRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class OtpService {

    private final OtpRepository otpRepository;
    private final EmailService emailService;

    @Transactional
    public void generateAndSendOtp(String email) {
        // Invalidate old OTPs
        otpRepository.deleteByEmail(email);

        String code = String.format("%06d", new Random().nextInt(999999));
        Otp otp = Otp.builder()
                .email(email)
                .code(code)
                .expiresAt(LocalDateTime.now().plusMinutes(10))
                .build();
        otpRepository.save(otp);
        emailService.sendOtpEmail(email, code);
    }

    @Transactional
    public boolean verifyOtp(String email, String code) {
        Otp otp = otpRepository.findTopByEmailAndIsUsedFalseOrderByCreatedAtDesc(email)
                .orElse(null);

        if (otp == null || otp.isExpired() || !otp.getCode().equals(code)) {
            return false;
        }

        otp.setIsUsed(true);
        otpRepository.save(otp);
        return true;
    }
}
