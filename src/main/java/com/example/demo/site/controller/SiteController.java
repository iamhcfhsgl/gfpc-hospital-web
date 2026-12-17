package com.example.demo.site.controller;

import com.example.demo.admin.entity.AdminUser;
import com.example.demo.admin.service.IAdminUserService;
import com.example.demo.site.entity.SitePage;
import com.example.demo.site.service.SiteConfigService;
import com.example.demo.site.service.SitePageService;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpSession;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 固定页面（医院介绍 / 联系我们）与前台导航顺序配置。
 * 这两个栏目的入口写在代码里，后台只能改正文，不能新增或删除。
 * </p>
 *
 * @author anxy
 * @since 2026-12-17
 */
@RestController
@RequestMapping("/site")
public class SiteController {

    private static final int MAX_CONTENT = 20000;
    private static final String SESSION_KEY = "ADMIN_USER";

    @Resource
    private SitePageService sitePageService;

    @Resource
    private SiteConfigService siteConfigService;

    @Resource
    private IAdminUserService adminUserService;

    /**
     * 前台读取固定页面正文
     */
    @GetMapping("/page")
    public Map<String, Object> page(@RequestParam("code") String code) {
        Map<String, Object> result = new HashMap<>();
        SitePage page = sitePageService.getByCode(code);
        if (page == null) {
            result.put("success", false);
            result.put("msg", "页面不存在");
            return result;
        }
        result.put("success", true);
        result.put("data", toRow(page));
        return result;
    }

    /**
     * 后台：固定页面列表
     */
    @GetMapping("/pageList")
    public Map<String, Object> pageList(HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        if (!isLogin(session)) {
            return fail(result, "登录已失效，请重新登录");
        }
        List<Map<String, Object>> rows = new ArrayList<>();
        for (SitePage page : sitePageService.listAll()) {
            rows.add(toRow(page));
        }
        result.put("success", true);
        result.put("data", rows);
        return result;
    }

    /**
     * 后台：保存固定页面正文
     */
    @PostMapping("/pageSave")
    public Map<String, Object> pageSave(@RequestBody Map<String, Object> body, HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        if (!isLogin(session)) {
            return fail(result, "登录已失效，请重新登录");
        }
        String code = str(body.get("code")).trim();
        String content = str(body.get("content"));
        if (code.isEmpty()) {
            return fail(result, "缺少页面标识");
        }
        if (content.length() > MAX_CONTENT) {
            return fail(result, "正文不能超过 " + MAX_CONTENT + " 字");
        }
        boolean ok = sitePageService.saveContent(code, str(body.get("title")), content);
        return result(ok, "已保存", "保存失败");
    }

    /**
     * 前台：导航顺序（未配置时返回空数组，前台按默认顺序渲染）
     */
    @GetMapping("/navOrder")
    public List<String> navOrder() {
        return siteConfigService.getNavOrder();
    }

    /**
     * 后台：保存导航顺序
     */
    @PostMapping("/navSave")
    public Map<String, Object> navSave(@RequestBody Map<String, Object> body, HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        if (!isLogin(session)) {
            return fail(result, "登录已失效，请重新登录");
        }
        List<String> order = new ArrayList<>();
        Object raw = body.get("order");
        if (raw instanceof List<?> list) {
            for (Object item : list) {
                String key = str(item).trim();
                if (!key.isEmpty() && !order.contains(key)) {
                    order.add(key);
                }
            }
        }
        if (order.isEmpty()) {
            return fail(result, "导航顺序不能为空");
        }
        boolean ok = siteConfigService.saveNavOrder(order);
        return result(ok, "排序已保存", "保存失败");
    }

    private Map<String, Object> toRow(SitePage page) {
        Map<String, Object> row = new HashMap<>();
        row.put("id", page.getId());
        row.put("code", page.getCode());
        row.put("title", page.getTitle());
        row.put("content", page.getContent());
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

    private static String str(Object value) {
        return value == null ? "" : String.valueOf(value);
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
