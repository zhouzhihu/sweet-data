package com.egrand.sweetdata.kettle.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * 项目执行状态
 *
 */
@Builder
@Data
public class TransExecutorDTO {

    private String requestId;

    private String executorId;

    private boolean transFinished;

    private String log;

    private long errors;

    /**
     * 执行的步骤集合
     */
    private List<TransExecutorStepDTO> executorSteps;

}
