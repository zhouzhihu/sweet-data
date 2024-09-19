package com.egrand.sweetdata.web.service;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.IService;
import com.egrand.sweetdata.core.interceptor.Result;
import com.egrand.sweetdata.core.interceptor.TreeDTO;
import com.egrand.sweetdata.core.repository.service.SweetRepositoryService;
import com.egrand.sweetdata.web.model.RepositoryUrlInfo;
import com.egrand.sweetdata.web.model.entity.Repository;
import com.github.pagehelper.PageInfo;
import org.pentaho.di.repository.RepositoryObjectType;

import java.util.List;

public interface RepositoryService extends IService<Repository>, SweetRepositoryService {

    Repository loadById(String id);

    RepositoryUrlInfo getRepositoryUrlInfoById(String id);

    RepositoryUrlInfo getEncryptionUrl(String id, int type, String scriptId);

    List<TreeDTO<String>> findDiCateryByRep(String id) throws Exception;

    Result addCategory(JSONObject json) throws Exception;

    Result<Object> deleteCategory(String dirId, String repId) throws Exception;

    /**
     * 更新目录名称
     *
     * @param json JSON对象，包含目录的repId、dirId和新名称
     * @throws Exception 如果更新目录名称时发生异常
     */
    void updateCategory(JSONObject json) throws Exception;

    void add(Repository repository);

    void delete(String id);

    void deleteBatch(List<String> ids);

    void update(Repository repository);

    PageInfo<Repository> findRepListByPage(Repository repository, Integer page, Integer rows);

    List<Repository> findRepList();

    TreeDTO<String> findRepTreeById(String id, RepositoryObjectType objectType) throws Exception;


    List<TreeDTO<String>> findTransRepTreegridById(String id, String dirPath) throws Exception;

    void testConnection(Repository repository);

//    List<TreeDTO<String>> initTransRep(String id, String dirPath) throws Exception;

    JSONArray getDatabasesByRepId(String id) throws Exception;

    List<String> selectAllRep();

    String createRepository(JSONObject jsonObject) throws Exception;
}
