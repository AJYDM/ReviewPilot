package com.reviewpilot.module.admin.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.reviewpilot.common.result.ApiResult;
import com.reviewpilot.module.admin.dto.AdminReviewQueryDTO;
import com.reviewpilot.module.admin.dto.AdminUserQueryDTO;
import com.reviewpilot.module.admin.dto.AdminUserUpdateDTO;
import com.reviewpilot.module.admin.service.AdminService;
import com.reviewpilot.module.admin.vo.AdminOverviewVO;
import com.reviewpilot.module.admin.vo.AdminReviewVO;
import com.reviewpilot.module.admin.vo.AdminUserVO;
import com.reviewpilot.module.review.dto.ReviewStatusDTO;
import com.reviewpilot.module.statistics.vo.ChartItemVO;
import com.reviewpilot.module.statistics.vo.TrendItemVO;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/overview")
    public ApiResult<AdminOverviewVO> overview() {
        return ApiResult.success(adminService.overview());
    }

    @GetMapping("/users/page")
    public ApiResult<IPage<AdminUserVO>> users(@ModelAttribute AdminUserQueryDTO dto) {
        return ApiResult.success(adminService.pageUsers(dto));
    }

    @PutMapping("/users/{id}")
    public ApiResult<Void> updateUser(@PathVariable Long id, @RequestBody AdminUserUpdateDTO dto) {
        adminService.updateUser(id, dto);
        return ApiResult.success();
    }

    @GetMapping("/reviews/page")
    public ApiResult<IPage<AdminReviewVO>> reviews(@ModelAttribute AdminReviewQueryDTO dto) {
        return ApiResult.success(adminService.pageReviews(dto));
    }

    @PutMapping("/reviews/{id}/status")
    public ApiResult<Void> updateReviewStatus(@PathVariable Long id, @Valid @RequestBody ReviewStatusDTO dto) {
        adminService.updateReviewStatus(id, dto);
        return ApiResult.success();
    }

    @GetMapping("/statistics/category")
    public ApiResult<List<ChartItemVO>> category() {
        return ApiResult.success(adminService.category());
    }

    @GetMapping("/statistics/platform")
    public ApiResult<List<ChartItemVO>> platform() {
        return ApiResult.success(adminService.platform());
    }

    @GetMapping("/statistics/trend")
    public ApiResult<List<TrendItemVO>> trend() {
        return ApiResult.success(adminService.trend());
    }
}
