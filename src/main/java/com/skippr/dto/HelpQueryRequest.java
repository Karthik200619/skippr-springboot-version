package com.skippr.dto;
import jakarta.validation.constraints.*;
import lombok.*;
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class HelpQueryRequest { @NotBlank private String message; }
