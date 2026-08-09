package com.smartcommunity.platform.service;

import com.smartcommunity.platform.dto.AssignmentResponseDto;
import com.smartcommunity.platform.dto.CompleteRequestDto;
import com.smartcommunity.platform.security.UserPrincipal;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface AssignmentService {
    AssignmentResponseDto accept(Long id, UserPrincipal volunteer);

    AssignmentResponseDto complete(Long id, @Valid CompleteRequestDto dto, UserPrincipal volunteer);

    Page<AssignmentResponseDto> myTasks(UserPrincipal volunteer, Pageable pageable);

    public AssignmentResponseDto getByRequestId(Long requestId);
}
