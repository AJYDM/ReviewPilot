package com.reviewpilot.module.ai.service;

import com.reviewpilot.module.ai.dto.AiReplyDTO;
import com.reviewpilot.module.ai.vo.AiAnalysisVO;
import com.reviewpilot.module.ai.vo.AiReplyVO;

import java.util.List;

public interface ReviewAiService {

    AiAnalysisVO analyze(String reviewContent);

    AiReplyVO generateReply(AiReplyDTO dto);

    List<AiReplyVO> generateAllStyleReplies(AiReplyDTO dto);

    List<AiReplyVO> listReplies(Long reviewId);
}
