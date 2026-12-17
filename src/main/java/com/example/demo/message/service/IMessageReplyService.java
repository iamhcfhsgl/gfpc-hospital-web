package com.example.demo.message.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.example.demo.message.entity.MessageReply;

import java.util.List;

/**
 * <p>
 * 留言回复 服务类
 * </p>
 *
 * @author anxy
 * @since 2026-12-17
 */
public interface IMessageReplyService extends IService<MessageReply> {

    /**
     * 某条留言下的全部回复，按时间正序（管理员与游客混排）
     */
    List<MessageReply> listByMessage(Long messageId);

    /**
     * 留言被删除时一并清理其回复
     */
    void removeByMessageIds(List<Long> messageIds);
}
