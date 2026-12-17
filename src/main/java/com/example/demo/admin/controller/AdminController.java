package com.example.demo.admin.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo.admin.entity.AdminUser;
import com.example.demo.admin.service.IAdminUserService;
import com.example.demo.admin.service.PermissionService;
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
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin")
public class AdminController {

    private static final String SESSION_KEY = "ADMIN_USER";

    @Resource
    private IAdminUserService adminUserService;

    @Resource
    private PermissionService permissionService;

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
        Map<String, Object> result = new HashMap<>();
        result.put("success", username != null);
        result.put("username", username == null ? "" : username);
        result.put("role", user == null ? "" : user.getRole());
        result.put("isSuper", permissionService.isSuper(user));
        result.put("perms", new ArrayList<>(permissionService.effective(user)));
        result.put("permOptions", permissionService.options());
        return result;
    }

    /**
     * 读取某个普通管理员的权限（仅超级管理员）
     */
    @GetMapping("/permissions")
    public Map<String, Object> permissions(Long userId, HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        AdminUser me = permissionService.current(session);
        if (me == null) {
            return fail(result, "登录已失效，请重新登录");
        }
        if (!permissionService.isSuper(me)) {
            return fail(result, "仅超级管理员可分配权限");
        }
        AdminUser target = userId == null ? null : adminUserService.getById(userId);
        if (target == null) {
            return fail(result, "账号不存在");
        }
        result.put("success", true);
        result.put("userId", target.getId());
        result.put("username", target.getUsername());
        result.put("isSuper", permissionService.isSuper(target));
        result.put("data", new ArrayList<>(permissionService.keysOf(target.getId())));
        result.put("options", permissionService.options());
        return result;
    }

    /**
     * 保存某个普通管理员的权限（仅超级管理员）
     */
    @PostMapping("/permissions")
    @SuppressWarnings("unchecked")
    public Map<String, Object> savePermissions(@RequestBody Map<String, Object> body, HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        AdminUser me = permissionService.current(session);
        if (me == null) {
            return fail(result, "登录已失效，请重新登录");
        }
        if (!permissionService.isSuper(me)) {
            return fail(result, "仅超级管理员可分配权限");
        }
        Long userId = parseLong(body.get("userId") == null ? null : String.valueOf(body.get("userId")));
        AdminUser target = userId == null ? null : adminUserService.getById(userId);
        if (target == null) {
            return fail(result, "账号不存在");
        }
        if (permissionService.isSuper(target)) {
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
        permissionService.save(target.getId(), keys);
        result.put("success", true);
        result.put("msg", "权限已保存");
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
        if (newUsername.isEmpty() || newPassword.isEmpty()) {
            result.put("success", false);
            result.put("msg", "账号和密码不能为空");
            return result;
        }
        if (!newUsername.equals(user.getUsername()) && findByUsername(newUsername) != null) {
            result.put("success", false);
            result.put("msg", "该账号已被使用");
            return result;
        }
        if (PasswordUtil.matches(newPassword, user.getPassword())) {
            result.put("success", false);
            result.put("msg", "新密码不能与原密码相同");
            return result;
        }
        user.setUsername(newUsername);
        user.setPassword(PasswordUtil.hash(newPassword));
        boolean ok = adminUserService.updateById(user);
        if (ok) {
            session.setAttribute(SESSION_KEY, newUsername);
        }
        result.put("success", ok);
        result.put("msg", ok ? "账号密码已更新" : "更新失败");
        result.put("username", newUsername);
        return result;
    }

    /**
     * 后台账号列表（仅超级管理员）
     */
    @GetMapping("/users")
    public Map<String, Object> users(HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        String role = loginRole(session);
        if (role == null) {
            return fail(result, "登录已失效，请重新登录");
        }
        if (!"ADMIN".equals(role)) {
            return fail(result, "仅超级管理员可查看账号列表");
        }
        String loginName = String.valueOf(session.getAttribute(SESSION_KEY));
        List<Map<String, Object>> list = new ArrayList<>();
        for (AdminUser user : adminUserService.list(new LambdaQueryWrapper<AdminUser>().orderByAsc(AdminUser::getId))) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", user.getId());
            item.put("username", user.getUsername());
            item.put("role", user.getRole());
            item.put("current", loginName.equals(user.getUsername()));
            item.put("perms", new ArrayList<>(permissionService.keysOf(user.getId())));
            list.add(item);
        }
        result.put("success", true);
        result.put("data", list);
        return result;
    }

    /**
     * 新增后台账号（仅超级管理员）
     */
    @PostMapping("/addUser")
    public Map<String, Object> addUser(@RequestBody Map<String, String> body, HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        String role = loginRole(session);
        if (role == null) {
            return fail(result, "登录已失效，请重新登录");
        }
        if (!"ADMIN".equals(role)) {
            return fail(result, "仅超级管理员可新增账号");
        }
        String username = trim(body.get("username"));
        String password = trim(body.get("password"));
        if (username.isEmpty() || password.isEmpty()) {
            return fail(result, "账号和密码不能为空");
        }
        if (findByUsername(username) != null) {
            return fail(result, "该账号已存在");
        }
        AdminUser user = new AdminUser();
        user.setUsername(username);
        user.setPassword(PasswordUtil.hash(password));
        user.setRole("ADMIN".equals(trim(body.get("role"))) ? "ADMIN" : "STAFF");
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
     * 重置指定账号的密码（仅超级管理员）
     */
    @PostMapping("/resetPassword")
    public Map<String, Object> resetPassword(@RequestBody Map<String, String> body, HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        String role = loginRole(session);
        if (role == null) {
            return fail(result, "登录已失效，请重新登录");
        }
        if (!"ADMIN".equals(role)) {
            return fail(result, "仅超级管理员可重置他人密码");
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
     * 删除后台账号（仅超级管理员）
     */
    @PostMapping("/deleteUser")
    public Map<String, Object> deleteUser(@RequestBody Map<String, String> body, HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        String role = loginRole(session);
        if (role == null) {
            return fail(result, "登录已失效，请重新登录");
        }
        if (!"ADMIN".equals(role)) {
            return fail(result, "仅超级管理员可删除账号");
        }
        Long id = parseLong(body.get("id"));
        if (id == null) {
            return fail(result, "账号参数不正确");
        }
        AdminUser user = adminUserService.getById(id);
        if (user == null) {
            return fail(result, "账号不存在");
        }
        if (user.getUsername().equals(String.valueOf(session.getAttribute(SESSION_KEY)))) {
            return fail(result, "不能删除当前登录的账号");
        }
        if ("ADMIN".equals(user.getRole())) {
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
     * 修改指定账号的登录名与密码（仅超级管理员）
     */
    @PostMapping("/updateUser")
    public Map<String, Object> updateUser(@RequestBody Map<String, String> body, HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        String role = loginRole(session);
        if (role == null) {
            return fail(result, "登录已失效，请重新登录");
        }
        if (!"ADMIN".equals(role)) {
            return fail(result, "仅超级管理员可修改他人账号");
        }
        Long id = parseLong(body.get("id"));
        if (id == null) {
            return fail(result, "账号参数不正确");
        }
        AdminUser user = adminUserService.getById(id);
        if (user == null) {
            return fail(result, "账号不存在");
        }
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
        user.setUsername(username);
        if (!password.isEmpty()) {
            user.setPassword(PasswordUtil.hash(password));
        }
        boolean ok;
        try {
            ok = adminUserService.updateById(user);
        } catch (DuplicateKeyException e) {
            return fail(result, "该账号已被使用，请换一个用户名");
        }
        if (ok && username.equals(String.valueOf(session.getAttribute(SESSION_KEY)))) {
            session.setAttribute(SESSION_KEY, username);
        }
        result.put("success", ok);
        result.put("msg", ok ? "账号已更新" : "更新失败");
        result.put("username", username);
        return result;
    }

    /**
     * 批量删除后台账号（仅超级管理员，超级管理员账号与当前登录账号受保护）
     */
    @PostMapping("/deleteUsers")
    public Map<String, Object> deleteUsers(@RequestBody Map<String, Object> body, HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        String role = loginRole(session);
        if (role == null) {
            return fail(result, "登录已失效，请重新登录");
        }
        if (!"ADMIN".equals(role)) {
            return fail(result, "仅超级管理员可删除账号");
        }
        List<Long> ids = parseIds(body.get("ids"));
        if (ids.isEmpty()) {
            return fail(result, "请先选择要删除的账号");
        }
        String loginName = String.valueOf(session.getAttribute(SESSION_KEY));
        int deleted = 0;
        int skipped = 0;
        for (Long id : ids) {
            AdminUser user = adminUserService.getById(id);
            if (user == null || "ADMIN".equals(user.getRole()) || user.getUsername().equals(loginName)) {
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
     * 后台统计数据（用户数仅超级管理员可见）
     */
    @GetMapping("/stats")
    public Map<String, Object> stats(HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        String role = loginRole(session);
        if (role == null) {
            return fail(result, "登录已失效，请重新登录");
        }
        result.put("success", true);
        result.put("role", role);
        if ("ADMIN".equals(role)) {
            result.put("users", adminUserService.count());
        }
        return result;
    }

    private String loginRole(HttpSession session) {
        Object name = session.getAttribute(SESSION_KEY);
        if (name == null) {
            return null;
        }
        AdminUser user = findByUsername(String.valueOf(name));
        return user == null ? null : user.getRole();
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

    private Long parseLong(String value) {
        try {
            return Long.valueOf(trim(value));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Map<String, Object> fail(Map<String, Object> result, String msg) {
        result.put("success", false);
        result.put("msg", msg);
        return result;
    }

}
