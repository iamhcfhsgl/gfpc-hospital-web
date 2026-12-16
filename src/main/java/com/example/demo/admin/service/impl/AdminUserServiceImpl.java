package com.example.demo.admin.service.impl;

import com.example.demo.admin.entity.AdminUser;
import com.example.demo.admin.mapper.AdminUserMapper;
import com.example.demo.admin.service.IAdminUserService;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 后台管理账号 服务实现类
 * </p>
 *
 * @author anxy
 * @since 2026-12-16
 */
@Service
public class AdminUserServiceImpl extends ServiceImpl<AdminUserMapper, AdminUser> implements IAdminUserService {

}
