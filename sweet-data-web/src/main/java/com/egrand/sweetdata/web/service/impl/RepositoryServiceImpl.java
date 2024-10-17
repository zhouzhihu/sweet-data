package com.egrand.sweetdata.web.service.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.egrand.sweetdata.core.provider.repository.entity.SweetRepository;
import com.egrand.sweetdata.core.provider.repository.service.RepositoryProviderService;
import com.egrand.sweetdata.web.model.vo.RepositoryVO;
import com.egrand.sweetdata.kettle.server.properties.SweetKettleProperties;
import com.egrand.sweetdata.core.interceptor.Result;
import com.egrand.sweetdata.core.interceptor.TreeDTO;
import com.egrand.sweetdata.core.utils.BeanUtil;
import com.egrand.sweetdata.core.utils.FileUtil;
import com.egrand.sweetdata.core.utils.StringUtil;
import com.egrand.sweetdata.web.mapper.RepositoryMapper;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.model.RepositoryUrlInfo;
import com.egrand.sweetdata.web.model.entity.Repository;
import com.egrand.sweetdata.web.service.RepositoryService;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.*;

/**
 * 资源库Service实现
 */
@Service
public class RepositoryServiceImpl extends ServiceImpl<RepositoryMapper, Repository> implements RepositoryService {

    @Autowired
    private RepositoryMapper repRepository;

    @Autowired
    private SweetKettleProperties sweetKettleProperties;

    @Autowired
    private RepositoryProviderService repositoryProviderService;

    public Repository loadById(String id) {
        return repRepository.selectById(id);
    }

    @Override
    public SweetRepository loadRepositoryById(String id) {
        return repRepository.selectById(id);
    }

    @Override
    public RepositoryUrlInfo getRepositoryUrlInfoById(String id) {
        Repository kRepository = repRepository.selectById(id);
        RepositoryUrlInfo repDto = null;
        if (kRepository != null) {
            repDto = BeanUtil.copyProperties(kRepository, RepositoryUrlInfo.class);
        }
        repDto.setUrl(sweetKettleProperties.getSpoonUrl());
        return repDto;
    }

    @Override
    public RepositoryUrlInfo getEncryptionUrl(String id, int type, String scriptId) {
        // 通过id查询KRepository对象
        Repository kRepository = repRepository.selectById(id);

        // 创建DiRespository对象
        RepositoryUrlInfo repDto = null;

        // 如果KRepository对象不为空，则将其属性复制到repDto对象中
        if (kRepository != null) {
            repDto = BeanUtil.copyProperties(kRepository, RepositoryUrlInfo.class);
        }

        // 构建加密URL
        String encryptionUrl = "rep=" + repDto.getRepName() + "&user=" + repDto.getRepUsername() + "&pass=" + repDto.getRepPassword();

        // 根据类型添加脚本id
        if (type == 1) {
            encryptionUrl = encryptionUrl + "&trans=" + scriptId;
        } else {
            encryptionUrl = encryptionUrl + "&job=" + scriptId;
        }

        // 清空密码和用户名
        repDto.setRepPassword("");
        repDto.setRepUsername("");

        // 加密URL
        //encryptionUrl = SecUtil.encrypt(encryptionUrl.trim());

        // 设置最终的URL地址
        repDto.setUrl(sweetKettleProperties.getSpoonUrl() + "?" + encryptionUrl);

        // 返回加密后的DiRespository对象
        return repDto;
    }

    @Override
    public List<TreeDTO<String>> findDiCateryByRep(String id) throws Exception {
        return this.repositoryProviderService.findDiCateryByRep(id);
    }

    @Override
    public Result addCategory(JSONObject json) throws Exception {
        return this.repositoryProviderService.addCategory(json);
    }

    @Override
    public Result<Object> deleteCategory(String dirId, String repId) throws Exception {
        return this.repositoryProviderService.deleteCategory(dirId, repId);
    }

    @Override
    public void updateCategory(JSONObject json) throws Exception {
        this.repositoryProviderService.updateCategory(json);
    }

    public void add(EgdUser egdUser, Repository repository) {
        repository.setId(StringUtil.generateUniqueId());
        repository.setAddTime(new Date());
        repository.setAddUser(egdUser.getId());
        repository.setEditTime(new Date());
        repository.setEditUser(egdUser.getId());
        // 添加资源库
        repository.setRepBasePath(FileUtil.replaceSeparator(repository.getRepBasePath()));
        repRepository.insert(repository);
    }

    public void delete(String id) {
        repRepository.deleteById(id);
    }

    public void update(Repository repository) {
        repRepository.updateById(repository);
    }

    public PageInfo<Repository> findRepListByPage(Repository repository, Integer page, Integer rows) {
        LambdaQueryWrapper<Repository> queryWrapper = new LambdaQueryWrapper<>();
        if (repository != null) {
            queryWrapper.orderByDesc(Repository::getEditTime);
            queryWrapper.eq(Repository::getRepName, repository.getRepName());
        }
        List<Repository> kRepositories = repRepository.selectList(queryWrapper);
        PageInfo<Repository> pageInfo = new PageInfo<>(kRepositories);
        return pageInfo;
    }

    public List<Repository> findRepList() {
        return repRepository.selectList(new QueryWrapper<>());
    }

    public TreeDTO<String> findRepTreeById(String id, String type) throws Exception {
        Repository kRepository = repRepository.selectById(id);
        if (kRepository != null) {
            return this.repositoryProviderService.findRepTreeById(id, type);
        }
        return new TreeDTO<>();
    }

    public void testConnection(Repository repository) {
        this.repositoryProviderService.testConnection(repository);
    }

    @Override
    public JSONArray getDatabasesByRepId(String id) throws Exception {
        return this.repositoryProviderService.getDatabasesByRepId(id);
    }

    @Override
    public List<String> listIds() {
        return repRepository.listIds();
    }

    @Override
    public List<RepositoryVO> getProjectRepository(EgdUser egdUser, String projectId) {
        LambdaQueryWrapper<Repository> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByDesc(Repository::getEditTime);
        queryWrapper.eq(Repository::getProjectId, projectId);
        List<Repository> repositoryList = repRepository.selectList(queryWrapper);
        if (null == repositoryList || repositoryList.size() == 0)
            return null;
        List<RepositoryVO> repositoryVOList = new ArrayList<>();
        for (Repository repository : repositoryList) {
            RepositoryVO repositoryVO = new RepositoryVO();
            BeanUtil.copyProperties(repository, repositoryVO);
            repositoryVOList.add(repositoryVO);
        }
        return repositoryVOList;
    }

    @Override
    public String createRepository(JSONObject jsonObject) throws Exception {
        return this.repositoryProviderService.createRepository(jsonObject);
    }
}
