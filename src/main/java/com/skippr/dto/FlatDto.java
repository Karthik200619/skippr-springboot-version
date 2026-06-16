package com.skippr.dto;

import com.skippr.entity.Flat;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class FlatDto {
    private Long id;
    private String flatNumber;
    private Long blockId;
    private String blockName;

    public static FlatDto from(Flat f) {
        return FlatDto.builder().id(f.getId()).flatNumber(f.getFlatNumber())
                .blockId(f.getBlock() != null ? f.getBlock().getId() : null)
                .blockName(f.getBlock() != null ? f.getBlock().getName() : null).build();
    }
}
