package com.example.demo.site.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.demo.site.entity.SiteConfig;
import com.example.demo.site.mapper.SiteConfigMapper;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.springframework.stereotype.Service;

/**
 * <p>
 * 站点配置：目前承载前台导航顺序（nav_order，按顺序用英文逗号拼接的键列表，
 * 如 intro,dept,contact,class:6,health,notice,board）
 * </p>
 *
 * @author anxy
 * @since 2026-12-17
 */
@Service
public class SiteConfigService {

    public static final String NAV_ORDER = "nav_order";

    private final SiteConfigMapper siteConfigMapper;

    public SiteConfigService(SiteConfigMapper siteConfigMapper) {
        this.siteConfigMapper = siteConfigMapper;
    }

    public String get(String key, String defaultValue) {
        QueryWrapper<SiteConfig> qw = new QueryWrapper<>();
        qw.eq("config_key", key).last("limit 1");
        SiteConfig cfg = siteConfigMapper.selectOne(qw);
        if (cfg == null || cfg.getConfigValue() == null || cfg.getConfigValue().trim().isEmpty()) {
            return defaultValue;
        }
        return cfg.getConfigValue();
    }

    public void put(String key, String value) {
        QueryWrapper<SiteConfig> qw = new QueryWrapper<>();
        qw.eq("config_key", key).last("limit 1");
        SiteConfig cfg = siteConfigMapper.selectOne(qw);
        if (cfg == null) {
            cfg = new SiteConfig();
            cfg.setConfigKey(key);
            cfg.setConfigValue(value);
            siteConfigMapper.insert(cfg);
        } else {
            cfg.setConfigValue(value);
            siteConfigMapper.updateById(cfg);
        }
    }

    /** 读取导航顺序；配置缺失时返回空列表，前台按默认顺序渲染 */
    public List<String> getNavOrder() {
        String raw = get(NAV_ORDER, "");
        List<String> list = new ArrayList<>();
        if (raw.isEmpty()) {
            return list;
        }
        for (String item : raw.split(",")) {
            String key = item.trim();
            if (!key.isEmpty() && !list.contains(key)) {
                list.add(key);
            }
        }
        return list;
    }

    public boolean saveNavOrder(List<String> order) {
        if (order == null || order.isEmpty()) {
            return false;
        }
        String value = String.join(",", order);
        put(NAV_ORDER, value);
        return true;
    }

    /** 兼容旧的分隔写法：逗号或中文逗号都能切 */
    public static List<String> split(String raw) {
        List<String> list = new ArrayList<>();
        if (raw == null || raw.trim().isEmpty()) {
            return list;
        }
        Arrays.stream(raw.split("[,，]")).map(String::trim).filter(s -> !s.isEmpty()).forEach(list::add);
        return list;
    }
}
