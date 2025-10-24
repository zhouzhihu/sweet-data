package com.egrand.sweetdata.core.provider.script.dto;

import com.egrand.sweetdata.core.provider.database.dto.DatasourceDTO;
import com.egrand.sweetdata.core.provider.script.ParameterDefinition;
import lombok.Data;
import java.util.List;

/**
 * 指标脚本DTO
 */
@Data
public class DiScriptIndicatorDTO {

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
     * 中台数据库连接
     */
    private DatasourceDTO platformDatabase;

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
     * 指标脚本参数
     */
    private List<ParameterDefinition> parameterDefinitionList;

    /**
     * 指标脚本规则
     */
    private List<DiScriptIndicatorRuleDTO> diScriptIndicatorRuleDTOList;

    /**
     * 字段列表
     */
    private List<String> fieldList;

    /**
     * 主键字段列表
     */
    private List<String> pkFieldList;
}
