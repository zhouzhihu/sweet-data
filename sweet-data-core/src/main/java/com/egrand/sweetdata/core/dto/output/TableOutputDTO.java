package com.egrand.sweetdata.core.dto.output;

import com.egrand.sweetdata.core.dto.StepInterface;
import com.egrand.sweetdata.core.dto.common.DatabaseMetaDTO;
import lombok.Data;

@Data
public class TableOutputDTO implements StepInterface {

    //唯一ID
    private String id;

    //表输出
    private String name;

    //转换数据库列表
    private DatabaseMetaDTO databaseMeta;

    //输出表
    private String tableName;

    //提交记录数量
    private String commitSize;

    //裁剪表
    private boolean truncateTable;
}
