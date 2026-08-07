package com.smartcommunity.platform.dto;


import com.smartcommunity.platform.model.Category;
import com.smartcommunity.platform.model.Priority;
import com.smartcommunity.platform.model.RequestStatus;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Builder
@AllArgsConstructor
public class RequestResponseDto {
    private Long id;

    private String title;

    private String description;

    private Category category;

    private String city;

    private String address;

    private Priority priority;

    private RequestStatus status;

    private List<String> images;

    private String rejectionReason;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    // Owner summary (no sensitive data such as password/email exposed here)
    private Long ownerId;
    private String ownerName;
    private String ownerPhone;
}
