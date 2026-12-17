package com.example.demo.site.controller;

import com.example.demo.admin.entity.AdminUser;
import com.example.demo.admin.service.IAdminUserService;
import com.example.demo.site.entity.Department;
import com.example.demo.site.service.DepartmentService;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpSession;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 科室导航接口：前台只读，后台增删改查与拖动排序。
 * 科室导航是固定栏目，栏目入口本身不可删除，这里管理的是科室条目。
 * </p>
 *
 * @author anxy
 * @since 2026-12-17
 */
@RestController
@RequestMapping("/department")
public class DepartmentController {

    private static final int MAX_NAME = 50;
    private static final int MAX_DESC = 300;
    private static final int MAX_TAGS = 200;
    private static final String SESSION_KEY = "ADMIN_USER";

    @Resource
    private DepartmentService departmentService;

    @Resource
    private IAdminUserService adminUserService;

    /**
     * 科室列表（前台渲染科室页 / 后台表格共用）
     */
    @GetMapping("/list")
    public List<Map<String, Object>> list() {
        List<Map<String, Object>> rows = new ArrayList<>();
        for (Department dept : departmentService.listAll()) {
            rows.add(toRow(dept));
        }
        return rows;
    }

    @PostMapping("/add")
    public Map<String, Object> add(@RequestBody Department dept, HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        if (!isLogin(session)) {
            return fail(result, "登录已失效，请重新登录");
        }
        String check = validate(dept);
        if (check != null) {
            return fail(result, check);
        }
        dept.setId(null);
        boolean ok = departmentService.add(dept);
        return result(ok, "科室已新增", "新增失败");
    }

    @PostMapping("/update")
    public Map<String, Object> update(@RequestBody Department dept, HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        if (!isLogin(session)) {
            return fail(result, "登录已失效，请重新登录");
        }
        if (dept.getId() == null) {
            return fail(result, "缺少科室 ID");
        }
        String check = validate(dept);
        if (check != null) {
            return fail(result, check);
        }
        boolean ok = departmentService.update(dept);
        return result(ok, "科室已更新", "更新失败");
    }

    @PostMapping("/delete")
    public Map<String, Object> delete(@RequestBody Map<String, Object> body, HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        if (!isLogin(session)) {
            return fail(result, "登录已失效，请重新登录");
        }
        Long id = parseLong(body.get("id"));
        if (id == null) {
            return fail(result, "缺少科室 ID");
        }
        boolean ok = departmentService.remove(id);
        return result(ok, "科室已删除", "删除失败");
    }

    @PostMapping("/deleteBatch")
    public Map<String, Object> deleteBatch(@RequestBody Map<String, Object> body, HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        if (!isLogin(session)) {
            return fail(result, "登录已失效，请重新登录");
        }
        List<Long> ids = new ArrayList<>();
        Object raw = body.get("ids");
        if (raw instanceof List<?> list) {
            for (Object item : list) {
                Long id = parseLong(item);
                if (id != null) {
                    ids.add(id);
                }
            }
        }
        if (ids.isEmpty()) {
            return fail(result, "请先选择要删除的科室");
        }
        int n = departmentService.removeBatch(ids);
        return result(n > 0, "已删除 " + n + " 个科室", "批量删除失败");
    }

    /**
     * 拖动排序：前端按新顺序传 ids
     */
    @PostMapping("/sort")
    public Map<String, Object> sort(@RequestBody Map<String, Object> body, HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        if (!isLogin(session)) {
            return fail(result, "登录已失效，请重新登录");
        }
        List<Long> ids = new ArrayList<>();
        Object raw = body.get("ids");
        if (raw instanceof List<?> list) {
            for (Object item : list) {
                Long id = parseLong(item);
                if (id != null) {
                    ids.add(id);
                }
            }
        }
        if (ids.isEmpty()) {
            return fail(result, "排序数据为空");
        }
        boolean ok = departmentService.sort(ids);
        return result(ok, "顺序已保存", "保存失败");
    }

    private String validate(Department dept) {
        String name = dept.getName() == null ? "" : dept.getName().trim();
        if (name.isEmpty()) {
            return "科室名称不能为空";
        }
        if (name.length() > MAX_NAME) {
            return "科室名称不能超过 " + MAX_NAME + " 字";
        }
        dept.setName(name);
        String desc = dept.getDescription() == null ? "" : dept.getDescription().trim();
        if (desc.length() > MAX_DESC) {
            return "科室简介不能超过 " + MAX_DESC + " 字";
        }
        dept.setDescription(desc);
        String tags = dept.getTags() == null ? "" : dept.getTags().trim();
        if (tags.length() > MAX_TAGS) {
            return "细分标签不能超过 " + MAX_TAGS + " 字";
        }
        dept.setTags(tags);
        if (dept.getSortOrder() == null) {
            dept.setSortOrder(0);
        }
        return null;
    }

    private Map<String, Object> toRow(Department dept) {
        Map<String, Object> row = new HashMap<>();
        row.put("id", dept.getId());
        row.put("name", dept.getName());
        row.put("description", dept.getDescription());
        row.put("tags", dept.getTags());
        row.put("tagList", DepartmentService.splitTags(dept.getTags()));
        row.put("sortOrder", dept.getSortOrder());
        return row;
    }

    private boolean isLogin(HttpSession session) {
        Object name = session.getAttribute(SESSION_KEY);
        if (name == null) {
            return false;
        }
        AdminUser user = adminUserService.lambdaQuery()
                .eq(AdminUser::getUsername, String.valueOf(name))
                .one();
        return user != null;
    }

    private static Long parseLong(Object value) {
        if (value == null) {
            return null;
        }
        try {
            return Long.valueOf(String.valueOf(value).trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Map<String, Object> result(boolean ok, String successMsg, String failMsg) {
        Map<String, Object> map = new HashMap<>();
        map.put("success", ok);
        map.put("msg", ok ? successMsg : failMsg);
        return map;
    }

    private Map<String, Object> fail(Map<String, Object> map, String msg) {
        map.put("success", false);
        map.put("msg", msg);
        return map;
    }
}
