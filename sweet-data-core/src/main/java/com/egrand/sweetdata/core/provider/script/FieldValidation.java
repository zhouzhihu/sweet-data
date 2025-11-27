package com.egrand.sweetdata.core.provider.script;

import lombok.Data;

/**
 * 字段校验实体
 */
@Data
public class FieldValidation {
    /**
     * 校验名称
     */
    private String name;

    /**
     * 校验字段
     */
    private String fieldName;

    /**
     * 校验字段类型
     */
    private String fieldType;

    /**
     * 错误代码
     */
    private String errorCode;

    /**
     * 错误描述
     */
    private String errorDescription;

    /**
     * 运行为空
     */
    private boolean nullAllowed;

    /**
     * 只允许为空
     */
    private boolean onlyNullAllowed;

    /**
     * 只允许数值类型的数据
     */
    private boolean onlyNumericAllowed;

    /**
     * 最大字符串长度
     */
    private String maximumLength;

    /**
     * 最小字符串长度
     */
    private String minimumLength;

    /**
     * 最大值
     */
    private String maximumValue;

    /**
     * 最小值
     */
    private String minimumValue;

    /**
     * 允许的开始字符串
     */
    private String startString;

    /**
     * 允许的结束字符串
     */
    private String endString;

    /**
     * 不允许的开始字符串
     */
    private String startStringNotAllowed;

    /**
     * 不允许的结束字符串
     */
    private String endStringNotAllowed;

    /**
     * 合法数据的正则表达式
     */
    private String regularExpression;

    /**
     * 不合法数据的正则表达式
     */
    private String regularExpressionNotAllowed;

    /**
     * 允许的值
     */
    private String[] allowedValues;

    /**
     * 从其他步骤获得允许的值
     */
    private boolean sourcingValues;

    /**
     * 要读取的步骤
     */
    private String sourcingStepName;

    /**
     * 要读取的字段
     */
    private String sourcingField;

    /**
     * 检验数据类型
     */
    private boolean dataTypeVerified;

    /**
     * 数据类型
     */
    private int dataType;

    /**
     * 转换掩码
     */
    private String conversionMask;

    /**
     * 小数点符号
     */
    private String decimalSymbol;

    /**
     * 分组符号
     */
    private String groupingSymbol;
}
