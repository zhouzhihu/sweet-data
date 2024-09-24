package com.egrand.sweetdata.web.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.egrand.sweetdata.web.mapper.QuartzMapper;
import com.egrand.sweetdata.web.model.entity.Quartz;
import com.egrand.sweetdata.web.service.QuartzService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 定时策略Service实现
 */
@Service
public class QuartzServiceImpl extends ServiceImpl<QuartzMapper, Quartz> implements QuartzService {

    @Autowired
    QuartzMapper quartzMapper;


    public Page<Quartz> findListByPage(Quartz quartz, Integer page, Integer rows) {
        QueryWrapper<Quartz> queryWrapper = new QueryWrapper<>();
        if (quartz != null) {
            queryWrapper.orderByDesc("edit_time");
            queryWrapper.like("QUARTZ_DESCRIPTION", quartz.getQuartzDescription());
        }
        Page<Quartz> result = quartzMapper.selectPage(new Page<>(page, rows), queryWrapper);
        return result;
    }
}
