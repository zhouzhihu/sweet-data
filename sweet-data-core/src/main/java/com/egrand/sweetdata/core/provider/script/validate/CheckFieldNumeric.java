package com.egrand.sweetdata.core.provider.script.validate;

import com.egrand.sweetdata.core.provider.script.FieldValidation;
import com.egrand.sweetdata.core.provider.script.FieldValidationService;

import java.util.Map;

/**
 * 校验只能是数值
 */
public class CheckFieldNumeric implements FieldValidationService {
    @Override
    public FieldValidation getFieldValidate(String name, String fieldName, String fieldType, String errorCode,
                                            String errorDescription, Map<String, Object> params) {
        FieldValidation fieldValidation = new FieldValidation();
        fieldValidation.setName(name);
        fieldValidation.setFieldName(fieldName);
        fieldValidation.setFieldType(fieldType);
        fieldValidation.setErrorCode(errorCode);
        fieldValidation.setErrorDescription(errorDescription);
        fieldValidation.setOnlyNumericAllowed(true);
        return fieldValidation;
    }
}
