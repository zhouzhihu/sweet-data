package com.egrand.sweetdata.core.provider.script.validate;

import cn.hutool.core.util.StrUtil;
import com.egrand.sweetdata.core.provider.script.FieldValidation;
import com.egrand.sweetdata.core.provider.script.FieldValidationService;
import com.egrand.sweetdata.core.utils.DatabaseUtil;

import java.util.Arrays;
import java.util.Map;

/**
 * 校验字段允许的值
 */
public class CheckFieldAllowedValues implements FieldValidationService {
    @Override
    public FieldValidation getFieldValidate(String name, String fieldName, String fieldType, String errorCode,
                                            String errorDescription, Map<String, Object> params) {
        if (null == params || !params.containsKey("allowedValues") || StrUtil.isEmpty(params.get("allowedValues").toString()))
            return null;
        FieldValidation fieldValidation = new FieldValidation();
        fieldValidation.setName(name);
        fieldValidation.setFieldName(fieldName);
        fieldValidation.setFieldType(fieldType);
        fieldValidation.setErrorCode(errorCode);
        fieldValidation.setErrorDescription(errorDescription);
        fieldValidation.setDataType(Arrays.asList(DatabaseUtil.fieldTypeCodes).indexOf(fieldType));
        fieldValidation.setAllowedValues(params.get("allowedValues").toString().split(","));
        return fieldValidation;
    }
}
