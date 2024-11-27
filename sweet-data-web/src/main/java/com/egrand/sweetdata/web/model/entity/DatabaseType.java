package com.egrand.sweetdata.web.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;

/**
 * 数据库连接类型实体
 */
@TableName("egd_data_database_type")
public class DatabaseType {

  private Long id;
  private String code;
  private String description;


  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }


  public String getCode() {
    return code;
  }

  public void setCode(String code) {
    this.code = code;
  }


  public String getDescription() {
    return description;
  }

  public void setDescription(String description) {
    this.description = description;
  }

}
