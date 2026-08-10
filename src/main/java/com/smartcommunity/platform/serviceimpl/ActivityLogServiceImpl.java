package com.smartcommunity.platform.serviceimpl;

import com.smartcommunity.platform.mongo.ActivityLog;
import com.smartcommunity.platform.mongo.ActivityLogRepository;
import com.smartcommunity.platform.service.ActivityLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Log4j2
public class ActivityLogServiceImpl implements ActivityLogService {
    private final ActivityLogRepository activityLogRepository;
    @Override
    public void log(Long requestId, String event, String user) {
        try{
            activityLogRepository.save(ActivityLog.builder()
                            .requestId(requestId)
                            .event(event)
                            .user(user)
                            .time(LocalDateTime.now())
                            .build());

        }catch (Exception ex){
            log.warn("Failed to write activity log (requestId={}, event={}): {}", requestId, event, ex.getMessage());
        }

    }
}
