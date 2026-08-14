package com.smartcommunity.platform.service;

import com.smartcommunity.platform.dto.FamilyDashboardDto;
import com.smartcommunity.platform.dto.RequestCreateDto;
import com.smartcommunity.platform.dto.RequestResponseDto;
import com.smartcommunity.platform.model.Category;
import com.smartcommunity.platform.model.Priority;
import com.smartcommunity.platform.model.RequestStatus;
import com.smartcommunity.platform.security.UserPrincipal;
import jakarta.transaction.Status;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface RequestService {
    RequestResponseDto create(@Valid RequestCreateDto request, UserPrincipal currentUser);

    Page<RequestResponseDto> search(String city, Category category, Priority priority, RequestStatus status, Pageable pageable);

    Page<RequestResponseDto> myRequests(UserPrincipal currentUser, Pageable pageable);

    RequestResponseDto getById(Long id);

    RequestResponseDto update(Long id, @Valid RequestCreateDto dto, UserPrincipal currentUser);

    void delete(Long id, UserPrincipal currentUser);

    RequestResponseDto approve(Long id, UserPrincipal admin);

    RequestResponseDto reject(Long id, String reason, UserPrincipal admin);

    FamilyDashboardDto getDashboardSummary(UserPrincipal currentUser);
}
