package com.skippr.dto;

import com.skippr.entity.User;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class UserDto {
    private Long id;
    private String name;
    private String email;
    private String phone;
    private String profileImageUrl;
    private String role;
    private String status;
    private Boolean isEmailVerified;
    private Long flatId;
    private String flatNumber;

    public static UserDto from(User u) {
        return UserDto.builder()
                .id(u.getId()).name(u.getName()).email(u.getEmail())
                .phone(u.getPhone()).profileImageUrl(u.getProfileImageUrl())
                .role(u.getRole().name()).status(u.getStatus().name())
                .isEmailVerified(u.getIsEmailVerified())
                .flatId(u.getFlat() != null ? u.getFlat().getId() : null)
                .flatNumber(u.getFlat() != null ? u.getFlat().getFlatNumber() : null)
                .build();
    }
}
