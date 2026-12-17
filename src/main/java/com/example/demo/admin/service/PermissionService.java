package com.example.demo.admin.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo.admin.entity.AdminPermission;
import com.example.demo.admin.entity.AdminUser;
import com.example.demo.admin.mapper.AdminPermissionMapper;
import com.example.demo.admin.mapper.AdminUserMapper;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 后台权限读写：超级管理员默认拥有全部权限，普通管理员按 admin_permission 表分配。
 *
 * @author anxy
 * @since 2026-12-17
 */
@Component
public class PermissionService {

    public static final String SESSION_KEY = "ADMIN_USER";

    /** 可分配的内容管理权限，key 与后台菜单 data-page 一致 */
    public static final Map<String, String> OPTIONS = new LinkedHashMap<>();

    static {
        OPTIONS.put("fixedPage", "医院介绍 / 联系我们");
        OPTIONS.put("dept", "科室导航");
        OPTIONS.put("classList", "自定义栏目");
        OPTIONS.put("navOrder", "导航排序");
        OPTIONS.put("health", "健康资讯");
        OPTIONS.put("notice", "公告管理");
        OPTIONS.put("message", "留言管理");
    }

    @Resource
    private AdminUserMapper adminUserMapper;

    @Resource
    private AdminPermissionMapper adminPermissionMapper;

    public List<Map<String, String>> options() {
        List<Map<String, String>> list = new ArrayList<>();
        OPTIONS.forEach((key, label) -> {
            Map<String, String> item = new LinkedHashMap<>();
            item.put("key", key);
            item.put("label", label);
            list.add(item);
        });
        return list;
    }

    public AdminUser current(HttpSession session) {
        Object name = session == null ? null : session.getAttribute(SESSION_KEY);
        if (name == null) {
            return null;
        }
        return adminUserMapper.selectOne(new LambdaQueryWrapper<AdminUser>()
                .eq(AdminUser::getUsername, String.valueOf(name).trim()));
    }

    public boolean isSuper(AdminUser user) {
        return user != null && "ADMIN".equals(user.getRole());
    }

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
     * 实际生效的权限：超级管理员返回全部
     */
    public Set<String> effective(AdminUser user) {
        if (isSuper(user)) {
            return new LinkedHashSet<>(OPTIONS.keySet());
        }
        return keysOf(user == null ? null : user.getId());
    }

    public boolean can(AdminUser user, String key) {
        if (user == null) {
            return false;
        }
        return isSuper(user) || keysOf(user.getId()).contains(key);
    }

    /**
     * 覆盖式保存某个普通管理员的权限
     */
    public void save(Long userId, Collection<String> keys) {
        adminPermissionMapper.delete(new LambdaQueryWrapper<AdminPermission>()
                .eq(AdminPermission::getUserId, userId));
        if (keys == null) {
            return;
        }
        Set<String> unique = new LinkedHashSet<>(keys);
        for (String key : unique) {
            if (!OPTIONS.containsKey(key)) {
                continue;
            }
            AdminPermission row = new AdminPermission();
            row.setUserId(userId);
            row.setPermKey(key);
            adminPermissionMapper.insert(row);
        }
    }

    public void removeByUser(Long userId) {
        if (userId != null) {
            adminPermissionMapper.delete(new LambdaQueryWrapper<AdminPermission>()
                    .eq(AdminPermission::getUserId, userId));
        }
    }
}
