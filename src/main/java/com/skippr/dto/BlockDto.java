package com.skippr.dto;

import com.skippr.entity.Block;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class BlockDto {
    private Long id;
    private String name;
    private Long apartmentId;

    public static BlockDto from(Block b) {
        return BlockDto.builder().id(b.getId()).name(b.getName())
                .apartmentId(b.getApartment() != null ? b.getApartment().getId() : null).build();
    }
}
