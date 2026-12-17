package com.example.demo.site.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;

import com.example.demo.site.entity.Department;
import com.example.demo.site.mapper.DepartmentMapper;

import java.util.Arrays;
import java.util.List;

import org.springframework.stereotype.Service;

/**
 * <p>
 * 科室导航
 * </p>
 *
 * @author anxy
 * @since 2026-12-17
 */
@Service
public class DepartmentService {

    private final DepartmentMapper departmentMapper;

    public DepartmentService(DepartmentMapper departmentMapper) {
        this.departmentMapper = departmentMapper;
    }

    public List<Department> listAll() {
        QueryWrapper<Department> qw = new QueryWrapper<>();
        qw.orderByAsc("sort_order").orderByAsc("id");
        return departmentMapper.selectList(qw);
    }

    public boolean add(Department dept) {
        if (dept.getSortOrder() == null) {
            dept.setSortOrder(nextSortOrder());
        }
        return departmentMapper.insert(dept) > 0;
    }

    public boolean update(Department dept) {
        return departmentMapper.updateById(dept) > 0;
    }

    public boolean remove(Long id) {
        return departmentMapper.deleteById(id) > 0;
    }

    public int removeBatch(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return 0;
        }
        QueryWrapper<Department> qw = new QueryWrapper<>();
        qw.in("id", ids);
        return departmentMapper.delete(qw);
    }

    /** 拖动排序：按传入顺序重写 sort_order */
    public boolean sort(List<Long> ids) {
        if (ids == null) {
            return false;
        }
        int step = 10;
        int order = step;
        for (Long id : ids) {
            Department d = new Department();
            d.setId(id);
            d.setSortOrder(order);
            departmentMapper.updateById(d);
            order += step;
        }
        return true;
    }

    private int nextSortOrder() {
        QueryWrapper<Department> qw = new QueryWrapper<>();
        qw.orderByDesc("sort_order").last("limit 1");
        Department last = departmentMapper.selectOne(qw);
        return last == null || last.getSortOrder() == null ? 10 : last.getSortOrder() + 10;
    }

    /** 标签字符串按中英文逗号切成列表，供后台编辑与前台展示复用 */
    public static List<String> splitTags(String tags) {
        if (tags == null || tags.trim().isEmpty()) {
            return List.of();
        }
        String[] arr = tags.split("[,，]");
        return Arrays.stream(arr).map(String::trim).filter(s -> !s.isEmpty()).toList();
    }
}
