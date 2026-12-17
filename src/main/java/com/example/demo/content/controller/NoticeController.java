package com.example.demo.content.controller;

import com.example.demo.content.entity.Notice;
import com.example.demo.content.service.INoticeService;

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
 * 医院公告：前台只读，后台增删改查
 * </p>
 *
 * @author anxy
 * @since 2026-12-17
 */
@RestController
@RequestMapping("/notice")
public class NoticeController {

    @Resource
    private INoticeService noticeService;

    /**
     * 公告列表，按发布日期倒序
     */
    @GetMapping("/list")
    public List<Notice> list() {
        return noticeService.listByDate();
    }

    /**
     * 单条公告详情
     */
    @GetMapping("/get")
    public Map<String, Object> get(@RequestParam("id") Long id) {
        Map<String, Object> map = new HashMap<>();
        Notice notice = noticeService.getById(id);
        map.put("success", notice != null);
        if (notice == null) {
            map.put("msg", "公告不存在或已被删除");
        } else {
            map.put("data", notice);
        }
        return map;
    }

    /**
     * 新增公告
     */
    @PostMapping("/add")
    public Map<String, Object> add(@RequestBody Notice notice) {
        notice.setId(null);
        if (notice.getPublishDate() == null) {
            notice.setPublishDate(LocalDate.now());
        }
        boolean ok = noticeService.save(notice);
        return result(ok, "新增成功", "新增失败");
    }

    /**
     * 修改公告
     */
    @PostMapping("/update")
    public Map<String, Object> update(@RequestBody Notice notice) {
        boolean ok = noticeService.updateById(notice);
        return result(ok, "修改成功", "修改失败");
    }

    /**
     * 删除公告
     */
    @PostMapping("/delete")
    public Map<String, Object> delete(@RequestBody Notice notice) {
        boolean ok = noticeService.removeById(notice.getId());
        return result(ok, "删除成功", "删除失败");
    }

    /**
     * 批量删除公告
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
            return result(false, "", "请先选择要删除的公告");
        }
        boolean ok = noticeService.removeByIds(ids);
        return result(ok, "已删除 " + ids.size() + " 条公告", "批量删除失败");
    }

    private Map<String, Object> result(boolean ok, String successMsg, String failMsg) {
        Map<String, Object> map = new HashMap<>();
        map.put("success", ok);
        map.put("msg", ok ? successMsg : failMsg);
        return map;
    }
}
