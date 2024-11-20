package com.egrand.sweetdata.web.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.egrand.sweetdata.web.model.entity.Model;
import org.apache.ibatis.annotations.Param;

public interface ModelMapper extends BaseMapper<Model> {
    Page<Model> getPageByProject(@Param("page") Page<Model> page, String projectId);
}
