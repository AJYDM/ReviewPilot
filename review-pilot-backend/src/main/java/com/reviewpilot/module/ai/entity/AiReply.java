package com.reviewpilot.module.ai.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("ai_reply")
public class AiReply {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long reviewId;
    private Long userId;
    private String style;
    private String replyContent;
    private String compensationSuggestion;
    private BigDecimal couponAmount;
    private String aiReason;
    private Boolean selected;
    private LocalDateTime createTime;
}
