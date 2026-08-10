package com.smartcommunity.platform.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor
public class NotificationResponseDto {
    private String id;
    private String title;
    private String message;
    private Boolean isRead;
    private LocalDateTime createdAt;
}
