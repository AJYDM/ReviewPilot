package com.reviewpilot.module.review.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.reviewpilot.module.review.entity.NegativeReview;
import com.reviewpilot.module.statistics.vo.ChartItemVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ReviewMapper extends BaseMapper<NegativeReview> {

    @Select("select category as name, count(*) as value from negative_review where user_id = #{userId} group by category")
    List<ChartItemVO> countByCategory(@Param("userId") Long userId);

    @Select("select platform as name, count(*) as value from negative_review where user_id = #{userId} group by platform")
    List<ChartItemVO> countByPlatform(@Param("userId") Long userId);
}
