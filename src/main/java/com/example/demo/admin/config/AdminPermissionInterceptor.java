package com.example.demo.admin.config;

import com.example.demo.admin.entity.AdminUser;
import com.example.demo.admin.service.PermissionService;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 内容管理写接口的权限校验：普通管理员只能操作被勾选的模块，超级管理员不受限。
 *
 * @author anxy
 * @since 2026-12-17
 */
@Component
public class AdminPermissionInterceptor implements HandlerInterceptor {

    /** 请求路径 -> 权限标识（只拦截写操作，读接口前后台共用，不做限制） */
    private static final Map<String, String> RULES = new LinkedHashMap<>();

    static {
        RULES.put("/classList/add", "classList");
        RULES.put("/classList/update", "classList");
        RULES.put("/classList/delete", "classList");
        RULES.put("/classList/deleteBatch", "classList");

        RULES.put("/department/add", "dept");
        RULES.put("/department/update", "dept");
        RULES.put("/department/delete", "dept");
        RULES.put("/department/deleteBatch", "dept");
        RULES.put("/department/sort", "dept");

        RULES.put("/health/add", "health");
        RULES.put("/health/update", "health");
        RULES.put("/health/delete", "health");
        RULES.put("/health/deleteBatch", "health");

        RULES.put("/notice/add", "notice");
        RULES.put("/notice/update", "notice");
        RULES.put("/notice/delete", "notice");
        RULES.put("/notice/deleteBatch", "notice");

        RULES.put("/message/update", "message");
        RULES.put("/message/delete", "message");
        RULES.put("/message/deleteBatch", "message");

        RULES.put("/reply/adminAdd", "message");
        RULES.put("/reply/update", "message");
        RULES.put("/reply/delete", "message");
        RULES.put("/reply/deleteBatch", "message");

        RULES.put("/site/pageSave", "fixedPage");
        RULES.put("/site/profileSave", "fixedPage");
        RULES.put("/site/heroSave", "fixedPage");
        RULES.put("/site/upload", "fixedPage");
        RULES.put("/site/navSave", "navOrder");
    }

    @Resource
    private PermissionService permissionService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        String method = request.getMethod();
        if (HttpMethod.GET.matches(method) || HttpMethod.HEAD.matches(method)) {
            return true;
        }
        String path = request.getRequestURI().substring(request.getContextPath().length());
        String permKey = RULES.get(path);
        if (permKey == null) {
            return true;
        }
        AdminUser user = permissionService.current(request.getSession(false));
        if (user == null) {
            return deny(response, "登录已失效，请重新登录");
        }
        if (permissionService.can(user, permKey)) {
            return true;
        }
        return deny(response, "没有该模块的操作权限，请联系超级管理员分配");
    }

    private boolean deny(HttpServletResponse response, String msg) throws Exception {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"success\":false,\"msg\":\"" + msg + "\"}");
        return false;
    }
}
