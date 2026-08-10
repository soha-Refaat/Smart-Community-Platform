package com.smartcommunity.platform.mongo;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface ActivityLogRepository extends MongoRepository<ActivityLog,String> {
    List<ActivityLog> findByRequestIdOrderByTimeDesc(Long requestId);
}
