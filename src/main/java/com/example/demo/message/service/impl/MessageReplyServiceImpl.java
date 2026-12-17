package com.example.demo.message.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.example.demo.message.entity.MessageReply;
import com.example.demo.message.mapper.MessageReplyMapper;
import com.example.demo.message.service.IMessageReplyService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 留言回复 服务实现类
 * </p>
 *
 * @author anxy
 * @since 2026-12-17
 */
@Service
public class MessageReplyServiceImpl extends ServiceImpl<MessageReplyMapper, MessageReply>
        implements IMessageReplyService {

    @Override
    public List<MessageReply> listByMessage(Long messageId) {
        return list(Wrappers.<MessageReply>lambdaQuery()
                .eq(MessageReply::getMessageId, messageId)
                .orderByAsc(MessageReply::getCreateTime)
                .orderByAsc(MessageReply::getId));
    }

    @Override
    public void removeByMessageIds(List<Long> messageIds) {
        if (messageIds == null || messageIds.isEmpty()) {
            return;
        }
        remove(Wrappers.<MessageReply>lambdaQuery().in(MessageReply::getMessageId, messageIds));
    }
}
