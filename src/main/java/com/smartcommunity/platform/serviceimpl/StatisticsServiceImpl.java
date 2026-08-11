package com.smartcommunity.platform.serviceimpl;

import com.smartcommunity.platform.dto.StatisticsSummaryDto;
import com.smartcommunity.platform.jdbc.StatisticsRepository;
import com.smartcommunity.platform.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class StatisticsServiceImpl implements StatisticsService {
    private final StatisticsRepository statisticsRepository;
    @Override
    public StatisticsSummaryDto getSummary() {
        Map<String,Long> breakdown = statisticsRepository.findRequestCountsBreakdown();
        long total = breakdown.getOrDefault("total",0L);
        long completed = breakdown.getOrDefault("completed",0L);
        long open = breakdown.getOrDefault("open",0L);
        Double completionRate = total > 0 ? (completed * 100.0)/total : null;

        return StatisticsSummaryDto.builder()
                .topCityByRequests(statisticsRepository.findTopCityByRequests().orElse(null))
                .mostActiveVolunteer(statisticsRepository.findMostActiveVolunteer().orElse(null))
                .avgCompletionTimeHours(statisticsRepository.findAvgCompletionTimeHours().orElse(null))
                .requestsByCategory(statisticsRepository.findRequestCountByCategory())
                .totalRequests(total)
                .completedRequests(completed)
                .openRequests(open)
                .completionRatePercent(completionRate)
                .build();
    }
}
