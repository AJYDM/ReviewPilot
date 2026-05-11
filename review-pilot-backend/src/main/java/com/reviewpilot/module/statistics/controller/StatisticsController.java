package com.reviewpilot.module.statistics.controller;

import com.reviewpilot.common.result.ApiResult;
import com.reviewpilot.module.statistics.service.StatisticsService;
import com.reviewpilot.module.statistics.vo.ChartItemVO;
import com.reviewpilot.module.statistics.vo.DashboardVO;
import com.reviewpilot.module.statistics.vo.TrendItemVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {

    private final StatisticsService statisticsService;

    public StatisticsController(StatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }

    @GetMapping("/overview")
    public ApiResult<DashboardVO> overview() {
        return ApiResult.success(statisticsService.overview());
    }

    @GetMapping("/category")
    public ApiResult<List<ChartItemVO>> category() {
        return ApiResult.success(statisticsService.category());
    }

    @GetMapping("/platform")
    public ApiResult<List<ChartItemVO>> platform() {
        return ApiResult.success(statisticsService.platform());
    }

    @GetMapping("/keywords")
    public ApiResult<List<ChartItemVO>> keywords() {
        return ApiResult.success(statisticsService.keywords());
    }

    @GetMapping("/trend")
    public ApiResult<List<TrendItemVO>> trend() {
        return ApiResult.success(statisticsService.trend());
    }
}
