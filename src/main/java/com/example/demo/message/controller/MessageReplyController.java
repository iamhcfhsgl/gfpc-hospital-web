package com.example.demo.message.controller;

import com.example.demo.admin.entity.AdminUser;
import com.example.demo.admin.service.IAdminUserService;
import com.example.demo.message.entity.Message;
import com.example.demo.message.entity.MessageReply;
import com.example.demo.message.service.IMessageReplyService;
import com.example.demo.message.service.IMessageService;
import com.example.demo.message.support.SensitiveWordFilter;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpSession;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * <p>
 * 留言回复接口：前台游客可匿名回复（违规词校验 + 频率限制），
 * 后台管理员回复统一记为「管理员」，并支持后台增删改查。
 * </p>
 *
 * @author anxy
 * @since 2026-12-17
 */
@RestController
@RequestMapping("/reply")
public class MessageReplyController {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final int MAX_LEN = 1000;
    private static final String ADMIN_NICKNAME = "管理员";
    private static final long VISITOR_INTERVAL_MS = 20 * 1000L;
    private static final String SESSION_KEY = "ADMIN_USER";
    private static final String LAST_REPLY_KEY = "LAST_REPLY_AT";

    @Resource
    private IMessageReplyService replyService;

    @Resource
    private IMessageService messageService;

    @Resource
    private IAdminUserService adminUserService;

    @Resource
    private SensitiveWordFilter wordFilter;

    /**
     * 某条留言的全部回复（含管理员回复），按时间正序
     */
    @GetMapping("/list")
    public List<Map<String, Object>> list(@RequestParam("messageId") Long messageId) {
        List<Map<String, Object>> rows = new ArrayList<>();
        for (MessageReply reply : replyService.listByMessage(messageId)) {
            rows.add(toRow(reply));
        }
        return rows;
    }

    /**
     * 游客回复：昵称可留空（匿名网友），但不允许冒充「管理员」
     */
    @PostMapping("/add")
    public Map<String, Object> add(@RequestBody Map<String, Object> body, HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        Long messageId = parseLong(body.get("messageId"));
        if (messageId == null || messageService.getById(messageId) == null) {
            return fail(result, "留言不存在或已被删除");
        }
        long now = System.currentTimeMillis();
        Object last = session.getAttribute(LAST_REPLY_KEY);
        if (last instanceof Long lastAt && now - lastAt < VISITOR_INTERVAL_MS) {
            long left = (VISITOR_INTERVAL_MS - (now - lastAt)) / 1000 + 1;
            return fail(result, "回复太频繁，请 " + left + " 秒后再试");
        }
        String content = str(body.get("content")).trim();
        String nickname = str(body.get("nickname")).trim();
        if (content.isEmpty()) {
            return fail(result, "回复内容不能为空");
        }
        if (content.length() > MAX_LEN) {
            return fail(result, "回复内容不能超过 " + MAX_LEN + " 字");
        }
        if (isFakeAdmin(nickname)) {
            return fail(result, "「管理员」为后台官方昵称，请换一个昵称");
        }
        String hit = wordFilter.find(nickname + " " + content);
        if (!hit.isEmpty()) {
            result.put("success", false);
            result.put("hit", hit);
            result.put("msg", "回复包含违规词「" + hit + "」，请修改后重新提交");
            return result;
        }
        MessageReply reply = new MessageReply();
        reply.setMessageId(messageId);
        reply.setNickname(nickname.isEmpty() ? "匿名网友" : cut(nickname, 50));
        reply.setContent(content);
        reply.setIsAdmin(0);
        reply.setCreateTime(LocalDateTime.now());
        boolean ok = replyService.save(reply);
        session.setAttribute(LAST_REPLY_KEY, now);
        result.put("success", ok);
        result.put("msg", ok ? "回复成功" : "回复失败，请稍后重试");
        return result;
    }

    /**
     * 后台回复列表：附带所属留言的内容预览，便于定位
     */
    @GetMapping("/adminList")
    public Map<String, Object> adminList(HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        if (!isLogin(session)) {
            return fail(result, "登录已失效，请重新登录");
        }
        List<MessageReply> list = replyService.lambdaQuery()
                .orderByDesc(MessageReply::getCreateTime)
                .orderByDesc(MessageReply::getId)
                .list();
        Set<Long> msgIds = new LinkedHashSet<>();
        for (MessageReply reply : list) {
            if (reply.getMessageId() != null) {
                msgIds.add(reply.getMessageId());
            }
        }
        Map<Long, String> msgMap = new HashMap<>();
        if (!msgIds.isEmpty()) {
            for (Message m : messageService.listByIds(msgIds)) {
                msgMap.put(m.getId(), m.getContent());
            }
        }
        List<Map<String, Object>> rows = new ArrayList<>();
        for (MessageReply reply : list) {
            Map<String, Object> row = toRow(reply);
            row.put("messageContent", msgMap.getOrDefault(reply.getMessageId(), "留言已删除"));
            rows.add(row);
        }
        result.put("success", true);
        result.put("data", rows);
        return result;
    }

