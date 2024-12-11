package com.egrand.sweetdata.web.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.egrand.sweetdata.core.provider.script.vo.DiScriptVO;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.model.entity.Script;
import com.egrand.sweetdata.web.model.entity.ScriptMonitor;
import com.egrand.sweetdata.web.model.entity.ScriptRecord;

/**
 * 模型脚本服务接口
 */
public interface ModelScriptService {

    /**
     * 自动生成脚本
     * @param egdUser 当前用户
     * @param id 模型ID
     * @return 生成脚本实体
     */
    DiScriptVO generateScript(EgdUser egdUser, Long id);

    /**
     * 自动生成校验脚本
     * @param egdUser 当前用户
     * @param id 模型ID
     * @return 生成校验脚本实体
     */
    DiScriptVO validateScript(EgdUser egdUser, Long id);

    /**
     * 获取模型运行状态
     * @param egdUser 当前用户
     * @param id 模型ID
     * @param modelScriptType 数据模型脚本类型(update:更新脚本;validate:校验脚本)
     * @return 模型运行状态
     */
    Script getModelScript(EgdUser egdUser, Long id, String modelScriptType);

    /**
     * 获取模型运行情况
     * @param egdUser 当前用户
     * @param id 模型ID
     * @param modelScriptType 数据模型脚本类型(update:更新脚本;validate:校验脚本)
     * @return 模型脚本运行情况
     */
    ScriptMonitor getModelScriptMonitor(EgdUser egdUser, Long id, String modelScriptType);

    /**
     * 运行一次模型
     * @param egdUser 当前用户
     * @param id 模型ID
     * @param modelScriptType 数据模型脚本类型(update:更新脚本;validate:校验脚本)
     * @return 是否成功
     */
    Boolean runModelScript(EgdUser egdUser, Long id, String modelScriptType);

    /**
     * 获取模型运行情况记录
     * @param egdUser 当前用户
     * @param id 模型ID
     * @param page 分页信息
     * @param modelScriptType 数据模型脚本类型(update:更新脚本;validate:校验脚本)
     * @return 模型运行情况记录
     */
    IPage<ScriptRecord> getPageByScriptId(EgdUser egdUser, Long id, Page<ScriptRecord> page, String modelScriptType);
}
