package com.smartcommunity.platform.controller;

import com.smartcommunity.platform.dto.StatisticsSummaryDto;
import com.smartcommunity.platform.service.StatisticsService;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/statistics")
public class AdminStatisticsController {
    private final StatisticsService statisticsService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<StatisticsSummaryDto> summary(){
        return ResponseEntity.ok(statisticsService.getSummary());

    }
}
