package com.egrand.sweetdata.core.enums;

import lombok.Data;

import java.io.Serializable;

/**
 * 枚举类型对外显示
 */
@Data
public class EnumInfoDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private String code;

    private String value;
}
