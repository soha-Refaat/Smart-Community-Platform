package com.smartcommunity.platform.repository;

import com.smartcommunity.platform.model.Role;
import com.smartcommunity.platform.model.UserStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import com.smartcommunity.platform.model.User;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User,Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    List<User> findByRoleAndStatus(Role role, UserStatus status);

    List<User> findByRole(Role role);

    List<User> findByStatus(UserStatus status);
}
