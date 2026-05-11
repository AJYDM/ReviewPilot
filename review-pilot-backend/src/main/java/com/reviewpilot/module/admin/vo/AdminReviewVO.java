package com.reviewpilot.module.admin.vo;

import com.reviewpilot.module.review.entity.NegativeReview;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class AdminReviewVO {

    private Long id;
    private Long userId;
    private String username;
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

    public static AdminReviewVO from(NegativeReview review, String username) {
        AdminReviewVO vo = new AdminReviewVO();
        vo.setId(review.getId());
        vo.setUserId(review.getUserId());
        vo.setUsername(username);
        vo.setPlatform(review.getPlatform());
        vo.setProductName(review.getProductName());
        vo.setOrderNo(review.getOrderNo());
        vo.setReviewContent(review.getReviewContent());
        vo.setCategory(review.getCategory());
        vo.setSentiment(review.getSentiment());
        vo.setSeverityLevel(review.getSeverityLevel());
        vo.setRecoverProbability(review.getRecoverProbability());
        vo.setAbusive(review.getAbusive());
        vo.setKeywords(review.getKeywords());
        vo.setStatus(review.getStatus());
        vo.setCreateTime(review.getCreateTime());
        return vo;
    }
}
