package com.egrand.sweetdata.web.model.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(description = "指标库分类VO")
public class DataMetricIndicatorCategoryVO {

    @ApiModelProperty(value = "分类ID")
    private String id;

    @ApiModelProperty(value = "父ID")
    private String parentId;

    @ApiModelProperty(value = "分类名称")
    private String name;

    @ApiModelProperty(value = "分类编码")
    private String code;

    @ApiModelProperty(value = "是否存在子项")
    private boolean hasChildren;
}
