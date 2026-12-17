package com.example.demo.message.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;
import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

/**
 * <p>
 * 留言回复：游客匿名回复与管理员官方回复共用一张表，用 isAdmin 区分
 * </p>
 *
 * @author anxy
 * @since 2026-12-17
 */
@Getter
@Setter
@TableName("message_reply")
public class MessageReply implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("message_id")
    private Long messageId;

    @TableField("nickname")
    private String nickname;

    @TableField("content")
    private String content;

    /**
     * 1 = 后台管理员回复（前台固定展示为「管理员」），0 = 游客回复
     */
    @TableField("is_admin")
    private Integer isAdmin;

    @TableField("create_time")
    private LocalDateTime createTime;
}
