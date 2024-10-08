package com.egrand.sweetdata.kettle.server.properties;

import com.egrand.sweetdata.kettle.bean.SystemVariablesBean;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

/**
 * 系统变量配置
 *
 */
@ConfigurationProperties(prefix = "kettle.engine.variable")
@Data
public class SystemVariableProperties {

    /**
     * 核心池大小
     */
    private List<SystemVariablesBean> systemVariables;
}
