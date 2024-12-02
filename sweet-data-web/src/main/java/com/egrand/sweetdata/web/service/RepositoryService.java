package com.egrand.sweetdata.web.service;

import com.alibaba.fastjson.JSONArray;
import com.baomidou.mybatisplus.extension.service.IService;
import com.egrand.sweetdata.core.interceptor.TreeDTO;
import com.egrand.sweetdata.core.provider.repository.dto.RepositoryCategoryOperateDTO;
import com.egrand.sweetdata.core.provider.repository.dto.RepositoryCategoryBaseDTO;
import com.egrand.sweetdata.core.provider.repository.service.SweetRepositoryService;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.model.RepositoryUrlInfo;
import com.egrand.sweetdata.web.model.dto.RepositorySaveDTO;
import com.egrand.sweetdata.web.model.entity.Repository;
import com.github.pagehelper.PageInfo;

import java.util.List;

/**
 * 资源库Service
 */
public interface RepositoryService extends IService<Repository>, SweetRepositoryService {

    /**
     * 加载资源库信息
     * @param id 资源ID
     * @return
     */
    Repository loadById(Long id);

    /**
     * 获取项目资源库信息
     * @param egdUser 当前用户
     * @param projectId 项目ID
     * @return 资源库列表
     */
    List<Repository> getProjectRepository(EgdUser egdUser, Long projectId);

    /**
     * 加载资源库连接信息
     * @param id 资源ID
     * @return
     */
    RepositoryUrlInfo getRepositoryUrlInfoById(Long id);

    /**
     * 添加资源库
     * @param egdUser 当前用户
     * @param repository 资源库信息
     */
    void add(EgdUser egdUser, Repository repository);

    /**
     * 删除资源库
     * @param id 资源库ID
     */
    void delete(Long id);

    /**
     * 更新资源库
     * @param repository 资源库信息
     */
    void update(Repository repository);

    /**
     * 根据条件查询资源库列表
     * @param repository 搜索条件
     * @param page 页码
     * @param rows 每页记录数
     * @return
     */
    PageInfo<Repository> findRepListByPage(Repository repository, Integer page, Integer rows);

    /**
     * 资源库列表
     * @return
     */
    List<Repository> findRepList();

    /**
     * 获取资源库跳转连接
     * @param id 资源库ID
     * @param type 类型（作业/转换）
     * @param scriptId 作业/转换的ID
     * @return
     */
    RepositoryUrlInfo getEncryptionUrl(Long id, int type, String scriptId);

    /**
     * 查询资源库目录树
     * @param repId 资源库ID
     * @return
     * @throws Exception
     */
    List<TreeDTO<String>> findCategoryByRepId(String repId) throws Exception;

    /**
     * 添加目录
     * @param repositoryCategoryOperateDTO 资源库目录操作信息DTO
     * @return 是否成功
     * @throws Exception
     */
    Boolean addCategory(RepositoryCategoryOperateDTO repositoryCategoryOperateDTO) throws Exception;

    /**
     * 通过id删除资源库目录
     * @param repositoryCategoryBaseDTO 资源库目录基础信息DTO
     * @return
     * @throws Exception
     */
    Boolean deleteCategory(RepositoryCategoryBaseDTO repositoryCategoryBaseDTO) throws Exception;

    /**
     * 更新目录名称
     *
     * @param repositoryCategoryOperateDTO 资源库目录操作信息DTO
     * @throws Exception
     */
    Boolean updateCategory(RepositoryCategoryOperateDTO repositoryCategoryOperateDTO) throws Exception;

    /**
     * 根据资源库id查询资源库中job作业内容树
     * @param id 资源库ID
     * @param type 对象类型(作业/转换)
     * @return
     * @throws Exception
     */
    TreeDTO<String> findRepTreeById(Long id, String type) throws Exception;

    /**
     * 测试连接
     * @param repository 资源库信息
     */
    void testConnection(Repository repository) throws Exception;

    /**
     * 获取资源库数据库
     * @param id 资源库ID
     * @return
     * @throws Exception
     */
    JSONArray getDatabasesByRepId(Long id) throws Exception;

    /**
     * 创建资源库
     * @param egdUser 当前用户
     * @param repositorySaveDTO 资源库保存信息
     * @return 是否成功
     * @throws Exception
     */
    Boolean createRepository(EgdUser egdUser, RepositorySaveDTO repositorySaveDTO) throws Exception;

    /**
     * 创建项目资源库
     * @param egdUser 当前用户
     * @param projectId 项目ID
     * @param projectName 项目名称
     * @return 是否成功
     * @throws Exception
     */
    Boolean createProjectRepository(EgdUser egdUser, Long projectId, String projectName) throws Exception;
}
