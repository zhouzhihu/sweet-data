package com.egrand.sweetdata.core.provider.database.vo;

import lombok.Data;
import javax.validation.constraints.NotBlank;

/**
 * 字段信息
 */
@Data
public class FieldsInfoVO {

    /**
     * 字段名
     */
    @NotBlank
    private String name;

    /**
     * 字段中文名
     */
    private String nameCn;

    /**
     * 字段类型
     */
    @NotBlank
    private String type;

    /**
     * 字段长度
     */
    @NotBlank
    private int length;

    /**
     * 字段精度
     */
    @NotBlank
    private int precision;
}
