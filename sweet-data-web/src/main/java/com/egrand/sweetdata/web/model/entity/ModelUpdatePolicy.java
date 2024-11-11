package com.egrand.sweetdata.web.model.entity;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 模型更新策略实体
 */
@TableName("egd_data_model_update_policy")
@Data
public class ModelUpdatePolicy {

    /**
     * 手工更新
     */
    public static final String RUN_POLICY_MANUAL = "manual";

    /**
     * 周期更新
     */
    public static final String RUN_POLICY_CYCLE = "cycle";

    /**
     * 全量更新
     */
    public static final String UPDATE_METHOD_FULL = "full";

    /**
     * 增量更新
     */
    public static final String UPDATE_METHOD_INCREMENT = "increment";

    /**
     * 同步增量数据
     */
    public static final String UPDATE_RANGE_INCREMENT = "increment";

    /**
     * 同步修改数据
     */
    public static final String UPDATE_RANGE_MODIFY = "modify";

    /**
     * 同步删除数据
     */
    public static final String UPDATE_RANGE_DELETE = "delete";

    /**
     * 字段对比
     */
    public static final String INCREMENT_METHOD_FIELD = "field";

    /**
     * 全表对比
     */
    public static final String INCREMENT_METHOD_TABLE = "table";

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

    @TableField("update_method")
    private String updateMethod;

    @TableField("update_range")
    private String updateRange;

    @TableField("increment_method")
    private String incrementMethod;

    @TableField("compare_field")
    private String compareField;

    @TableField("split_page")
    private int splitPage;

    @TableField("page_limit")
    private Integer pageLimit;

    /**
     * 获取是否同步
     * @param range 同步范围标识
     * @return
     */
    public Boolean syncStatus(String range) {
        return StrUtil.isNotEmpty(this.updateRange) && this.updateRange.indexOf(range) != -1;
    }

    /**
     * 获取是否分页同步
     * @return
     */
    public Boolean calSplitPage() {
        return this.splitPage == SPLIT_PAGE_YES;
    }

}
