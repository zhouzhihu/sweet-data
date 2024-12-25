package com.egrand.sweetdata.core.provider.script.vo;

import cn.hutool.json.JSONObject;
import lombok.Data;

/**
 * 生成脚本实体
 */
@Data
public class DiScriptVO {

    /**
     * 脚本关键转换名称，JOB存在多个转换时，指定关键执行转换的名称
     */
    public final static String PRIMARY_TRANS_NAME = "primaryTrans";

    /**
     * 源输出步骤名称，执行转换源输出步骤名称
     */
    public final static String SOURCE_OUTPUT_STEP_NAME = "sourceOutputStep";

    /**
     * 目标输出步骤名称，执行转换目标输出步骤名称
     */
    public final static String TARGET_OUTPUT_STEP_NAME = "targetOutputStep";

    /**
     * 输入步骤名称，执行转换输入步骤名称
     */
    public final static String INPUT_STEP_NAME = "inputStep";

    /**
     * 失败输入步骤名称，执行转换成功失败输入步骤名称
     */
    public final static String ERROR_INPUT_STEP_NAME = "errorInputStep";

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

    /**
     * 脚本扩展配置
     */
    private JSONObject scriptExtendedSetting;
}
