package com.smartcommunity.platform.dto;

import com.smartcommunity.platform.model.Role;
import com.smartcommunity.platform.model.UserStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;



@Getter
@Builder
@AllArgsConstructor
public class AuthResponse {
    private String token;
    private String tokeType;
    private Long userId;
    private String name;
    private String email;
    private Role role;
    private UserStatus status;
}
