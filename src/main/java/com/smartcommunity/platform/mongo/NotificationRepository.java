package com.smartcommunity.platform.mongo;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface NotificationRepository extends MongoRepository<Notification,String> {
    List<Notification> findByReceiverIdOrderByCreatedAtDesc(Long receiverId);
    long CountByReceiverIdAndIsReadFalse(Long receiverId);
}
