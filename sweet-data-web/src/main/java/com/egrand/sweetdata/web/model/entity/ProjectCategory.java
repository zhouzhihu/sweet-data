package com.egrand.sweetdata.web.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

/**
 * 项目分类实体
 */
@TableName("egd_data_project_category")
@Data
public class ProjectCategory {

    @TableField("id")
    private String id;

    @TableField("project_id")
    private String projectId;

    @TableField("parent_id")
    private String parentId;

    @TableField("name")
    private String name;

    @TableField("code")
    private String code;

    @TableField("order_no")
    private Integer orderNo;

    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("add_time")
    private Date addTime;

    @TableField("add_user")
    private String addUser;

    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("edit_time")
    private Date editTime;

    @TableField("edit_user")
    private String editUser;
}
