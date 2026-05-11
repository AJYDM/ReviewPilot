package com.reviewpilot.module.review.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.reviewpilot.module.review.dto.ReviewCreateDTO;
import com.reviewpilot.module.review.dto.ReviewQueryDTO;
import com.reviewpilot.module.review.dto.ReviewStatusDTO;
import com.reviewpilot.module.review.entity.NegativeReview;
import com.reviewpilot.module.review.vo.ReviewDetailVO;

public interface ReviewService extends IService<NegativeReview> {

    ReviewDetailVO create(ReviewCreateDTO dto);

    IPage<ReviewDetailVO> pageReviews(ReviewQueryDTO dto);

    ReviewDetailVO detail(Long id);

    void updateStatus(Long id, ReviewStatusDTO dto);

    void deleteReview(Long id);
}
