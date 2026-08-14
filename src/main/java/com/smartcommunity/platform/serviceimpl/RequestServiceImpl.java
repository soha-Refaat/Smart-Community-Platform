package com.smartcommunity.platform.serviceimpl;

import com.smartcommunity.platform.dto.FamilyDashboardDto;
import com.smartcommunity.platform.dto.RequestCreateDto;
import com.smartcommunity.platform.dto.RequestResponseDto;
import com.smartcommunity.platform.exception.ResourceNotFoundException;
import com.smartcommunity.platform.service.ActivityLogService;
import com.smartcommunity.platform.service.NotificationService;
import com.smartcommunity.platform.util.RequestSpecifications;
import org.springframework.security.access.AccessDeniedException;
import com.smartcommunity.platform.model.*;
import com.smartcommunity.platform.repository.RequestRepository;
import com.smartcommunity.platform.repository.UserRepository;
import com.smartcommunity.platform.security.UserPrincipal;
import com.smartcommunity.platform.service.RequestService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Log4j2
public class RequestServiceImpl implements RequestService {

    private final UserRepository userRepository;
    private final RequestRepository requestRepository;
    private final ActivityLogService activityLogService;
    private final NotificationService notificationService;
    @Override
    public RequestResponseDto create(RequestCreateDto dto, UserPrincipal currentUser) {
        User owner = userRepository.findById(currentUser.getId())
                .orElseThrow(()-> new ResourceNotFoundException("User not found"));
        Request request = Request.builder()
                .title(dto.getTitle())
                .description(dto.getDescription())
                .category(dto.getCategory())
                .city(dto.getCity())
                .address(dto.getAddress())
                .priority(dto.getPriority() != null ? dto.getPriority() : Priority.MEDIUM)
                .status(RequestStatus.PENDING)
                .image(dto.getImage() != null ? new ArrayList<>(dto.getImage()) : new ArrayList<>())
                .user(owner)
                .build();

        Request saved = requestRepository.save(request);

        log.info("Request created: id={}, owner={}, category={}, city={}",
                saved.getId(), owner.getEmail(), saved.getCategory(), saved.getCity());

        activityLogService.log(saved.getId(), "Request Created", owner.getEmail());
        return toDto(saved);
    }


    @Override
    public Page<RequestResponseDto> search(String city, Category category, Priority priority, RequestStatus status, Pageable pageable) {
        var spec = RequestSpecifications.withFilters(city, category, priority, status, null);
        return requestRepository.findAll(spec, pageable).map(this::toDto);
    }

    @Override
    public Page<RequestResponseDto> myRequests(UserPrincipal currentUser, Pageable pageable) {
        var spec = RequestSpecifications.withFilters(null, null, null, null, currentUser.getId());
        return  requestRepository.findAll(spec, pageable).map(this::toDto);
    }

    @Override
    public RequestResponseDto getById(Long id) {
        return toDto(findRequestOrThrow(id));
    }

    @Override
    @Transactional
    public RequestResponseDto update(Long id, RequestCreateDto dto, UserPrincipal currentUser) {
        Request request = findRequestOrThrow(id);
        boolean isAdmin = currentUser.getUser().getRole() == Role.ADMIN;
        boolean isOwner = request.getUser().getId().equals(currentUser.getId());

        if(!isAdmin && !isOwner){
            throw new AccessDeniedException("You are not allowed to update this request.");
        }
        if(!isAdmin && request.getStatus() != RequestStatus.PENDING){
            throw new AccessDeniedException("This request cannot be updated after it has been reviewed by the administrator.");
        }

        if(dto.getTitle() != null)request.setTitle(dto.getTitle());
        if(dto.getDescription() != null)request.setDescription(dto.getDescription());
        if(dto.getCategory() != null)request.setCategory(dto.getCategory());
        if(dto.getCity() != null)request.setCity(dto.getCity());
        if(dto.getAddress() != null)request.setAddress(dto.getAddress());
        if(dto.getPriority() != null)request.setPriority(dto.getPriority());
        if(dto.getImage() !=null)request.setImage(dto.getImage());

        Request saved = requestRepository.save(request);
        log.info("Request updated: id={}, by={}", saved.getId(), currentUser.getUsername());

        return toDto(saved);
    }

