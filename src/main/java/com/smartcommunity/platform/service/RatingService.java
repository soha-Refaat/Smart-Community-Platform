package com.smartcommunity.platform.service;

import com.smartcommunity.platform.dto.RatingCreateDto;
import com.smartcommunity.platform.dto.RatingResponseDto;
import com.smartcommunity.platform.security.UserPrincipal;
import jakarta.validation.Valid;

public interface RatingService {
    RatingResponseDto rate(Long id, @Valid RatingCreateDto dto, UserPrincipal familyUser);

    RatingResponseDto getByRequestId(Long id);
}
