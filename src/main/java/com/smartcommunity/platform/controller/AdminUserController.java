package com.smartcommunity.platform.controller;

import com.smartcommunity.platform.dto.UserResponseDto;
import com.smartcommunity.platform.model.Role;
import com.smartcommunity.platform.model.UserStatus;
import com.smartcommunity.platform.service.UserService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
@Tag(name = "Admin - Users", description = "List, approve, and ban users (mainly NGO/Volunteer accounts pending review)")
public class AdminUserController {

    private final UserService userService;

    @GetMapping
    public ResponseEntity<List<UserResponseDto>> list(
            @RequestParam(required = false) Role role,
            @RequestParam(required = false) UserStatus status) {
        return ResponseEntity.ok(userService.list(role, status));
    }

    @PutMapping("/{id}/approve")
    public ResponseEntity<UserResponseDto> approve(@PathVariable Long id) {
        return ResponseEntity.ok(userService.approve(id));
    }

    @PutMapping("/{id}/ban")
    public ResponseEntity<UserResponseDto> ban(@PathVariable Long id) {
        return ResponseEntity.ok(userService.ban(id));
    }
}

