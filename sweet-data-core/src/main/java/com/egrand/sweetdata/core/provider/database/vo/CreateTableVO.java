package com.egrand.sweetdata.core.provider.database.vo;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * 建表实体类
 */
@Data
public class CreateTableVO {

    /**
     * 数据源名称
     */
    @NotBlank
    private String databaseName;

    /**
     * 表的schema
     */
    private String schema;

    /**
     * 表名
     */
    @NotBlank
    private String tableName;

    /**
     * 主/技术键字段的名称
     */
    private String pk;

    /**
     * 技术键字段的名称
     */
    private String tk;

    /**
     * 如果需要对主键使用自动递增字段，则为true
     */
    @NotBlank
    private boolean use_autoinc;

    /**
     * 在语句中附加分号
     */
    @NotBlank
    private boolean semicolon;

    /**
     * 字段信息
     */
    @NotBlank
    List<FieldsInfoVO> fieldsInfos;

}
