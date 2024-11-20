package com.egrand.sweetdata.core.page;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.egrand.sweetdata.core.mybatis.CriteriaQuery;
import com.egrand.sweetdata.core.mybatis.QueryToWrapper;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 分页参数对象
 * @param <T>
 */
@Data
@NoArgsConstructor
public class PageParams<T> extends Page<T> implements Serializable {

    /**
     * 页码，默认为1
     */
    private int page = 1;

    /**
     * 每页记录数，默认为20
     */
    private int limit = 20;

    /**
     * 升序字段，多个用逗号隔开
     */
    private String ascs;

    /**
     * 降序字段，多个用逗号隔开
     */
    private String descs;

    /**
     * 搜索条件
     */
    private JSONObject filters;

    /**
     * 显示字段
     */
    private List<String> fieldList;

    public PageParams<T> toPage() {
        super.setCurrent(this.getPage());
        super.setSize(this.getLimit());
        String ascs = this.getAscs();
        String descs = this.getDescs();
        if(StrUtil.isNotEmpty(ascs)){
            String[] ascArray = ascs.split(",");
            for(String asc : ascArray){
                super.addOrder(OrderItem.asc(StringUtils.camelToUnderline(asc)));
            }
        }
        if(StrUtil.isNotEmpty(descs)){
            String[] descArray = descs.split(",");
            for(String desc : descArray){
                super.addOrder(OrderItem.desc(StringUtils.camelToUnderline(desc)));
            }
        }
        return this;
    }

    public <T> CriteriaQuery<T> getQueryWrapper(CriteriaQuery<T> criteriaQuery) {
        CriteriaQuery<T> queryWrapper = (null == criteriaQuery ? new CriteriaQuery<T>() : criteriaQuery);
        if (null != this.filters && !this.filters.isEmpty()) {
            try {
                new QueryToWrapper<T>().parseCondition(queryWrapper, this.filters, "and");
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return queryWrapper;
    }
}
