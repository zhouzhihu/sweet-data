package com.egrand.sweetdata.kettle.model;

import com.egrand.sweetdata.kettle.utils.StatusCode;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.builder.ReflectionToStringBuilder;

import java.io.Serializable;

/**
 * 接口数据响应对象.
 */
@Setter
@Getter
public class Result<T, A> implements Serializable {

    private String code;

    private String msg;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String sign;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private T content;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private A attachment;

    public Result() {
    }

    public Result(final String code) {
        this.code = code;
    }

    public Result(final String code, final String msg) {
        this.code = code;
        this.msg = msg;
    }

    public Result(final String code, final String msg, final T content) {
        this.code = code;
        this.msg = msg;
        this.content = content;
    }

    /**
     * 成功.
     *
     * @param content 返回内容对象
     * @param <T>     content type
     * @return 返回PrimeResponse对象
     */
    public static <T> Result<T, Object> success(final T content) {
        Result<T, Object> result = new Result<>();
        result.setContent(content);
        result.setCode(StatusCode.CODE_10000.getCode());

        return result;
    }

    /**
     * 成功.
     *
     * @param content 返回内容对象
     * @param message 提示信息
     * @param <T>     content type
     * @return 返回PrimeResponse对象
     */
    public static <T> Result<T, Object> success(final T content, final String message) {
        Result<T, Object> result = new Result<>();
        result.setContent(content);
        result.setMsg(message);
        result.setCode(StatusCode.CODE_10000.getCode());
        return result;
    }

    /**
     * 失败.
     *
     * @param code    状态码
     * @param content 返回内容对象
     * @param message 提示信息
     * @param <T>     content type
     * @return 返回PrimeResponse对象
     */
    public static <T> Result fail(final String code, final T content, final String message) {
        Result<T, Object> result = new Result<>();
        result.setContent(content);
        result.setMsg(message);
        result.setCode(code);
        return result;
    }

    /**
     * 失败.
     *
     * @param code    状态码
     * @param content 返回内容对象
     * @param message 提示信息
     * @param <T>     content type
     * @return 返回PrimeResponse对象
     */
    public static <T> Result fail(final StatusCode code, final T content, final String message) {
        Result<T, Object> result = new Result<>();
        result.setContent(content);
        result.setMsg(message);
        result.setCode(code.getCode());
        return result;
    }

    /**
     * 失败.
     *
     * @param code    状态码
     * @param message 提示信息
     * @param <T>     content type
     * @return 返回PrimeResponse对象
     */
    public static <T> Result fail(final String code, final String message) {
        Result<T, Object> result = new Result<>();
        result.setMsg(message);
        result.setCode(code);
        return result;
    }

    @Override
    public String toString() {
        return ReflectionToStringBuilder.toString(this);
    }

}
