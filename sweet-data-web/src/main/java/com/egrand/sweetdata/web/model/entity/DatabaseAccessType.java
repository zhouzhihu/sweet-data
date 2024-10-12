package com.egrand.sweetdata.web.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 数据库访问模式实体
 */
@TableName("egd_data_database_access_type")
@Data
public class DatabaseAccessType {

    @TableField("id")
    private String id;

    @TableField("code")
    private String code;

    @TableField("description")
    private String description;
}
