package com.egrand.sweetdata.core.page;

import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;

/**
 * 查询助手
 * <pre>
 *     包含分页对象和查询条件对象
 * </pre>
 *
 */
@Data
@NoArgsConstructor
public class QueryHelper<T> {

    @Valid
    private T query;
    private Integer page;
    private Integer rows;
}
