package com.example.demo.captcha;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.imageio.ImageIO;
import java.io.IOException;

/**
 * <p>
 * 图形验证码接口：GET /captcha 返回 PNG，验证码存放在会话中
 * </p>
 *
 * @author anxy
 * @since 2026-12-16
 */
@RestController
public class CaptchaController {

    @GetMapping("/captcha")
    public void image(HttpSession session, HttpServletResponse response) throws IOException {
        String code = CaptchaUtil.randomCode();
        session.setAttribute(CaptchaUtil.SESSION_KEY, code);
        response.setContentType("image/png");
        response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate, max-age=0");
        response.setHeader("Pragma", "no-cache");
        ImageIO.write(CaptchaUtil.draw(code), "png", response.getOutputStream());
    }
}
