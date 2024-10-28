package com.egrand.sweetdata.core.provider.database.dto;

import lombok.Data;

/**
 * 基础模型结构DTO
 */
@Data
public class BasicModelMetaDataDTO {

    /**
     * 列名
     */
    private String columnName;

    /**
     * 列中文名
     */
    private String columnChineseName;

    /**
     * 列类型
     */
    private String columnType;

    /**
     * 列长度
     */
    private Integer columnLength;

    /**
     * 列精度
     */
    private Integer columnPrecision;

    /**
     * 列描述
     */
    private String columnDescription;

    /**
     * 尺寸度量
     */
    private String dimensionMetric;

    /**
     * metric分组
     */
    private String metricGroup;

    /**
     * 统计信息
     */
    private String statistics;

    /**
     * 排序
     */
    private int orderNo;

}

