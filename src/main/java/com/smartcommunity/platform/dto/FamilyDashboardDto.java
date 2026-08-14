package com.smartcommunity.platform.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class FamilyDashboardDto {
    private long totalRequests;
    private long pending;
    private long open;
    private long inProgress;
    private long completed;
    private long rejected;
    private long cancelled;
}
