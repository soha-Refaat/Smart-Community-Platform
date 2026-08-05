package com.smartcommunity.platform.controller;

import com.smartcommunity.platform.dto.AuthResponse;
import com.smartcommunity.platform.dto.LoginRequest;
import com.smartcommunity.platform.dto.RegisterRequest;
import com.smartcommunity.platform.security.UserPrincipal;
import com.smartcommunity.platform.service.AuthService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.Table;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "Register, login, logout")
public class AuthController {
    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request){
        AuthResponse response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    @PostMapping("/login")
    public ResponseEntity<AuthResponse>login(@Valid @RequestBody LoginRequest request){
        AuthResponse response = authService.login(request);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
    @PostMapping("/logout")
    public ResponseEntity<Map<String,String>>logout(){
        return ResponseEntity.ok(Map.of("message", "Logged out successfully."));
    }

    @GetMapping("/me")
    public ResponseEntity<Map<String,Object>>me(@AuthenticationPrincipal UserPrincipal principal){
        return ResponseEntity.ok(Map.of(
               "id",principal.getId(),
               "email",principal.getUsername(),
                "name",principal.getUser().getName(),
                "role",principal.getUser().getRole(),
                "status",principal.getUser().getStatus()

        ));
    }

}
