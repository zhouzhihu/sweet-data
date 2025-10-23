package com.egrand.sweetdata.core.provider.script;

import com.egrand.sweetdata.core.interceptor.TreeDTO;
import com.egrand.sweetdata.core.provider.script.dto.*;
import com.egrand.sweetdata.core.provider.script.vo.DiScriptVO;

import java.util.List;

/**
 * 需要第三方脚本实现该接口，Sweet Data调用接口获取第三方脚本数据，用于完成脚本展示和其它业务逻辑实现；
 */
public interface ScriptProviderService {
    /**
     * 添加转换或作业
     * @param diScriptSaveDTO 脚本保存DTO
     * @return 返回保存实体的ID
     * @throws Exception
     */
    String add(DiScriptSaveDTO diScriptSaveDTO) throws Exception;

    /**
     * 更新转换或作业
     * @param diScriptUpdateDTO 脚本更新DTO
     * @throws Exception
     */
    void update(DiScriptUpdateDTO diScriptUpdateDTO) throws Exception;

    /**
     * 移动转换或作业
     * @param diScriptMoveDTO 脚本移动DTO
     * @return
     * @throws Exception
     */
    Boolean move(DiScriptMoveDTO diScriptMoveDTO) throws Exception;

    /**
     * 根据给定的repId、id和type删除一个转换或作业
     *
     * @param repId 仓库的标识符
     * @param id    要删除的对象的标识符
     * @param type  要删除的对象的类型（"TRANS"表示转换，其他值表示作业）
     * @throws Exception 如果删除过程中发生错误
     */
    void delete(String repId, String id, String type) throws Exception;

    /**
     * 查询资源库目录下的转换或作业
     * @param repId     资源库ID
     * @param categoryId 分类ID
     * @return
     */
    List<TreeDTO<String>> findDiScriptByCategoryId(String repId, String categoryId);

    /**
     * 生成脚本
     * @param diScriptGenerationDTO 脚本自动生成DTO
     * @return 返回生成脚本对象
     * @throws Exception
     */
    DiScriptVO generation(DiScriptGenerationDTO diScriptGenerationDTO) throws Exception;

    /**
     * 生成校验脚本
     * @param diScriptValidatorDTO 脚本校验生成DTO
     * @return 返回生成脚本对象
     * @throws Exception
     */
    DiScriptVO generationValidate(DiScriptValidatorDTO diScriptValidatorDTO) throws Exception;

    /**
     * 生成指标脚本
     * @param diScriptIndicatorDTO 指标脚本生成DTO
     * @return 返回生成脚本对象
     * @throws Exception
     */
    DiScriptVO generationIndicator(DiScriptIndicatorDTO diScriptIndicatorDTO) throws Exception;
}
