package com.reviewpilot.module.review.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ReviewStatusDTO {

    @NotBlank
    private String status;
}
