package com.example.demo.message.controller;

import com.example.demo.captcha.CaptchaUtil;
import com.example.demo.message.entity.Message;
import com.example.demo.message.service.IMessageService;
import com.example.demo.message.support.SensitiveWordFilter;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 官网留言建议接口：前台匿名提交（提交后不可修改），后台查询 / 编辑 / 删除
 * </p>
 *
 * @author anxy
 * @since 2026-12-16
 */
@RestController
@RequestMapping("/message")
public class MessageController {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final int MAX_LEN = 1000;

    private final IMessageService messageService;
    private final SensitiveWordFilter wordFilter;

    public MessageController(IMessageService messageService, SensitiveWordFilter wordFilter) {
        this.messageService = messageService;
        this.wordFilter = wordFilter;
    }

    /**
     * 前台匿名留言，提交前需通过图形验证码与违规词校验，提交后不可修改
     */
    @PostMapping("/add")
    public Map<String, Object> add(@RequestBody Map<String, Object> body, HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        if (!CaptchaUtil.verify(session, str(body.get("code")))) {
            result.put("success", false);
            result.put("msg", "验证码错误或已过期，请重新输入");
            return result;
        }
        String content = str(body.get("content")).trim();
        String nickname = str(body.get("nickname")).trim();
        if (content.isEmpty()) {
            result.put("success", false);
            result.put("msg", "留言内容不能为空");
            return result;
        }
        if (content.length() > MAX_LEN) {
            result.put("success", false);
            result.put("msg", "留言内容不能超过 " + MAX_LEN + " 字");
            return result;
        }
        String hit = wordFilter.find(nickname + " " + content);
        if (!hit.isEmpty()) {
            result.put("success", false);
            result.put("hit", hit);
            result.put("msg", "留言包含违规词「" + hit + "」，请修改后重新提交");
            return result;
        }
        if (nickname.isEmpty()) {
            nickname = "匿名网友";
        }
        if (nickname.length() > 50) {
            nickname = nickname.substring(0, 50);
        }
        Message message = new Message();
        message.setNickname(nickname);
        message.setContent(content);
        message.setCreateTime(LocalDateTime.now());
        boolean ok = messageService.save(message);
        result.put("success", ok);
        result.put("msg", ok ? "留言提交成功，感谢您的建议" : "留言提交失败，请稍后重试");
        return result;
    }

    private static String str(Object value) {
        return value == null ? "" : String.valueOf(value);
    }

    /**
     * 违规词库，供前台提交前做一次本地预校验（正式校验以 /message/add 为准）
     */
    @GetMapping("/keywords")
    public List<String> keywords() {
        return wordFilter.words();
    }

    /**
     * 全部留言，按时间倒序
     */
    @GetMapping("/listAll")
    public List<Map<String, Object>> listAll() {
        List<Message> list = messageService.lambdaQuery()
                .orderByDesc(Message::getCreateTime)
                .orderByDesc(Message::getId)
                .list();
        List<Map<String, Object>> rows = new ArrayList<>();
        for (Message m : list) {
            Map<String, Object> row = new HashMap<>();
            row.put("id", m.getId());
            row.put("nickname", m.getNickname());
            row.put("content", m.getContent());
            row.put("create_time", m.getCreateTime() == null ? "" : m.getCreateTime().format(FMT));
            rows.add(row);
        }
        return rows;
    }

    /**
     * 后台编辑留言（昵称 / 内容）
     */
    @PostMapping("/update")
    public Map<String, Object> update(@RequestBody Message message) {
        Map<String, Object> result = new HashMap<>();
        if (message.getId() == null) {
            result.put("success", false);
            result.put("msg", "缺少留言 ID");
            return result;
        }
        Message db = messageService.getById(message.getId());
        if (db == null) {
            result.put("success", false);
            result.put("msg", "留言不存在或已被删除");
            return result;
        }
        String content = message.getContent() == null ? "" : message.getContent().trim();
        String nickname = message.getNickname() == null ? "" : message.getNickname().trim();
        if (content.isEmpty()) {
            result.put("success", false);
            result.put("msg", "留言内容不能为空");
            return result;
        }
        if (content.length() > MAX_LEN) {
            result.put("success", false);
            result.put("msg", "留言内容不能超过 " + MAX_LEN + " 字");
            return result;
        }
        db.setNickname(nickname.isEmpty() ? "匿名网友" : nickname);
        db.setContent(content);
        boolean ok = messageService.updateById(db);
        result.put("success", ok);
        result.put("msg", ok ? "留言已更新" : "更新失败");
        return result;
    }

    /**
     * 后台批量删除留言
     */
    @PostMapping("/deleteBatch")
    public Map<String, Object> deleteBatch(@RequestBody Map<String, Object> body) {
        Map<String, Object> result = new HashMap<>();
        List<Long> ids = new ArrayList<>();
        Object raw = body.get("ids");
        if (raw instanceof List<?> list) {
            for (Object item : list) {
                try {
                    ids.add(Long.valueOf(String.valueOf(item)));
                } catch (NumberFormatException ignored) {
                }
            }
        }
        if (ids.isEmpty()) {
            result.put("success", false);
            result.put("msg", "请先选择要删除的留言");
            return result;
        }
        boolean ok = messageService.removeByIds(ids);
        result.put("success", ok);
        result.put("msg", ok ? "已删除 " + ids.size() + " 条留言" : "批量删除失败");
        return result;
    }

    /**
     * 后台删除留言
     */
    @PostMapping("/delete")
    public Map<String, Object> delete(@RequestBody Message message) {
        Map<String, Object> result = new HashMap<>();
        if (message.getId() == null) {
            result.put("success", false);
            result.put("msg", "缺少留言 ID");
            return result;
        }
        boolean ok = messageService.removeById(message.getId());
        result.put("success", ok);
        result.put("msg", ok ? "留言已删除" : "删除失败");
        return result;
    }
}
