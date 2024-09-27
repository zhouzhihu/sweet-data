package com.egrand.sweetdata.web.service;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.IService;
import com.egrand.sweetdata.core.interceptor.Result;
import com.egrand.sweetdata.core.interceptor.TreeDTO;
import com.egrand.sweetdata.core.repository.service.SweetRepositoryService;
import com.egrand.sweetdata.web.model.EgdUser;
import com.egrand.sweetdata.web.model.RepositoryUrlInfo;
import com.egrand.sweetdata.web.model.entity.Repository;
import com.github.pagehelper.PageInfo;
import org.pentaho.di.repository.RepositoryObjectType;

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
    Repository loadById(String id);

    /**
     * 加载资源库连接信息
     * @param id 资源ID
     * @return
     */
    RepositoryUrlInfo getRepositoryUrlInfoById(String id);

    /**
     * 获取资源库跳转连接
     * @param id 资源库ID
     * @param type 类型（作业/转换）
     * @param scriptId 作业/转换的ID
     * @return
     */
    RepositoryUrlInfo getEncryptionUrl(String id, int type, String scriptId);

    /**
     * 查询资源库目录树
     * @param id 资源库ID
     * @return
     * @throws Exception
     */
    List<TreeDTO<String>> findDiCateryByRep(String id) throws Exception;

    /**
     * 添加目录
     * @param json 目录信息
     * @return
     * @throws Exception
     */
    Result addCategory(JSONObject json) throws Exception;

    /**
     * 通过id删除资源库目录
     * @param dirId 目录ID
     * @param repId 资源库ID
     * @return
     * @throws Exception
     */
    Result<Object> deleteCategory(String dirId, String repId) throws Exception;

    /**
     * 更新目录名称
     *
     * @param json JSON对象，包含目录的repId、dirId和新名称
     * @throws Exception 如果更新目录名称时发生异常
     */
    void updateCategory(JSONObject json) throws Exception;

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
    void delete(String id);

    /**
     * 批量删除资源库
     * @param ids 资源库ID集合
     */
    void deleteBatch(List<String> ids);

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
     * 根据资源库id查询资源库中job作业内容树
     * @param id 资源库ID
     * @param objectType 对象类型(作业/转换)
     * @return
     * @throws Exception
     */
    TreeDTO<String> findRepTreeById(String id, RepositoryObjectType objectType) throws Exception;

    /**
     * 根据资源库id查询资源库中job作业内容树,根据树形表格来封装数据
     * @param id 资源库ID
     * @param dirPath 目录路径
     * @return
     * @throws Exception
     */
    List<TreeDTO<String>> findTransRepTreegridById(String id, String dirPath) throws Exception;

    /**
     * 测试连接
     * @param repository 资源库信息
     */
    void testConnection(Repository repository);

//    List<TreeDTO<String>> initTransRep(String id, String dirPath) throws Exception;

    /**
     * 获取资源库数据库
     * @param id 资源库ID
     * @return
     * @throws Exception
     */
    JSONArray getDatabasesByRepId(String id) throws Exception;

    /**
     * 创建资源库
     * @param jsonObject 资源库信息
     * @return
     * @throws Exception
     */
    String createRepository(JSONObject jsonObject) throws Exception;
}
