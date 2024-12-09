package com.egrand.sweetdata.web.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.egrand.sweetdata.core.exception.SweetMessageException;
import com.egrand.sweetdata.core.provider.database.dto.BasicModelDTO;
import com.egrand.sweetdata.core.provider.database.dto.BasicModelMetaDataDTO;
import com.egrand.sweetdata.core.provider.database.service.DataBaseProviderService;
import com.egrand.sweetdata.core.provider.database.service.DatabaseQueryProviderService;
import com.egrand.sweetdata.core.utils.JsonUtils;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.mapper.DatabaseMapper;
import com.egrand.sweetdata.web.model.dto.DatabaseSaveDTO;
import com.egrand.sweetdata.web.model.dto.DatabaseUpdateDTO;
import com.egrand.sweetdata.web.model.entity.Database;
import com.egrand.sweetdata.web.model.vo.TableAndViewVO;
import com.egrand.sweetdata.web.service.DatabaseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 数据库连接Service实现
 */
@Service
public class DatabaseServiceImpl extends ServiceImpl<DatabaseMapper, Database> implements DatabaseService {

    @Autowired
    private DatabaseMapper databaseMapper;

    @Autowired
    private DataBaseProviderService dataBaseProviderService;

    @Autowired
    private DatabaseQueryProviderService databaseQueryProviderService;

    @Override
    public Database loadByDataSourceCode(String code) {
        QueryWrapper<Database> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("code", code);
        return this.databaseMapper.selectOne(queryWrapper);
    }

    @Override
    public Database loadPlatformDatabase() {
        QueryWrapper<Database> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("code", "platform");
        return this.databaseMapper.selectOne(queryWrapper);
    }

    @Override
    public Database save(EgdUser egdUser, DatabaseSaveDTO databaseSaveDTO) {
        Database database = BeanUtil.toBean(databaseSaveDTO, Database.class);
        if (databaseSaveDTO.getDsConnectorSetting() != null) {
            database.setConnectorSetting(JsonUtils.toString(databaseSaveDTO.getDsConnectorSetting()));
        }
        if ("GENERIC".equalsIgnoreCase(databaseSaveDTO.getDbType())) {
            try {
                this.dataBaseProviderService.getDataBaseUrl(database.toDatasourceDTO());
                database.setUrl(databaseSaveDTO.getCustomUrl());
                database.setDriverClassName(databaseSaveDTO.getCustomDriverClass());
            } catch (Exception e) {
                throw new SweetMessageException("数据库连接失败，请检查相关配置！");
            }
        } else {
            String url;
            try {
                url = this.dataBaseProviderService.getDataBaseUrl(database.toDatasourceDTO());
            } catch (Exception e) {
                throw new SweetMessageException("数据库连接失败，请检查相关配置！");
            }
            database.setUrl(url);
        }
        database.setAddTime(new Date());
        database.setAddUser(egdUser.getId());
        database.setAddUserName(egdUser.getNickname());
        database.setEditTime(new Date());
        database.setEditUser(egdUser.getId());
        database.setEditUserName(egdUser.getNickname());
        super.save(database);
        return database;
    }

    @Override
    public Boolean update(EgdUser egdUser, Long id, DatabaseUpdateDTO databaseUpdateDTO) {
        Database database = super.getById(id);
        if (database == null) {
            throw new SweetMessageException("数据连接不存在");
        }
        if (databaseUpdateDTO.getDsConnectorSetting() != null) {
            database.setConnectorSetting(JsonUtils.toString(databaseUpdateDTO.getDsConnectorSetting()));
        } else {
            database.setConnectorSetting("");
        }
        database.setEditTime(new Date());
        database.setEditUser(egdUser.getId());
        database.setEditUserName(egdUser.getNickname());
        BeanUtil.copyProperties(databaseUpdateDTO, database, new CopyOptions().setIgnoreNullValue(true));
        if ("GENERIC".equalsIgnoreCase(databaseUpdateDTO.getDbType())) {
            try {
                database.setUrl(databaseUpdateDTO.getCustomUrl());
                database.setDriverClassName(databaseUpdateDTO.getCustomDriverClass());
                this.dataBaseProviderService.getDataBaseUrl(database.toDatasourceDTO());
            } catch (Exception e) {
                throw new SweetMessageException("数据库连接失败，请检查相关配置！");
            }
        } else {
            String url;
            try {
                url = this.dataBaseProviderService.getDataBaseUrl(database.toDatasourceDTO());
            } catch (Exception e) {
                throw new SweetMessageException("数据库连接失败，请检查相关配置！");
            }
            database.setUrl(url);
        }
        return super.updateById(database);
    }

