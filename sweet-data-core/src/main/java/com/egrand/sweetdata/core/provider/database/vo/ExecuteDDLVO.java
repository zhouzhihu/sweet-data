package com.egrand.sweetdata.core.provider.database.vo;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 执行建表语句实体类
 */
@Data
public class ExecuteDDLVO {

    /**
     * 数据源id
     */
    @NotBlank
    private String dataSourceId;

    /**
     * ddl
     */
    @NotBlank
    private String ddl;
}
