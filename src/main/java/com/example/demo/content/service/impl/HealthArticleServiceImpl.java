package com.example.demo.content.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.example.demo.content.entity.HealthArticle;
import com.example.demo.content.mapper.HealthArticleMapper;
import com.example.demo.content.service.IHealthArticleService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 健康资讯 服务实现类
 * </p>
 *
 * @author anxy
 * @since 2026-12-17
 */
@Service
public class HealthArticleServiceImpl extends ServiceImpl<HealthArticleMapper, HealthArticle> implements IHealthArticleService {

    @Override
    public List<HealthArticle> listByDate() {
        return list(Wrappers.<HealthArticle>lambdaQuery()
                .orderByDesc(HealthArticle::getPublishDate)
                .orderByDesc(HealthArticle::getId));
    }
}
