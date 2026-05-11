package com.reviewpilot.module.statistics.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.reviewpilot.common.security.SecurityUtil;
import com.reviewpilot.module.ai.entity.AiReply;
import com.reviewpilot.module.ai.service.AiReplyService;
import com.reviewpilot.module.review.entity.NegativeReview;
import com.reviewpilot.module.review.mapper.ReviewMapper;
import com.reviewpilot.module.review.service.ReviewService;
import com.reviewpilot.module.statistics.service.StatisticsService;
import com.reviewpilot.module.statistics.vo.ChartItemVO;
import com.reviewpilot.module.statistics.vo.DashboardVO;
import com.reviewpilot.module.statistics.vo.TrendItemVO;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class StatisticsServiceImpl implements StatisticsService {

    private final ReviewService reviewService;
    private final ReviewMapper reviewMapper;
    private final AiReplyService aiReplyService;

    public StatisticsServiceImpl(ReviewService reviewService, ReviewMapper reviewMapper, AiReplyService aiReplyService) {
        this.reviewService = reviewService;
        this.reviewMapper = reviewMapper;
        this.aiReplyService = aiReplyService;
    }

    @Override
    public DashboardVO overview() {
        Long userId = SecurityUtil.currentUserId();
        List<NegativeReview> reviews = reviews(userId);
        DashboardVO vo = new DashboardVO();
        vo.setTotalReviews((long) reviews.size());
        vo.setHighRiskCount(reviews.stream().filter(r -> "HIGH".equals(r.getSeverityLevel()) || "CRITICAL".equals(r.getSeverityLevel())).count());
        vo.setAbusiveCount(reviews.stream().filter(r -> Boolean.TRUE.equals(r.getAbusive())).count());
        vo.setRecoveredCount(reviews.stream().filter(r -> "已挽回".equals(r.getStatus())).count());
        vo.setAvgRecoverProbability(avg(reviews.stream().map(NegativeReview::getRecoverProbability).toList()));
        vo.setAvgCouponAmount(avg(aiReplyService.list(new LambdaQueryWrapper<AiReply>().eq(AiReply::getUserId, userId))
                .stream().map(AiReply::getCouponAmount).toList()));
        return vo;
    }

    @Override
    public List<ChartItemVO> category() {
        return reviewMapper.countByCategory(SecurityUtil.currentUserId());
    }

    @Override
    public List<ChartItemVO> platform() {
        return reviewMapper.countByPlatform(SecurityUtil.currentUserId());
    }

    @Override
    public List<ChartItemVO> keywords() {
        Map<String, Long> counts = new HashMap<>();
        reviews(SecurityUtil.currentUserId()).forEach(review -> {
            if (review.getKeywords() != null) {
                for (String keyword : review.getKeywords().split(",")) {
                    if (!keyword.isBlank()) {
                        counts.merge(keyword.trim(), 1L, Long::sum);
                    }
                }
            }
        });
        return counts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(30)
                .map(entry -> item(entry.getKey(), entry.getValue()))
                .toList();
    }

    @Override
    public List<TrendItemVO> trend() {
        LocalDate start = LocalDate.now().minusDays(6);
        Map<LocalDate, List<NegativeReview>> grouped = reviews(SecurityUtil.currentUserId()).stream()
                .filter(r -> r.getCreateTime() != null && !r.getCreateTime().toLocalDate().isBefore(start))
                .collect(Collectors.groupingBy(r -> r.getCreateTime().toLocalDate()));

        List<TrendItemVO> items = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            LocalDate date = start.plusDays(i);
            List<NegativeReview> dayReviews = grouped.getOrDefault(date, List.of());
            TrendItemVO item = new TrendItemVO();
            item.setDate(date);
            item.setRecoverProbability(avg(dayReviews.stream().map(NegativeReview::getRecoverProbability).toList()));
            item.setRecoveredCount(dayReviews.stream().filter(r -> "已挽回".equals(r.getStatus())).count());
            items.add(item);
        }
        return items.stream().sorted(Comparator.comparing(TrendItemVO::getDate)).toList();
    }

    private List<NegativeReview> reviews(Long userId) {
        return reviewService.list(new LambdaQueryWrapper<NegativeReview>().eq(NegativeReview::getUserId, userId));
    }

    private BigDecimal avg(List<BigDecimal> values) {
        List<BigDecimal> valid = values.stream().filter(v -> v != null).toList();
        if (valid.isEmpty()) {
            return BigDecimal.ZERO;
        }
        BigDecimal sum = valid.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        return sum.divide(BigDecimal.valueOf(valid.size()), 2, RoundingMode.HALF_UP);
    }

    private ChartItemVO item(String name, Number value) {
        ChartItemVO item = new ChartItemVO();
        item.setName(name);
        item.setValue(value);
        return item;
    }
}
