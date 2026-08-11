package com.smartcommunity.platform.dto;

import com.smartcommunity.platform.model.Category;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
@Builder
public class StatisticsSummaryDto {

    private CityStatDto topCityByRequests;

    private VolunteerStatDto mostActiveVolunteer;

    private double avgCompletionTimeHours;

    private List<CategoryCountDto> requestsByCategory;

    private long totalRequests;
    private long completedRequests;
    private long openRequests;

    private Double completionRatePercent;

    @Getter
    @AllArgsConstructor
    @Builder
    public static class CityStatDto{
        private String city;
        private long requestCount;
    }

    @Getter
    @AllArgsConstructor
    @Builder
    public static class VolunteerStatDto{
        private Long volunteerId;
        private String volunteerName;
        private long completedCount;
    }

    @Getter
    @AllArgsConstructor
    @Builder
    public static class CategoryCountDto{
        private String category;
        private long count;
    }
}
