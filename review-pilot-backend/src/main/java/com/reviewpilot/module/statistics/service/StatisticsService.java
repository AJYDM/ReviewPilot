package com.reviewpilot.module.statistics.service;

import com.reviewpilot.module.statistics.vo.ChartItemVO;
import com.reviewpilot.module.statistics.vo.DashboardVO;
import com.reviewpilot.module.statistics.vo.TrendItemVO;

import java.util.List;

public interface StatisticsService {

    DashboardVO overview();

    List<ChartItemVO> category();

    List<ChartItemVO> platform();

    List<ChartItemVO> keywords();

    List<TrendItemVO> trend();
}
