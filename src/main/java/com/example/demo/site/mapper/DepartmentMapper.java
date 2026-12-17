package com.example.demo.site.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import com.example.demo.site.entity.Department;

import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 科室导航 Mapper
 * </p>
 *
 * @author anxy
 * @since 2026-12-17
 */
@Mapper
public interface DepartmentMapper extends BaseMapper<Department> {
}
