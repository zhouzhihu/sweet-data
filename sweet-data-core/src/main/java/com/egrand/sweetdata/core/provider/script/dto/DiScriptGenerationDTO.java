package com.egrand.sweetdata.core.provider.script.dto;

import com.egrand.sweetdata.core.provider.database.dto.DatasourceDTO;
import com.egrand.sweetdata.core.provider.script.ParameterDefinition;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 脚本生成DTO
 */
@Data
public class DiScriptGenerationDTO {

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
     * 脚本
     */
    private String modelType;

    /**
     * 需要的数据连接
     */
    private Map<String, DatasourceDTO> datasourceDTOList;

    /**
     * 源数据同步SQL语句
     */
    private String sourceEtlSql;

    /**
     * 源数据分页同步SQL语句
     */
    private String sourceEtlPageSql;

    /**
     * 源数据计算总数同步SQL语句
     */
    private String sourceEtlTotalSql;

    /**
     * 目标表schema
     */
    private String targetTableSchema;

    /**
     * 目标表名
     */
    private String targetTableName;

    /**
     * 字段列表
     */
    private List<String> fieldList;

    /**
     * 字段类型列表
     */
    private List<String> fieldTypeList;

    /**
     * 字段格式列表
     */
    private List<String> fieldFormatList;

    /**
     * 匹配字段列表
     */
    private List<String> matchFieldList;

    /**
     * 更新方式
     */
    private String updateMethod;

    /**
     * 是否同步增量数据
     */
    private Boolean syncIncrementData;

    /**
     * 是否同步修改数据
     */
    private Boolean syncModifyData;

    /**
     * 是否同步删除数据
     */
    private Boolean syncDeleteData;

    /**
     * 是否分页
     */
    private Boolean splitPage;

    /**
     * 分页记录数
     */
    private Integer pageLimit;

    /**
     * 脚本参数
     */
    private List<ParameterDefinition> parameterDefinitionList;
}
