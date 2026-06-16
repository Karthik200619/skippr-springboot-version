package com.skippr.dto;

import com.skippr.entity.Service;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ServiceDto {
    private Long id;
    private String name;
    private String description;
    private String imageUrl;
    private Boolean isActive;

    public static ServiceDto from(Service s) {
        return ServiceDto.builder().id(s.getId()).name(s.getName())
                .description(s.getDescription()).imageUrl(s.getImageUrl())
                .isActive(s.getIsActive()).build();
    }
}
