package com.example.demo.admin.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo.admin.entity.AdminRole;
import com.example.demo.admin.entity.AdminUser;
import com.example.demo.admin.service.IAdminUserService;
import com.example.demo.admin.service.PermissionService;
import com.example.demo.admin.service.RoleService;
import com.example.demo.admin.support.AdminPerms;
import com.example.demo.admin.support.PasswordUtil;
import com.example.demo.captcha.CaptchaUtil;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpSession;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 后台账号与权限接口：超级管理员与普通管理员可以管理账号，
 * 其他用户只能维护自己的账号信息。
 *
 * @author anxy
 * @since 2026-12-16
 */
@RestController
@RequestMapping("/admin")
public class AdminController {

    private static final String SESSION_KEY = "ADMIN_USER";

    @Resource
    private IAdminUserService adminUserService;

    @Resource
    private PermissionService permissionService;

    @Resource
    private RoleService roleService;

    /**
     * 登录（需图形验证码）
     */
    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> body, HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        if (!CaptchaUtil.verify(session, body.get("code"))) {
            result.put("success", false);
            result.put("msg", "验证码错误或已过期，请重新输入");
            return result;
        }
        String username = body.get("username") == null ? "" : body.get("username").trim();
        String password = body.get("password") == null ? "" : body.get("password").trim();
        AdminUser user = findByUsername(username);
        if (user == null || !PasswordUtil.matches(password, user.getPassword())) {
            result.put("success", false);
            result.put("msg", "用户名或密码错误");
            return result;
        }
        // 历史明文密码：登录成功时顺便升级成摘要
        if (!PasswordUtil.isHashed(user.getPassword())) {
            user.setPassword(PasswordUtil.hash(password));
            adminUserService.updateById(user);
        }
        session.setAttribute(SESSION_KEY, user.getUsername());
        result.put("success", true);
        result.put("msg", "登录成功");
        result.put("username", user.getUsername());
        result.put("nickname", displayName(user));
        return result;
    }

    /**
     * 退出登录
     */
    @PostMapping("/logout")
    public Map<String, Object> logout(HttpSession session) {
        session.invalidate();
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("msg", "已退出登录");
        return result;
    }

    /**
     * 当前登录状态
     */
    @GetMapping("/current")
    public Map<String, Object> current(HttpSession session) {
        Object username = session.getAttribute(SESSION_KEY);
        AdminUser user = username == null ? null : findByUsername(String.valueOf(username));
        AdminRole role = roleService.roleOf(user);
        Map<String, Object> result = new HashMap<>();
        result.put("success", username != null && user != null);
        result.put("username", username == null ? "" : username);
        result.put("nickname", user == null ? "" : displayName(user));
        result.put("role", user == null ? "" : user.getRole());
        result.put("roleId", role == null ? null : role.getId());
        result.put("roleName", role == null ? "" : role.getRoleName());
        result.put("isSuper", permissionService.isSuper(user));
        result.put("canManage", permissionService.isManager(user));
        result.put("perms", new ArrayList<>(permissionService.effective(user)));
        result.put("permOptions", permissionService.options());
        return result;
    }

    /**
     * 读取某个账号所属角色的权限
     */
    @GetMapping("/permissions")
    public Map<String, Object> permissions(Long userId, HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        AdminUser me = permissionService.current(session);
        if (me == null) {
            return fail(result, "登录已失效，请重新登录");
        }
        if (!permissionService.isManager(me)) {
            return fail(result, "没有分配权限的资格");
        }
        AdminUser target = userId == null ? null : adminUserService.getById(userId);
        if (target == null) {
            return fail(result, "账号不存在");
        }
        if (!canTouch(me, target)) {
            return fail(result, "不能查看超级管理员账号");
        }
        AdminRole role = roleService.roleOf(target);
        result.put("success", true);
        result.put("userId", target.getId());
        result.put("username", target.getUsername());
        result.put("roleId", role == null ? null : role.getId());
        result.put("roleName", role == null ? "" : role.getRoleName());
        result.put("isSuper", permissionService.isSuper(target));
        result.put("data", new ArrayList<>(roleService.permsOf(role)));
        result.put("options", permissionService.options());
        return result;
    }

    /**
     * 保存某个账号所属角色的权限
     */
    @PostMapping("/permissions")
    @SuppressWarnings("unchecked")
    public Map<String, Object> savePermissions(@RequestBody Map<String, Object> body, HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        AdminUser me = permissionService.current(session);
        if (me == null) {
            return fail(result, "登录已失效，请重新登录");
        }
        if (!permissionService.isManager(me)) {
            return fail(result, "没有分配权限的资格");
        }
        Long userId = parseLong(body.get("userId") == null ? null : String.valueOf(body.get("userId")));
        AdminUser target = userId == null ? null : adminUserService.getById(userId);
        if (target == null) {
            return fail(result, "账号不存在");
        }
        if (!canTouch(me, target)) {
            return fail(result, "不能修改超级管理员账号");
        }
        AdminRole role = roleService.roleOf(target);
        if (role == null) {
            return fail(result, "账号还没有绑定角色");
        }
        if (roleService.isSuper(role)) {
            return fail(result, "超级管理员默认拥有全部权限，无需分配");
        }
        List<String> keys = new ArrayList<>();
        Object raw = body.get("keys");
        if (raw instanceof List<?> list) {
            for (Object item : list) {
                if (item != null) {
                    keys.add(String.valueOf(item).trim());
                }
            }
        }
        role.setPerms(AdminPerms.join(keys));
        roleService.save(role);
        result.put("success", true);
        result.put("msg", "权限已保存，角色下的账号下次刷新即可生效");
        return result;
    }

    /**
     * 修改登录账号与密码
     */
    @PostMapping("/updateAccount")
    public Map<String, Object> updateAccount(@RequestBody Map<String, String> body, HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        Object loginName = session.getAttribute(SESSION_KEY);
        if (loginName == null) {
            result.put("success", false);
            result.put("msg", "登录已失效，请重新登录");
            return result;
        }
        AdminUser user = findByUsername(String.valueOf(loginName));
        if (user == null) {
            result.put("success", false);
            result.put("msg", "账号不存在");
            return result;
        }
        String newUsername = trim(body.get("username"));
        String oldPassword = trim(body.get("oldPassword"));
        String newPassword = trim(body.get("newPassword"));
        if (!PasswordUtil.matches(oldPassword, user.getPassword())) {
            result.put("success", false);
            result.put("msg", "原密码不正确");
            return result;
        }
        if (newUsername.isEmpty()) {
            result.put("success", false);
            result.put("msg", "登录账号不能为空");
            return result;
        }
        if (!newUsername.equals(user.getUsername()) && findByUsername(newUsername) != null) {
            result.put("success", false);
            result.put("msg", "该账号已被使用");
            return result;
        }
        // 新密码留空表示只改昵称 / 账号，不动密码
        if (!newPassword.isEmpty() && PasswordUtil.matches(newPassword, user.getPassword())) {
            result.put("success", false);
            result.put("msg", "新密码不能与原密码相同");
            return result;
        }
        String beforeName = user.getUsername();
        String beforeNick = trim(user.getNickname());
        String beforePwd = user.getPassword();
        user.setUsername(newUsername);
        String nickname = nicknameOf(body.get("nickname"));
        if (body.containsKey("nickname")) {
            user.setNickname(nickname.isEmpty() ? null : nickname);
        }
        if (!newPassword.isEmpty()) {
            user.setPassword(PasswordUtil.hash(newPassword));
        }
        boolean changed = !newUsername.equals(beforeName)
                || !trim(user.getNickname()).equals(beforeNick)
                || !user.getPassword().equals(beforePwd);
        // 没有实际改动时 updateById 会返回 0 行，这种情况按成功处理
        boolean ok = !changed || adminUserService.updateById(user);
        if (ok) {
            session.setAttribute(SESSION_KEY, newUsername);
        }
        result.put("success", ok);
        result.put("msg", ok ? "账号信息已更新" : "更新失败");
        result.put("username", newUsername);
        result.put("nickname", displayName(user));
        return result;
    }

    /**
     * 后台账号列表（具备管理能力的角色可见，其他用户看不到超级管理员之外无权限的账号）
     */
    @GetMapping("/users")
    public Map<String, Object> users(HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        AdminUser me = permissionService.current(session);
        if (me == null) {
            return fail(result, "登录已失效，请重新登录");
        }
        if (!permissionService.isManager(me)) {
            return fail(result, "没有查看账号列表的权限");
        }
        boolean superMe = permissionService.isSuper(me);
        List<Map<String, Object>> list = new ArrayList<>();
        for (AdminUser user : adminUserService.list(new LambdaQueryWrapper<AdminUser>().orderByAsc(AdminUser::getId))) {
            AdminRole role = roleService.roleOf(user);
            boolean isSuperUser = roleService.isSuper(role);
            boolean isManagerUser = roleService.canManage(role);
            // 非超级管理员只看得到自己可以管理的普通用户账号
            if ((isSuperUser || isManagerUser) && !superMe) {
                continue;
            }
            Map<String, Object> item = new HashMap<>();
            item.put("id", user.getId());
            item.put("username", user.getUsername());
            item.put("nickname", trim(user.getNickname()));
            item.put("displayName", displayName(user));
            item.put("role", user.getRole());
            item.put("roleId", role == null ? null : role.getId());
            item.put("roleName", role == null ? "未分配角色" : role.getRoleName());
            item.put("isSuper", isSuperUser);
            item.put("canManage", permissionService.isManager(user));
            item.put("manageOverride", user.getManageOverride());
            item.put("current", me.getUsername().equals(user.getUsername()));
            item.put("perms", new ArrayList<>(roleService.permsOf(role)));
            list.add(item);
        }
        result.put("success", true);
        result.put("data", list);
        result.put("roles", roleOptions(superMe));
        return result;
    }

    /**
     * 新增后台账号
     */
    @PostMapping("/addUser")
    public Map<String, Object> addUser(@RequestBody Map<String, String> body, HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        AdminUser me = permissionService.current(session);
        if (me == null) {
            return fail(result, "登录已失效，请重新登录");
        }
        if (!permissionService.isManager(me)) {
            return fail(result, "没有新增账号的权限");
        }
        String username = trim(body.get("username"));
        String password = trim(body.get("password"));
        if (username.isEmpty() || password.isEmpty()) {
            return fail(result, "账号和密码不能为空");
        }
        if (findByUsername(username) != null) {
            return fail(result, "该账号已存在");
        }
        AdminRole role = pickRole(body.get("roleId"), me);
        if (role == null) {
            AdminRole raw = roleService.get(parseLong(body.get("roleId")));
            if (raw != null && roleService.isSuper(raw)) {
                return fail(result, "只有超级管理员可以创建超级管理员账号");
            }
            if (raw != null && roleService.canManage(raw)) {
                return fail(result, "只有超级管理员可以分配管理员角色");
            }
            return fail(result, "请选择账号角色");
        }
        AdminUser user = new AdminUser();
        user.setUsername(username);
        String nickname = nicknameOf(body.get("nickname"));
        user.setNickname(nickname.isEmpty() ? null : nickname);
        user.setPassword(PasswordUtil.hash(password));
        user.setRole(roleService.isSuper(role) ? "ADMIN" : "STAFF");
        user.setRoleId(role.getId());
        Integer manage = parseSwitch(body.get("manage"));
        if (permissionService.isSuper(me) && manage != null) {
            user.setManageOverride(manage);
        }
        boolean ok;
        try {
            ok = adminUserService.save(user);
        } catch (DuplicateKeyException e) {
            // 数据库唯一索引兜底：并发提交时也可能走到这里，统一提示为账号已存在
            return fail(result, "该账号已存在，请换一个用户名");
        }
        result.put("success", ok);
        result.put("msg", ok ? "账号已新增" : "新增失败");
        return result;
    }

    /**
     * 重置指定账号的密码
     */
    @PostMapping("/resetPassword")
    public Map<String, Object> resetPassword(@RequestBody Map<String, String> body, HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        AdminUser me = permissionService.current(session);
        if (me == null) {
            return fail(result, "登录已失效，请重新登录");
        }
        if (!permissionService.isManager(me)) {
            return fail(result, "没有重置密码的权限");
        }
        Long id = parseLong(body.get("id"));
        String password = trim(body.get("password"));
        if (id == null) {
            return fail(result, "账号参数不正确");
        }
        if (password.isEmpty()) {
            return fail(result, "新密码不能为空");
        }
        AdminUser user = adminUserService.getById(id);
        if (user == null) {
            return fail(result, "账号不存在");
        }
        if (!canTouch(me, user)) {
            return fail(result, "不能修改超级管理员账号");
        }
        if (PasswordUtil.matches(password, user.getPassword())) {
            return fail(result, "新密码不能与原密码相同");
        }
        user.setPassword(PasswordUtil.hash(password));
        boolean ok = adminUserService.updateById(user);
        result.put("success", ok);
        result.put("msg", ok ? "密码已重置" : "重置失败");
        return result;
    }

    /**
     * 删除后台账号
     */
    @PostMapping("/deleteUser")
    public Map<String, Object> deleteUser(@RequestBody Map<String, String> body, HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        AdminUser me = permissionService.current(session);
        if (me == null) {
            return fail(result, "登录已失效，请重新登录");
        }
        if (!permissionService.isManager(me)) {
            return fail(result, "没有删除账号的权限");
        }
        Long id = parseLong(body.get("id"));
        if (id == null) {
            return fail(result, "账号参数不正确");
        }
        AdminUser user = adminUserService.getById(id);
        if (user == null) {
            return fail(result, "账号不存在");
        }
        if (user.getUsername().equals(me.getUsername())) {
            return fail(result, "不能删除当前登录的账号");
        }
        if (!canTouch(me, user) || "ADMIN".equals(user.getRole())) {
            return fail(result, "超级管理员账号不可删除");
        }
        if (adminUserService.count() <= 1) {
            return fail(result, "至少要保留一个后台账号");
        }
        boolean ok = adminUserService.removeById(id);
        if (ok) {
            permissionService.removeByUser(id);
        }
        result.put("success", ok);
        result.put("msg", ok ? "账号已删除" : "删除失败");
        return result;
    }

    /**
     * 修改指定账号的登录名、密码与角色
     */
    @PostMapping("/updateUser")
    public Map<String, Object> updateUser(@RequestBody Map<String, String> body, HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        AdminUser me = permissionService.current(session);
        if (me == null) {
            return fail(result, "登录已失效，请重新登录");
        }
        if (!permissionService.isManager(me)) {
            return fail(result, "没有修改账号的权限");
        }
        Long id = parseLong(body.get("id"));
        if (id == null) {
            return fail(result, "账号参数不正确");
        }
        AdminUser user = adminUserService.getById(id);
        if (user == null) {
            return fail(result, "账号不存在");
        }
        if (!canTouch(me, user)) {
            return fail(result, "不能修改超级管理员账号");
        }
        String beforeName = user.getUsername();
        String beforeNick = trim(user.getNickname());
        String beforePwd = user.getPassword();
        Long beforeRole = user.getRoleId();
        Integer beforeManage = user.getManageOverride();
        String username = trim(body.get("username"));
        String password = trim(body.get("password"));
        if (username.isEmpty()) {
            return fail(result, "登录账号不能为空");
        }
        if (!username.equals(user.getUsername()) && findByUsername(username) != null) {
            return fail(result, "该账号已被使用");
        }
        if (!password.isEmpty() && PasswordUtil.matches(password, user.getPassword())) {
            return fail(result, "新密码不能与原密码相同");
        }
        if (body.get("roleId") != null && !trim(body.get("roleId")).isEmpty()) {
            AdminRole role = pickRole(body.get("roleId"), me);
            if (role == null) {
                AdminRole raw = roleService.get(parseLong(body.get("roleId")));
                if (raw != null && roleService.isSuper(raw)) {
                    return fail(result, "只有超级管理员可以分配超级管理员角色");
                }
                if (raw != null && roleService.canManage(raw)) {
                    return fail(result, "只有超级管理员可以任命管理员");
                }
                return fail(result, "账号角色不正确");
            }
            user.setRoleId(role.getId());
            user.setRole(roleService.isSuper(role) ? "ADMIN" : "STAFF");
        }
        // 逐账号的管理能力开关只由超级管理员设置
        if (body.containsKey("manage") && permissionService.isSuper(me)) {
            user.setManageOverride(parseSwitch(body.get("manage")));
        }
        user.setUsername(username);
        if (body.containsKey("nickname")) {
            String nickname = nicknameOf(body.get("nickname"));
            user.setNickname(nickname.isEmpty() ? null : nickname);
        }
        if (!password.isEmpty()) {
            user.setPassword(PasswordUtil.hash(password));
        }
        boolean changed = !username.equals(beforeName)
                || !trim(user.getNickname()).equals(beforeNick)
                || !user.getPassword().equals(beforePwd)
                || !java.util.Objects.equals(user.getRoleId(), beforeRole)
                || !java.util.Objects.equals(user.getManageOverride(), beforeManage);
        boolean ok;
        try {
            // 没有实际改动时 updateById 会返回 0 行，这种情况按成功处理
            ok = !changed || adminUserService.updateById(user);
        } catch (DuplicateKeyException e) {
            return fail(result, "该账号已被使用，请换一个用户名");
        }
        if (ok && username.equals(me.getUsername())) {
            session.setAttribute(SESSION_KEY, username);
        }
        result.put("success", ok);
        result.put("msg", ok ? "账号已更新" : "更新失败");
        result.put("username", username);
        return result;
    }

    /**
     * 批量删除后台账号（超级管理员账号与当前登录账号受保护）
     */
    @PostMapping("/deleteUsers")
    public Map<String, Object> deleteUsers(@RequestBody Map<String, Object> body, HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        AdminUser me = permissionService.current(session);
        if (me == null) {
            return fail(result, "登录已失效，请重新登录");
        }
        if (!permissionService.isManager(me)) {
            return fail(result, "没有删除账号的权限");
        }
        List<Long> ids = parseIds(body.get("ids"));
        if (ids.isEmpty()) {
            return fail(result, "请先选择要删除的账号");
        }
        int deleted = 0;
        int skipped = 0;
        for (Long id : ids) {
            AdminUser user = adminUserService.getById(id);
            if (user == null || "ADMIN".equals(user.getRole())
                    || user.getUsername().equals(me.getUsername()) || !canTouch(me, user)) {
                skipped++;
                continue;
            }
            if (adminUserService.removeById(id)) {
                permissionService.removeByUser(id);
                deleted++;
            }
        }
        result.put("success", deleted > 0);
        result.put("deleted", deleted);
        result.put("skipped", skipped);
        result.put("msg", deleted > 0
                ? "已删除 " + deleted + " 个账号" + (skipped > 0 ? "，跳过 " + skipped + " 个受保护账号" : "")
                : "没有可删除的账号（超级管理员与当前登录账号受保护）");
        return result;
    }

    /**
     * 后台统计数据（账号数仅具备管理能力的角色可见）
     */
    @GetMapping("/stats")
    public Map<String, Object> stats(HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        AdminUser me = permissionService.current(session);
        if (me == null) {
            return fail(result, "登录已失效，请重新登录");
        }
        result.put("success", true);
        result.put("role", me.getRole());
        if (permissionService.isManager(me)) {
            result.put("users", adminUserService.count());
        }
        return result;
    }

    /** 可分配的角色列表：只有超级管理员能看到并分配「管理员」与「超级管理员」角色 */
    private List<Map<String, Object>> roleOptions(boolean includeSuper) {
        List<Map<String, Object>> list = new ArrayList<>();
        for (AdminRole role : roleService.listAll()) {
            boolean isSuperRole = roleService.isSuper(role);
            boolean isManagerRole = roleService.canManage(role);
            if (!includeSuper && (isSuperRole || isManagerRole)) {
                continue;
            }
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", role.getId());
            item.put("name", role.getRoleName());
            item.put("code", role.getRoleCode());
            item.put("isSuper", isSuperRole);
            item.put("canManage", isManagerRole);
            item.put("builtin", role.getBuiltin());
            list.add(item);
        }
        return list;
    }

    private AdminRole pickRole(String rawRoleId, AdminUser me) {
        Long roleId = parseLong(rawRoleId);
        if (roleId == null) {
            return null;
        }
        AdminRole role = roleService.get(roleId);
        if (role == null) {
            return null;
        }
        // 任命管理员、分配管理类角色都属于超级管理员的权利
        if ((roleService.isSuper(role) || roleService.canManage(role)) && !permissionService.isSuper(me)) {
            return null;
        }
        return role;
    }

    /** 非超级管理员只能管理「普通用户及自定义角色」的账号 */
    private boolean canTouch(AdminUser me, AdminUser target) {
        if (target == null) {
            return false;
        }
        if (permissionService.isSuper(me)) {
            return true;
        }
        AdminRole role = roleService.roleOf(target);
        return !"ADMIN".equals(target.getRole())
                && !roleService.isSuper(role)
                && !roleService.canManage(role);
    }

    private List<Long> parseIds(Object raw) {
        List<Long> ids = new ArrayList<>();
        if (raw instanceof List<?> list) {
            for (Object item : list) {
                Long id = parseLong(item == null ? null : String.valueOf(item));
                if (id != null) {
                    ids.add(id);
                }
            }
        }
        return ids;
    }

    private AdminUser findByUsername(String username) {
        String name = trim(username);
        if (name.isEmpty()) {
            return null;
        }
        return adminUserService.getOne(new LambdaQueryWrapper<AdminUser>().eq(AdminUser::getUsername, name));
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }

    /** 昵称裁剪：去掉首尾空格并限制在 30 字以内（与数据库列宽一致） */
    private String nicknameOf(String raw) {
        String name = trim(raw);
        return name.length() > 30 ? name.substring(0, 30) : name;
    }

    /** 昵称为空时回落到登录账号，保证界面永远有可读的称呼 */
    private String displayName(AdminUser user) {
        if (user == null) {
            return "";
        }
        String nickname = trim(user.getNickname());
        return nickname.isEmpty() ? trim(user.getUsername()) : nickname;
    }

    private Long parseLong(String value) {
        try {
            return Long.valueOf(trim(value));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** 三态开关：1 允许 / 0 不允许 / null 跟随角色 */
    private Integer parseSwitch(Object raw) {
        String value = trim(raw == null ? null : String.valueOf(raw)).toLowerCase();
        if (value.isEmpty() || "null".equals(value)) {
            return null;
        }
        if ("1".equals(value) || "on".equals(value) || "true".equals(value) || "yes".equals(value)) {
            return 1;
        }
        return 0;
    }

    private Map<String, Object> fail(Map<String, Object> result, String msg) {
        result.put("success", false);
        result.put("msg", msg);
        return result;
    }

}
