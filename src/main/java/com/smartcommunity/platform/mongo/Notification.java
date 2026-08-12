package com.smartcommunity.platform.mongo;

import org.springframework.data.annotation.Id;
import lombok.*;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "notifications")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Notification {
    @Id
    private String id;
    private Long receiverId;
    private String title;
    private String message;
    @Builder.Default
    private Boolean isRead = false;
    private LocalDateTime createdAt;
}
