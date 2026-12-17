package com.example.demo.content.controller;

import com.example.demo.content.entity.HealthArticle;
import com.example.demo.content.service.IHealthArticleService;

import jakarta.annotation.Resource;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 健康资讯：前台只读，后台增删改查
 * </p>
 *
 * @author anxy
 * @since 2026-12-17
 */
@RestController
@RequestMapping("/health")
public class HealthController {

    @Resource
    private IHealthArticleService healthService;

    /**
     * 资讯列表，按发布日期倒序
     */
    @GetMapping("/list")
    public List<HealthArticle> list() {
        return healthService.listByDate();
    }

    /**
     * 单篇资讯详情
     */
    @GetMapping("/get")
    public Map<String, Object> get(@RequestParam("id") Long id) {
        Map<String, Object> map = new HashMap<>();
        HealthArticle article = healthService.getById(id);
        map.put("success", article != null);
        if (article == null) {
            map.put("msg", "资讯不存在或已被删除");
        } else {
            map.put("data", article);
        }
        return map;
    }

    /**
     * 新增资讯
     */
    @PostMapping("/add")
    public Map<String, Object> add(@RequestBody HealthArticle article) {
        article.setId(null);
        if (article.getPublishDate() == null) {
            article.setPublishDate(LocalDate.now());
        }
        boolean ok = healthService.save(article);
        return result(ok, "新增成功", "新增失败");
    }

    /**
     * 修改资讯
     */
    @PostMapping("/update")
    public Map<String, Object> update(@RequestBody HealthArticle article) {
        boolean ok = healthService.updateById(article);
        return result(ok, "修改成功", "修改失败");
    }

    /**
     * 删除资讯
     */
    @PostMapping("/delete")
    public Map<String, Object> delete(@RequestBody HealthArticle article) {
        boolean ok = healthService.removeById(article.getId());
        return result(ok, "删除成功", "删除失败");
    }

    /**
     * 批量删除资讯
     */
    @PostMapping("/deleteBatch")
    public Map<String, Object> deleteBatch(@RequestBody Map<String, Object> body) {
        List<Long> ids = new ArrayList<>();
        Object raw = body.get("ids");
        if (raw instanceof List<?> list) {
            for (Object item : list) {
                try {
                    ids.add(Long.valueOf(String.valueOf(item)));
                } catch (NumberFormatException ignored) {
                }
            }
        }
        if (ids.isEmpty()) {
            return result(false, "", "请先选择要删除的资讯");
        }
        boolean ok = healthService.removeByIds(ids);
        return result(ok, "已删除 " + ids.size() + " 篇资讯", "批量删除失败");
    }

    private Map<String, Object> result(boolean ok, String successMsg, String failMsg) {
        Map<String, Object> map = new HashMap<>();
        map.put("success", ok);
        map.put("msg", ok ? successMsg : failMsg);
        return map;
    }
}
