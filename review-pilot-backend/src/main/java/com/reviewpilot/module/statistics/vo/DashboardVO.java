package com.reviewpilot.module.statistics.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class DashboardVO {

    private Long totalReviews;
    private Long highRiskCount;
    private Long abusiveCount;
    private Long recoveredCount;
    private BigDecimal avgRecoverProbability;
    private BigDecimal avgCouponAmount;
}
