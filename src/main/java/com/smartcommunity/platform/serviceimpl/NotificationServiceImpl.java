package com.smartcommunity.platform.serviceimpl;

import com.smartcommunity.platform.dto.NotificationResponseDto;
import com.smartcommunity.platform.exception.ResourceNotFoundException;
import com.smartcommunity.platform.mongo.Notification;
import com.smartcommunity.platform.mongo.NotificationRepository;
import com.smartcommunity.platform.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Log4j2
public class NotificationServiceImpl implements NotificationService {
    private final NotificationRepository notificationRepository;
    private final SimpMessagingTemplate messagingTemplate;

    @Override
    public List<NotificationResponseDto> getMyNotifications(Long userId) {
        return notificationRepository.findByReceiverIdOrderByCreatedAtDesc(userId)
                .stream().map(this::toDto).toList();

    }



    @Override
    public Long getUnreadCount(Long userId) {
        return notificationRepository.countByReceiverIdAndIsReadFalse(userId);
    }

    @Override
    public NotificationResponseDto markAsRead(String id, Long UserId) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(()-> new ResourceNotFoundException("Notification not found"));
        if(!notification.getReceiverId().equals(UserId)){
            throw new AccessDeniedException("This notification does not belong to you.");
        }
        notification.setIsRead(true);
        return toDto(notificationRepository.save(notification));
    }

    @Override
    public void notify(Long receiverId, String title, String message) {

        log.info(">>> NOTIFY CALLED");
        log.info(">>> receiverId = {}", receiverId);
        log.info(">>> title = {}", title);

        Notification notification = Notification.builder()
                .receiverId(receiverId)
                .title(title)
                .message(message)
                .isRead(false)
                .createdAt(LocalDateTime.now())
                .build();

        log.info(">>> Before Mongo save");

        Notification saved = notificationRepository.save(notification);

        log.info(">>> AFTER Mongo save");
        log.info(">>> saved id = {}", saved.getId());
        log.info(">>> saved receiverId = {}", saved.getReceiverId());

        messagingTemplate.convertAndSend(
                "/topic/notifications/" + receiverId,
                toDto(saved)
        );
    }


    private NotificationResponseDto toDto(Notification notification) {
        return NotificationResponseDto.builder()
                .id(notification.getId())
                .title(notification.getTitle())
                .message(notification.getMessage())
                .isRead(notification.getIsRead())
                .createdAt(notification.getCreatedAt())
                .build();
    };
}
