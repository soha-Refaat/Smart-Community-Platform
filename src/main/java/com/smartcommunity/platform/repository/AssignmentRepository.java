package com.smartcommunity.platform.repository;

import com.smartcommunity.platform.model.Assignment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AssignmentRepository extends JpaRepository<Assignment,Long> {
    Optional<Assignment> findByRequestId(Long id);
    boolean existsByRequestId(Long id);

    Page<Assignment> findByVolunteerId(Long volunteerId, Pageable pageable);
}
