package com.egrand.sweetdata.kettle.server.script;

import cn.hutool.json.JSONObject;
import com.egrand.sweetdata.core.provider.script.dto.DiScriptGenerationDTO;
import org.pentaho.di.base.AbstractMeta;
import org.pentaho.di.core.database.DatabaseMeta;
import org.pentaho.di.repository.AbstractRepository;
import org.pentaho.di.repository.RepositoryDirectoryInterface;

import java.util.List;

/**
 * 同步脚本服务接口
 */
public interface SyncScriptService {

    /**
     * 生成转换脚本
     * @param abstractRepository 资源库
     * @param directory 资源库目录
     * @param platformDatabaseMeta 数据中台数据库
     * @param sourceDatabaseMeta 源数据库
     * @param targetDatabaseMeta 目标数据库
     * @param diScriptGenerationDTO 脚本生成DTO
     * @return
     * @throws Exception
     */
    AbstractMeta generate(AbstractRepository abstractRepository, RepositoryDirectoryInterface directory, DatabaseMeta platformDatabaseMeta,
                          DatabaseMeta sourceDatabaseMeta,
                          DatabaseMeta targetDatabaseMeta, DiScriptGenerationDTO diScriptGenerationDTO) throws Exception;

    /**
     * 判断是否符合运行
     * @param type 类型
     * @param updateMethod 更新方式(全量更新:full;增量更新:increment)
     * @param syncIncrementData 是否同步增量数据
     * @param syncModifyData 是否同步修改数据
     * @param syncDeleteData 是否同步删除数据
     * @param splitPage 是否分页
     * @return 返回是否符合
     */
    Boolean isMatch(String type, String updateMethod, Boolean syncIncrementData, Boolean syncModifyData, Boolean syncDeleteData, Boolean splitPage);

    /**
     * 脚本扩展配置
     * @return
     */
    JSONObject getScriptExtendedSetting();
}
