package com.egrand.sweetdata.web.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.egrand.sweetdata.web.mapper.DatabaseMapper;
import com.egrand.sweetdata.web.model.entity.Database;
import com.egrand.sweetdata.web.service.DatabaseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 数据库连接Service实现
 */
@Service
public class DatabaseServiceImpl extends ServiceImpl<DatabaseMapper, Database> implements DatabaseService {

    @Autowired
    private DatabaseMapper databaseMapper;

    @Override
    public Database loadByDataSourceId(String name) {
        QueryWrapper<Database> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("name", name);
        return this.databaseMapper.selectOne(queryWrapper);
    }
}
