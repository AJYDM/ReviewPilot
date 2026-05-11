package com.reviewpilot.module.review.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.reviewpilot.common.result.ApiResult;
import com.reviewpilot.module.review.dto.ReviewCreateDTO;
import com.reviewpilot.module.review.dto.ReviewQueryDTO;
import com.reviewpilot.module.review.dto.ReviewStatusDTO;
import com.reviewpilot.module.review.service.ReviewService;
import com.reviewpilot.module.review.vo.ReviewDetailVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @PostMapping
    public ApiResult<ReviewDetailVO> create(@Valid @RequestBody ReviewCreateDTO dto) {
        return ApiResult.success(reviewService.create(dto));
    }

    @GetMapping("/page")
    public ApiResult<IPage<ReviewDetailVO>> page(@ModelAttribute ReviewQueryDTO dto) {
        return ApiResult.success(reviewService.pageReviews(dto));
    }

    @GetMapping("/{id}")
    public ApiResult<ReviewDetailVO> detail(@PathVariable Long id) {
        return ApiResult.success(reviewService.detail(id));
    }

    @PutMapping("/{id}/status")
    public ApiResult<Void> updateStatus(@PathVariable Long id, @Valid @RequestBody ReviewStatusDTO dto) {
        reviewService.updateStatus(id, dto);
        return ApiResult.success();
    }

    @DeleteMapping("/{id}")
    public ApiResult<Void> delete(@PathVariable Long id) {
        reviewService.deleteReview(id);
        return ApiResult.success();
    }
}
