package com.egrand.sweetdata.core.provider.repository.entity;

import com.egrand.sweetdata.core.provider.database.dto.DatasourceDTO;
import lombok.Data;

@Data
public abstract class SweetRepository {

    /**
     * 获取资源库ID
     * @return
     */
    public abstract String getIdStr();

    /**
     * 获取资源库类型
     * @return
     */
    public abstract String getRepType();

    /**
     * 获取资源库名称
     * @return
     */
    public abstract String getRepName();

    /**
     * 获取资源库基本路径
     * @return
     */
    public abstract String getRepBasePath();

    /**
     * 获取资源库登录用户名
     * @return
     */
    public abstract String getRepUsername();

    /**
     * 获取资源库登录密码
     * @return
     */
    public abstract String getRepPassword();

    /**
     * 获取数据库数据库类型
     * @return
     */
    public abstract String getDbType();

    /**
     * 获取数据库Access
     * @return
     */
    public abstract String getDbAccess();

    /**
     * 获取数据库Host
     * @return
     */
    public abstract String getDbHost();

    /**
     * 获取数据库名称
     * @return
     */
    public abstract String getDbName();

    /**
     * 获取数据库端口
     * @return
     */
    public abstract String getDbPort();

    /**
     * 获取数据库用户名
     * @return
     */
    public abstract String getDbUsername();

    /**
     * 获取数据库库密码
     * @return
     */
    public abstract String getDbPassword();

    /**
     * 转换为数据源对象
     * @return
     */
    public DatasourceDTO toDatasourceDTO() {
        DatasourceDTO datasourceDTO = new DatasourceDTO();
        datasourceDTO.setDsName(this.getRepName());
        datasourceDTO.setDescribe(this.getRepName());
        datasourceDTO.setDsType(this.getDbType());
        datasourceDTO.setPort(this.getDbPort());
        datasourceDTO.setDatabase(this.getDbName());
        datasourceDTO.setDbhost(this.getDbHost());
        datasourceDTO.setDsUsername(this.getDbUsername());
        datasourceDTO.setDsPassword(this.getDbPassword());
        datasourceDTO.setAccess(this.getDbAccess());
        return datasourceDTO;
    }
}
