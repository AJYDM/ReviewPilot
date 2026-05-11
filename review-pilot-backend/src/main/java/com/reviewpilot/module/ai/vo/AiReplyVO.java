package com.reviewpilot.module.ai.vo;

import com.reviewpilot.module.ai.entity.AiReply;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class AiReplyVO {

    private Long id;
    private Long reviewId;
    private String style;
    private String replyContent;
    private String compensationSuggestion;
    private BigDecimal couponAmount;
    private String aiReason;
    private Boolean selected;
    private LocalDateTime createTime;

    public static AiReplyVO from(AiReply reply) {
        AiReplyVO vo = new AiReplyVO();
        vo.setId(reply.getId());
        vo.setReviewId(reply.getReviewId());
        vo.setStyle(reply.getStyle());
        vo.setReplyContent(reply.getReplyContent());
        vo.setCompensationSuggestion(reply.getCompensationSuggestion());
        vo.setCouponAmount(reply.getCouponAmount());
        vo.setAiReason(reply.getAiReason());
        vo.setSelected(reply.getSelected());
        vo.setCreateTime(reply.getCreateTime());
        return vo;
    }
}
