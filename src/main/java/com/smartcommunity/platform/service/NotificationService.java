package com.smartcommunity.platform.service;

import com.smartcommunity.platform.dto.NotificationResponseDto;

import java.util.List;

public interface NotificationService {
    List<NotificationResponseDto> getMyNotifications(Long id);

    Long getUnreadCount(Long id);

    NotificationResponseDto markAsRead(String id, Long id1);

    void notify(Long receiverId, String title, String message);
}
