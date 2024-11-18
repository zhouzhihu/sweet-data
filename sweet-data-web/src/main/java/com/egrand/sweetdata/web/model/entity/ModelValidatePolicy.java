package com.egrand.sweetdata.web.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 模型校验策略实体
 */
@TableName("egd_data_model_validate_policy")
@Data
public class ModelValidatePolicy {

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

    @TableField("model_id")
    private String modelId;

    @TableField("repository_id")
    private String repositoryId;

    @TableField(exist = false)
    private String repositoryName;

    @TableField("dir_id")
    private String dirId;

    @TableField(exist = false)
    private String dirName;

    @TableField("run_policy")
    private String runPolicy;

    @TableField("script_quartz")
    private String scriptQuartz;

    @TableField("run_log_level")
    private String runLogLevel;

    @TableField("split_page")
    private int splitPage;

    @TableField("page_limit")
    private Integer pageLimit;

    /**
     * 获取是否分页同步
     * @return
     */
    public Boolean calSplitPage() {
        return this.splitPage == SPLIT_PAGE_YES;
    }

}
