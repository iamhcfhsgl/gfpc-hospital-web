package com.example.demo.admin.support;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 后台内容管理权限清单：key 与后台菜单 data-page 一致，角色按勾选结果分配。
 *
 * @author anxy
 * @since 2026-12-18
 */
public final class AdminPerms {

    /** ALL 表示拥有全部内容模块权限 */
    public static final String ALL = "ALL";

    /** 账号管理/角色管理不属于内容模块，由角色的 can_manage 控制 */
    public static final String USER = "user";
    public static final String ROLE = "role";

    public static final Map<String, String> OPTIONS = new LinkedHashMap<>();

    static {
        OPTIONS.put("fixedPage", "站点信息");
        OPTIONS.put("dept", "科室导航");
        OPTIONS.put("classList", "自定义栏目");
        OPTIONS.put("navOrder", "导航排序");
        OPTIONS.put("health", "健康资讯");
        OPTIONS.put("notice", "公告管理");
        OPTIONS.put("message", "留言管理");
    }

    private AdminPerms() {
    }

    public static List<Map<String, String>> optionList() {
        List<Map<String, String>> list = new ArrayList<>();
        OPTIONS.forEach((key, label) -> {
            Map<String, String> item = new LinkedHashMap<>();
            item.put("key", key);
            item.put("label", label);
            list.add(item);
        });
        return list;
    }

    /** 把逗号分隔的权限串解析成有效 key 集合（自动去掉未知 key） */
    public static Set<String> parse(String perms) {
        Set<String> keys = new LinkedHashSet<>();
        if (perms == null) {
            return keys;
        }
        String raw = perms.trim();
        if (raw.isEmpty()) {
            return keys;
        }
        if (ALL.equalsIgnoreCase(raw)) {
            keys.addAll(OPTIONS.keySet());
            return keys;
        }
        for (String item : raw.split("[,，\\s]+")) {
            String key = item.trim();
            if (OPTIONS.containsKey(key)) {
                keys.add(key);
            }
        }
        return keys;
    }

    /** 只保留合法 key，再用逗号拼回字符串 */
    public static String join(Iterable<String> keys) {
        Set<String> valid = new LinkedHashSet<>();
        if (keys != null) {
            for (String key : keys) {
                String k = key == null ? "" : key.trim();
                if (OPTIONS.containsKey(k)) {
                    valid.add(k);
                }
            }
        }
        return String.join(",", valid);
    }
}
