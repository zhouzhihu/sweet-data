package com.egrand.sweetdata.kettle.server.script;

import com.egrand.sweetdata.core.provider.script.dto.DiScriptGenerationDTO;
import org.pentaho.di.trans.TransMeta;

/**
 * 同步脚本服务接口
 */
public interface SyncScriptService {

    /**
     * 生成转换脚本
     * @param diScriptGenerationDTO 脚本生成DTO
     * @return
     * @throws Exception
     */
    TransMeta generate(DiScriptGenerationDTO diScriptGenerationDTO) throws Exception;

    /**
     * 判断是否符合运行
     * @param type 类型
     * @return 返回是否符合
     */
    Boolean isMatch(String type);
}
