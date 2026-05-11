package com.reviewpilot.module.ai.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AiAnalyzeDTO {

    @NotBlank
    private String reviewContent;
}
