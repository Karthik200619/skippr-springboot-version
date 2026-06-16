package com.skippr.dto;

import com.skippr.entity.HelpQuery;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class HelpQueryDto {
    private Long id;
    private Long userId;
    private String userName;
    private String message;
    private String status;
    private String resolution;

    public static HelpQueryDto from(HelpQuery q) {
        return HelpQueryDto.builder().id(q.getId())
                .userId(q.getUser().getId()).userName(q.getUser().getName())
                .message(q.getMessage()).status(q.getStatus().name())
                .resolution(q.getResolution()).build();
    }
}
