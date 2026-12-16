package com.example.demo.about;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.info.BuildProperties;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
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

    public AboutController(ObjectProvider<BuildProperties> buildProperties) {
        this.buildProperties = buildProperties.getIfAvailable();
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
        return map;
    }
}
