package com.reviewpilot.module.template.vo;

import com.reviewpilot.module.template.entity.ReplyTemplate;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ReplyTemplateVO {

    private Long id;
    private String title;
    private String content;
    private String style;
    private String category;
    private Integer useCount;
    private LocalDateTime createTime;

    public static ReplyTemplateVO from(ReplyTemplate template) {
        ReplyTemplateVO vo = new ReplyTemplateVO();
        vo.setId(template.getId());
        vo.setTitle(template.getTitle());
        vo.setContent(template.getContent());
        vo.setStyle(template.getStyle());
        vo.setCategory(template.getCategory());
        vo.setUseCount(template.getUseCount());
        vo.setCreateTime(template.getCreateTime());
        return vo;
    }
}
