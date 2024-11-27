package com.egrand.sweetdata.web.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 定时策略实体
 */
@Data
@TableName("egd_data_quartz")
public class Quartz {

  @TableField("id")
  private Long id;

  @TableField("quartz_description")
  private String quartzDescription;

  @TableField("quartz_cron")
  private String quartzCron;

}
