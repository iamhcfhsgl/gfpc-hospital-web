package com.example.demo.web;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * 后台上传文件的落盘位置与访问前缀（与 /uploads/** 静态映射保持一致）。
 *
 * @author anxy
 * @since 2026-12-18
 */
public final class UploadStore {

    public static final String URL_PREFIX = "/uploads/";

    private UploadStore() {
    }

    /** 上传目录：应用启动目录下的 uploads */
    public static Path dir() {
        return Paths.get(System.getProperty("user.dir"), "uploads").toAbsolutePath();
    }
}
