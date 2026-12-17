package com.example.demo.message.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo.message.entity.MessageReply;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 留言回复 Mapper
 * </p>
 *
 * @author anxy
 * @since 2026-12-17
 */
@Mapper
public interface MessageReplyMapper extends BaseMapper<MessageReply> {
}
