package com.example.demo.content.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo.content.entity.Notice;
import org.apache.ibatis.annotations.Mapper;

/**
 * 医院公告 Mapper
 *
 * @author anxy
 * @since 2026-12-17
 */
@Mapper
public interface NoticeMapper extends BaseMapper<Notice> {

}
