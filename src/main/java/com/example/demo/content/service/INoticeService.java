package com.example.demo.content.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.example.demo.content.entity.Notice;

import java.util.List;

/**
 * <p>
 * 医院公告 服务类
 * </p>
 *
 * @author anxy
 * @since 2026-12-17
 */
public interface INoticeService extends IService<Notice> {

    /**
     * 按发布日期倒序查询全部公告
     */
    List<Notice> listByDate();
}
