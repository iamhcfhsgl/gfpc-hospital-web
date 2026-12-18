package com.example.demo.site.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.demo.site.entity.SiteConfig;
import com.example.demo.site.mapper.SiteConfigMapper;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

/**
 * <p>
 * 站点配置：导航顺序（nav_order）、站点名称与 Logo（site_name / site_name_en / site_logo）、
 * 首页轮播图（hero_images，按顺序用换行拼接）
 * </p>
 *
 * @author anxy
 * @since 2026-12-17
 */
@Service
public class SiteConfigService {

    public static final String NAV_ORDER = "nav_order";
    public static final String SITE_NAME = "site_name";
    public static final String SITE_NAME_EN = "site_name_en";
    public static final String SITE_LOGO = "site_logo";
    public static final String HERO_IMAGES = "hero_images";

    /** 默认站点标识，配置为空时回落到这里 */
    public static final String DEFAULT_NAME = "广药职附属医院";
    public static final String DEFAULT_NAME_EN = "GYZY AFFILIATED HOSPITAL";
    public static final String DEFAULT_LOGO = "images/logo.png";
    public static final List<String> DEFAULT_HEROES =
            List.of("images/hero.jpg", "images/hero2.jpg", "images/hero3.jpg");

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

    /** 站点标识：名称、英文名、Logo；任何一项没配置就回落到默认 */
    public Map<String, String> profile() {
        Map<String, String> map = new LinkedHashMap<>();
        map.put("name", get(SITE_NAME, DEFAULT_NAME).trim());
        map.put("nameEn", get(SITE_NAME_EN, DEFAULT_NAME_EN).trim());
        String logo = get(SITE_LOGO, DEFAULT_LOGO).trim();
        map.put("logo", logo.isEmpty() ? DEFAULT_LOGO : logo);
        return map;
    }

    public boolean saveProfile(String name, String nameEn, String logo) {
        put(SITE_NAME, name == null ? "" : name.trim());
        put(SITE_NAME_EN, nameEn == null ? "" : nameEn.trim());
        put(SITE_LOGO, logo == null ? "" : logo.trim());
        return true;
    }

    /** 首页轮播图；没有配置或是空配置时返回默认三张 */
    public List<String> getHeroes() {
        List<String> list = new ArrayList<>();
        String raw = get(HERO_IMAGES, "");
        if (!raw.trim().isEmpty()) {
            for (String item : raw.split("[\\r\\n,，]+")) {
                String url = item.trim();
                if (!url.isEmpty() && !list.contains(url)) {
                    list.add(url);
                }
            }
        }
        if (list.isEmpty()) {
            list.addAll(DEFAULT_HEROES);
        }
        return list;
    }

    public boolean saveHeroes(List<String> images) {
        if (images == null || images.isEmpty()) {
            return false;
        }
        List<String> clean = new ArrayList<>();
        for (String item : images) {
            String url = item == null ? "" : item.trim();
            if (!url.isEmpty() && !clean.contains(url)) {
                clean.add(url);
            }
        }
        if (clean.isEmpty()) {
            return false;
        }
        put(HERO_IMAGES, String.join("\n", clean));
        return true;
    }

    /** 恢复默认轮播：清空配置即可回落到默认三张 */
    public boolean resetHeroes() {
        put(HERO_IMAGES, "");
        return true;
    }
}
