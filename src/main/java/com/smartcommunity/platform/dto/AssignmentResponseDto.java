package com.smartcommunity.platform.dto;

import com.smartcommunity.platform.model.AssignmentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor
public class AssignmentResponseDto {
    private Long id;
    private Long requestId;
    private String requestTitle;
    private Long volunteerId;
    private String volunteerName;
    private AssignmentStatus status;
    private LocalDateTime assignedAt;
    private String proofImage;
    private String proofNotes;
    private LocalDateTime completedAt;
}
