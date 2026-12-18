package com.example.demo.admin.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo.admin.entity.AdminPermission;
import com.example.demo.admin.entity.AdminRole;
import com.example.demo.admin.entity.AdminUser;
import com.example.demo.admin.mapper.AdminPermissionMapper;
import com.example.demo.admin.mapper.AdminUserMapper;
import com.example.demo.admin.support.AdminPerms;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 后台权限判定：权限挂在角色上，超级管理员与普通管理员都具备管理能力，
 * 其他用户只拥有角色勾选的内容模块。
 *
 * @author anxy
 * @since 2026-12-17
 */
@Component
public class PermissionService {

    public static final String SESSION_KEY = "ADMIN_USER";

    /** 可分配的内容管理权限，key 与后台菜单 data-page 一致 */
    public static final Map<String, String> OPTIONS = AdminPerms.OPTIONS;

    @Resource
    private AdminUserMapper adminUserMapper;

    @Resource
    private AdminPermissionMapper adminPermissionMapper;

    @Resource
    private RoleService roleService;

    public List<Map<String, String>> options() {
        return AdminPerms.optionList();
    }

    public AdminUser current(HttpSession session) {
        Object name = session == null ? null : session.getAttribute(SESSION_KEY);
        if (name == null) {
            return null;
        }
        return adminUserMapper.selectOne(new LambdaQueryWrapper<AdminUser>()
                .eq(AdminUser::getUsername, String.valueOf(name).trim()));
    }

    public AdminRole roleOf(AdminUser user) {
        return roleService.roleOf(user);
    }

    public boolean isSuper(AdminUser user) {
        return roleService.isSuper(roleService.roleOf(user));
    }

    /** 是否具备账号与角色管理能力：超级管理员恒为真，其他账号看逐账号开关，未设置时跟随角色 */
    public boolean isManager(AdminUser user) {
        if (user == null) {
            return false;
        }
        AdminRole role = roleService.roleOf(user);
        if (roleService.isSuper(role)) {
            return true;
        }
        Integer override = user.getManageOverride();
        if (override != null) {
            return override == 1;
        }
        return roleService.canManage(role);
    }

    /**
     * 历史遗留的按人分配的权限（admin_permission），仅用于迁移期兜底
     */
    public Set<String> keysOf(Long userId) {
        Set<String> keys = new LinkedHashSet<>();
        if (userId == null) {
            return keys;
        }
        List<AdminPermission> rows = adminPermissionMapper.selectList(
                new LambdaQueryWrapper<AdminPermission>().eq(AdminPermission::getUserId, userId));
        for (AdminPermission row : rows) {
            if (OPTIONS.containsKey(row.getPermKey())) {
                keys.add(row.getPermKey());
            }
        }
        return keys;
    }

    /**
     * 实际生效的内容模块权限
     */
    public Set<String> effective(AdminUser user) {
        if (user == null) {
            return new LinkedHashSet<>();
        }
        AdminRole role = roleService.roleOf(user);
        Set<String> keys = roleService.permsOf(role);
        if (keys.isEmpty()) {
            keys = keysOf(user.getId());
        }
        return keys;
    }

    public boolean can(AdminUser user, String key) {
        if (user == null) {
            return false;
        }
        if (AdminPerms.USER.equals(key) || AdminPerms.ROLE.equals(key)) {
            return isManager(user);
        }
        if (isSuper(user)) {
            return true;
        }
        return effective(user).contains(key);
    }

    /**
     * 覆盖式保存某个普通管理员的权限（兼容旧接口，写入其角色）
     */
    public void save(Long userId, Collection<String> keys) {
        if (userId == null) {
            return;
        }
        AdminUser user = adminUserMapper.selectById(userId);
        AdminRole role = roleService.roleOf(user);
        if (role == null || roleService.isSuper(role)) {
            return;
        }
        role.setPerms(AdminPerms.join(keys));
        roleService.save(role);
    }

    public void removeByUser(Long userId) {
        if (userId != null) {
            adminPermissionMapper.delete(new LambdaQueryWrapper<AdminPermission>()
                    .eq(AdminPermission::getUserId, userId));
        }
    }
}
