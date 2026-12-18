package com.example.demo.admin.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo.admin.entity.AdminRole;
import com.example.demo.admin.entity.AdminUser;
import com.example.demo.admin.mapper.AdminRoleMapper;
import com.example.demo.admin.support.AdminPerms;

import jakarta.annotation.Resource;

import org.springframework.stereotype.Service;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * 后台角色服务：超级管理员、普通管理员、其他用户与自定义角色。
 * 权限分两层——内容模块（perms 勾选）与账号/角色管理（can_manage）。
 *
 * @author anxy
 * @since 2026-12-18
 */
@Service
public class RoleService {

    public static final String CODE_SUPER = "ADMIN";
    public static final String CODE_EDITOR = "EDITOR";
    public static final String CODE_STAFF = "STAFF";

    @Resource
    private AdminRoleMapper adminRoleMapper;

    public List<AdminRole> listAll() {
        return adminRoleMapper.selectList(new LambdaQueryWrapper<AdminRole>()
                .orderByAsc(AdminRole::getSortNo)
                .orderByAsc(AdminRole::getId));
    }

    public AdminRole get(Long id) {
        return id == null ? null : adminRoleMapper.selectById(id);
    }

    public AdminRole byCode(String code) {
        if (code == null || code.trim().isEmpty()) {
            return null;
        }
        return adminRoleMapper.selectOne(new LambdaQueryWrapper<AdminRole>()
                .eq(AdminRole::getRoleCode, code.trim()).last("limit 1"));
    }

    /** 账号实际挂载的角色；历史数据没有 role_id 时按 role 字段兜底 */
    public AdminRole roleOf(AdminUser user) {
        if (user == null) {
            return null;
        }
        AdminRole role = get(user.getRoleId());
        if (role != null) {
            return role;
        }
        if (CODE_SUPER.equals(user.getRole())) {
            return byCode(CODE_SUPER);
        }
        return byCode(CODE_STAFF);
    }

    public boolean isSuper(AdminRole role) {
        return role != null && CODE_SUPER.equals(role.getRoleCode());
    }

    public boolean canManage(AdminRole role) {
        return isSuper(role) || (role != null && role.getCanManage() != null && role.getCanManage() == 1);
    }

    public Set<String> permsOf(AdminRole role) {
        if (role == null) {
            return new LinkedHashSet<>();
        }
        return AdminPerms.parse(role.getPerms());
    }

    public boolean save(AdminRole role) {
        if (role.getId() == null) {
            role.setSortNo(nextSortNo());
            return adminRoleMapper.insert(role) > 0;
        }
        return adminRoleMapper.updateById(role) > 0;
    }

    public boolean remove(Long id) {
        return adminRoleMapper.deleteById(id) > 0;
    }

    private int nextSortNo() {
        int max = 10;
        for (AdminRole role : listAll()) {
            if (role.getSortNo() != null && role.getSortNo() > max) {
                max = role.getSortNo();
            }
        }
        return max + 1;
    }
}
