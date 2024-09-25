package com.egrand.sweetdata.web.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.egrand.sweetdata.web.model.entity.Repository;

import java.util.List;

public interface RepositoryMapper extends BaseMapper<Repository> {
    /**
     * 获取资源库所有ID集合
     * @return
     */
    List<String> listIds();
}
