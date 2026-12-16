package com.example.demo.admin.mapper;

import com.example.demo.admin.entity.AdminUser;
import org.apache.ibatis.annotations.Mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * Mapper 接口
 * @author anxy
 * @since 2026-12-16
 */
@Mapper
public interface AdminUserMapper extends BaseMapper<AdminUser> {

}
