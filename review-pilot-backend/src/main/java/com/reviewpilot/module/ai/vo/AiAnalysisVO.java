package com.reviewpilot.module.ai.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
public class AiAnalysisVO {

    private String sentiment;
    private String category;
    private List<String> keywords = new ArrayList<>();
    private Boolean abusive;
    private String severityLevel;
    private BigDecimal recoverProbability;
    private String suggestedAction;
    private String reason;
}
