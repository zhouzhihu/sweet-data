package com.egrand.sweetdata.kettle.dto;

import com.egrand.sweetdata.core.dto.TransExecutorStepDTO;
import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 项目执行状态
 *
 */
@Builder
@Data
public class ExecutorDTO {

    private String requestId;

    private String executorId;

    private boolean finished;

    private String log;

    private long errors;

    /**
     * 执行的步骤集合
     */
    private Map<String, List<TransExecutorStepDTO>> executorSteps;

}
