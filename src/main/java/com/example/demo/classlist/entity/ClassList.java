package com.example.demo.classlist.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;

import lombok.Getter;
import lombok.Setter;

/**
 * <p>
 * 课程列表
 * </p>
 *
 * @author anxy
 * @since 2026-12-15
 */
@Getter
@Setter
@TableName("class_list")

public class ClassList implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("class_name")
    private String className;

    @TableField("memo")
    private String memo;
}
