package com.egrand.sweetdata.web.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 文件模型实体
 */
@TableName("egd_data_model_file")
@Data
public class ModelFile {

    @TableField("model_id")
    private String modelId;

    @TableField("data_file_path")
    private String dataFilePath;
}
