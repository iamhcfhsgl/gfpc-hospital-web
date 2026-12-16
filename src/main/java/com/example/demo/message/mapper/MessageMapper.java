package com.example.demo.message.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo.message.entity.Message;

import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 留言 Mapper
 * </p>
 *
 * @author lyh
 * @since 2026-12-16
 */
@Mapper
public interface MessageMapper extends BaseMapper<Message> {
}
