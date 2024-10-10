package com.egrand.sweetdata.core.provider.database.vo;

import lombok.Data;
import lombok.NoArgsConstructor;
import javax.validation.constraints.NotNull;

/**
 * 步骤字段对象
 */
@Data
@NoArgsConstructor
public class StepFieldVO {

    /**
     * 字段名
     */
    @NotNull
    String filedName;

    /**
     * 字段中文名
     */
    @NotNull
    String filedCname;

}
