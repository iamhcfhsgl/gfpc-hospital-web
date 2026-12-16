package com.example.demo.captcha;

import jakarta.servlet.http.HttpSession;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.security.SecureRandom;

/**
 * <p>
 * 本地图形验证码：四位字符、噪点噪线干扰，校验一次即失效
 * </p>
 *
 * @author anxy
 * @since 2026-12-16
 */
public final class CaptchaUtil {

    public static final String SESSION_KEY = "CAPTCHA_CODE";

    private static final char[] POOL = "23456789ABCDEFGHJKLMNPQRSTUVWXY".toCharArray();
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int WIDTH = 120;
    private static final int HEIGHT = 40;
    private static final int LENGTH = 4;

    private CaptchaUtil() {
    }

    public static String randomCode() {
        StringBuilder sb = new StringBuilder(LENGTH);
        for (int i = 0; i < LENGTH; i++) {
            sb.append(POOL[RANDOM.nextInt(POOL.length)]);
        }
        return sb.toString();
    }

    public static BufferedImage draw(String code) {
        BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setPaint(new GradientPaint(0, 0, new Color(240, 247, 255), WIDTH, HEIGHT, new Color(213, 231, 250)));
        g.fillRect(0, 0, WIDTH, HEIGHT);

        g.setStroke(new BasicStroke(1.2f));
        for (int i = 0; i < 6; i++) {
            g.setColor(new Color(150 + RANDOM.nextInt(80), 170 + RANDOM.nextInt(70), 200 + RANDOM.nextInt(55)));
            g.drawLine(RANDOM.nextInt(WIDTH), RANDOM.nextInt(HEIGHT), RANDOM.nextInt(WIDTH), RANDOM.nextInt(HEIGHT));
        }
        for (int i = 0; i < 40; i++) {
            g.setColor(new Color(120 + RANDOM.nextInt(110), 150 + RANDOM.nextInt(80), 180 + RANDOM.nextInt(70)));
            g.fillOval(RANDOM.nextInt(WIDTH), RANDOM.nextInt(HEIGHT), 2, 2);
        }

        int step = WIDTH / (code.length() + 1);
        for (int i = 0; i < code.length(); i++) {
            g.setColor(new Color(20 + RANDOM.nextInt(60), 70 + RANDOM.nextInt(70), 140 + RANDOM.nextInt(70)));
            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 26 + RANDOM.nextInt(4)));
            double angle = (RANDOM.nextInt(50) - 25) * Math.PI / 180;
            int x = step * (i + 1) - 10;
            int y = 29 + RANDOM.nextInt(6);
            g.rotate(angle, x, y);
            g.drawString(String.valueOf(code.charAt(i)), x, y);
            g.rotate(-angle, x, y);
        }
        g.dispose();
        return image;
    }

    public static boolean verify(HttpSession session, String input) {
        Object saved = session.getAttribute(SESSION_KEY);
        session.removeAttribute(SESSION_KEY);
        if (saved == null || input == null) {
            return false;
        }
        return saved.toString().equalsIgnoreCase(input.trim());
    }
}
