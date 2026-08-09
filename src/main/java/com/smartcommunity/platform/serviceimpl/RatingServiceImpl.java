package com.smartcommunity.platform.serviceimpl;

import com.smartcommunity.platform.dto.RatingCreateDto;
import com.smartcommunity.platform.dto.RatingResponseDto;
import com.smartcommunity.platform.exception.ResourceNotFoundException;
import com.smartcommunity.platform.model.Rating;
import com.smartcommunity.platform.model.Request;
import com.smartcommunity.platform.model.RequestStatus;
import com.smartcommunity.platform.model.Role;
import com.smartcommunity.platform.repository.RatingRepository;
import com.smartcommunity.platform.repository.RequestRepository;
import com.smartcommunity.platform.security.UserPrincipal;
import com.smartcommunity.platform.service.RatingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Log4j2
public class RatingServiceImpl implements RatingService {

    private final RatingRepository ratingRepository;
    private final RequestRepository requestRepository;

    @Override
    public RatingResponseDto rate(Long requestId, RatingCreateDto dto, UserPrincipal familyUser) {
        Request request = requestRepository.findById(requestId)
                .orElseThrow(()-> new ResourceNotFoundException("Request not found: " + requestId));
        boolean isAdmin = familyUser.getUser().getRole() == Role.ADMIN;
        boolean isFamily = request.getId().equals(familyUser.getId());
        if(!isAdmin && !isFamily){
            throw new AccessDeniedException("");
        }
        if(request.getStatus() != RequestStatus.COMPLETED){
            throw new IllegalStateException("A request can only be rated after it has been completed.");
        }
        if (ratingRepository.existsByRequestId(requestId)) {

            throw new IllegalStateException("This request has already been rated.");
        }
        Rating rating = Rating.builder()
                .request(request)
                .comment(dto.getComment())
                .stars(dto.getStars())
                .build();

        Rating saved = ratingRepository.save(rating);
        log.info("Request rated: requestId={}, stars={}", requestId, dto.getStars());

        return toDto(saved);
    }
    @Override
    public RatingResponseDto getByRequestId(Long requestId) {
        return toDto(ratingRepository.findByRequestId(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("No rating found for this request")));
    }

    public RatingResponseDto toDto(Rating rating){
        return RatingResponseDto.builder()
                .id(rating.getId())
                .requestId(rating.getRequest().getId())
                .stars(rating.getStars())
                .comment(rating.getComment())
                .createdAt(rating.getCreatedAt())
                .build();
    }
}
