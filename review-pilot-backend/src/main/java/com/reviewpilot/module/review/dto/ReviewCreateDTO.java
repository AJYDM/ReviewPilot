package com.reviewpilot.module.review.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ReviewCreateDTO {

    @NotBlank
    private String platform;

    @NotBlank
    private String productName;

    private String orderNo;

    @NotBlank
    private String reviewContent;
}
