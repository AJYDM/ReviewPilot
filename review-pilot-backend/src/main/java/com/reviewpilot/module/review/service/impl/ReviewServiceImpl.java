package com.reviewpilot.module.review.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.reviewpilot.common.exception.BizException;
import com.reviewpilot.common.security.SecurityUtil;
import com.reviewpilot.module.ai.dto.AiReplyDTO;
import com.reviewpilot.module.ai.service.ReviewAiService;
import com.reviewpilot.module.ai.vo.AiAnalysisVO;
import com.reviewpilot.module.review.dto.ReviewCreateDTO;
import com.reviewpilot.module.review.dto.ReviewQueryDTO;
import com.reviewpilot.module.review.dto.ReviewStatusDTO;
import com.reviewpilot.module.review.entity.NegativeReview;
import com.reviewpilot.module.review.mapper.ReviewMapper;
import com.reviewpilot.module.review.service.ReviewService;
import com.reviewpilot.module.review.vo.ReviewDetailVO;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

@Service
public class ReviewServiceImpl extends ServiceImpl<ReviewMapper, NegativeReview> implements ReviewService {

    private final ReviewAiService reviewAiService;
    private final ObjectMapper objectMapper;

    public ReviewServiceImpl(ReviewAiService reviewAiService, ObjectMapper objectMapper) {
        this.reviewAiService = reviewAiService;
        this.objectMapper = objectMapper;
    }

    @Override
    public ReviewDetailVO create(ReviewCreateDTO dto) {
        Long userId = SecurityUtil.currentUserId();
        AiAnalysisVO analysis = reviewAiService.analyze(dto.getReviewContent());

        NegativeReview review = new NegativeReview();
        review.setUserId(userId);
        review.setPlatform(dto.getPlatform());
        review.setProductName(dto.getProductName());
        review.setOrderNo(dto.getOrderNo());
        review.setReviewContent(dto.getReviewContent());
        review.setCategory(analysis.getCategory());
        review.setSentiment(analysis.getSentiment());
        review.setSeverityLevel(analysis.getSeverityLevel());
        review.setRecoverProbability(analysis.getRecoverProbability());
        review.setAbusive(analysis.getAbusive());
        review.setKeywords(String.join(",", analysis.getKeywords()));
        review.setStatus("待处理");
        review.setCreateTime(LocalDateTime.now());
        review.setUpdateTime(LocalDateTime.now());
        save(review);

        AiReplyDTO replyDTO = new AiReplyDTO();
        replyDTO.setReviewId(review.getId());
        replyDTO.setReviewContent(dto.getReviewContent());
        try {
            replyDTO.setAnalysisJson(objectMapper.writeValueAsString(analysis));
        } catch (Exception ignored) {
            replyDTO.setAnalysisJson("{}");
        }
        reviewAiService.generateAllStyleReplies(replyDTO);
        return detail(review.getId());
    }

    @Override
    public IPage<ReviewDetailVO> pageReviews(ReviewQueryDTO dto) {
        Long userId = SecurityUtil.currentUserId();
        LambdaQueryWrapper<NegativeReview> wrapper = new LambdaQueryWrapper<NegativeReview>()
                .eq(NegativeReview::getUserId, userId)
                .eq(StringUtils.hasText(dto.getPlatform()), NegativeReview::getPlatform, dto.getPlatform())
                .eq(StringUtils.hasText(dto.getSeverityLevel()), NegativeReview::getSeverityLevel, dto.getSeverityLevel())
                .eq(StringUtils.hasText(dto.getStatus()), NegativeReview::getStatus, dto.getStatus())
                .and(StringUtils.hasText(dto.getKeyword()), w -> w
                        .like(NegativeReview::getProductName, dto.getKeyword())
                        .or()
                        .like(NegativeReview::getReviewContent, dto.getKeyword()))
                .orderByDesc(NegativeReview::getCreateTime);

        Page<NegativeReview> page = page(new Page<>(dto.getCurrent(), dto.getSize()), wrapper);
        Page<ReviewDetailVO> voPage = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        voPage.setRecords(page.getRecords().stream().map(ReviewDetailVO::from).collect(Collectors.toList()));
        return voPage;
    }

    @Override
    public ReviewDetailVO detail(Long id) {
        NegativeReview review = mustGetMine(id);
        ReviewDetailVO vo = ReviewDetailVO.from(review);
        vo.setReplies(reviewAiService.listReplies(id));
        return vo;
    }

    @Override
    public void updateStatus(Long id, ReviewStatusDTO dto) {
        NegativeReview review = mustGetMine(id);
        review.setStatus(dto.getStatus());
        review.setUpdateTime(LocalDateTime.now());
        updateById(review);
    }

    @Override
    public void deleteReview(Long id) {
        NegativeReview review = mustGetMine(id);
        removeById(review.getId());
    }

    private NegativeReview mustGetMine(Long id) {
        NegativeReview review = getById(id);
        if (review == null || !review.getUserId().equals(SecurityUtil.currentUserId())) {
            throw new BizException(404, "差评记录不存在");
        }
        return review;
    }
}
