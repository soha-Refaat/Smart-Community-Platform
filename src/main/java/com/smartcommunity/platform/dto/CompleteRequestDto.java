package com.smartcommunity.platform.dto;

import lombok.Getter;
import lombok.Setter;
import org.apache.logging.log4j.core.config.plugins.validation.constraints.NotBlank;

@Getter
@Setter
public class CompleteRequestDto {

    @NotBlank(message = "Proof of completion image is required")
    private String proofImage;

    private String notes;
}
