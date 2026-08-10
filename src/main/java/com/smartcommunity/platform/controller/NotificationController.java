package com.smartcommunity.platform.controller;

import com.smartcommunity.platform.dto.NotificationResponseDto;
import com.smartcommunity.platform.security.UserPrincipal;
import com.smartcommunity.platform.service.NotificationService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@Tag(name = "Notifications" , description = "In-app notifications for the current user")
public class NotificationController {
    private final NotificationService notificationService;

    @GetMapping
    public ResponseEntity<List<NotificationResponseDto>> myNotifications(@AuthenticationPrincipal UserPrincipal user){
        return ResponseEntity.ok(notificationService.getMyNotifications(user.getId()));
    }

    @GetMapping("/unread-count")
    public ResponseEntity<Map<String,Long>> unreadCount(@AuthenticationPrincipal UserPrincipal user){
        return ResponseEntity.ok(Map.of("unread", notificationService.getUnreadCount(user.getId())));
    }

    @PutMapping("/{id}/read")
    public ResponseEntity<NotificationResponseDto> markAsRead(@PathVariable String id,
                                                              @AuthenticationPrincipal UserPrincipal user){
        return ResponseEntity.ok(notificationService.markAsRead(id,user.getId()));
    }


}
