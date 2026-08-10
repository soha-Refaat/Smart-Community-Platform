package com.smartcommunity.platform.serviceimpl;

import com.smartcommunity.platform.dto.AssignmentResponseDto;
import com.smartcommunity.platform.dto.CompleteRequestDto;
import com.smartcommunity.platform.exception.ResourceNotFoundException;
import com.smartcommunity.platform.model.*;
import com.smartcommunity.platform.repository.AssignmentRepository;
import com.smartcommunity.platform.repository.RequestRepository;
import com.smartcommunity.platform.repository.UserRepository;
import com.smartcommunity.platform.security.UserPrincipal;
import com.smartcommunity.platform.service.ActivityLogService;
import com.smartcommunity.platform.service.AssignmentService;
import com.smartcommunity.platform.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Log4j2
public class AssignmentServiceImpl implements AssignmentService {

    private final AssignmentRepository assignmentRepository;
    private final RequestRepository requestRepository;
    private final UserRepository userRepository;
    private final ActivityLogService activityLogService;
    private final NotificationService notificationService;

    @Override
    @Transactional
    public AssignmentResponseDto accept(Long requestId, UserPrincipal volunteerPrincipal) {
        Request request = requestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Request not found: " + requestId));

        if (request.getStatus() != RequestStatus.OPEN) {
            throw new IllegalStateException("The request can only be accepted when its status is OPEN.");
        }

        if (assignmentRepository.existsByRequestId(requestId)) {
            throw new IllegalStateException("This request has already been accepted by another volunteer.");
        }

        User volunteer = userRepository.findById(volunteerPrincipal.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        Assignment assignment = Assignment.builder()
                .request(request)
                .volunteer(volunteer)
                .status(AssignmentStatus.ASSIGNED)
                .build();

        Assignment saved = assignmentRepository.save(assignment);

        request.setStatus(RequestStatus.IN_PROGRESS);
        requestRepository.save(request);

        log.info("Request accepted: requestId={}, volunteer={}", requestId, volunteer.getEmail());

        activityLogService.log(requestId,"Request accepted", volunteer.getName());
        notificationService.notify(
                request.getUser().getId(),
                "Your request has been accepted",
                "Volunteer " + volunteer.getName() + " has started working on your request \""
                        + request.getTitle() + "\""
        );
        return toDto(saved);

    }



    @Override
    public AssignmentResponseDto complete(Long requestId, CompleteRequestDto dto, UserPrincipal volunteerPrincipal) {
        Assignment assignment = assignmentRepository.findByRequestId(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("No assignment found for this request"));

        boolean isAdmin = volunteerPrincipal.getUser().getRole() == Role.ADMIN;
        boolean isAssignedVolunteer = assignment.getVolunteer().getId().equals(volunteerPrincipal.getId());

        if (!isAdmin && !isAssignedVolunteer) {
            throw new AccessDeniedException("This request is assigned to another volunteer.");
        }

        if (assignment.getStatus() != AssignmentStatus.ASSIGNED) {
            throw new IllegalStateException("This assignment has already been completed or cancelled.");
        }

        Request request = assignment.getRequest();

        if (request.getStatus() != RequestStatus.IN_PROGRESS) {
            throw new IllegalStateException("The request is not currently in progress.");
        }

        assignment.setProofImage(dto.getProofImage());
        assignment.setProofNotes(dto.getNotes());
        assignment.setCompletedAt(LocalDateTime.now());
        assignment.setStatus(AssignmentStatus.COMPLETED);

        Assignment saved = assignmentRepository.save(assignment);

        request.setStatus(RequestStatus.COMPLETED);
        requestRepository.save(request);

        log.info("Request completed: requestId={}, volunteer={}", requestId, volunteerPrincipal.getUsername());

        activityLogService.log(requestId, "Request Completed", assignment.getVolunteer().getName());

        notificationService.notify(
                request.getUser().getId(),
                "Your request has been completed",
                "Your request \"" + request.getTitle() + "\" has been completed successfully. We would appreciate your feedback."
        );
        return toDto(saved);
    }
    @Override
    public AssignmentResponseDto getByRequestId(Long requestId) {
        return toDto(assignmentRepository.findByRequestId(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("No assignment found for this request")));
    }

    @Override
    public Page<AssignmentResponseDto> myTasks(UserPrincipal volunteer, Pageable pageable) {
        return assignmentRepository.findByVolunteerId(volunteer.getId(), pageable).map(this::toDto);
    }

    private AssignmentResponseDto toDto(Assignment a) {

        return AssignmentResponseDto.builder()
                .id(a.getId())
                .requestId(a.getRequest().getId())
                .requestTitle(a.getRequest().getTitle())
                .volunteerId(a.getVolunteer().getId())
                .volunteerName(a.getVolunteer().getName())
                .status(a.getStatus())
                .assignedAt(a.getAssignedAt())
                .proofImage(a.getProofImage())
                .proofNotes(a.getProofNotes())
                .completedAt(a.getCompletedAt())
                .build();
    }
}
