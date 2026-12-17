package com.example.demo.content.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

/**
 * <p>
 * 健康资讯
 * </p>
 *
 * @author anxy
 * @since 2026-12-17
 */
@Getter
@Setter
@TableName("health_article")
public class HealthArticle implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("title")
    private String title;

    @TableField("category")
    private String category;

    @TableField("summary")
    private String summary;

    @TableField("content")
    private String content;

    @TableField("publish_date")
    private LocalDate publishDate;

    @TableField("create_time")
    private LocalDateTime createTime;
}
