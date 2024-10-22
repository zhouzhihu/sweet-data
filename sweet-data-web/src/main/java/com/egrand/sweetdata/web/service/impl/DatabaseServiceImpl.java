package com.egrand.sweetdata.web.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.egrand.sweetdata.core.exception.SweetMessageException;
import com.egrand.sweetdata.core.utils.StringUtil;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.mapper.DatabaseMapper;
import com.egrand.sweetdata.web.model.dto.DatabaseSaveDTO;
import com.egrand.sweetdata.web.model.dto.DatabaseUpdateDTO;
import com.egrand.sweetdata.web.model.entity.Database;
import com.egrand.sweetdata.web.service.DatabaseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Date;
import java.util.List;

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

    @Override
    public Database save(EgdUser egdUser, DatabaseSaveDTO databaseSaveDTO) {
        Database database = BeanUtil.toBean(databaseSaveDTO, Database.class);
        database.setId(StringUtil.generateUniqueId());
        database.setAddTime(new Date());
        database.setAddUser(egdUser.getId());
        database.setEditTime(new Date());
        database.setEditUser(egdUser.getId());
        super.save(database);
        return database;
    }

    @Override
    public Boolean update(EgdUser egdUser, String id, DatabaseUpdateDTO databaseUpdateDTO) {
        Database database = super.getById(id);
        if (database == null) {
            throw new SweetMessageException("数据连接不存在");
        }
        database.setEditTime(new Date());
        database.setEditUser(egdUser.getId());
        BeanUtil.copyProperties(databaseUpdateDTO, database, new CopyOptions().setIgnoreNullValue(true));
        return super.updateById(database);
    }

    @Override
    public Boolean delete(EgdUser egdUser, List<String> ids) {
        return super.removeByIds(ids);
    }

    @Override
    public List<Database> list(EgdUser egdUser) {
        return super.list();
    }

    @Override
    public IPage<Database> page(EgdUser egdUser, Page<Database> page) {
        return this.baseMapper.selectPage(page, new QueryWrapper<>());
    }
}
