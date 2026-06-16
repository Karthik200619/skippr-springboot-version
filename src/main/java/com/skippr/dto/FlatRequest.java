package com.skippr.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class FlatRequest {
    @NotBlank private String flatNumber;
    @NotNull  private Long blockId;
}