    @Override
    @Transactional
    public void delete(Long id, UserPrincipal currentUser) {

        Request request = findRequestOrThrow(id);
        boolean isAdmin = currentUser.getUser().getRole() == Role.ADMIN;
        boolean isOwner = request.getUser().getId().equals(currentUser.getId());

        if(!isAdmin && !isOwner){
            throw new AccessDeniedException("You are not allowed to delete this request.");
        }
        if(!isAdmin && request.getStatus() != RequestStatus.PENDING){
            throw new AccessDeniedException("This request cannot be deleted after it has been reviewed by the administrator.");
        }

        requestRepository.delete(request);
        log.info("Request deleted: id={}, by={}", id, currentUser.getUsername());
    }

    @Override
    @Transactional
    public RequestResponseDto approve(Long id, UserPrincipal admin) {
        Request request = findRequestOrThrow(id);
        if(request.getStatus() != RequestStatus.PENDING){
            throw new IllegalStateException("Only requests with pending status can be approved.");
        }

        User adminUser = userRepository.findById(admin.getId())
                .orElseThrow(()-> new ResourceNotFoundException("User not found"));
        request.setStatus(RequestStatus.OPEN);
        request.setReviewedBy(adminUser);
        request.setRejectionReason(null);
        Request saved = requestRepository.save(request);
        log.info("Request approved: id={}, by admin={}", saved.getId(), adminUser.getEmail());

        activityLogService.log(saved.getId(), "Request Approved", adminUser.getEmail());

        notificationService.notify(
                saved.getUser().getId(),
                "Your request has been approved",
                "Your request \"" + saved.getTitle() + "\" has been approved and is now available to volunteers."
        );

        return toDto(saved);
    }

    @Override
    @Transactional
    public RequestResponseDto reject(Long id, String reason, UserPrincipal admin) {

        Request request = findRequestOrThrow(id);
        if(request.getStatus() != RequestStatus.PENDING){
            throw new IllegalStateException("Only requests with pending status can be rejected.");
        }
        User adminUser = userRepository.findById(admin.getId())
                .orElseThrow(()-> new ResourceNotFoundException("User not found"));

        request.setStatus(RequestStatus.REJECTED);
        request.setReviewedBy(adminUser);
        request.setRejectionReason(reason);

        Request saved = requestRepository.save(request);
        log.info("Request rejected: id={}, by admin={}, reason={}", saved.getId(), adminUser.getEmail(), reason);

        activityLogService.log(saved.getId(), "Request Rejected", adminUser.getEmail());

        notificationService.notify(
                saved.getUser().getId(),
                "Your request has been rejected",
                "Your request \"" + saved.getTitle() + "\" has been rejected. Reason: " + reason
        );

        return toDto(saved);
    }
    @Override
    public FamilyDashboardDto getDashboardSummary(UserPrincipal currentUser) {
        List<Request> myRequests = requestRepository.findByUserId(currentUser.getId());

        Map<RequestStatus, Long> counts = myRequests.stream()
                .collect(Collectors.groupingBy(Request::getStatus, Collectors.counting()));

        return FamilyDashboardDto.builder()
                .totalRequests(myRequests.size())
                .pending(counts.getOrDefault(RequestStatus.PENDING, 0L))
                .open(counts.getOrDefault(RequestStatus.OPEN, 0L))
                .inProgress(counts.getOrDefault(RequestStatus.IN_PROGRESS, 0L))
                .completed(counts.getOrDefault(RequestStatus.COMPLETED, 0L))
                .rejected(counts.getOrDefault(RequestStatus.REJECTED, 0L))
                .cancelled(counts.getOrDefault(RequestStatus.CANCELLED, 0L))
                .build();
    }

//    Helpers....

    private Request findRequestOrThrow(Long id) {
        return requestRepository.findById(id)
                .orElseThrow(()->new ResourceNotFoundException("Request not found "+id));
    }

    private RequestResponseDto toDto(Request r) {
        return RequestResponseDto.builder()
                .id(r.getId())
                .title(r.getTitle())
                .description(r.getDescription())
                .category(r.getCategory())
                .city(r.getCity())
                .address(r.getAddress())
                .priority(r.getPriority())
                .status(r.getStatus())
                .images(r.getImage())
                .rejectionReason(r.getRejectionReason())
                .createdAt(r.getCreatedAt())
                .updatedAt(r.getUpdatedAt())
                .ownerId(r.getUser().getId())
                .ownerName(r.getUser().getName())
                .ownerPhone(r.getUser().getPhone())
                .build();
    }
}
