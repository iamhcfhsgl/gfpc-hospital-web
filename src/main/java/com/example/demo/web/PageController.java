package com.example.demo.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * <p>
 * 页面入口：后台对外统一走 /admin，避免暴露 static 下的长路径
 * </p>
 *
 * @author anxy
 * @since 2026-12-16
 */
@Controller
public class PageController {

    @GetMapping("/admin")
    public String adminEntry() {
        return "redirect:admin/";
    }

    @GetMapping("/admin/")
    public String adminPage() {
        return "forward:/admin/index.html";
    }
}
