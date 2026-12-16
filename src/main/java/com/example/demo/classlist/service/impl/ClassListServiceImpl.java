package com.example.demo.classlist.service.impl;

import com.example.demo.classlist.entity.ClassList;
import com.example.demo.classlist.mapper.ClassListMapper;
import com.example.demo.classlist.service.IClassListService;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 课程列表 服务实现类
 * </p>
 *
 * @author anxy
 * @since 2026-12-15
 */
@Service
public class ClassListServiceImpl extends ServiceImpl<ClassListMapper, ClassList> implements IClassListService {

}
