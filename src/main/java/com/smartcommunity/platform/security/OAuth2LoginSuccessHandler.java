package com.smartcommunity.platform.security;

import com.smartcommunity.platform.model.Role;
import com.smartcommunity.platform.model.User;
import com.smartcommunity.platform.model.UserStatus;
import com.smartcommunity.platform.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;

@Component
@RequiredArgsConstructor
@Log4j2
public class OAuth2LoginSuccessHandler extends SavedRequestAwareAuthenticationSuccessHandler {
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;

    @Value("${app.oauth2.redirect-uri}")
    String redirectUri;

    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException {

        OAuth2User auth2User = (OAuth2User) authentication.getPrincipal();
        String email = auth2User.getAttribute("email");
        String name = auth2User.getAttribute("name");

        if (email == null) {
            response.sendRedirect(UriComponentsBuilder.fromUriString(redirectUri)
                    .queryParam("error", "no_email_from_google")
                    .build().toUriString());
            return;
        }

        User user = userRepository.findByEmail(email).orElseGet(() -> {

            User newUser = User.builder()
                    .name(name != null ? name : email)
                    .email(email)
                    .password(null)
                    .role(Role.FAMILY)
                    .status(UserStatus.APPROVED)
                    .build();
            User savedUser = userRepository.save(newUser);
            log.info("New user created via Google OAuth2: id={}, email={}", savedUser.getId(), savedUser.getEmail());
            return savedUser;
        });
        if (user.getStatus() == UserStatus.BANNED) {
            response.sendRedirect(UriComponentsBuilder.fromUriString(redirectUri)
                    .queryParam("error", "account_banned")
                    .build().toUriString());
            return;
        }

        if (user.getStatus() == UserStatus.PENDING) {
            response.sendRedirect(UriComponentsBuilder.fromUriString(redirectUri)
                    .queryParam("error", "account_pending")
                    .build().toUriString());
            return;
        }

        String token = jwtUtil.generateToken(user.getId(), user.getEmail(), user.getRole().name());
        log.info("User logged in via Google OAuth2: id={}, email={}", user.getId(), user.getEmail());

        String targetUri = UriComponentsBuilder.fromUriString(redirectUri)
                .queryParam("token", token)
                .build().toUriString();

        response.sendRedirect(targetUri);


    }
}
