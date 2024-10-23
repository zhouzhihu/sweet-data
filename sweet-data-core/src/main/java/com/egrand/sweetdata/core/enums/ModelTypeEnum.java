package com.egrand.sweetdata.core.enums;

import com.egrand.sweetdata.core.enums.base.BaseEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;

/**
 * 数据模型类型枚举
 * relation:关系建模;
 * table:数据库表;
 * sql:sql数据集;
 * file:文件数据集;
 * interface:接口;
 */
@Getter
@AllArgsConstructor
public enum ModelTypeEnum implements BaseEnum<String> {
    /**
     * 关系建模
     */
    RELATION("relation", "关系建模"),
    /**
     * 数据库表
     */
    TABLE("table", "数据库表"),
    /**
     * sql数据集
     */
    SQL("sql", "sql数据集"),
    /**
     * 文件数据集
     */
    FILE("file", "文件数据集"),
    /**
     * 接口
     */
    INTERFACE("interface", "接口");

    private final String code;
    private final String desc;

    public static ModelTypeEnum getEnum(String code) {
        return Arrays.stream(values()).filter(b -> Objects.equals(b.code, code)).findFirst().orElse(null);
    }

    public static String getEnumDesc(String code) {
        ModelTypeEnum e = getEnum(code);
        return e != null ? e.desc : null;
    }
}
