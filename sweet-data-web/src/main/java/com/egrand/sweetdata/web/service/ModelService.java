package com.egrand.sweetdata.web.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.egrand.sweetapi.core.model.PageResult;
import com.egrand.sweetdata.core.provider.script.vo.DiScriptVO;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.model.PageParams;
import com.egrand.sweetdata.web.model.RepositoryUrlInfo;
import com.egrand.sweetdata.web.model.dto.ModelInterfaceRunDTO;
import com.egrand.sweetdata.web.model.dto.ModelSaveDTO;
import com.egrand.sweetdata.web.model.dto.ModelUpdateDTO;
import com.egrand.sweetdata.web.model.dto.ModelUpdatePolicyUpdateDTO;
import com.egrand.sweetdata.web.model.entity.*;

import java.util.List;
import java.util.Map;

/**
 * 模型Service接口
 */
public interface ModelService extends IService<Model> {
    /**
     * 保存数据模型
     * @param egdUser 当前用户
     * @param modelSaveDTO 数据模型信息
     * @return 数据连接
     */
    Model save(EgdUser egdUser, ModelSaveDTO modelSaveDTO);

    /**
     * 批量保存数据模型
     * @param egdUser 当前用户
     * @param modelSaveDTOList 数据模型信息列表
     * @return 数据连接
     */
    List<Model> save(EgdUser egdUser, List<ModelSaveDTO> modelSaveDTOList);

    /**
     * 更新数据模型
     * @param egdUser 当前用户
     * @param id 更新实体ID
     * @param modelUpdateDTO 数据模型信息
     * @return 是否更新成功
     */
    Boolean update(EgdUser egdUser, String id, ModelUpdateDTO modelUpdateDTO);

    /**
     * 删除数据模型
     * @param egdUser 当前用户
     * @param ids 数据模型ID集合
     * @return 是否成功
     */
    Boolean delete(EgdUser egdUser, List<String> ids);

    /**
     * 获取所有数据模型
     * @param egdUser 当前用户
     * @return 数据模型列表
     */
    List<Model> list(EgdUser egdUser);

    /**
     * 获取创建表语句
     * @param egdUser 当前用户
     * @param id 模型ID
     * @return
     */
    String getCreateTableDDL(EgdUser egdUser, String id);

    /**
     * 执行创建表语句
     * @param egdUser 当前用户
     * @param id 模型ID
     * @return
     */
    Boolean executeCreateDDL(EgdUser egdUser, String id);

    /**
     * 执行创建表语句
     * @param egdUser 当前用户
     * @param id 模型ID
     * @param ddl 创建表语句
     * @return
     */
    Boolean executeCreateDDL(EgdUser egdUser, String id, String ddl);

    /**
     * 根据项目分类获取数据模型分页数据
     * @param egdUser 当前用户
     * @param page 分页信息
     * @param categoryId 分类ID
     * @return 分页信息
     */
    IPage<Model> getPageByCategory(EgdUser egdUser, Page<Model> page, String categoryId);

    /**
     * 根据项目分类获取数据模型列表数据
     * @param egdUser 当前用户
     * @param categoryId 分类ID
     * @return 模型列表
     */
    List<Model> listByCategory(EgdUser egdUser, String categoryId);

    /**
     * 根据项目获取数据模型分页数据
     * @param egdUser 当前用户
     * @param page 分页信息
     * @param projectId 项目ID
     * @return 分页信息
     */
    IPage<Model> getPageByProject(EgdUser egdUser, Page<Model> page, String projectId);

    /**
     * 获取预览模型数据列表
     * @param egdUser 当前用户
     * @param id 模型ID
     * @return 模型数据列表
     */
    List<Map<String, Object>> listModelData(EgdUser egdUser, String id);

    /**
     * 获取预览模型数据分页信息
     * @param egdUser 当前用户
     * @param id 模型ID
     * @param pageParams 分页参数
     * @return
     */
    PageResult getModelDataPage(EgdUser egdUser, String id, PageParams pageParams);

    /**
     * 运行接口类数据模型脚本
     * @param egdUser 当前用户
     * @param modelInterfaceRunDTO 接口模型运行参数
     * @return 执行后列名集合
     */
    List<String> runScript(EgdUser egdUser, ModelInterfaceRunDTO modelInterfaceRunDTO);

    /**
     * 运行接口类数据模型脚本
     * @param egdUser 当前用户
     * @param id 模型ID
     * @return 执行后列名集合
     */
    List<String> runScript(EgdUser egdUser, String id);

    /**
     * 获取模型运行状态
     * @param egdUser 当前用户
     * @param id 模型ID
     * @return 模型运行状态
     */
    Script getModelScript(EgdUser egdUser, String id);

    /**
     * 运行一次模型
     * @param egdUser 当前用户
     * @param id 模型ID
     * @return 是否成功
     */
    Boolean runModelScript(EgdUser egdUser, String id);

    /**
     * 获取模型运行情况
     * @param egdUser 当前用户
     * @param id 模型ID
     * @return 模型脚本运行情况
     */
    ScriptMonitor getModelScriptMonitor(EgdUser egdUser, String id);

    /**
     * 获取模型运行情况记录
     * @param egdUser 当前用户
     * @param id 模型ID
     * @return 模型运行情况记录
     */
    List<ScriptRecord> getModelScriptMonitorRecord(EgdUser egdUser, String id);

    /**
     * 获取模型更新策略
     * @param egdUser 当前用户
     * @param id 模型ID
     * @return 模型更新策略
     */
    ModelUpdatePolicy getModelUpdatePolicy(EgdUser egdUser, String id);

    /**
     * 保存模型更新策略
     * @param egdUser 当前用户
     * @param id 模型ID
     * @param modelUpdatePolicyUpdateDTO 模型更新DTO
     * @return 是否成功
     */
    Boolean updateModelUpdatePolicy(EgdUser egdUser, String id, ModelUpdatePolicyUpdateDTO modelUpdatePolicyUpdateDTO);

    /**
     * 自动生成脚本
     * @param egdUser 当前用户
     * @param id 模型ID
     * @return 生成脚本实体
     */
    DiScriptVO generateScript(EgdUser egdUser, String id);

    /**
     * 获取脚本编辑信息
     * @param egdUser 当前用户
     * @param id 模型ID
     * @return 脚本编辑信息
     */
    RepositoryUrlInfo getEncryptionUrl(EgdUser egdUser, String id);

}
