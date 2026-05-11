package com.reviewpilot.module.template.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("reply_template")
public class ReplyTemplate {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String title;
    private String content;
    private String style;
    private String category;
    private Integer useCount;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
