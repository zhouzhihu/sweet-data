package com.egrand.sweetdata.core.provider.database.vo;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 预览数据下载
 */
public class PreviewDownloadVO {

    /**
     * 数据查询sql
     */
    @NotBlank
    String dataQuerySql;

    /**
     * 下载的excel名称
     */
    @NotBlank
    private String fileName;

    /**
     * 数据源名称
     */
    @NotBlank
    private String databaseName;

    /**
     * 步骤字段数组
     */
    @NotNull
    private StepFieldVO[] stepFields;

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getDataQuerySql() {
        return dataQuerySql;
    }

    public void setDataQuerySql(String dataQuerySql) {
        this.dataQuerySql = dataQuerySql;
    }

    public String getDatabaseName() {
        return databaseName;
    }

    public void setDatabaseName(String databaseName) {
        this.databaseName = databaseName;
    }

    public StepFieldVO[] getStepFields() {
        return stepFields;
    }

    public void setStepFields(StepFieldVO[] stepFields) {
        this.stepFields = stepFields;
    }
}
