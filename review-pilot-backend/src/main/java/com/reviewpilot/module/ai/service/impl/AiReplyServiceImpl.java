package com.reviewpilot.module.ai.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.reviewpilot.module.ai.entity.AiReply;
import com.reviewpilot.module.ai.mapper.AiReplyMapper;
import com.reviewpilot.module.ai.service.AiReplyService;
import org.springframework.stereotype.Service;

@Service
public class AiReplyServiceImpl extends ServiceImpl<AiReplyMapper, AiReply> implements AiReplyService {
}
