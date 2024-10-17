package com.egrand.sweetdata.core.provider.repository.service;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.egrand.sweetdata.core.interceptor.Result;
import com.egrand.sweetdata.core.interceptor.TreeDTO;
import com.egrand.sweetdata.core.provider.repository.entity.SweetRepository;

import java.util.List;

/**
 * 需要第三方资源库实现该接口，Sweet Data调用接口获取第三方资源库数据，用于完成资源库展示和其它业务逻辑实现；
 */
public interface RepositoryProviderService {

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
     * 根据资源库id查询资源库中job作业内容树
     * @param id 资源库ID
     * @param type 对象类型(作业/转换)
     * @return
     * @throws Exception
     */
    TreeDTO<String> findRepTreeById(String id, String type) throws Exception;

    /**
     * 测试连接
     * @param sweetRepository 资源库信息
     */
    void testConnection(SweetRepository sweetRepository);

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
