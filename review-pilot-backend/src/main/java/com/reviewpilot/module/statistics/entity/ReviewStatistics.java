package com.reviewpilot.module.statistics.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("review_statistics")
public class ReviewStatistics {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private LocalDate statDate;
    private Integer totalReviews;
    private Integer highRiskCount;
    private Integer abusiveCount;
    private Integer recoveredCount;
    private BigDecimal avgRecoverProbability;
    private BigDecimal avgCouponAmount;
    private LocalDateTime createTime;
}
