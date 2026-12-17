package com.example.demo.site.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;

import com.example.demo.site.entity.SitePage;
import com.example.demo.site.mapper.SitePageMapper;

import java.util.List;

import org.springframework.stereotype.Service;

/**
 * <p>
 * 固定页面内容
 * </p>
 *
 * @author anxy
 * @since 2026-12-17
 */
@Service
public class SitePageService {

    private final SitePageMapper sitePageMapper;

    public SitePageService(SitePageMapper sitePageMapper) {
        this.sitePageMapper = sitePageMapper;
    }

    public SitePage getByCode(String code) {
        QueryWrapper<SitePage> qw = new QueryWrapper<>();
        qw.eq("code", code).last("limit 1");
        return sitePageMapper.selectOne(qw);
    }

    public List<SitePage> listAll() {
        QueryWrapper<SitePage> qw = new QueryWrapper<>();
        qw.orderByAsc("id");
        return sitePageMapper.selectList(qw);
    }

    /** 只允许更新固定页面正文与标题，code 不存在时拒绝 */
    public boolean saveContent(String code, String title, String content) {
        SitePage page = getByCode(code);
        if (page == null) {
            return false;
        }
        if (title != null && !title.trim().isEmpty()) {
            page.setTitle(title.trim());
        }
        page.setContent(content);
        return sitePageMapper.updateById(page) > 0;
    }
}
