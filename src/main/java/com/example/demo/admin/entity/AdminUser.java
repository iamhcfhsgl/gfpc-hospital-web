package com.example.demo.admin.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;

import lombok.Getter;
import lombok.Setter;

/**
 * <p>
 * 后台管理账号
 * </p>
 *
 * @author anxy
 * @since 2026-12-16
 */
@Getter
@Setter
@TableName("admin_user")
public class AdminUser implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("username")
    private String username;

    @TableField("password")
    private String password;

    /** 昵称（后台显示名，可为空，空时回落到登录账号） */
    @TableField("nickname")
    private String nickname;

    /**
     * 账号角色（兼容字段）：ADMIN 超级管理员，STAFF 其他用户。
     * 真正的角色信息看 roleId。
     */
    @TableField("role")
    private String role;

    /** 角色 ID，对应 admin_role 表 */
    @TableField("role_id")
    private Long roleId;

    /**
     * 管理能力开关（由超级管理员逐账号设置）：
     * null 跟随角色，1 允许管理账号与角色，0 不允许。
     */
    @TableField("manage_override")
    private Integer manageOverride;
}
