package com.reviewpilot.module.admin.dto;

import lombok.Data;

@Data
public class AdminReviewQueryDTO {

    private Long current = 1L;
    private Long size = 10L;
    private String platform;
    private String severityLevel;
    private String status;
    private String keyword;
}
