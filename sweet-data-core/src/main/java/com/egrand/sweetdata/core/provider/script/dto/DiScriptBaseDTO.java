package com.egrand.sweetdata.core.provider.script.dto;

import lombok.Data;

/**
 * 脚本基本信息DTO
 */
@Data
public class DiScriptBaseDTO {

    /**
     * 资源库ID
     */
    private String repId;

    /**
     * 目录ID
     */
    private String dirId;

    /**
     * 脚本类型(0:作业；1:转换)
     */
    private String type;
}
