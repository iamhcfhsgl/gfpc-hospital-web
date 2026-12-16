package com.example.demo.classlist.controller;

import com.example.demo.classlist.entity.ClassList;
import com.example.demo.classlist.service.IClassListService;

import jakarta.annotation.Resource;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/classList")
public class ClassListController {

    @Resource
    private IClassListService classListService;

    /**
     * 查询分类列表
     */
    @GetMapping("/listAll")
    public List<Map<String, Object>> listAll() {
        return classListService.listMaps();
    }

    /**
     * 新增分类
     */
    @PostMapping("/add")
    public Map<String, Object> add(@RequestBody ClassList classList) {
        classList.setId(null);
        boolean ok = classListService.save(classList);
        return result(ok, "新增成功", "新增失败");
    }

    /**
     * 修改分类
     */
    @PostMapping("/update")
    public Map<String, Object> update(@RequestBody ClassList classList) {
        boolean ok = classListService.updateById(classList);
        return result(ok, "修改成功", "修改失败");
    }

    /**
     * 删除分类
     */
    @PostMapping("/delete")
    public Map<String, Object> delete(@RequestBody ClassList classList) {
        boolean ok = classListService.removeById(classList.getId());
        return result(ok, "删除成功", "删除失败");
    }

    /**
     * 批量删除分类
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
            return result(false, "已删除", "请先选择要删除的栏目");
        }
        boolean ok = classListService.removeByIds(ids);
        Map<String, Object> map = result(ok, "已删除 " + ids.size() + " 个栏目", "批量删除失败");
        return map;
    }

    private Map<String, Object> result(boolean ok, String successMsg, String failMsg) {
        Map<String, Object> map = new HashMap<>();
        map.put("success", ok);
        map.put("msg", ok ? successMsg : failMsg);
        return map;
    }

}
