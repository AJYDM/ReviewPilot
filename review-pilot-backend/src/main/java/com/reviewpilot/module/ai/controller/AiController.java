package com.reviewpilot.module.ai.controller;

import com.reviewpilot.common.result.ApiResult;
import com.reviewpilot.module.ai.dto.AiAnalyzeDTO;
import com.reviewpilot.module.ai.dto.AiReplyDTO;
import com.reviewpilot.module.ai.service.ReviewAiService;
import com.reviewpilot.module.ai.vo.AiAnalysisVO;
import com.reviewpilot.module.ai.vo.AiReplyVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final ReviewAiService reviewAiService;

    public AiController(ReviewAiService reviewAiService) {
        this.reviewAiService = reviewAiService;
    }

    @PostMapping("/analyze")
    public ApiResult<AiAnalysisVO> analyze(@Valid @RequestBody AiAnalyzeDTO dto) {
        return ApiResult.success(reviewAiService.analyze(dto.getReviewContent()));
    }

    @PostMapping("/reply")
    public ApiResult<AiReplyVO> reply(@Valid @RequestBody AiReplyDTO dto) {
        return ApiResult.success(reviewAiService.generateReply(dto));
    }

    @PostMapping("/reply/all-styles")
    public ApiResult<List<AiReplyVO>> allStyles(@Valid @RequestBody AiReplyDTO dto) {
        return ApiResult.success(reviewAiService.generateAllStyleReplies(dto));
    }

    @GetMapping("/replies/{reviewId}")
    public ApiResult<List<AiReplyVO>> replies(@PathVariable Long reviewId) {
        return ApiResult.success(reviewAiService.listReplies(reviewId));
    }
}
