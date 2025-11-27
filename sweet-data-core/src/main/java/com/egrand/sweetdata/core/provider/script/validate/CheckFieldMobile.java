package com.egrand.sweetdata.core.provider.script.validate;

import com.egrand.sweetdata.core.provider.script.FieldValidation;
import com.egrand.sweetdata.core.provider.script.FieldValidationService;

import java.util.Map;

/**
 * 手机号码校验
 */
public class CheckFieldMobile implements FieldValidationService {

    @Override
    public FieldValidation getFieldValidate(String name, String fieldName, String fieldType, String errorCode,
                                            String errorDescription, Map<String, Object> params) {
        FieldValidation fieldValidation = new FieldValidation();
        fieldValidation.setName(name);
        fieldValidation.setFieldName(fieldName);
        fieldValidation.setFieldType(fieldType);
        fieldValidation.setErrorCode(errorCode);
        fieldValidation.setErrorDescription(errorDescription);
        fieldValidation.setRegularExpression("^1[3-9]\\d{9}$");
        return fieldValidation;
    }
}
