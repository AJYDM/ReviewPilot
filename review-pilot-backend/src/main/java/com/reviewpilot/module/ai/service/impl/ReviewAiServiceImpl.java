package com.reviewpilot.module.ai.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.reviewpilot.common.security.SecurityUtil;
import com.reviewpilot.module.ai.client.AiClient;
import com.reviewpilot.module.ai.dto.AiReplyDTO;
import com.reviewpilot.module.ai.entity.AiReply;
import com.reviewpilot.module.ai.prompt.PromptTemplates;
import com.reviewpilot.module.ai.service.AiReplyService;
import com.reviewpilot.module.ai.service.ReviewAiService;
import com.reviewpilot.module.ai.vo.AiAnalysisVO;
import com.reviewpilot.module.ai.vo.AiReplyVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class ReviewAiServiceImpl implements ReviewAiService {

    private final AiClient aiClient;
    private final AiReplyService aiReplyService;
    private final ObjectMapper objectMapper;

    public ReviewAiServiceImpl(AiClient aiClient, AiReplyService aiReplyService, ObjectMapper objectMapper) {
        this.aiClient = aiClient;
        this.aiReplyService = aiReplyService;
        this.objectMapper = objectMapper;
    }

    @Override
    public AiAnalysisVO analyze(String reviewContent) {
        AiAnalysisVO fallback = fallbackAnalysis(reviewContent);
        if (!aiClient.available()) {
            return fallback;
        }

        try {
            JsonNode analysisNode = parseJson(aiClient.chat(PromptTemplates.analysis(reviewContent)));
            JsonNode severityNode = parseJson(aiClient.chat(PromptTemplates.severity(reviewContent)));
            fallback.setSentiment(text(analysisNode, "sentiment", fallback.getSentiment()));
            fallback.setCategory(text(analysisNode, "category", fallback.getCategory()));
            fallback.setAbusive(analysisNode.path("abusive").asBoolean(Boolean.TRUE.equals(fallback.getAbusive())));
            fallback.setReason(text(analysisNode, "reason", fallback.getReason()));
            fallback.setKeywords(readKeywords(analysisNode, fallback.getKeywords()));
            fallback.setSeverityLevel(text(severityNode, "severityLevel", fallback.getSeverityLevel()));

            JsonNode recoverNode = parseJson(aiClient.chat(PromptTemplates.recover(
                    reviewContent,
                    fallback.getSeverityLevel(),
                    fallback.getSentiment(),
                    fallback.getAbusive()
            )));
            fallback.setRecoverProbability(BigDecimal.valueOf(recoverNode.path("recoverProbability").asDouble(fallback.getRecoverProbability().doubleValue())));
            fallback.setSuggestedAction(text(recoverNode, "suggestedAction", fallback.getSuggestedAction()));
            return fallback;
        } catch (Exception e) {
            log.warn("AI 分析失败，使用本地兜底规则", e);
            return fallback;
        }
    }

    @Override
    public AiReplyVO generateReply(AiReplyDTO dto) {
        String style = normalizeStyle(dto.getStyle());
        AiReply reply = fallbackReply(dto.getReviewContent(), dto.getReviewId(), style);
        if (aiClient.available()) {
            try {
                JsonNode node = parseJson(aiClient.chat(PromptTemplates.reply(dto.getReviewContent(), styleLabel(style), dto.getAnalysisJson())));
                reply.setReplyContent(text(node, "reply", reply.getReplyContent()));
                reply.setCompensationSuggestion(text(node, "compensationSuggestion", reply.getCompensationSuggestion()));
                reply.setCouponAmount(BigDecimal.valueOf(node.path("couponAmount").asDouble(reply.getCouponAmount().doubleValue())));
                reply.setAiReason(text(node, "reason", "由 AI 根据差评内容和风格要求生成"));
            } catch (Exception e) {
                log.warn("AI 回复生成失败，使用本地兜底话术", e);
            }
        }

        if (dto.getReviewId() != null) {
            aiReplyService.save(reply);
        }
        return AiReplyVO.from(reply);
    }

    @Override
    public List<AiReplyVO> generateAllStyleReplies(AiReplyDTO dto) {
        return List.of("OFFICIAL", "GENTLE", "HUMOR").stream()
                .map(style -> {
                    AiReplyDTO copy = new AiReplyDTO();
                    copy.setReviewId(dto.getReviewId());
                    copy.setReviewContent(dto.getReviewContent());
                    copy.setAnalysisJson(dto.getAnalysisJson());
                    copy.setStyle(style);
                    return generateReply(copy);
                })
                .toList();
    }

    @Override
    public List<AiReplyVO> listReplies(Long reviewId) {
        return aiReplyService.list(new LambdaQueryWrapper<AiReply>()
                        .eq(AiReply::getReviewId, reviewId)
                        .eq(AiReply::getUserId, SecurityUtil.currentUserId())
                        .orderByDesc(AiReply::getCreateTime))
                .stream()
                .map(AiReplyVO::from)
                .toList();
    }

    private AiAnalysisVO fallbackAnalysis(String content) {
        String text = content == null ? "" : content;
        AiAnalysisVO vo = new AiAnalysisVO();
        vo.setCategory("其他");
        vo.setSentiment("不满");
        vo.setSeverityLevel("MEDIUM");
        vo.setRecoverProbability(BigDecimal.valueOf(62));
        vo.setAbusive(false);
        vo.setSuggestedAction("优先道歉并给出明确处理时限");
        vo.setReason("根据关键词和语气进行本地规则分析");

        if (containsAny(text, "物流", "快递", "晚到", "破损")) {
            vo.setCategory("物流");
            vo.getKeywords().add("物流");
        }
        if (containsAny(text, "质量", "坏了", "不好用", "假货", "掉色")) {
            vo.setCategory("商品质量");
            vo.getKeywords().add("质量");
        }
        if (containsAny(text, "客服", "没人理", "态度")) {
            vo.setCategory("客服服务");
            vo.getKeywords().add("客服");
        }
        if (containsAny(text, "退货", "退款", "售后")) {
            vo.setCategory("售后");
            vo.getKeywords().add("售后");
        }
        if (containsAny(text, "垃圾", "骗子", "投诉", "曝光", "平台介入")) {
            vo.setSeverityLevel("CRITICAL");
            vo.setSentiment("愤怒");
            vo.setRecoverProbability(BigDecimal.valueOf(35));
            vo.setSuggestedAction("由资深客服跟进，先安抚情绪，再提供明确补偿方案");
        } else if (containsAny(text, "非常", "再也不", "太差", "失望")) {
            vo.setSeverityLevel("HIGH");
            vo.setSentiment("失望");
            vo.setRecoverProbability(BigDecimal.valueOf(48));
        }
        if (containsAny(text, "傻", "滚", "烂人", "废物")) {
            vo.setAbusive(true);
            vo.setSeverityLevel("CRITICAL");
        }
        if (vo.getKeywords().isEmpty()) {
            vo.getKeywords().addAll(extractKeywords(text));
        }
        return vo;
    }

    private AiReply fallbackReply(String content, Long reviewId, String style) {
        AiAnalysisVO analysis = fallbackAnalysis(content);
        AiReply reply = new AiReply();
        reply.setReviewId(reviewId);
        reply.setUserId(SecurityUtil.currentUserId());
        reply.setStyle(style);
        reply.setCouponAmount(suggestCoupon(analysis));
        reply.setCompensationSuggestion("建议提供" + reply.getCouponAmount() + "元优惠券，并承诺24小时内跟进处理。");
        reply.setAiReason("本地规则根据情绪、严重等级和分类生成兜底话术");
        reply.setSelected(false);
        reply.setCreateTime(LocalDateTime.now());
        reply.setReplyContent(switch (style) {
            case "GENTLE" -> "真的很抱歉让您有这次不好的体验，我们已经看到您的反馈，会优先核实并尽快给您处理。也感谢您愿意指出问题，我们会拿出具体方案补偿您的时间和信任。";
            case "HUMOR" -> "非常抱歉这次体验拖了后腿，我们已经把问题记在小本本上马上处理。请给我们一次补救机会，我们会尽快核实并提供合适补偿，争取把这次不愉快圆回来。";
            default -> "您好，非常抱歉给您带来不佳体验。我们已收到您的反馈，将第一时间核实订单和问题原因，并尽快提供处理方案与补偿安排，感谢您的理解。";
        });
        return reply;
    }

    private BigDecimal suggestCoupon(AiAnalysisVO analysis) {
        if ("CRITICAL".equals(analysis.getSeverityLevel())) {
            return BigDecimal.valueOf(30);
        }
        if ("HIGH".equals(analysis.getSeverityLevel())) {
            return BigDecimal.valueOf(20);
        }
        if ("MEDIUM".equals(analysis.getSeverityLevel())) {
            return BigDecimal.valueOf(10);
        }
        return BigDecimal.valueOf(5);
    }

    private JsonNode parseJson(String content) throws Exception {
        String json = content == null ? "{}" : content.trim();
        int start = json.indexOf('{');
        int end = json.lastIndexOf('}');
        if (start >= 0 && end > start) {
            json = json.substring(start, end + 1);
        }
        return objectMapper.readTree(json);
    }

    private String text(JsonNode node, String field, String fallback) {
        String value = node.path(field).asText();
        return StringUtils.hasText(value) ? value : fallback;
    }

    private List<String> readKeywords(JsonNode node, List<String> fallback) {
        JsonNode keywords = node.path("keywords");
        if (!keywords.isArray()) {
            return fallback;
        }
        List<String> values = new ArrayList<>();
        keywords.forEach(item -> {
            if (StringUtils.hasText(item.asText())) {
                values.add(item.asText());
            }
        });
        return values.isEmpty() ? fallback : values;
    }

    private boolean containsAny(String text, String... words) {
        for (String word : words) {
            if (text.contains(word)) {
                return true;
            }
        }
        return false;
    }

    private List<String> extractKeywords(String text) {
        List<String> keywords = new ArrayList<>();
        for (String word : List.of("发货", "包装", "质量", "客服", "售后", "退款", "价格", "味道", "尺寸", "颜色")) {
            if (text.contains(word)) {
                keywords.add(word);
            }
        }
        if (keywords.isEmpty()) {
            keywords.add("体验");
        }
        return keywords;
    }

    private String normalizeStyle(String style) {
        if (!StringUtils.hasText(style)) {
            return "OFFICIAL";
        }
        String upper = style.toUpperCase();
        if (List.of("OFFICIAL", "GENTLE", "HUMOR").contains(upper)) {
            return upper;
        }
        return "OFFICIAL";
    }

    private String styleLabel(String style) {
        return switch (style) {
            case "GENTLE" -> "温柔道歉风格";
            case "HUMOR" -> "幽默风格";
            default -> "官方客服风格";
        };
    }
}
