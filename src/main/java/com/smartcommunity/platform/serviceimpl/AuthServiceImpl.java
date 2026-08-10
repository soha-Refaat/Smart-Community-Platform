package com.smartcommunity.platform.serviceimpl;

import com.smartcommunity.platform.dto.AuthResponse;
import com.smartcommunity.platform.dto.LoginRequest;
import com.smartcommunity.platform.dto.RegisterRequest;
import com.smartcommunity.platform.exception.AccountNotActiveException;
import com.smartcommunity.platform.exception.EmailAlreadyExistsException;
import com.smartcommunity.platform.exception.InvalidCredentialsException;
import com.smartcommunity.platform.model.Role;
import com.smartcommunity.platform.model.User;
import com.smartcommunity.platform.model.UserStatus;
import com.smartcommunity.platform.repository.UserRepository;
import com.smartcommunity.platform.security.JwtUtil;
import com.smartcommunity.platform.service.ActivityLogService;
import com.smartcommunity.platform.service.AuthService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Log4j2
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final ActivityLogService activityLogService;
    private final JwtUtil jwtUtil;

    /**
     * Security note:
     * ADMIN accounts cannot be created through public registration.
     * Any incoming ADMIN role is downgraded to FAMILY.
     * The initial administrator account must be created manually
     */
    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if(userRepository.existsByEmail(request.getEmail())){
            throw new EmailAlreadyExistsException(request.getEmail());
        }
        Role role = request.getRole()==Role.ADMIN?Role.FAMILY:request.getRole();
        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .phone(request.getPhone())
                .city(request.getCity())
                .role(role)
                .status(role==Role.FAMILY? UserStatus.APPROVED:UserStatus.PENDING)
                .build();

        User saved = userRepository.save(user);
        log.info("New user registered: id={}, email={}, role={}, status={}",
                saved.getId(),saved.getEmail(),saved.getRole(),saved.getStatus());

        activityLogService.log(null, "User Registered", saved.getEmail());

        String token = jwtUtil.generateToken(saved.getId(), saved.getEmail(), saved.getRole().name());

        return AuthResponse.builder()
                .token(token)
                .tokeType("Bearer")
                .userId(saved.getId())
                .name(saved.getName())
                .email(saved.getEmail())
                .role(saved.getRole())
                .status(saved.getStatus())
                .build();
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(InvalidCredentialsException::new);

        if(user.getPassword()==null || !passwordEncoder.matches(request.getPassword(), user.getPassword())){
            throw new InvalidCredentialsException();
        }

        if(user.getStatus()==UserStatus.BANNED){
            throw new AccountNotActiveException("This account has been banned. Please contact the administrator.");
        }

        if(user.getStatus()==UserStatus.PENDING){
            throw new AccountNotActiveException("Your account is currently under review and will be activated soon.");
        }

        log.info("User logged in: id={}, email={}, role={}", user.getId(), user.getEmail(), user.getRole());

        activityLogService.log(null,"User logged in", user.getEmail());

        String token = jwtUtil.generateToken(user.getId(),user.getEmail(),user.getRole().name());

        return AuthResponse.builder()
                .token(token)
                .tokeType("Bearer")
                .userId(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .status(user.getStatus())
                .build();
    }
}
