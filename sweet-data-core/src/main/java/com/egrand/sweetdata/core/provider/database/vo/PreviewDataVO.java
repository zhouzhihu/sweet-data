package com.egrand.sweetdata.core.provider.database.vo;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 数据预览对象
 */
public class PreviewDataVO {

    /**
     * 数据查询sql
     */
    @NotBlank
    String dataQuerySql;

    /**
     * 查询多少条记录
     */
    @NotNull
    Integer size;

    /**
     * 数据源Id
     */
    @NotNull
    private String dataSourceId;

    public String getDataSourceId() {
        return dataSourceId;
    }

    public void setDataSourceId(String dataSourceId) {
        this.dataSourceId = dataSourceId;
    }

    public String getDataQuerySql() {
        return dataQuerySql;
    }

    public void setDataQuerySql(String dataQuerySql) {
        this.dataQuerySql = dataQuerySql;
    }

    public Integer getSize() {
        return size;
    }

    public void setSize(Integer size) {
        this.size = size;
    }
}
