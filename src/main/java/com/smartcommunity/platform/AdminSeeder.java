package com.smartcommunity.platform;

import com.smartcommunity.platform.model.Role;
import com.smartcommunity.platform.model.UserStatus;
import com.smartcommunity.platform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import com.smartcommunity.platform.model.User;

@Component
@RequiredArgsConstructor
public class AdminSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (!userRepository.existsByEmail("admin@smartcommunity.com")) {

            User admin = User.builder()
                    .name("System Admin")
                    .email("admin@smartcommunity.com")
                    .password(passwordEncoder.encode("Admin@123"))
                    .role(Role.ADMIN)
                    .status(UserStatus.APPROVED)
                    .build();

            userRepository.save(admin);
        }
    }
}
