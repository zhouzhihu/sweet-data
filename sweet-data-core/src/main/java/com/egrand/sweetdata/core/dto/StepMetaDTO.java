package com.egrand.sweetdata.core.dto;

import com.egrand.sweetdata.core.dto.common.DatabaseMetaDTO;
import lombok.Data;

import java.util.List;

/**
 * 转换步骤实体类
 */
@Data
public class StepMetaDTO implements StepInterface{

    //步骤库
    private List<DatabaseMetaDTO> databaseMetaList;

    //转换数据库列表
    private DatabaseMetaDTO databaseMeta;

    //步骤命令
    private String sql;


}