    /**
     * 后台管理员回复：昵称固定「管理员」，同样走违规词校验
     */
    @PostMapping("/adminAdd")
    public Map<String, Object> adminAdd(@RequestBody Map<String, Object> body, HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        if (!isLogin(session)) {
            return fail(result, "登录已失效，请重新登录");
        }
        Long messageId = parseLong(body.get("messageId"));
        if (messageId == null || messageService.getById(messageId) == null) {
            return fail(result, "留言不存在或已被删除");
        }
        String content = str(body.get("content")).trim();
        if (content.isEmpty()) {
            return fail(result, "回复内容不能为空");
        }
        if (content.length() > MAX_LEN) {
            return fail(result, "回复内容不能超过 " + MAX_LEN + " 字");
        }
        String hit = wordFilter.find(content);
        if (!hit.isEmpty()) {
            result.put("success", false);
            result.put("hit", hit);
            result.put("msg", "回复包含违规词「" + hit + "」，请修改后重新提交");
            return result;
        }
        MessageReply reply = new MessageReply();
        reply.setMessageId(messageId);
        reply.setNickname(ADMIN_NICKNAME);
        reply.setContent(content);
        reply.setIsAdmin(1);
        reply.setCreateTime(LocalDateTime.now());
        boolean ok = replyService.save(reply);
        return result(ok, "回复已发布", "回复失败");
    }

    /**
     * 后台编辑回复（昵称 / 内容），管理员回复的昵称保持「管理员」
     */
    @PostMapping("/update")
    public Map<String, Object> update(@RequestBody Map<String, Object> body, HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        if (!isLogin(session)) {
            return fail(result, "登录已失效，请重新登录");
        }
        Long id = parseLong(body.get("id"));
        MessageReply db = id == null ? null : replyService.getById(id);
        if (db == null) {
            return fail(result, "回复不存在或已被删除");
        }
        String content = str(body.get("content")).trim();
        if (content.isEmpty()) {
            return fail(result, "回复内容不能为空");
        }
        if (content.length() > MAX_LEN) {
            return fail(result, "回复内容不能超过 " + MAX_LEN + " 字");
        }
        String nickname = str(body.get("nickname")).trim();
        String hit = wordFilter.find(nickname + " " + content);
        if (!hit.isEmpty()) {
            result.put("success", false);
            result.put("hit", hit);
            result.put("msg", "回复包含违规词「" + hit + "」，请修改后重新提交");
            return result;
        }
        db.setContent(content);
        if (Integer.valueOf(1).equals(db.getIsAdmin())) {
            db.setNickname(ADMIN_NICKNAME);
        } else {
            db.setNickname(nickname.isEmpty() ? "匿名网友" : cut(nickname, 50));
        }
        boolean ok = replyService.updateById(db);
        return result(ok, "回复已更新", "更新失败");
    }

    /**
     * 后台删除单条回复
     */
    @PostMapping("/delete")
    public Map<String, Object> delete(@RequestBody Map<String, Object> body, HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        if (!isLogin(session)) {
            return fail(result, "登录已失效，请重新登录");
        }
        Long id = parseLong(body.get("id"));
        if (id == null) {
            return fail(result, "缺少回复 ID");
        }
        boolean ok = replyService.removeById(id);
        return result(ok, "回复已删除", "删除失败");
    }

    /**
     * 后台批量删除回复
     */
    @PostMapping("/deleteBatch")
    public Map<String, Object> deleteBatch(@RequestBody Map<String, Object> body, HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        if (!isLogin(session)) {
            return fail(result, "登录已失效，请重新登录");
        }
        List<Long> ids = new ArrayList<>();
        Object raw = body.get("ids");
        if (raw instanceof List<?> list) {
            for (Object item : list) {
                Long id = parseLong(item);
                if (id != null) {
                    ids.add(id);
                }
            }
        }
        if (ids.isEmpty()) {
            return fail(result, "请先选择要删除的回复");
        }
        boolean ok = replyService.removeByIds(ids);
        return result(ok, "已删除 " + ids.size() + " 条回复", "批量删除失败");
    }

    private Map<String, Object> toRow(MessageReply reply) {
        Map<String, Object> row = new HashMap<>();
        row.put("id", reply.getId());
        row.put("messageId", reply.getMessageId());
        row.put("nickname", Integer.valueOf(1).equals(reply.getIsAdmin()) ? ADMIN_NICKNAME : reply.getNickname());
        row.put("content", reply.getContent());
        row.put("isAdmin", Integer.valueOf(1).equals(reply.getIsAdmin()) ? 1 : 0);
        row.put("createTime", reply.getCreateTime() == null ? "" : reply.getCreateTime().format(FMT));
        row.put("create_time", row.get("createTime"));
        return row;
    }

    private boolean isFakeAdmin(String nickname) {
        if (nickname == null) {
            return false;
        }
        String s = nickname.replaceAll("\\s+", "").toLowerCase();
        return s.contains("管理员") || s.equals("admin") || s.startsWith("admin") || s.contains("官方");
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

    private static Long parseLong(Object value) {
        if (value == null) {
            return null;
        }
        try {
            return Long.valueOf(String.valueOf(value).trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static String cut(String text, int max) {
        return text.length() <= max ? text : text.substring(0, max);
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
