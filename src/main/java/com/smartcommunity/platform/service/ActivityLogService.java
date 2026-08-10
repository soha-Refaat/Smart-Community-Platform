package com.smartcommunity.platform.service;

public interface ActivityLogService {
    void log(Long requestId, String event, String user);
}
