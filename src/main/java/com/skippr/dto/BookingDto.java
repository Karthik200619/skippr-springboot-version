package com.skippr.dto;

import com.skippr.entity.Booking;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class BookingDto {
    private Long id;
    private Long userId;
    private String userName;
    private Long serviceId;
    private String serviceName;
    private Long slotId;
    private String slotTime;
    private String bookingDate;
    private String status;
    private String notes;

    public static BookingDto from(Booking b) {
        return BookingDto.builder().id(b.getId())
                .userId(b.getUser().getId()).userName(b.getUser().getName())
                .serviceId(b.getService().getId()).serviceName(b.getService().getName())
                .slotId(b.getSlot().getId())
                .slotTime(b.getSlot().getStartTime() + " - " + b.getSlot().getEndTime())
                .bookingDate(b.getBookingDate().toString())
                .status(b.getStatus().name()).notes(b.getNotes()).build();
    }
}
