package com.egrand.sweetdata.core.provider.database.dto;

import lombok.Data;

import java.util.List;

/**
 * 基础模型DTO
 */
@Data
public class BasicModelDTO {

    /**
     * 表模式
     */
    private String tableSchema;

    /**
     * 表名
     */
    private String tableName;

    /**
     * 表列
     */
    private List<BasicModelMetaDataDTO> modelMetaDataList;
}
