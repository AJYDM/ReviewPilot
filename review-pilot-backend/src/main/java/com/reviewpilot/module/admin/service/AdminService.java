package com.reviewpilot.module.admin.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.reviewpilot.module.admin.dto.AdminReviewQueryDTO;
import com.reviewpilot.module.admin.dto.AdminUserQueryDTO;
import com.reviewpilot.module.admin.dto.AdminUserUpdateDTO;
import com.reviewpilot.module.admin.vo.AdminOverviewVO;
import com.reviewpilot.module.admin.vo.AdminReviewVO;
import com.reviewpilot.module.admin.vo.AdminUserVO;
import com.reviewpilot.module.review.dto.ReviewStatusDTO;
import com.reviewpilot.module.statistics.vo.ChartItemVO;
import com.reviewpilot.module.statistics.vo.TrendItemVO;

import java.util.List;

public interface AdminService {

    AdminOverviewVO overview();

    IPage<AdminUserVO> pageUsers(AdminUserQueryDTO dto);

    void updateUser(Long id, AdminUserUpdateDTO dto);

    IPage<AdminReviewVO> pageReviews(AdminReviewQueryDTO dto);

    void updateReviewStatus(Long id, ReviewStatusDTO dto);

    List<ChartItemVO> category();

    List<ChartItemVO> platform();

    List<TrendItemVO> trend();
}
