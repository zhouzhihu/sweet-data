package com.egrand.sweetdata.core.provider.execute.enums;

import com.egrand.sweetdata.core.enums.base.BaseEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;

/**
 * 脚本类型枚举类
 *
 */
@Getter
@AllArgsConstructor
public enum ScriptTypeEnum implements BaseEnum<String> {
    /**
     * 运行
     */
    JOB("0", "作业"),
    /**
     * 停止
     */
    TRANS("1", "转换");

    private String code;
    private String desc;

    public static ScriptTypeEnum getEnum(String code) {
        return Arrays.stream(values()).filter(b -> Objects.equals(b.code, code)).findFirst().orElse(null);
    }

    public static String getEnumDesc(String code) {
        ScriptTypeEnum e = getEnum(code);
        return e != null ? e.desc : null;
    }
}
