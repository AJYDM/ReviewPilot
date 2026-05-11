package com.reviewpilot.module.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.reviewpilot.common.exception.BizException;
import com.reviewpilot.common.security.SecurityUtil;
import com.reviewpilot.module.admin.dto.AdminReviewQueryDTO;
import com.reviewpilot.module.admin.dto.AdminUserQueryDTO;
import com.reviewpilot.module.admin.dto.AdminUserUpdateDTO;
import com.reviewpilot.module.admin.service.AdminService;
import com.reviewpilot.module.admin.vo.AdminOverviewVO;
import com.reviewpilot.module.admin.vo.AdminReviewVO;
import com.reviewpilot.module.admin.vo.AdminUserVO;
import com.reviewpilot.module.review.dto.ReviewStatusDTO;
import com.reviewpilot.module.review.entity.NegativeReview;
import com.reviewpilot.module.review.service.ReviewService;
import com.reviewpilot.module.statistics.vo.ChartItemVO;
import com.reviewpilot.module.statistics.vo.TrendItemVO;
import com.reviewpilot.module.user.entity.SysUser;
import com.reviewpilot.module.user.service.UserService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class AdminServiceImpl implements AdminService {

    private static final String RECOVERED_STATUS = "\u5df2\u633d\u56de";

    private final UserService userService;
    private final ReviewService reviewService;

    public AdminServiceImpl(UserService userService, ReviewService reviewService) {
        this.userService = userService;
        this.reviewService = reviewService;
    }

    @Override
    public AdminOverviewVO overview() {
        List<NegativeReview> reviews = reviewService.list();
        AdminOverviewVO vo = new AdminOverviewVO();
        vo.setUserCount(userService.count());
        vo.setTotalReviews((long) reviews.size());
        vo.setHighRiskCount(reviews.stream().filter(this::isHighRisk).count());
        vo.setAbusiveCount(reviews.stream().filter(r -> Boolean.TRUE.equals(r.getAbusive())).count());
        vo.setRecoveredCount(reviews.stream().filter(r -> RECOVERED_STATUS.equals(r.getStatus())).count());
        vo.setAvgRecoverProbability(avg(reviews.stream().map(NegativeReview::getRecoverProbability).toList()));
        return vo;
    }

    @Override
    public IPage<AdminUserVO> pageUsers(AdminUserQueryDTO dto) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<SysUser>()
                .and(StringUtils.hasText(dto.getKeyword()), w -> w
                        .like(SysUser::getUsername, dto.getKeyword())
                        .or()
                        .like(SysUser::getNickname, dto.getKeyword()))
                .eq(StringUtils.hasText(dto.getRole()), SysUser::getRole, dto.getRole())
                .eq(dto.getStatus() != null, SysUser::getStatus, dto.getStatus())
                .orderByDesc(SysUser::getCreateTime);
        Page<SysUser> page = userService.page(new Page<>(dto.getCurrent(), dto.getSize()), wrapper);
        Page<AdminUserVO> voPage = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        voPage.setRecords(page.getRecords().stream().map(AdminUserVO::from).toList());
        return voPage;
    }

    @Override
    public void updateUser(Long id, AdminUserUpdateDTO dto) {
        SysUser user = userService.getById(id);
        if (user == null) {
            throw new BizException(404, "User not found");
        }
        if (id.equals(SecurityUtil.currentUserId()) && dto.getStatus() != null && dto.getStatus() == 0) {
            throw new BizException(400, "Current admin cannot disable self");
        }
        if (StringUtils.hasText(dto.getRole())) {
            if (!List.of("USER", "ADMIN").contains(dto.getRole())) {
                throw new BizException(400, "Invalid role");
            }
            user.setRole(dto.getRole());
        }
        if (dto.getStatus() != null) {
            user.setStatus(dto.getStatus());
        }
        user.setUpdateTime(LocalDateTime.now());
        userService.updateById(user);
    }

    @Override
    public IPage<AdminReviewVO> pageReviews(AdminReviewQueryDTO dto) {
        LambdaQueryWrapper<NegativeReview> wrapper = new LambdaQueryWrapper<NegativeReview>()
                .eq(StringUtils.hasText(dto.getPlatform()), NegativeReview::getPlatform, dto.getPlatform())
                .eq(StringUtils.hasText(dto.getSeverityLevel()), NegativeReview::getSeverityLevel, dto.getSeverityLevel())
                .eq(StringUtils.hasText(dto.getStatus()), NegativeReview::getStatus, dto.getStatus())
                .and(StringUtils.hasText(dto.getKeyword()), w -> w
                        .like(NegativeReview::getProductName, dto.getKeyword())
                        .or()
                        .like(NegativeReview::getReviewContent, dto.getKeyword()))
                .orderByDesc(NegativeReview::getCreateTime);
        Page<NegativeReview> page = reviewService.page(new Page<>(dto.getCurrent(), dto.getSize()), wrapper);
        List<Long> userIds = page.getRecords().stream()
                .map(NegativeReview::getUserId)
                .distinct()
                .toList();
        Map<Long, SysUser> userMap = userIds.isEmpty()
                ? Map.of()
                : userService.listByIds(userIds).stream().collect(Collectors.toMap(SysUser::getId, Function.identity()));

        Page<AdminReviewVO> voPage = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        voPage.setRecords(page.getRecords().stream()
                .map(review -> AdminReviewVO.from(review, username(userMap.get(review.getUserId()))))
                .toList());
        return voPage;
    }

    @Override
    public void updateReviewStatus(Long id, ReviewStatusDTO dto) {
        NegativeReview review = reviewService.getById(id);
        if (review == null) {
            throw new BizException(404, "Review not found");
        }
        review.setStatus(dto.getStatus());
        review.setUpdateTime(LocalDateTime.now());
        reviewService.updateById(review);
    }

    @Override
    public List<ChartItemVO> category() {
        return groupBy(reviewService.list(), NegativeReview::getCategory);
    }

    @Override
    public List<ChartItemVO> platform() {
        return groupBy(reviewService.list(), NegativeReview::getPlatform);
    }

    @Override
    public List<TrendItemVO> trend() {
        LocalDate start = LocalDate.now().minusDays(6);
        Map<LocalDate, List<NegativeReview>> grouped = reviewService.list().stream()
                .filter(r -> r.getCreateTime() != null && !r.getCreateTime().toLocalDate().isBefore(start))
                .collect(Collectors.groupingBy(r -> r.getCreateTime().toLocalDate()));
        List<TrendItemVO> items = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            LocalDate date = start.plusDays(i);
            List<NegativeReview> dayReviews = grouped.getOrDefault(date, List.of());
            TrendItemVO item = new TrendItemVO();
            item.setDate(date);
            item.setRecoverProbability(avg(dayReviews.stream().map(NegativeReview::getRecoverProbability).toList()));
            item.setRecoveredCount(dayReviews.stream().filter(r -> RECOVERED_STATUS.equals(r.getStatus())).count());
            items.add(item);
        }
        return items.stream().sorted(Comparator.comparing(TrendItemVO::getDate)).toList();
    }

    private List<ChartItemVO> groupBy(List<NegativeReview> reviews, Function<NegativeReview, String> getter) {
        return reviews.stream()
                .collect(Collectors.groupingBy(r -> {
                    String value = getter.apply(r);
                    return StringUtils.hasText(value) ? value : "Unknown";
                }, Collectors.counting()))
                .entrySet()
                .stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .map(entry -> {
                    ChartItemVO item = new ChartItemVO();
                    item.setName(entry.getKey());
                    item.setValue(entry.getValue());
                    return item;
                })
                .toList();
    }

    private boolean isHighRisk(NegativeReview review) {
        return "HIGH".equals(review.getSeverityLevel()) || "CRITICAL".equals(review.getSeverityLevel());
    }

    private BigDecimal avg(List<BigDecimal> values) {
        List<BigDecimal> valid = values.stream().filter(v -> v != null).toList();
        if (valid.isEmpty()) {
            return BigDecimal.ZERO;
        }
        BigDecimal sum = valid.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        return sum.divide(BigDecimal.valueOf(valid.size()), 2, RoundingMode.HALF_UP);
    }

    private String username(SysUser user) {
        return user == null ? "unknown" : user.getUsername();
    }
}
