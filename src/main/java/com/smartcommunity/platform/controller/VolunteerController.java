package com.smartcommunity.platform.controller;

import com.smartcommunity.platform.dto.AssignmentResponseDto;
import com.smartcommunity.platform.dto.CompleteRequestDto;
import com.smartcommunity.platform.security.UserPrincipal;
import com.smartcommunity.platform.service.AssignmentService;
import com.smartcommunity.platform.service.FileStorageService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/volunteer")
@RequiredArgsConstructor
@Tag(name="Volunteer", description = "Accept and complete help requests")
public class VolunteerController {
    private final AssignmentService assignmentService;
    private final FileStorageService fileStorageService;

    @PostMapping("/requests/{id}/accept")
    public ResponseEntity<AssignmentResponseDto> accept(@PathVariable Long id,
                                                        @AuthenticationPrincipal UserPrincipal volunteer){
        return ResponseEntity.ok(assignmentService.accept(id,volunteer));
    }
    @PostMapping("/requests/{id}/complete")
    public ResponseEntity<AssignmentResponseDto> complete(@PathVariable Long id,
                                                          @Valid @RequestBody CompleteRequestDto dto,
                                                          @AuthenticationPrincipal UserPrincipal volunteer){
        return ResponseEntity.ok(assignmentService.complete(id,dto,volunteer));
    }

    @GetMapping("/my-tasks")
    public ResponseEntity<Page<AssignmentResponseDto>>myTasks(@AuthenticationPrincipal UserPrincipal volunteer,
                                                              @PageableDefault(size=20, sort = "assignedAt")Pageable pageable){
        return ResponseEntity.ok((assignmentService.myTasks(volunteer,pageable)));

    }

    @PostMapping(value = "/uploads/proof-image", consumes = "multipart/form-data" )
    public ResponseEntity<Map<String,String>> uploadRequestImage(@RequestParam("file") MultipartFile file) {
        String url = fileStorageService.store(file, "proofs");
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("url",url));

    }
}
