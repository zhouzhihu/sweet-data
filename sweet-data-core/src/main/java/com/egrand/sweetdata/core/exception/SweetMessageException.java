package com.egrand.sweetdata.core.exception;

import com.egrand.sweetdata.core.enums.GlobalStatusEnum;
import com.egrand.sweetdata.core.enums.base.BaseEnum;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.text.MessageFormat;

/**
 * 自定义业务异常类
 */
@EqualsAndHashCode(callSuper = false)
@Data
public class SweetMessageException extends RuntimeException {
    private static final long serialVersionUID = 1950743775280327107L;

    private String errorCode;
    private String errorMsg;

    public SweetMessageException() {
    }

    public SweetMessageException(String errorMsg) {
        this(GlobalStatusEnum.FAIL, errorMsg);
    }

    public SweetMessageException(BaseEnum errorEnum, String errorMsg) {
        super(MessageFormat.format("errorCode:{0}, errorMsg:{1}---->{2}", errorEnum.getCode(), errorEnum.getDesc(), errorMsg));
        this.errorCode = errorEnum.getCode().toString();
        this.errorMsg = errorMsg;
    }

    public SweetMessageException(String errorCode, String errorMsg) {
        super(MessageFormat.format("errorCode:{0}, errorMsg:{1}", errorCode, errorMsg));
        this.errorCode = errorCode;
        this.errorMsg = errorMsg;
    }

    public SweetMessageException(String errorCode, String errorMsg, Throwable cause) {
        super(MessageFormat.format("errorCode:{0}, errorMsg:{1}", errorCode, errorMsg), cause);
        this.errorCode = errorCode;
        this.errorMsg = errorMsg;
    }
}