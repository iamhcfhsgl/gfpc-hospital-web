package com.example.demo.about;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.info.BuildProperties;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.lang.management.ManagementFactory;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/about")
public class AboutController {

    private final BuildProperties buildProperties;
    private final ChangelogService changelogService;

    public AboutController(ObjectProvider<BuildProperties> buildProperties, ChangelogService changelogService) {
        this.buildProperties = buildProperties.getIfAvailable();
        this.changelogService = changelogService;
    }

    @GetMapping("/info")
    public Map<String, Object> info() {
        SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        DateTimeFormatter buildFmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").withZone(ZoneId.systemDefault());
        Instant buildTime = buildProperties == null ? null : buildProperties.getTime();
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("buildTime", buildTime == null ? "" : buildFmt.format(buildTime));
        map.put("startTime", fmt.format(new Date(ManagementFactory.getRuntimeMXBean().getStartTime())));
        map.put("javaVersion", System.getProperty("java.version"));
        map.put("osName", System.getProperty("os.name"));
        map.put("version", buildProperties == null ? "" : buildProperties.getVersion());
        map.put("siteVersion", changelogService.latestVersion());
        return map;
    }

    /**
     * 站点版本与更新日志，version 为空时返回最新版本
     */
    @GetMapping("/changelog")
    public Map<String, Object> changelog(@RequestParam(required = false) String version) {
        Map<String, Object> map = new LinkedHashMap<>();
        Map<String, String> entry = changelogService.find(version);
        if (entry == null) {
            map.put("success", false);
            map.put("msg", "未找到更新日志");
            return map;
        }
        map.put("success", true);
        map.put("version", entry.get("version"));
        map.put("latest", changelogService.latestVersion());
        map.put("date", entry.get("date"));
        map.put("summary", entry.get("summary"));
        map.put("content", entry.get("content"));
        map.put("versions", changelogService.versions());
        return map;
    }
}
