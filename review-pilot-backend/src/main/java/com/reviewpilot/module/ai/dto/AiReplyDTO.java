package com.reviewpilot.module.ai.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AiReplyDTO {

    private Long reviewId;

    @NotBlank
    private String reviewContent;

    private String analysisJson;

    private String style = "OFFICIAL";
}
