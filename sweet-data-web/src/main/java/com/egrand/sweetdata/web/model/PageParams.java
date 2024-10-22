package com.egrand.sweetdata.web.model;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@ApiModel(value="分页参数对象", description="分页参数对象")
public class PageParams {

    @ApiModelProperty(value = "页码，默认为1")
    private int page = 1;

    @ApiModelProperty(value = "每页记录数，默认为20")
    private int limit = 20;

    @ApiModelProperty(value = "升序字段，多个用逗号隔开")
    private String ascs;

    @ApiModelProperty(value = "降序字段，多个用逗号隔开")
    private String descs;


    public Page toPage() {
        Page page = new Page<>();
        page.setCurrent(this.getPage());
        page.setSize(this.getLimit());
        String ascs = this.getAscs();
        String descs = this.getDescs();
        if(StrUtil.isNotEmpty(ascs)){
            String[] ascArray = ascs.split(",");
            for(String asc : ascArray){
                page.addOrder(OrderItem.asc(StringUtils.camelToUnderline(asc)));
            }
        }
        if(StrUtil.isNotEmpty(descs)){
            String[] descArray = descs.split(",");
            for(String desc : descArray){
                page.addOrder(OrderItem.desc(StringUtils.camelToUnderline(desc)));
            }
        }
        return page;
    }
}
