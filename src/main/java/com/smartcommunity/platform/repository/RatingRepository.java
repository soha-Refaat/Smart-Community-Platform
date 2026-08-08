package com.smartcommunity.platform.repository;

import com.smartcommunity.platform.model.Rating;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RatingRepository extends JpaRepository<Rating,Long> {

    Optional<Rating> findByRequestId(Long id);
    boolean existsByRequestId(Long id);
}
