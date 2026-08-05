package com.smartcommunity.platform.dto;

import lombok.Getter;
import lombok.Setter;
import org.apache.logging.log4j.core.config.plugins.validation.constraints.NotBlank;

@Setter
@Getter
public class LoginRequest {
    @NotBlank(message="Email")
    private String email;
    @NotBlank(message="Password")
    private String password;
}
