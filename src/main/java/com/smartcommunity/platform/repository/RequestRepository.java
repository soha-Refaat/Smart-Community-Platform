package com.smartcommunity.platform.repository;

import com.smartcommunity.platform.model.Request;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface RequestRepository extends JpaRepository<Request,Long>, JpaSpecificationExecutor<Request> {
    List<Request> findByUserId(Long userId);
}
