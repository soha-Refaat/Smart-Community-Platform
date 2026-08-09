package com.smartcommunity.platform.controller;

import com.smartcommunity.platform.dto.RatingCreateDto;
import com.smartcommunity.platform.dto.RatingResponseDto;
import com.smartcommunity.platform.security.UserPrincipal;
import com.smartcommunity.platform.service.RatingService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/family")
@RequiredArgsConstructor
@Tag(name = "Family", description = "Rate a completed request")
public class FamilyController {
    private final RatingService ratingService;

    @PostMapping("/requests/{id}/rate")
    public ResponseEntity<RatingResponseDto> rate(@PathVariable Long id,
                                                  @Valid @RequestBody RatingCreateDto dto,
                                                  @AuthenticationPrincipal UserPrincipal familyUser){
        return ResponseEntity.status(HttpStatus.CREATED).body(ratingService.rate(id,dto,familyUser));
    }
}
