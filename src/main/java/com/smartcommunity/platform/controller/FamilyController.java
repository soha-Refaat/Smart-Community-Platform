package com.smartcommunity.platform.controller;

import com.smartcommunity.platform.dto.RatingCreateDto;
import com.smartcommunity.platform.dto.RatingResponseDto;
import com.smartcommunity.platform.security.UserPrincipal;
import com.smartcommunity.platform.service.FileStorageService;
import com.smartcommunity.platform.service.RatingService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/family")
@RequiredArgsConstructor
@Tag(name = "Family", description = "Rate a completed request")
public class FamilyController {
    private final RatingService ratingService;
    private final FileStorageService fileStorageService;

    @PostMapping("/requests/{id}/rate")
    public ResponseEntity<RatingResponseDto> rate(@PathVariable Long id,
                                                  @Valid @RequestBody RatingCreateDto dto,
                                                  @AuthenticationPrincipal UserPrincipal familyUser){
        return ResponseEntity.status(HttpStatus.CREATED).body(ratingService.rate(id,dto,familyUser));
    }

    @PostMapping(value = "/uploads/request-image", consumes = "multipart/form-data" )
    public ResponseEntity<Map<String,String>> uploadRequestImage(@RequestParam("file") MultipartFile file) {
        String url = fileStorageService.store(file, "requests");
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("url",url));

    }

}
