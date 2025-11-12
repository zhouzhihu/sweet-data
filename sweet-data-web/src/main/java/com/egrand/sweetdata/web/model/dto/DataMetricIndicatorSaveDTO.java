package com.egrand.sweetdata.web.model.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@ApiModel(description = "指标模型指标库保存DTO")
public class DataMetricIndicatorSaveDTO {

    @ApiModelProperty(value = "项目ID")
    private Long projectId;

    @ApiModelProperty(value = "指标名称")
    private String indicatorName;

    @ApiModelProperty(value = "指标编码")
    private String indicatorCode;

    @ApiModelProperty(value = "指标描述")
    private String indicatorDescribe;

    @ApiModelProperty(value = "指标分类ID")
    private Long indicatorCategoryId;

    @ApiModelProperty(value = "指标类型(0:考核指标;1:监督指标)")
    private int indicatorType;

    @ApiModelProperty(value = "状态")
    private Integer status;

    @ApiModelProperty(value = "执行频率")
    private String scheduleType;

    @ApiModelProperty(value = "执行时间")
    private String scheduleConf;

    @ApiModelProperty(value = "关联考核指标ID")
    private Long linkIndicatorId;

    @ApiModelProperty(value = "关联考核指标名称")
    private String linkIndicatorName;

    @ApiModelProperty(value = "关联考核指标考核方式")
    private String linkIndicatorType;

    @ApiModelProperty(value = "上级考核指标名称")
    private String linkParentIndicatorName;

    @ApiModelProperty(value = "指标规则集合")
    private List<DataMetricIndicatorRuleDTO> indicatorRuleList;
}
