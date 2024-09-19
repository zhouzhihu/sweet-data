package com.egrand.sweetdata.web.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.egrand.sweetdata.web.model.entity.Quartz;

/**
 * 定时任务管理业务逻辑层
 *
 */
public interface QuartzService extends IService<Quartz> {
    Page<Quartz> findListByPage(Quartz quartz, Integer page, Integer rows);
}
