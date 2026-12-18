package com.example.demo.admin.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo.admin.entity.AdminRole;
import com.example.demo.admin.entity.AdminUser;
import com.example.demo.admin.service.IAdminUserService;
import com.example.demo.admin.service.PermissionService;
import com.example.demo.admin.service.RoleService;
import com.example.demo.admin.support.AdminPerms;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpSession;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 角色管理：超级管理员与普通管理员都可以维护角色名称与内容模块权限。
 * 超级管理员角色固定，内置角色不可删除。
 *
 * @author anxy
 * @since 2026-12-18
 */
@RestController
@RequestMapping("/admin/roles")
public class RoleController {

    private static final int MAX_NAME = 30;

    @Resource
    private RoleService roleService;

    @Resource
    private PermissionService permissionService;

    @Resource
    private IAdminUserService adminUserService;

    /**
     * 角色列表（含每个角色的账号数）
     */
    @GetMapping
    public Map<String, Object> list(HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        AdminUser me = permissionService.current(session);
        if (me == null) {
            return fail(result, "登录已失效，请重新登录");
        }
        if (!permissionService.isManager(me)) {
            return fail(result, "没有角色管理的权限");
        }
        List<Map<String, Object>> rows = new ArrayList<>();
        for (AdminRole role : roleService.listAll()) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", role.getId());
            row.put("name", role.getRoleName());
            row.put("code", role.getRoleCode());
            row.put("perms", new ArrayList<>(roleService.permsOf(role)));
            row.put("permsLabel", permsLabel(role));
            row.put("canManage", roleService.canManage(role));
            row.put("builtin", role.getBuiltin() != null && role.getBuiltin() == 1);
            row.put("isSuper", roleService.isSuper(role));
            row.put("userCount", adminUserService.count(new LambdaQueryWrapper<AdminUser>()
                    .eq(AdminUser::getRoleId, role.getId())));
            rows.add(row);
        }
        result.put("success", true);
        result.put("data", rows);
        result.put("permOptions", permissionService.options());
        return result;
    }

    /**
     * 新增或修改角色：内置角色只允许改名，权限随勾选保存
     */
    @PostMapping("/save")
    public Map<String, Object> save(@RequestBody Map<String, Object> body, HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        AdminUser me = permissionService.current(session);
        if (me == null) {
            return fail(result, "登录已失效，请重新登录");
        }
        if (!permissionService.isManager(me)) {
            return fail(result, "没有角色管理的权限");
        }
        String name = str(body.get("name")).trim();
        if (name.isEmpty() || name.length() > MAX_NAME) {
            return fail(result, "角色名称长度需在 1-" + MAX_NAME + " 个字之间");
        }
        Long id = parseLong(body.get("id"));
        List<String> keys = new ArrayList<>();
        Object raw = body.get("perms");
        if (raw instanceof List<?> list) {
            for (Object item : list) {
                if (item != null) {
                    keys.add(String.valueOf(item).trim());
                }
            }
        }
        AdminRole role;
        if (id == null) {
            role = new AdminRole();
            role.setRoleCode("R" + System.currentTimeMillis());
            role.setCanManage(0);
            role.setBuiltin(0);
            role.setRoleName(name);
            role.setPerms(AdminPerms.join(keys));
        } else {
            role = roleService.get(id);
            if (role == null) {
                return fail(result, "角色不存在");
            }
            if (roleService.isSuper(role)) {
                return fail(result, "超级管理员角色固定拥有全部权限，不可修改");
            }
            // 管理类角色（管理员）的权限与名称只由超级管理员维护
            if (roleService.canManage(role) && !permissionService.isSuper(me)) {
                return fail(result, "管理员角色由超级管理员维护");
            }
            if (nameExists(name, role.getId())) {
                return fail(result, "已经有同名角色了");
            }
            role.setRoleName(name);
            // 普通管理员角色固定拥有全部内容模块，只允许改名
            if (!RoleService.CODE_EDITOR.equals(role.getRoleCode())) {
                role.setPerms(AdminPerms.join(keys));
            }
        }
        if (nameExists(name, role.getId())) {
            return fail(result, "已经有同名角色了");
        }
        boolean ok = roleService.save(role);
        return done(result, ok, ok ? "角色已保存" : "保存失败");
    }

    /**
     * 删除自定义角色（内置角色与仍有账号的角色不可删除）
     */
    @PostMapping("/delete")
    public Map<String, Object> delete(@RequestBody Map<String, String> body, HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        AdminUser me = permissionService.current(session);
        if (me == null) {
            return fail(result, "登录已失效，请重新登录");
        }
        if (!permissionService.isManager(me)) {
            return fail(result, "没有角色管理的权限");
        }
        Long id = parseLong(body.get("id"));
        AdminRole role = roleService.get(id);
        if (role == null) {
            return fail(result, "角色不存在");
        }
        if (roleService.isSuper(role) || (role.getBuiltin() != null && role.getBuiltin() == 1)) {
            return fail(result, "内置角色不可删除，可改名或调整权限");
        }
        if (roleService.canManage(role) && !permissionService.isSuper(me)) {
            return fail(result, "管理员角色由超级管理员维护");
        }
        long used = adminUserService.count(new LambdaQueryWrapper<AdminUser>().eq(AdminUser::getRoleId, id));
        if (used > 0) {
            return fail(result, "该角色下还有 " + used + " 个账号，请先调整这些账号的角色");
        }
        boolean ok = roleService.remove(id);
        return done(result, ok, ok ? "角色已删除" : "删除失败");
    }

    private boolean nameExists(String name, Long excludeId) {
        for (AdminRole role : roleService.listAll()) {
            if (excludeId != null && excludeId.equals(role.getId())) {
                continue;
            }
            if (name.equals(role.getRoleName())) {
                return true;
            }
        }
        return false;
    }

    private String permsLabel(AdminRole role) {
        if (roleService.isSuper(role)) {
            return "全部功能";
        }
        if (RoleService.CODE_EDITOR.equals(role.getRoleCode())) {
            return "全部内容模块 + 账号/角色管理";
        }
        List<String> labels = new ArrayList<>();
        for (String key : roleService.permsOf(role)) {
            labels.add(AdminPerms.OPTIONS.getOrDefault(key, key));
        }
        if (labels.isEmpty()) {
            return "仅查看数据概览";
        }
        return String.join("、", labels);
    }

    private String str(Object value) {
        return value == null ? "" : String.valueOf(value);
    }

    private Long parseLong(Object value) {
        try {
            String raw = str(value).trim();
            return raw.isEmpty() ? null : Long.valueOf(raw);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Map<String, Object> done(Map<String, Object> result, boolean ok, String msg) {
        result.put("success", ok);
        result.put("msg", msg);
        return result;
    }

    private Map<String, Object> fail(Map<String, Object> result, String msg) {
        result.put("success", false);
        result.put("msg", msg);
        return result;
    }
}
