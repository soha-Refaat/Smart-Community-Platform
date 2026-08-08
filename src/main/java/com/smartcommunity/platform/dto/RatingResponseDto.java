package com.smartcommunity.platform.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor
public class RatingResponseDto {
    private Long id;

    private Long requestId;

    private Integer stars;

    private String comment;

    private LocalDateTime createdAt;
}
