package com.smartcommunity.platform.serviceimpl;

import com.smartcommunity.platform.dto.UserResponseDto;
import com.smartcommunity.platform.exception.ResourceNotFoundException;
import com.smartcommunity.platform.model.Role;
import com.smartcommunity.platform.model.User;
import com.smartcommunity.platform.model.UserStatus;
import com.smartcommunity.platform.repository.UserRepository;
import com.smartcommunity.platform.service.ActivityLogService;
import com.smartcommunity.platform.service.NotificationService;
import com.smartcommunity.platform.service.UserService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Log4j2
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final ActivityLogService activityLogService;
    private final NotificationService notificationService;

    @Override
    public List<UserResponseDto> list(Role role, UserStatus status) {
        List<User> users;
        if (role != null && status != null) {
            users = userRepository.findByRoleAndStatus(role, status);
        } else if (role != null) {
            users = userRepository.findByRole(role);
        } else if (status != null) {
            users = userRepository.findByStatus(status);
        } else {
            users = userRepository.findAll();
        }
        return users.stream().map(this::toDto).toList();
    }

    @Override
    @Transactional
    public UserResponseDto approve(Long userId) {
        User user = findOrThrow(userId);
        user.setStatus(UserStatus.APPROVED);
        User saved = userRepository.save(user);

        log.info("User approved by admin: id={}, email={}", saved.getId(), saved.getEmail());
        activityLogService.log(null, "User Approved", saved.getEmail());
        notificationService.notify(
                saved.getId(),
                "Your account has been activated",
                "Your account has been approved. You can now use the platform with full access."
        );

        return toDto(saved);
    }

    @Override
    @Transactional
    public UserResponseDto ban(Long userId) {
        User user = findOrThrow(userId);
        user.setStatus(UserStatus.BANNED);
        User saved = userRepository.save(user);

        log.info("User banned by admin: id={}, email={}", saved.getId(), saved.getEmail());
        activityLogService.log(null, "User Banned", saved.getEmail());

        return toDto(saved);
    }

    private User findOrThrow(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
    }

    private UserResponseDto toDto(User u) {
        return UserResponseDto.builder()
                .id(u.getId())
                .name(u.getName())
                .email(u.getEmail())
                .phone(u.getPhone())
                .city(u.getCity())
                .role(u.getRole())
                .status(u.getStatus())
                .createdAt(u.getCreatedAt())
                .build();
    }
}

