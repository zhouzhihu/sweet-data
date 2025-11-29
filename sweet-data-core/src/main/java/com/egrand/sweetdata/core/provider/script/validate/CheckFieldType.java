package com.egrand.sweetdata.core.provider.script.validate;

import com.egrand.sweetdata.core.provider.script.FieldValidation;
import com.egrand.sweetdata.core.provider.script.FieldValidationService;
import com.egrand.sweetdata.core.utils.DatabaseUtil;

import java.util.Arrays;
import java.util.Map;

/**
 * 校验字段类型
 */
public class CheckFieldType implements FieldValidationService {
    @Override
    public FieldValidation getFieldValidate(String name, String fieldName, String fieldType, String errorCode,
                                            String errorDescription, Map<String, Object> params) {
        if (null == params || !params.containsKey("dataType"))
            return null;
        FieldValidation fieldValidation = new FieldValidation();
        fieldValidation.setName(name);
        fieldValidation.setFieldName(fieldName);
        fieldValidation.setFieldType(fieldType);
        fieldValidation.setErrorCode(errorCode);
        fieldValidation.setErrorDescription(errorDescription);
        fieldValidation.setDataTypeVerified(true);
        fieldValidation.setDataType(Arrays.asList(DatabaseUtil.fieldTypeCodes).indexOf((String)params.get("dataType")));
        return fieldValidation;
    }
}
