package com.smartcommunity.platform.dto;

import com.smartcommunity.platform.model.Role;
import com.smartcommunity.platform.model.UserStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor
public class UserResponseDto {
    private Long id;
    private String name;
    private String email;
    private String phone;
    private String city;
    private Role role;
    private UserStatus status;
    private LocalDateTime createdAt;
}
