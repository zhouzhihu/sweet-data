package com.egrand.sweetdata.web.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 指标策略实体
 */
@TableName("egd_data_metric_indicator_policy")
@Data
public class DataMetricIndicatorPolicy {

    /**
     * 手工更新
     */
    public static final String RUN_POLICY_MANUAL = "manual";

    /**
     * 周期更新
     */
    public static final String RUN_POLICY_CYCLE = "cycle";

    /**
     * 分页同步
     */
    public static final int SPLIT_PAGE_YES = 1;

    /**
     * 不分页同步
     */
    public static final int SPLIT_PAGE_NO = 0;

    @TableField("indicator_id")
    private Long indicatorId;

    @TableField("repository_id")
    private Long repositoryId;

    @TableField(exist = false)
    private String repositoryName;

    @TableField("dir_id")
    private String dirId;

    @TableField(exist = false)
    private String dirName;

    @TableField("run_policy")
    private String runPolicy;

    @TableField("script_quartz_cron")
    private String scriptQuartzCron;

    @TableField("run_log_level")
    private String runLogLevel;

    @TableField("split_page")
    private int splitPage;

    @TableField("page_limit")
    private Integer pageLimit;

    @TableField("fields")
    private String fields;

    @TableField("pk_fields")
    private String pkFields;

    /**
     * 获取是否分页同步
     * @return
     */
    public Boolean calSplitPage() {
        return this.splitPage == SPLIT_PAGE_YES;
    }

}
