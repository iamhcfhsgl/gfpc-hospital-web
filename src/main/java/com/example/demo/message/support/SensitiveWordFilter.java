package com.example.demo.message.support;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * <p>
 * 留言板敏感词校验：词库来自 classpath:sensitive/words.txt（每行一个词）
 * 比对前会去掉空白与常见标点，避免用「代 开 发 票」这类写法绕过
 * </p>
 *
 * @author anxy
 * @since 2026-12-17
 */
@Component
public class SensitiveWordFilter {

    private static final Logger log = LoggerFactory.getLogger(SensitiveWordFilter.class);
    private static final String WORDS_FILE = "sensitive/words.txt";

    private List<String> words = Collections.emptyList();

    @PostConstruct
    public void load() {
        List<String> list = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                new ClassPathResource(WORDS_FILE).getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String word = line.trim();
                if (!word.isEmpty() && word.length() >= 2) {
                    list.add(word);
                }
            }
            words = Collections.unmodifiableList(list);
            log.info("留言板敏感词库加载完成，共 {} 个词", words.size());
        } catch (Exception e) {
            log.warn("敏感词库加载失败，留言将跳过违规词校验：{}", e.getMessage());
        }
    }

    /**
     * 命中的第一个违规词，未命中返回空串
     */
    public String find(String text) {
        String target = normalize(text);
        if (target.isEmpty() || words.isEmpty()) {
            return "";
        }
        for (String word : words) {
            if (target.contains(normalize(word))) {
                return word;
            }
        }
        return "";
    }

    public List<String> words() {
        return words;
    }

    private static String normalize(String text) {
        if (text == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(text.length());
        for (char c : text.toCharArray()) {
            if (Character.isWhitespace(c) || Character.isSpaceChar(c)) {
                continue;
            }
            if ("，。、；：！？“”‘’（）《》【】…—·,.!?;:\"'()<>[]{}~`|\\/-_+=*&^%$#@".indexOf(c) >= 0) {
                continue;
            }
            sb.append(Character.toLowerCase(c));
        }
        return sb.toString();
    }
}
