package com.reviewpilot.module.admin.dto;

import lombok.Data;

@Data
public class AdminUserQueryDTO {

    private Long current = 1L;
    private Long size = 10L;
    private String keyword;
    private String role;
    private Integer status;
}
