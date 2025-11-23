package com.egrand.sweetdata.web.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.egrand.sweetdata.core.provider.database.dto.BasicModelDTO;
import com.egrand.sweetdata.core.provider.database.dto.BasicModelMetaDataDTO;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 模型实体
 */
@TableName("egd_data_model")
@Data
public class Model {

    @TableField("id")
    private Long id;

    @TableField("project_category_id")
    private Long projectCategoryId;

    @TableField("database_code")
    private String databaseCode;

    @TableField("model_name")
    private String modelName;

    @TableField("model_type")
    private String modelType;

    @TableField("model_status")
    private Integer modelStatus;

    @TableField("table_schema")
    private String tableSchema;

    @TableField("table_name")
    private String tableName;

    @TableField("table_description")
    private String tableDescription;

    @TableField("column_etl_sql")
    private String columnEtlSql;

    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("add_time")
    private Date addTime;

    @TableField("add_user")
    private String addUser;

    @TableField("add_user_name")
    private String addUserName;

    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("edit_time")
    private Date editTime;

    @TableField("edit_user")
    private String editUser;

    @TableField("edit_user_name")
    private String editUserName;

    /**
     * 模型转换为BasicModelDTO
     * @param modelMetaDataList 模型结构
     * @return
     */
    public BasicModelDTO parseModelToBasicModel(List<ModelMetaData> modelMetaDataList) {
        BasicModelDTO basicModelDTO = new BasicModelDTO();
        basicModelDTO.setTableSchema(this.getTableSchema());
        basicModelDTO.setTableName(this.getTableName());
        List<BasicModelMetaDataDTO> basicModelMetaDataDTOList = new ArrayList<>();
        for (ModelMetaData modelMetaData : modelMetaDataList) {
            BasicModelMetaDataDTO basicModelMetaDataDTO = new BasicModelMetaDataDTO();
            basicModelMetaDataDTO.setColumnName(modelMetaData.getColumnName());
            basicModelMetaDataDTO.setColumnChineseName(modelMetaData.getColumnChineseName());
            basicModelMetaDataDTO.setColumnType(modelMetaData.getColumnType());
            basicModelMetaDataDTO.setColumnFormat(modelMetaData.getColumnFormat());
            basicModelMetaDataDTO.setColumnLength(modelMetaData.getColumnLength());
            basicModelMetaDataDTO.setColumnPrecision(modelMetaData.getColumnPrecision());
            basicModelMetaDataDTO.setColumnDescription(modelMetaData.getColumnDescription());
            basicModelMetaDataDTO.setIsPk(modelMetaData.getIsPk());
            basicModelMetaDataDTO.setUseAutoinc(modelMetaData.getUseAutoinc());
            basicModelMetaDataDTOList.add(basicModelMetaDataDTO);
        }
        basicModelDTO.setModelMetaDataList(basicModelMetaDataDTOList);
        return basicModelDTO;
    }
}
