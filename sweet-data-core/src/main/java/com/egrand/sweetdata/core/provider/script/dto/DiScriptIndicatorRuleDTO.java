package com.egrand.sweetdata.core.provider.script.dto;

import com.egrand.sweetdata.core.provider.database.dto.DatasourceDTO;
import com.egrand.sweetdata.core.provider.script.FieldValidation;
import lombok.Data;

import java.util.LinkedList;
import java.util.List;

/**
 * 指标规则脚本DTO
 */
@Data
public class DiScriptIndicatorRuleDTO {

    /**
     * 查询表SQL
     */
    private String sql;

    /**
     * 查询表分页SQL
     */
    private String pageSql;

    /**
     * 查询表数据总量SQL
     */
    private String totalSql;

    /**
     * 字段校验规则列表
     */
    private LinkedList<List<FieldValidation>> fieldValidationList;

    /**
     * 数据连接
     */
    private DatasourceDTO ruleDatasource;
}
