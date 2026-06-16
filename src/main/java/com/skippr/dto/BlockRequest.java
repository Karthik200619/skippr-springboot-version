package com.skippr.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class BlockRequest {
    @NotBlank private String name;
    @NotNull  private Long apartmentId;
}
