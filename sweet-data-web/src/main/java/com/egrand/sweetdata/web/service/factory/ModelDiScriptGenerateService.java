package com.egrand.sweetdata.web.service.factory;

import com.egrand.sweetdata.core.exception.SweetMessageException;
import com.egrand.sweetdata.core.provider.script.dto.DiScriptGenerationDTO;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.model.entity.Model;
import com.egrand.sweetdata.web.model.entity.ModelMetaData;
import com.egrand.sweetdata.web.model.entity.ModelUpdatePolicy;

import java.util.List;

/**
 * 模型脚本生成服务接口
 */
public interface ModelDiScriptGenerateService {

    /**
     * 生成代码
     * @param egdUser 当前用户
     * @param model 模型
     * @param modelMetaDataList 模型结构
     * @param modelUpdatePolicy 模型更新策略
     * @return 需要生成模型参数信息
     */
    DiScriptGenerationDTO generate(EgdUser egdUser, Model model, List<ModelMetaData> modelMetaDataList,
                                   ModelUpdatePolicy modelUpdatePolicy) throws SweetMessageException;

    /**
     * 判断是否符合运行
     * @param type 类型
     * @return 返回是否符合
     */
    Boolean isMatch(String type);
}
