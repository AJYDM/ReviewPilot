package com.reviewpilot.module.admin.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class AdminOverviewVO {

    private Long userCount;
    private Long totalReviews;
    private Long highRiskCount;
    private Long abusiveCount;
    private Long recoveredCount;
    private BigDecimal avgRecoverProbability;
}
