package com.egrand.sweetdata.web.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 项目API分类实体
 */
@TableName("egd_data_project_api_category")
@Data
public class ProjectApiCategory {

    @TableField("project_id")
    private String projectId;

    @TableField("api_folder_id")
    private Long apiFolderId;
}
