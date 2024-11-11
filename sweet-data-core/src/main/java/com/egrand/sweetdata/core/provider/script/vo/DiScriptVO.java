package com.egrand.sweetdata.core.provider.script.vo;

import lombok.Data;

/**
 * 生成脚本实体
 */
@Data
public class DiScriptVO {
    /**
     * 脚本ID
     */
    private String scriptId;

    /**
     * 脚本名称
     */
    private String scriptName;

    /**
     * 脚本路径
     */
    private String scriptPath;

    /**
     * 脚本类型(0:作业;1:转换)
     */
    private String scriptType;
}
