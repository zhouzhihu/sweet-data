package com.egrand.sweetdata.web.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.egrand.sweetdata.web.model.entity.Quartz;

/**
 * 定时策略Service
 */
public interface QuartzService extends IService<Quartz> {
    /**
     * 获取定时策略分页
     * @param quartz 搜索条件
     * @param page 页数
     * @param rows 每页记录数
     * @return
     */
    Page<Quartz> findListByPage(Quartz quartz, Integer page, Integer rows);
}
