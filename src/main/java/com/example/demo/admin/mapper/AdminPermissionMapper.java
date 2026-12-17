package com.example.demo.admin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo.admin.entity.AdminPermission;

import org.apache.ibatis.annotations.Mapper;

/**
 * 管理员权限 Mapper
 *
 * @author anxy
 * @since 2026-12-17
 */
@Mapper
public interface AdminPermissionMapper extends BaseMapper<AdminPermission> {

}
