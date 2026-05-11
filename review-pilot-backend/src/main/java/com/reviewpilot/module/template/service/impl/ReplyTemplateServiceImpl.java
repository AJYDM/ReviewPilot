package com.reviewpilot.module.template.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.reviewpilot.common.exception.BizException;
import com.reviewpilot.common.security.SecurityUtil;
import com.reviewpilot.module.template.dto.TemplateSaveDTO;
import com.reviewpilot.module.template.entity.ReplyTemplate;
import com.reviewpilot.module.template.mapper.ReplyTemplateMapper;
import com.reviewpilot.module.template.service.ReplyTemplateService;
import com.reviewpilot.module.template.vo.ReplyTemplateVO;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

@Service
public class ReplyTemplateServiceImpl extends ServiceImpl<ReplyTemplateMapper, ReplyTemplate> implements ReplyTemplateService {

    @Override
    public ReplyTemplateVO saveTemplate(TemplateSaveDTO dto) {
        ReplyTemplate template = new ReplyTemplate();
        template.setUserId(SecurityUtil.currentUserId());
        fill(template, dto);
        template.setUseCount(0);
        template.setCreateTime(LocalDateTime.now());
        template.setUpdateTime(LocalDateTime.now());
        save(template);
        return ReplyTemplateVO.from(template);
    }

    @Override
    public ReplyTemplateVO updateTemplate(Long id, TemplateSaveDTO dto) {
        ReplyTemplate template = mustGetMine(id);
        fill(template, dto);
        template.setUpdateTime(LocalDateTime.now());
        updateById(template);
        return ReplyTemplateVO.from(template);
    }

    @Override
    public IPage<ReplyTemplateVO> pageTemplates(Long current, Long size, String keyword) {
        Page<ReplyTemplate> page = page(new Page<>(current, size), new LambdaQueryWrapper<ReplyTemplate>()
                .eq(ReplyTemplate::getUserId, SecurityUtil.currentUserId())
                .and(StringUtils.hasText(keyword), w -> w
                        .like(ReplyTemplate::getTitle, keyword)
                        .or()
                        .like(ReplyTemplate::getContent, keyword))
                .orderByDesc(ReplyTemplate::getCreateTime));
        Page<ReplyTemplateVO> voPage = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        voPage.setRecords(page.getRecords().stream().map(ReplyTemplateVO::from).toList());
        return voPage;
    }

    @Override
    public void deleteTemplate(Long id) {
        removeById(mustGetMine(id).getId());
    }

    @Override
    public void useTemplate(Long id) {
        ReplyTemplate template = mustGetMine(id);
        template.setUseCount(template.getUseCount() == null ? 1 : template.getUseCount() + 1);
        template.setUpdateTime(LocalDateTime.now());
        updateById(template);
    }

    private void fill(ReplyTemplate template, TemplateSaveDTO dto) {
        template.setTitle(dto.getTitle());
        template.setContent(dto.getContent());
        template.setStyle(StringUtils.hasText(dto.getStyle()) ? dto.getStyle() : "OFFICIAL");
        template.setCategory(StringUtils.hasText(dto.getCategory()) ? dto.getCategory() : "通用");
    }

    private ReplyTemplate mustGetMine(Long id) {
        ReplyTemplate template = getById(id);
        if (template == null || !template.getUserId().equals(SecurityUtil.currentUserId())) {
            throw new BizException(404, "模板不存在");
        }
        return template;
    }
}
