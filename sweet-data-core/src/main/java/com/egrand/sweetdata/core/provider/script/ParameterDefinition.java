package com.egrand.sweetdata.core.provider.script;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 工作/转换参数定义
 */
@Data
@AllArgsConstructor
public class ParameterDefinition {
    /**
     * key of this parameter
     */
    public String key;

    /**
     * Default value for this parameter
     */
    public String defaultValue;

    /**
     * Description of the parameter
     */
    public String description;
}
