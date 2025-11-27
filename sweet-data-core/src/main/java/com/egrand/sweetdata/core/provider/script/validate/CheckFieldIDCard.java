package com.egrand.sweetdata.core.provider.script.validate;

import com.egrand.sweetdata.core.provider.script.FieldValidation;
import com.egrand.sweetdata.core.provider.script.FieldValidationService;

import java.util.Map;

/**
 * 身份证号码校验
 */
public class CheckFieldIDCard implements FieldValidationService {

    @Override
    public FieldValidation getFieldValidate(String name, String fieldName, String fieldType, String errorCode,
                                            String errorDescription, Map<String, Object> params) {
        FieldValidation fieldValidation = new FieldValidation();
        fieldValidation.setName(name);
        fieldValidation.setFieldName(fieldName);
        fieldValidation.setFieldType(fieldType);
        fieldValidation.setErrorCode(errorCode);
        fieldValidation.setErrorDescription(errorDescription);
        fieldValidation.setRegularExpression("^[1-9]\\d{5}(18|19|([23]\\d))\\d{2}((0[1-9])|(10|11|12))(([0-2][1-9])|10|20|30|31)\\d{3}[0-9Xx]$");
        return fieldValidation;
    }
}
