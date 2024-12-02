package com.egrand.sweetdata.web.service.impl;

import cn.hutool.core.bean.copier.CopyOptions;
import com.alibaba.fastjson.JSONArray;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.egrand.sweetdata.core.enums.RepTypeEnum;
import com.egrand.sweetdata.core.exception.SweetMessageException;
import com.egrand.sweetdata.core.provider.repository.dto.RepositoryCategoryOperateDTO;
import com.egrand.sweetdata.core.provider.repository.dto.RepositoryCategoryBaseDTO;
import com.egrand.sweetdata.core.provider.repository.entity.SweetRepository;
import com.egrand.sweetdata.core.provider.repository.service.RepositoryProviderService;
import com.egrand.sweetdata.kettle.server.properties.SweetKettleProperties;
import com.egrand.sweetdata.core.interceptor.TreeDTO;
import com.egrand.sweetdata.core.utils.BeanUtil;
import com.egrand.sweetdata.core.utils.FileUtil;
import com.egrand.sweetdata.web.mapper.RepositoryMapper;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.model.RepositoryUrlInfo;
import com.egrand.sweetdata.web.model.dto.RepositorySaveDTO;
import com.egrand.sweetdata.web.model.entity.Repository;
import com.egrand.sweetdata.web.service.RepositoryService;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.io.File;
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

    @Override
    public Repository loadById(Long id) {
        return repRepository.selectById(id);
    }

    @Override
    public SweetRepository loadRepositoryById(String id) {
        return repRepository.selectById(id);
    }

    @Override
    public List<String> listIds() {
        return repRepository.listIds();
    }

    @Override
    public List<Repository> getProjectRepository(EgdUser egdUser, Long projectId) {
        LambdaQueryWrapper<Repository> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByDesc(Repository::getEditTime);
        queryWrapper.eq(Repository::getProjectId, projectId);
        return repRepository.selectList(queryWrapper);
    }

    @Override
    public RepositoryUrlInfo getRepositoryUrlInfoById(Long id) {
        Repository kRepository = repRepository.selectById(id);
        RepositoryUrlInfo repDto = null;
        if (kRepository != null) {
            repDto = BeanUtil.copyProperties(kRepository, RepositoryUrlInfo.class);
        }
        repDto.setUrl(sweetKettleProperties.getSpoonUrl());
        return repDto;
    }

    @Override
    public void add(EgdUser egdUser, Repository repository) {
        repository.setAddTime(new Date());
        repository.setAddUser(egdUser.getId());
        repository.setAddUserName(egdUser.getNickname());
        repository.setEditTime(new Date());
        repository.setEditUser(egdUser.getId());
        repository.setEditUserName(egdUser.getNickname());
        // 添加资源库
        repository.setRepBasePath(FileUtil.replaceSeparator(repository.getRepBasePath()));
        repRepository.insert(repository);
    }

    @Override
    public void delete(Long id) {
        repRepository.deleteById(id);
    }

    @Override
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

    @Override
    public RepositoryUrlInfo getEncryptionUrl(Long id, int type, String scriptId) {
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
    public List<TreeDTO<String>> findCategoryByRepId(String repId) throws Exception {
        return this.repositoryProviderService.findCategoryByRepId(repId);
    }

    @Override
    public Boolean addCategory(RepositoryCategoryOperateDTO repositoryCategoryOperateDTO) throws Exception {
        return this.repositoryProviderService.addCategory(repositoryCategoryOperateDTO);
    }

    @Override
    public Boolean deleteCategory(RepositoryCategoryBaseDTO repositoryCategoryBaseDTO) throws Exception {
        return this.repositoryProviderService.deleteCategory(repositoryCategoryBaseDTO);
    }

    @Override
    public Boolean updateCategory(RepositoryCategoryOperateDTO repositoryCategoryOperateDTO) throws Exception {
        return this.repositoryProviderService.updateCategory(repositoryCategoryOperateDTO);
    }

    @Override
    public TreeDTO<String> findRepTreeById(Long id, String type) throws Exception {
        Repository kRepository = repRepository.selectById(id);
        if (kRepository != null) {
            return this.repositoryProviderService.findRepTreeById(String.valueOf(id), type);
        }
        return new TreeDTO<>();
    }

    public void testConnection(Repository repository) throws Exception {
        this.repositoryProviderService.testConnection(repository);
    }

    @Override
    public JSONArray getDatabasesByRepId(Long id) throws Exception {
        return this.repositoryProviderService.getDatabasesByRepId(String.valueOf(id));
    }

    @Override
    @Transactional
    public Boolean createRepository(EgdUser egdUser, RepositorySaveDTO repositorySaveDTO) throws Exception {
        RepTypeEnum repTypeEnum = RepTypeEnum.getEnum(repositorySaveDTO.getRepType());
        if (null == repTypeEnum)
            throw new SweetMessageException("仓库资源类型[" + repositorySaveDTO.getRepType() + "]不存在");
        // 保存资源库
        Repository repository = new Repository();
        cn.hutool.core.bean.BeanUtil.copyProperties(repositorySaveDTO, repository, new CopyOptions().setIgnoreNullValue(true));
        repository.setRepUsername("admin");
        repository.setRepPassword("admin");
        repository.setAddTime(new Date());
        repository.setAddUser(egdUser.getId());
        repository.setAddUserName(egdUser.getNickname());
        repository.setEditTime(new Date());
        repository.setEditUser(egdUser.getId());
        repository.setEditUserName(egdUser.getNickname());
        this.save(repository);
        this.repositoryProviderService.createRepository(repository);
        return true;
    }

    @Override
    public Boolean createProjectRepository(EgdUser egdUser, Long projectId, String projectName) throws Exception {
        RepositorySaveDTO repositorySaveDTO = new RepositorySaveDTO();
        repositorySaveDTO.setProjectId(projectId);
        repositorySaveDTO.setRepType(RepTypeEnum.FILE.getCode());
        repositorySaveDTO.setRepName(projectName);
        String repoPath = sweetKettleProperties.getKettleFileRepo() + File.separator + projectId;
        // 创建仓库文件夹并复制模板到该文件夹下
        FileUtil.forceMkdir(new File(repoPath));
        String repoTplPath = sweetKettleProperties.kettleHome + File.separator + "repo-tpl";
        FileUtil.copyDirectory(new File(repoTplPath), new File(repoPath));
        repositorySaveDTO.setRepBasePath(FileUtil.replaceSeparator(repoPath));
        return this.createRepository(egdUser, repositorySaveDTO);
    }
}
