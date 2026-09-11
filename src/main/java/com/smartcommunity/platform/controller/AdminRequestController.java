package com.smartcommunity.platform.controller;

import com.smartcommunity.platform.dto.RejectRequestDto;
import com.smartcommunity.platform.dto.RequestResponseDto;
import com.smartcommunity.platform.security.UserPrincipal;
import com.smartcommunity.platform.service.RequestService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

// update..

@RestController
@RequestMapping("/api/admin/requests")
@RequiredArgsConstructor
@Tag(name = "Admin - Requests", description = "Approve or reject pending requests")
public class AdminRequestController {

    private final RequestService requestService;

    @PutMapping("/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<RequestResponseDto> approve(@PathVariable Long id ,
                                                      @AuthenticationPrincipal UserPrincipal admin){
        return ResponseEntity.ok(requestService.approve(id,admin));
    }

    @PutMapping("/{id}/reject")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<RequestResponseDto> reject(@PathVariable Long id,
                                                     @Valid  @RequestBody RejectRequestDto dto,
                                                     @AuthenticationPrincipal UserPrincipal admin){
        return ResponseEntity.ok(requestService.reject(id,dto.getReason(),admin));
    }

}
