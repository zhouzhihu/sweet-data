package com.egrand.sweetdata.core.provider.script.dto;

import lombok.Data;

/**
 * 脚本保存DTO
 */
@Data
public class DiScriptUpdateDTO extends DiScriptSaveDTO {

    /**
     * 脚本ID
     */
    private String scriptId;
}
