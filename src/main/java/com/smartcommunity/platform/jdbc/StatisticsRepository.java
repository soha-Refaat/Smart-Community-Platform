package com.smartcommunity.platform.jdbc;

import com.smartcommunity.platform.dto.StatisticsSummaryDto;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class StatisticsRepository {
    private final JdbcTemplate jdbcTemplate;

    public StatisticsRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Optional<StatisticsSummaryDto.CityStatDto> findTopCityByRequests(){
        String sql = """
                SELECT city, COUNT(*) AS request_count
                 FROM requests GROUP BY city 
                 ORDER BY request_count DESC
                 LIMIT 1;""";
        List<StatisticsSummaryDto.CityStatDto> results = jdbcTemplate.query(sql,(rs,rowNum)->
            StatisticsSummaryDto.CityStatDto.builder()
                    .city(rs.getString("city"))
                    .requestCount(rs.getInt("request_count"))
                    .build());

        return results.stream().findFirst();
    }
    public Optional<StatisticsSummaryDto.VolunteerStatDto>findMostActiveVolunteer(){
        String sql = """
                SELECT a.volunteer_id, u.name, COUNT(*) AS completed_count
                FROM assignments a
                JOIN users u ON u.id = a.volunteer_id
                WHERE a.status = 'COMPLETED'
                GROUP BY a.volunteer_id, u.name
                ORDER BY completed_count DESC
                LIMIT 1
                """;
        List<StatisticsSummaryDto.VolunteerStatDto>result = jdbcTemplate.query(sql,(rs,rowNum)->
                StatisticsSummaryDto.VolunteerStatDto.builder()
                        .volunteerId(rs.getLong("volunteer_id"))
                        .volunteerName(rs.getString("name"))
                        .completedCount(rs.getLong("completed_count"))
                        .build());
        return result.stream().findFirst();
    }

    public Optional<Double>findAvgCompletionTimeHours(){
        String sql = """
                SELECT AVG(TIMESTAMPDIFF(HOUR, assigned_at, completed_at)) AS avg_hours
                FROM assignments
                WHERE status = 'COMPLETED' AND completed_at IS NOT NULL
                """;
        Double avg = jdbcTemplate.queryForObject(sql, Double.class);
        return Optional.ofNullable(avg);
    }
    public List<StatisticsSummaryDto.CategoryCountDto>findRequestCountByCategory(){
        String sql = """
                SELECT category, COUNT(*) AS cnt FROM requests
                GROUP BY category
                ORDER BY cnt DESC
                """;
        return jdbcTemplate.query(sql,(rs,rowMum)->
                StatisticsSummaryDto.CategoryCountDto.builder()
                        .category(rs.getString("category"))
                        .count(rs.getLong("cnt"))
                        .build());
    }

    public Map<String, Long> findRequestCountsBreakdown() {
        String sql = """
            SELECT
                COUNT(*) AS total,
                SUM(CASE WHEN status = 'COMPLETED' THEN 1 ELSE 0 END) AS completed,
                SUM(CASE WHEN status = 'OPEN' THEN 1 ELSE 0 END) AS open
            FROM requests
            """;

        return jdbcTemplate.queryForMap(sql)
                .entrySet()
                .stream()
                .collect(java.util.stream.Collectors.toMap(
                        e -> e.getKey().toLowerCase(),
                        e -> e.getValue() == null
                                ? 0L
                                : ((Number) e.getValue()).longValue()
                ));
    }

}
