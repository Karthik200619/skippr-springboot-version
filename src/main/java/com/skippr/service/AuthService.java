package com.skippr.service;

import com.skippr.dto.*;
import com.skippr.entity.*;
import com.skippr.repository.*;
import com.skippr.security.JwtUtils;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final FlatRepository flatRepository;
    private final JwtUtils jwtUtils;
    private final PasswordEncoder passwordEncoder;
    private final CloudinaryService cloudinaryService;
    private final OtpService otpService;

    @Value("${app.cookie.name}")
    private String cookieName;

    @Value("${app.cookie.secure}")
    private boolean cookieSecure;

    public ApiResponse login(LoginRequest request, HttpServletResponse response) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid email or password");
        }
        if (!user.getIsEmailVerified()) {
            throw new RuntimeException("Please verify your email first");
        }
        if (user.getStatus() == User.UserStatus.PENDING) {
            throw new RuntimeException("Your account is pending admin approval");
        }
        if (user.getStatus() == User.UserStatus.REJECTED) {
            throw new RuntimeException("Your account has been rejected. Contact support.");
        }

        String token = jwtUtils.generateToken(user.getEmail(), user.getRole().name());
        addCookie(response, token);

        return ApiResponse.success("Login successful", UserDto.from(user));
    }

    @Transactional
    public ApiResponse register(RegisterRequest request, MultipartFile profileImage) throws Exception {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already registered");
        }

        Flat flat = flatRepository.findById(request.getFlatId())
                .orElseThrow(() -> new RuntimeException("Flat not found"));

        String imageUrl = null;
        if (profileImage != null && !profileImage.isEmpty()) {
            imageUrl = cloudinaryService.uploadFile(profileImage, "skippr/profiles");
        }

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .phone(request.getPhone())
                .role(User.Role.CUSTOMER)
                .status(User.UserStatus.PENDING)
                .isEmailVerified(false)
                .flat(flat)
                .profileImageUrl(imageUrl)
                .build();

        userRepository.save(user);
        otpService.generateAndSendOtp(user.getEmail());

        return ApiResponse.success("Registration successful. Please verify your email.", null);
    }

    public void logout(HttpServletResponse response) {
        Cookie cookie = new Cookie(cookieName, "");
        cookie.setHttpOnly(true);
        cookie.setMaxAge(0);
        cookie.setPath("/");
        response.addCookie(cookie);
    }

    private void addCookie(HttpServletResponse response, String token) {
        Cookie cookie = new Cookie(cookieName, token);
        cookie.setHttpOnly(true);
        cookie.setSecure(cookieSecure);
        cookie.setPath("/");
        cookie.setMaxAge(86400); // 1 day
        response.addCookie(cookie);
    }
}
