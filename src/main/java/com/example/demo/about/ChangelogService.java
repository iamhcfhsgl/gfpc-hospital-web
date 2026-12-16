package com.example.demo.about;

import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * <p>
 * 读取项目根目录 changelog/ 下的版本更新日志（打包时会被复制进 classpath:changelog/）
 * </p>
 *
 * @author anxy
 * @since 2026-12-16
 */
@Service
public class ChangelogService {

    private static final Pattern DATE = Pattern.compile("（(\\d{4}-\\d{2}-\\d{2})）");

    private final List<Map<String, String>> entries = new ArrayList<>();

    public ChangelogService() {
        load();
    }

    private void load() {
        try {
            Resource[] resources = new PathMatchingResourcePatternResolver()
                    .getResources("classpath*:changelog/*.md");
            for (Resource resource : resources) {
                String filename = resource.getFilename();
                if (filename == null || "README.md".equalsIgnoreCase(filename)) {
                    continue;
                }
                String version = filename.substring(0, filename.length() - 3);
                if (!version.matches("\\d+(\\.\\d+)+")) {
                    continue;
                }
                String content = read(resource);
                Map<String, String> entry = new LinkedHashMap<>();
                entry.put("version", version);
                entry.put("date", parseDate(content));
                entry.put("summary", parseSummary(content));
                entry.put("content", content);
                entries.add(entry);
            }
            entries.sort(Comparator.comparing(this::sortKey).reversed());
        } catch (IOException e) {
            entries.clear();
        }
    }

    private String read(Resource resource) throws IOException {
        try (InputStream in = resource.getInputStream()) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8).replace("\r\n", "\n");
        }
    }

    private String parseDate(String content) {
        Matcher matcher = DATE.matcher(firstLine(content));
        return matcher.find() ? matcher.group(1) : "";
    }

    private String parseSummary(String content) {
        for (String line : content.split("\n")) {
            String text = line.trim();
            if (text.startsWith(">")) {
                return text.substring(1).trim();
            }
        }
        return "";
    }

    private String firstLine(String content) {
        int idx = content.indexOf('\n');
        return idx < 0 ? content : content.substring(0, idx);
    }

    private String sortKey(Map<String, String> entry) {
        String[] parts = entry.get("version").split("\\.");
        StringBuilder key = new StringBuilder();
        for (int i = 0; i < 3; i++) {
            int value = 0;
            if (i < parts.length) {
                try {
                    value = Integer.parseInt(parts[i]);
                } catch (NumberFormatException ignored) {
                    value = 0;
                }
            }
            key.append(String.format("%05d", value));
        }
        return key.toString();
    }

    /**
     * 全部版本，按版本号倒序（不含正文）
     */
    public List<Map<String, Object>> versions() {
        List<Map<String, Object>> list = new ArrayList<>();
        for (Map<String, String> entry : entries) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("version", entry.get("version"));
            item.put("date", entry.get("date"));
            item.put("summary", entry.get("summary"));
            list.add(item);
        }
        return list;
    }

    /**
     * 最新版本号，没有日志时返回空串
     */
    public String latestVersion() {
        return entries.isEmpty() ? "" : entries.get(0).get("version");
    }

    /**
     * 指定版本的完整日志，version 为空时返回最新版本
     */
    public Map<String, String> find(String version) {
        if (entries.isEmpty()) {
            return null;
        }
        if (version == null || version.isBlank()) {
            return entries.get(0);
        }
        for (Map<String, String> entry : entries) {
            if (entry.get("version").equals(version.trim())) {
                return entry;
            }
        }
        return entries.get(0);
    }
}
