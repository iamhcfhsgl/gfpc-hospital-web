package com.example.demo.content.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.example.demo.content.entity.Notice;
import com.example.demo.content.mapper.NoticeMapper;
import com.example.demo.content.service.INoticeService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 医院公告 服务实现类
 * </p>
 *
 * @author anxy
 * @since 2026-12-17
 */
@Service
public class NoticeServiceImpl extends ServiceImpl<NoticeMapper, Notice> implements INoticeService {

    @Override
    public List<Notice> listByDate() {
        return list(Wrappers.<Notice>lambdaQuery()
                .orderByDesc(Notice::getPublishDate)
                .orderByDesc(Notice::getId));
    }
}
