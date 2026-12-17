package com.example.demo.content.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.example.demo.content.entity.HealthArticle;

import java.util.List;

/**
 * <p>
 * 健康资讯 服务类
 * </p>
 *
 * @author anxy
 * @since 2026-12-17
 */
public interface IHealthArticleService extends IService<HealthArticle> {

    /**
     * 按发布日期倒序查询全部资讯
     */
    List<HealthArticle> listByDate();
}
