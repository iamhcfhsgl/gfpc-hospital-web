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
 * 后台角色：超级管理员 / 普通管理员 / 其他用户（可自定义名称）
 * </p>
 *
 * @author anxy
 * @since 2026-12-18
 */
@Getter
@Setter
@TableName("admin_role")
public class AdminRole implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 角色名称，可自定义，如「医生留言管理员」 */
    @TableField("role_name")
    private String roleName;

    /** 角色代码：ADMIN 超级管理员 / EDITOR 普通管理员 / STAFF 其他用户 / R+时间戳 自定义 */
    @TableField("role_code")
    private String roleCode;

    /** 内容管理权限，逗号分隔；ALL 表示全部内容模块 */
    @TableField("perms")
    private String perms;

    /** 是否具备管理能力（可分配权限、管理账号与角色） */
    @TableField("can_manage")
    private Integer canManage;

    /** 1 内置角色（不可删除），0 自定义角色 */
    @TableField("builtin")
    private Integer builtin;

    @TableField("sort_no")
    private Integer sortNo;
}
