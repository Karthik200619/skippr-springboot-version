package com.skippr.dto;

import com.skippr.entity.Slot;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SlotDto {
    private Long id;
    private String startTime;
    private String endTime;
    private Integer maxBookings;
    private Long serviceId;

    public static SlotDto from(Slot s) {
        return SlotDto.builder().id(s.getId())
                .startTime(s.getStartTime().toString()).endTime(s.getEndTime().toString())
                .maxBookings(s.getMaxBookings())
                .serviceId(s.getService() != null ? s.getService().getId() : null).build();
    }
}
