package com.skippr.controller;

import com.skippr.dto.*;
import com.skippr.entity.User;
import com.skippr.repository.UserRepository;
import com.skippr.service.AuthService;
import com.skippr.service.OtpService;
import com.skippr.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/user-api")
@RequiredArgsConstructor
public class UserController {

    private final AuthService authService;
    private final UserService userService;
    private final OtpService otpService;
    private final UserRepository userRepository;

    /** POST /user-api/register — public (multipart/form-data) */
    @PostMapping(value = "/register", consumes = "multipart/form-data")
    public ResponseEntity<ApiResponse> register(
            @RequestPart("data") @Valid RegisterRequest request,
            @RequestPart(value = "profileImage", required = false) MultipartFile profileImage) throws Exception {
        return ResponseEntity.ok(authService.register(request, profileImage));
    }

    /** POST /user-api/verify-otp — public */
    @PostMapping("/verify-otp")
    public ResponseEntity<ApiResponse> verifyOtp(@Valid @RequestBody OtpRequest request) {
        boolean verified = otpService.verifyOtp(request.getEmail(), request.getOtp());
        if (!verified) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Invalid or expired OTP"));
        }
        // Mark user as email-verified
        userRepository.findByEmail(request.getEmail()).ifPresent(u -> {
            u.setIsEmailVerified(true);
            userRepository.save(u);
        });
        return ResponseEntity.ok(ApiResponse.success("Email verified successfully", null));
    }

    /** POST /user-api/resend-otp — public */
    @PostMapping("/resend-otp")
    public ResponseEntity<ApiResponse> resendOtp(@RequestBody OtpRequest request) {
        otpService.generateAndSendOtp(request.getEmail());
        return ResponseEntity.ok(ApiResponse.success("OTP resent", null));
    }

    /** GET /user-api/services — CUSTOMER, ADMIN */
    @GetMapping("/services")
    public ResponseEntity<ApiResponse> getServices() {
        List<ServiceDto> services = userService.getAllServices();
        return ResponseEntity.ok(ApiResponse.success("Services fetched", services));
    }

    /** POST /user-api/book-service — CUSTOMER */
    @PostMapping("/book-service")
    public ResponseEntity<ApiResponse> bookService(
            @Valid @RequestBody BookingRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(userService.bookService(request, userDetails.getUsername()));
    }

    /** GET /user-api/my-bookings — CUSTOMER */
    @GetMapping("/my-bookings")
    public ResponseEntity<ApiResponse> getMyBookings(@AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(ApiResponse.success("Bookings fetched",
                userService.getMyBookings(userDetails.getUsername())));
    }

    /** GET /user-api/service-slots?serviceId=X — CUSTOMER, ADMIN */
    @GetMapping("/service-slots")
    public ResponseEntity<ApiResponse> getServiceSlots(@RequestParam Long serviceId) {
        return ResponseEntity.ok(ApiResponse.success("Slots fetched",
                userService.getSlotsForService(serviceId)));
    }

    /** POST /user-api/help-queries — CUSTOMER */
    @PostMapping("/help-queries")
    public ResponseEntity<ApiResponse> submitHelpQuery(
            @Valid @RequestBody HelpQueryRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(userService.submitHelpQuery(request, userDetails.getUsername()));
    }
}
