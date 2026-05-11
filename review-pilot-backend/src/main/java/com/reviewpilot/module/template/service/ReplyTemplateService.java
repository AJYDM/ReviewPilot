package com.reviewpilot.module.template.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.reviewpilot.module.template.dto.TemplateSaveDTO;
import com.reviewpilot.module.template.entity.ReplyTemplate;
import com.reviewpilot.module.template.vo.ReplyTemplateVO;

public interface ReplyTemplateService extends IService<ReplyTemplate> {

    ReplyTemplateVO saveTemplate(TemplateSaveDTO dto);

    ReplyTemplateVO updateTemplate(Long id, TemplateSaveDTO dto);

    IPage<ReplyTemplateVO> pageTemplates(Long current, Long size, String keyword);

    void deleteTemplate(Long id);

    void useTemplate(Long id);
}
