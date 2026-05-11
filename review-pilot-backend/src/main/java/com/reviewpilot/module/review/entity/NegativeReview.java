package com.reviewpilot.module.review.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("negative_review")
public class NegativeReview {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String platform;
    private String productName;
    private String orderNo;
    private String reviewContent;
    private String category;
    private String sentiment;
    private String severityLevel;
    private BigDecimal recoverProbability;
    private Boolean abusive;
    private String keywords;
    private String status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
