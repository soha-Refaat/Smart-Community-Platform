package com.smartcommunity.platform.controller;

import com.smartcommunity.platform.dto.*;
import com.smartcommunity.platform.model.Category;
import com.smartcommunity.platform.model.Priority;
import com.smartcommunity.platform.model.RequestStatus;
import com.smartcommunity.platform.security.UserPrincipal;
import com.smartcommunity.platform.service.AssignmentService;
import com.smartcommunity.platform.service.RatingService;
import com.smartcommunity.platform.service.RequestService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/requests")
@RequiredArgsConstructor
@Tag(name = "Requests", description = "Create, browse, update and delete help requests")
public class RequestController {
    private final RequestService requestService;
    private final AssignmentService assignmentService;
    private final RatingService ratingService;

    @PostMapping
    public ResponseEntity<RequestResponseDto> create(@Valid @RequestBody RequestCreateDto request,
                                                     @AuthenticationPrincipal UserPrincipal currentUser){
        return ResponseEntity.status(HttpStatus.CREATED).body(requestService.create(request,currentUser));
    }

    @GetMapping
    public ResponseEntity<Page<RequestResponseDto>>search(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) Category category,
            @RequestParam(required = false) Priority priority,
            @RequestParam(required = false) RequestStatus status,
            @PageableDefault(size = 20, sort = "createdAt") Pageable pageable){
        return ResponseEntity.ok(requestService.search(city,category,priority,status,pageable));
    }

    @GetMapping("/mine")
    public ResponseEntity<Page<RequestResponseDto>> myRequests(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PageableDefault(size = 20) Pageable pageable){
        return ResponseEntity.ok(requestService.myRequests(currentUser,pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<RequestResponseDto>getById(@PathVariable Long id){
        return ResponseEntity.ok(requestService.getById(id));
    }

    /** Owner while PENDING or Admin any time. */
    @PutMapping("/{id}")
    public ResponseEntity<RequestResponseDto>update(@PathVariable Long id,
                                                    @Valid @RequestBody RequestCreateDto dto,
                                                    @AuthenticationPrincipal UserPrincipal currentUser){
        return ResponseEntity.ok(requestService.update(id,dto,currentUser));
    }

    /** Owner while PENDING or Admin any time. */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal currentUser) {
        requestService.delete(id, currentUser);
        return ResponseEntity.noContent().build();
    }


    @GetMapping("/{id}/assignment")
    public ResponseEntity<AssignmentResponseDto> getAssignment(@PathVariable Long id) {
        return ResponseEntity.ok(assignmentService.getByRequestId(id));
    }

    /** The family's rating for this request, once given. */
    @GetMapping("/{id}/rating")
    public ResponseEntity<RatingResponseDto> getRating(@PathVariable Long id) {
        return ResponseEntity.ok(ratingService.getByRequestId(id));
    }

    @GetMapping("/mine/summary")
    public ResponseEntity<FamilyDashboardDto> myDashboardSummary(@AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(requestService.getDashboardSummary(currentUser));
    }
}
