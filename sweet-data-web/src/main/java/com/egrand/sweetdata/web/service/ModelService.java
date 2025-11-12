package com.egrand.sweetdata.web.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.egrand.sweetapi.core.model.PageResult;
import com.egrand.sweetdata.core.interceptor.Result;
import com.egrand.sweetdata.core.provider.script.vo.DiScriptVO;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.core.page.PageParams;
import com.egrand.sweetdata.web.model.RepositoryUrlInfo;
import com.egrand.sweetdata.web.model.dto.ModelInterfaceRunDTO;
import com.egrand.sweetdata.web.model.dto.ModelSaveDTO;
import com.egrand.sweetdata.web.model.dto.ModelUpdateDTO;
import com.egrand.sweetdata.web.model.entity.*;
import com.egrand.sweetdata.web.model.vo.ModelVO;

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
    Boolean update(EgdUser egdUser, Long id, ModelUpdateDTO modelUpdateDTO);

    /**
     * 删除数据模型
     * @param egdUser 当前用户
     * @param ids 数据模型ID集合
     * @return 是否成功
     */
    Boolean delete(EgdUser egdUser, List<Long> ids);

    /**
     * 加载模型信息
     * @param egdUser 当前用户
     * @param id 模型ID
     * @return 模型相关信息
     */
    ModelVO getById(EgdUser egdUser, Long id);

    /**
     * 获取所有数据模型
     * @param egdUser 当前用户
     * @return 数据模型列表
     */
    List<Model> list(EgdUser egdUser);

    /**
     * 根据项目分类获取数据模型分页数据
     * @param egdUser 当前用户
     * @param page 分页信息
     * @param categoryId 分类ID
     * @return 分页信息
     */
    IPage<Model> getPageByCategory(EgdUser egdUser, PageParams<Model> page, Long categoryId);

    /**
     * 根据项目分类获取数据模型列表数据
     * @param egdUser 当前用户
     * @param categoryId 分类ID
     * @return 模型列表
     */
    List<Model> listByCategory(EgdUser egdUser, Long categoryId);

    /**
     * 根据项目获取数据模型分页数据
     * @param egdUser 当前用户
     * @param page 分页信息
     * @param projectId 项目ID
     * @return 分页信息
     */
    IPage<Model> getPageByProject(EgdUser egdUser, Page<Model> page, Long projectId);

    /**
     * 运行接口类数据模型脚本获取列名
     * @param egdUser 当前用户
     * @param modelInterfaceRunDTO 接口模型运行参数
     * @return 执行后列名集合
     */
    List<String> runScript(EgdUser egdUser, ModelInterfaceRunDTO modelInterfaceRunDTO);

    /**
     * 运行接口类数据模型脚本获取列名
     * @param egdUser 当前用户
     * @param id 模型ID
     * @return 执行后列名集合
     */
    List<String> runScript(EgdUser egdUser, Long id);

    /**
     * 运行接口类数据模型脚本获取记录总数
     * @param id 模型ID
     * @param parameters 请求参数
     * @return 执行后列名集合
     */
    Result runScript(Long id, Map<String, Object> parameters);

    /**
     * 获取脚本编辑信息
     * @param egdUser 当前用户
     * @param id 模型ID
     * @param modelScriptType 数据模型脚本类型(update:更新脚本;validate:校验脚本)
     * @return 脚本编辑信息
     */
    RepositoryUrlInfo getEncryptionUrl(EgdUser egdUser, Long id, String modelScriptType);

    /**
     * 获取模型查询SQL
     * @param model 模型
     * @param modelMetaDataList 模型结构
     * @return
     */
    String getModelSelectSQL(Model model, List<ModelMetaData> modelMetaDataList);

}
