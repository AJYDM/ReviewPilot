package com.reviewpilot.module.statistics.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class TrendItemVO {

    private LocalDate date;
    private BigDecimal recoverProbability;
    private Long recoveredCount;
}
