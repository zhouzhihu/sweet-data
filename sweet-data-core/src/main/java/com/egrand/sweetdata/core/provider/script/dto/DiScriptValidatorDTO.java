package com.egrand.sweetdata.core.provider.script.dto;

import com.egrand.sweetdata.core.provider.database.dto.DatasourceDTO;
import com.egrand.sweetdata.core.provider.script.FieldValidation;
import com.egrand.sweetdata.core.provider.script.ParameterDefinition;
import lombok.Data;
import java.util.List;
import java.util.Map;

/**
 * 脚本校验DTO
 */
@Data
public class DiScriptValidatorDTO {

    /**
     * 资源库ID
     */
    private String repId;

    /**
     * 目录ID
     */
    private String dirId;

    /**
     * 脚本名称
     */
    private String name;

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
    private List<FieldValidation> fieldValidationList;

    /**
     * 字段列表
     */
    private List<String> fieldList;

    /**
     * 需要的数据连接
     */
    private Map<String, DatasourceDTO> datasourceDTOList;

    /**
     * 校验成功表schema
     */
    private String validateSuccessTableSchema;

    /**
     * 校验成功表名
     */
    private String validateSuccessTableName;

    /**
     * 校验失败表schema
     */
    private String validateFailedTableSchema;

    /**
     * 校验失败表名
     */
    private String validateFailedTableName;

    /**
     * 批量提交个数
     */
    private int commitSize;

    /**
     * 脚本参数
     */
    private List<ParameterDefinition> parameterDefinitionList;
}
