package com.example.demo.admin.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * <p>
 * 普通管理员的内容管理权限（超级管理员不需要记录，默认全开）
 * </p>
 *
 * @author anxy
 * @since 2026-12-17
 */
@Getter
@Setter
@TableName("admin_permission")
public class AdminPermission implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("user_id")
    private Long userId;

    /**
     * 权限标识，与后台菜单 data-page 对应：
     * fixedPage 医院介绍/联系我们、dept 科室导航、classList 自定义栏目、
     * navOrder 导航排序、health 健康资讯、notice 公告管理、message 留言管理
     */
    @TableField("perm_key")
    private String permKey;
}
