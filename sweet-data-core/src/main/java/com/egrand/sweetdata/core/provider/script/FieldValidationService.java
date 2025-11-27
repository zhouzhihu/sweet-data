package com.egrand.sweetdata.core.provider.script;

import java.util.Map;

/**
 * 字段校验接口
 */
public interface FieldValidationService {

    /**
     * 获取字段校验
     * @param name 校验名称
     * @param fieldName 校验字段
     * @param fieldType 校验字段类型
     * @param errorCode 校验错误编码
     * @param errorDescription 校验错误描述
     * @param params 参数
     * @return
     */
    FieldValidation getFieldValidate(String name, String fieldName, String fieldType, String errorCode,
                                     String errorDescription, Map<String, Object> params);
}
