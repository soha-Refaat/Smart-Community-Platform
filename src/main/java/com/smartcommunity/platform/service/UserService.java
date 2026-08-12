package com.smartcommunity.platform.service;

import com.smartcommunity.platform.dto.UserResponseDto;
import com.smartcommunity.platform.model.Role;
import com.smartcommunity.platform.model.UserStatus;

import java.util.List;

public interface UserService {
    List<UserResponseDto> list(Role role, UserStatus status);

    UserResponseDto approve(Long id);

    UserResponseDto ban(Long id);
}
