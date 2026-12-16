package com.example.demo.admin.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo.admin.entity.AdminUser;
import com.example.demo.admin.service.IAdminUserService;
import com.example.demo.captcha.CaptchaUtil;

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

@RestController
@RequestMapping("/admin")
public class AdminController {

    private static final String SESSION_KEY = "ADMIN_USER";

    @Resource
    private IAdminUserService adminUserService;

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
        if (user == null || !user.getPassword().equals(password)) {
            result.put("success", false);
            result.put("msg", "用户名或密码错误");
            return result;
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
        if (!user.getPassword().equals(oldPassword)) {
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
        user.setUsername(newUsername);
        user.setPassword(newPassword);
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
     * 后台账号列表
     */
    @GetMapping("/users")
    public Map<String, Object> users(HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        if (session.getAttribute(SESSION_KEY) == null) {
            return fail(result, "登录已失效，请重新登录");
        }
        String loginName = String.valueOf(session.getAttribute(SESSION_KEY));
        List<Map<String, Object>> list = new ArrayList<>();
        for (AdminUser user : adminUserService.list(new LambdaQueryWrapper<AdminUser>().orderByAsc(AdminUser::getId))) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", user.getId());
            item.put("username", user.getUsername());
            item.put("role", user.getRole());
            item.put("current", loginName.equals(user.getUsername()));
            list.add(item);
        }
        result.put("success", true);
        result.put("data", list);
        return result;
    }

    /**
     * 新增后台账号
     */
    @PostMapping("/addUser")
    public Map<String, Object> addUser(@RequestBody Map<String, String> body, HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        if (session.getAttribute(SESSION_KEY) == null) {
            return fail(result, "登录已失效，请重新登录");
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
        user.setPassword(password);
        user.setRole("ADMIN".equals(trim(body.get("role"))) ? "ADMIN" : "STAFF");
        boolean ok = adminUserService.save(user);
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
        if (session.getAttribute(SESSION_KEY) == null) {
            return fail(result, "登录已失效，请重新登录");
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
        user.setPassword(password);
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
        if (session.getAttribute(SESSION_KEY) == null) {
            return fail(result, "登录已失效，请重新登录");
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
        result.put("success", ok);
        result.put("msg", ok ? "账号已删除" : "删除失败");
        return result;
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
