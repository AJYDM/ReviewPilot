package com.reviewpilot.module.review.vo;

import com.reviewpilot.module.ai.vo.AiReplyVO;
import com.reviewpilot.module.review.entity.NegativeReview;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class ReviewDetailVO {

    private Long id;
    private String platform;
    private String productName;
    private String orderNo;
    private String reviewContent;
    private String category;
    private String sentiment;
    private String severityLevel;
    private BigDecimal recoverProbability;
    private Boolean abusive;
    private List<String> keywords;
    private String status;
    private LocalDateTime createTime;
    private List<AiReplyVO> replies;

    public static ReviewDetailVO from(NegativeReview review) {
        ReviewDetailVO vo = new ReviewDetailVO();
        vo.setId(review.getId());
        vo.setPlatform(review.getPlatform());
        vo.setProductName(review.getProductName());
        vo.setOrderNo(review.getOrderNo());
        vo.setReviewContent(review.getReviewContent());
        vo.setCategory(review.getCategory());
        vo.setSentiment(review.getSentiment());
        vo.setSeverityLevel(review.getSeverityLevel());
        vo.setRecoverProbability(review.getRecoverProbability());
        vo.setAbusive(review.getAbusive());
        vo.setStatus(review.getStatus());
        vo.setCreateTime(review.getCreateTime());
        vo.setKeywords(review.getKeywords() == null || review.getKeywords().isBlank()
                ? List.of()
                : List.of(review.getKeywords().split(",")));
        return vo;
    }
}