    @Override
    public Boolean delete(EgdUser egdUser, List<Long> ids) {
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

    @Override
    public Boolean testConnection(EgdUser egdUser, Long id) {
        Database database = super.getById(id);
        if (database == null) {
            throw new SweetMessageException("数据连接不存在");
        }
        try {
            this.dataBaseProviderService.getDataBaseUrl(database.toDatasourceDTO());
            return true;
        } catch (Exception e) {
            throw new SweetMessageException("数据库连接失败，请检查相关配置！");
        }
    }

    @Override
    public List<String> getSchemas(EgdUser egdUser, Long id) {
        Database database = super.getById(id);
        if (database == null) {
            throw new SweetMessageException("数据连接不存在");
        }
        try {
            return this.dataBaseProviderService.getSchemas(database.toDatasourceDTO());
        } catch (Exception e) {
            throw new SweetMessageException(e.getMessage());
        }
    }

    @Override
    public List<String> getTables(EgdUser egdUser, Long id, String schema) {
        Database database = super.getById(id);
        if (database == null) {
            throw new SweetMessageException("数据连接不存在");
        }
        try {
            return this.dataBaseProviderService.getTables(database.toDatasourceDTO(), schema);
        } catch (Exception e) {
            throw new SweetMessageException(e.getMessage());
        }
    }

    @Override
    public List<String> getViews(EgdUser egdUser, Long id, String schema) {
        Database database = super.getById(id);
        if (database == null) {
            throw new SweetMessageException("数据连接不存在");
        }
        try {
            return this.dataBaseProviderService.getViews(database.toDatasourceDTO(), schema);
        } catch (Exception e) {
            throw new SweetMessageException(e.getMessage());
        }
    }

    @Override
    public List<String> getSynonyms(EgdUser egdUser, Long id, String schema) {
        Database database = super.getById(id);
        if (database == null) {
            throw new SweetMessageException("数据连接不存在");
        }
        try {
            return this.dataBaseProviderService.getSynonyms(database.toDatasourceDTO(), schema);
        } catch (Exception e) {
            throw new SweetMessageException(e.getMessage());
        }
    }

    @Override
    public List<String> getProcedures(EgdUser egdUser, Long id) {
        Database database = super.getById(id);
        if (database == null) {
            throw new SweetMessageException("数据连接不存在");
        }
        try {
            return this.dataBaseProviderService.getProcedures(database.toDatasourceDTO());
        } catch (Exception e) {
            throw new SweetMessageException(e.getMessage());
        }
    }

    @Override
    public TableAndViewVO getTableAndView(EgdUser egdUser, Long id, String schema) {
        Database database = super.getById(id);
        if (database == null) {
            throw new SweetMessageException("数据连接不存在");
        }
        TableAndViewVO tableAndViewVO = new TableAndViewVO();
        try {
            tableAndViewVO.setTables(this.dataBaseProviderService.getTables(database.toDatasourceDTO(), schema));
            tableAndViewVO.setViews(this.dataBaseProviderService.getViews(database.toDatasourceDTO(), schema));
        } catch (Exception e) {
            throw new SweetMessageException(e.getMessage());
        }
        return tableAndViewVO;
    }

    @Override
    public BasicModelDTO getTableBasicModel(EgdUser egdUser, Long id, String schema, String tableName) {
        Database database = super.getById(id);
        if (database == null) {
            throw new SweetMessageException("数据连接不存在");
        }
        try {
            return this.dataBaseProviderService.getTableBasicModel(database.toDatasourceDTO(), schema, tableName);
        } catch (Exception e) {
            throw new SweetMessageException(e.getMessage());
        }
    }

    @Override
    public List<BasicModelDTO> getTableBasicModel(EgdUser egdUser, Long id, String schema, List<String> tableNameList) {
        Database database = super.getById(id);
        if (database == null) {
            throw new SweetMessageException("数据连接不存在");
        }
        try {
            return this.dataBaseProviderService.getTableBasicModel(database.toDatasourceDTO(), schema, tableNameList);
        } catch (Exception e) {
            throw new SweetMessageException(e.getMessage());
        }
    }

    @Override
    public List<BasicModelMetaDataDTO> getSqlModelMetaData(EgdUser egdUser, Long id, String sql) {
        Database database = super.getById(id);
        if (database == null) {
            throw new SweetMessageException("数据连接不存在");
        }
        try {
            return this.dataBaseProviderService.getSqlModelMetaData(database.toDatasourceDTO(), sql);
        } catch (Exception e) {
            throw new SweetMessageException(e.getMessage());
        }
    }

    @Override
    public String getTableQuerySql(EgdUser egdUser, Long id, String schema, String tableName) {
        Database database = super.getById(id);
        if (database == null) {
            throw new SweetMessageException("数据连接不存在");
        }
        try {
            return this.dataBaseProviderService.getTableQuerySql(database.toDatasourceDTO(), schema, tableName);
        } catch (Exception e) {
            throw new SweetMessageException(e.getMessage());
        }
    }

    @Override
    public List<Map<String, Object>> query(EgdUser egdUser, Long id, String querySql) {
        Database database = super.getById(id);
        if (database == null) {
            throw new SweetMessageException("数据连接不存在");
        }
        try {
            return this.dataBaseProviderService.query(database.toDatasourceDTO(), querySql);
        } catch (Exception e) {
            throw new SweetMessageException(e.getMessage());
        }
    }

    @Override
    public Boolean dropTable(EgdUser egdUser, Long id, String schema, String tableName) {
        Database database = super.getById(id);
        if (database == null) {
            throw new SweetMessageException("数据连接不存在");
        }
        try {
            return this.dataBaseProviderService.dropTable(database.toDatasourceDTO(), schema, tableName);
        } catch (Exception e) {
            throw new SweetMessageException(e.getMessage());
        }
    }

    @Override
    public String getCountSql(String code, String sql) {
        Database database = this.loadByDataSourceCode(code);
        if (database == null) {
            throw new SweetMessageException("数据连接不存在");
        }
        return this.databaseQueryProviderService.getCountSql(database.getUrl(), sql);
    }

    @Override
    public String getPageSql(String code, String sql) {
        Database database = this.loadByDataSourceCode(code);
        if (database == null) {
            throw new SweetMessageException("数据连接不存在");
        }
        return this.databaseQueryProviderService.getPageSql(database.getUrl(), sql);
    }

    @Override
    public String getCountSqlByJdbcUrl(String jdbcUrl, String sql) {
        return this.databaseQueryProviderService.getCountSql(jdbcUrl, sql);
    }

    @Override
    public String getPageSqlByJdbcUrl(String jdbcUrl, String sql) {
        return this.databaseQueryProviderService.getPageSql(jdbcUrl, sql);
    }
}
