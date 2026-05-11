package com.reviewpilot.module.template.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.reviewpilot.common.result.ApiResult;
import com.reviewpilot.module.template.dto.TemplateSaveDTO;
import com.reviewpilot.module.template.service.ReplyTemplateService;
import com.reviewpilot.module.template.vo.ReplyTemplateVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/templates")
public class ReplyTemplateController {

    private final ReplyTemplateService replyTemplateService;

    public ReplyTemplateController(ReplyTemplateService replyTemplateService) {
        this.replyTemplateService = replyTemplateService;
    }

    @PostMapping
    public ApiResult<ReplyTemplateVO> save(@Valid @RequestBody TemplateSaveDTO dto) {
        return ApiResult.success(replyTemplateService.saveTemplate(dto));
    }

    @GetMapping("/page")
    public ApiResult<IPage<ReplyTemplateVO>> page(@RequestParam(defaultValue = "1") Long current,
                                                  @RequestParam(defaultValue = "10") Long size,
                                                  @RequestParam(required = false) String keyword) {
        return ApiResult.success(replyTemplateService.pageTemplates(current, size, keyword));
    }

    @PutMapping("/{id}")
    public ApiResult<ReplyTemplateVO> update(@PathVariable Long id, @Valid @RequestBody TemplateSaveDTO dto) {
        return ApiResult.success(replyTemplateService.updateTemplate(id, dto));
    }

    @DeleteMapping("/{id}")
    public ApiResult<Void> delete(@PathVariable Long id) {
        replyTemplateService.deleteTemplate(id);
        return ApiResult.success();
    }

    @PostMapping("/{id}/use")
    public ApiResult<Void> use(@PathVariable Long id) {
        replyTemplateService.useTemplate(id);
        return ApiResult.success();
    }
}
