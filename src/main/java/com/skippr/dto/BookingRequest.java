package com.skippr.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDate;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class BookingRequest {
    @NotNull private Long serviceId;
    @NotNull private Long slotId;
    @NotNull private LocalDate bookingDate;
    private String notes;
}
