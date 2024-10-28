package com.egrand.sweetdata.core.provider.database.dto;

import lombok.Data;
import java.util.List;

/**
 * 数据源输入高级参数.
 */
@Data
public class AdvancedParametersDTO {

    /**
     * 高级参数
     */
    private List<ParameterDTO> advancedParameter;

    /**
     * 选项参数
     */
    private List<ParameterDTO> optionsParameter;

    /**
     * 连接池参数
     */
    private List<ParameterDTO> poolParameter;

    /**
     * 集群参数
     */
    private List<ParameterDTO> clusterParameter;

}
