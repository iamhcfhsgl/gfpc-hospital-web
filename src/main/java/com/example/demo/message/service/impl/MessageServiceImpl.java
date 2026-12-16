package com.example.demo.message.service.impl;

import com.example.demo.message.entity.Message;
import com.example.demo.message.mapper.MessageMapper;
import com.example.demo.message.service.IMessageService;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 留言 服务实现类
 * </p>
 *
 * @author anxy
 * @since 2026-12-16
 */
@Service
public class MessageServiceImpl extends ServiceImpl<MessageMapper, Message> implements IMessageService {

}
