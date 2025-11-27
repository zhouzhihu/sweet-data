package com.egrand.sweetdata.core.provider.script.validate;

import com.egrand.sweetdata.core.provider.script.FieldValidation;
import com.egrand.sweetdata.core.provider.script.FieldValidationService;

import java.util.Map;

/**
 * 不合法正则表达式校验
 */
public class CheckFieldRegularNotAllowed implements FieldValidationService {

    @Override
    public FieldValidation getFieldValidate(String name, String fieldName, String fieldType, String errorCode,
                                            String errorDescription, Map<String, Object> params) {
        if (null == params || !params.containsKey("regularExpressionNotAllowed"))
            return null;
        FieldValidation fieldValidation = new FieldValidation();
        fieldValidation.setName(name);
        fieldValidation.setFieldName(fieldName);
        fieldValidation.setFieldType(fieldType);
        fieldValidation.setErrorCode(errorCode);
        fieldValidation.setErrorDescription(errorDescription);
        fieldValidation.setRegularExpressionNotAllowed((String) params.get("regularExpressionNotAllowed"));
        return fieldValidation;
    }
}
