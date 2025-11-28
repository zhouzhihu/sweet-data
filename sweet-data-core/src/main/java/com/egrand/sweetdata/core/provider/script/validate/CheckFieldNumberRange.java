package com.egrand.sweetdata.core.provider.script.validate;

import com.egrand.sweetdata.core.provider.script.FieldValidation;
import com.egrand.sweetdata.core.provider.script.FieldValidationService;

import java.util.Map;

/**
 * 校验数值范围
 */
public class CheckFieldNumberRange implements FieldValidationService {
    @Override
    public FieldValidation getFieldValidate(String name, String fieldName, String fieldType, String errorCode,
                                            String errorDescription, Map<String, Object> params) {
        if (null == params || !params.containsKey("minimumValue") || !params.containsKey("maximumValue"))
            return null;
        FieldValidation fieldValidation = new FieldValidation();
        fieldValidation.setName(name);
        fieldValidation.setFieldName(fieldName);
        fieldValidation.setFieldType(fieldType);
        fieldValidation.setErrorCode(errorCode);
        fieldValidation.setErrorDescription(errorDescription);
        fieldValidation.setOnlyNumericAllowed(true);
        fieldValidation.setMinimumValue((String)params.get("minimumValue"));
        fieldValidation.setMaximumValue((String)params.get("maximumValue"));
        return fieldValidation;
    }
}
