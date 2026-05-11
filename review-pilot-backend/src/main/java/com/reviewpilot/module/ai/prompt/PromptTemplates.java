package com.reviewpilot.module.ai.prompt;

public final class PromptTemplates {

    private PromptTemplates() {
    }

    public static String analysis(String reviewContent) {
        return """
                你是电商客服质检专家。请分析以下差评内容的用户情绪。
                要求只返回 JSON，不要返回 Markdown：
                {
                  "sentiment": "愤怒/失望/焦虑/不满/中性",
                  "category": "物流/商品质量/客服服务/售后/价格/其他",
                  "keywords": ["关键词1","关键词2"],
                  "abusive": true/false,
                  "reason": "简短原因"
                }
                差评内容：%s
                """.formatted(reviewContent);
    }

    public static String severity(String reviewContent) {
        return """
                你是电商售后风险评估专家。请判断差评严重等级。
                要求只返回 JSON，不要返回 Markdown：
                {
                  "severityLevel": "LOW/MEDIUM/HIGH/CRITICAL",
                  "riskReason": "判断依据"
                }
                判断标准：
                LOW=普通吐槽；MEDIUM=明显不满；HIGH=强烈投诉或影响复购；CRITICAL=辱骂、威胁投诉、曝光、平台介入。
                差评内容：%s
                """.formatted(reviewContent);
    }

    public static String recover(String reviewContent, String severityLevel, String sentiment, Boolean abusive) {
        return """
                你是电商客户成功专家。请判断该用户修改评价或接受补偿的概率。
                要求只返回 JSON，不要返回 Markdown：
                {
                  "recoverProbability": 0-100,
                  "suggestedAction": "建议客服动作",
                  "reason": "简短依据"
                }
                差评内容：%s
                严重等级：%s
                情绪：%s
                是否辱骂：%s
                """.formatted(reviewContent, severityLevel, sentiment, abusive);
    }

    public static String reply(String reviewContent, String style, String analysisJson) {
        return """
                你是资深电商客服，请根据差评内容生成高情商回复。
                回复风格：%s，可选：官方客服、温柔道歉、幽默。
                要求：
                1. 先共情和道歉
                2. 不推卸责任
                3. 给出明确处理动作
                4. 语气自然，不机械
                5. 不超过180字
                6. 对辱骂类用户保持克制，不反击
                要求只返回 JSON，不要返回 Markdown：
                {
                  "reply": "回复内容",
                  "compensationSuggestion": "补偿建议",
                  "couponAmount": 10.00,
                  "reason": "生成依据"
                }
                差评内容：%s
                AI分析结果：%s
                """.formatted(style, reviewContent, analysisJson);
    }
}
