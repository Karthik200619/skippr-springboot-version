package com.skippr.dto;
import jakarta.validation.constraints.*;
import lombok.*;
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class OtpRequest {
    @NotBlank @Email private String email;
    @NotBlank private String otp;
}
