package com.egrand.sweetdata.web.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.egrand.sweetdata.core.enums.LogLevelEnum;
import com.egrand.sweetdata.core.exception.SweetMessageException;
import com.egrand.sweetdata.core.provider.repository.dto.RepositoryCategoryBaseDTO;
import com.egrand.sweetdata.core.provider.repository.service.RepositoryProviderService;
import com.egrand.sweetdata.core.utils.SpringContextHolder;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.mapper.ModelUpdatePolicyMapper;
import com.egrand.sweetdata.web.model.dto.ModelUpdatePolicyUpdateDTO;
import com.egrand.sweetdata.web.model.entity.Model;
import com.egrand.sweetdata.web.model.entity.ModelUpdatePolicy;
import com.egrand.sweetdata.web.model.entity.ProjectCategory;
import com.egrand.sweetdata.web.model.entity.Repository;
import com.egrand.sweetdata.web.service.ModelService;
import com.egrand.sweetdata.web.service.ModelUpdatePolicyService;
import com.egrand.sweetdata.web.service.ProjectCategoryService;
import com.egrand.sweetdata.web.service.RepositoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 模型更新策略Service实现
 */
@Service
public class ModelUpdatePolicyServiceImpl extends ServiceImpl<ModelUpdatePolicyMapper, ModelUpdatePolicy> implements ModelUpdatePolicyService {

    @Autowired
    private RepositoryService repositoryService;

    @Autowired
    private RepositoryProviderService repositoryProviderService;

    @Autowired
    private ProjectCategoryService projectCategoryService;

    @Override
    public ModelUpdatePolicy loadByModelId(EgdUser egdUser, Long modelId) {
        QueryWrapper<ModelUpdatePolicy> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("model_id", modelId);
        return this.baseMapper.selectOne(queryWrapper);
    }

    @Override
    public void removeByModelId(EgdUser egdUser, Long modelId) {
        QueryWrapper<ModelUpdatePolicy> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("model_id", modelId);
        this.baseMapper.delete(queryWrapper);
    }

    @Override
    public ModelUpdatePolicy getModelUpdatePolicy(EgdUser egdUser, Long id) {
        ModelUpdatePolicy modelUpdatePolicy = this.loadByModelId(egdUser, id);
        if (null == modelUpdatePolicy)
            throw new SweetMessageException("更新策略未设置，执行失败！");
        Repository repository = this.repositoryService.loadById(modelUpdatePolicy.getRepositoryId());
        if (null != repository)
            modelUpdatePolicy.setRepositoryName(repository.getRepName());
        try {
            if (null != modelUpdatePolicy.getRepositoryId() && StrUtil.isNotEmpty(modelUpdatePolicy.getDirId())) {
                RepositoryCategoryBaseDTO repositoryCategoryBaseDTO = new RepositoryCategoryBaseDTO();
                repositoryCategoryBaseDTO.setRepId(String.valueOf(modelUpdatePolicy.getRepositoryId()));
                repositoryCategoryBaseDTO.setDirId(modelUpdatePolicy.getDirId());
                List<String> resultList = this.repositoryProviderService.getCategory(repositoryCategoryBaseDTO);
                if (null != resultList && resultList.size() == 3)
                    modelUpdatePolicy.setDirName(resultList.get(1));
            }
        } catch (Exception e) {
            throw new SweetMessageException("资源库目录查询异常，执行失败！");
        }
        return modelUpdatePolicy;
    }

    @Override
    public Boolean updateModelUpdatePolicy(EgdUser egdUser, Long modelId, ModelUpdatePolicyUpdateDTO modelUpdatePolicyUpdateDTO) {
        // 根据模型获取项目默认资源库
        Long repositoryId = Long.valueOf(0);
        String dirId = "";
        ModelService modelService = SpringContextHolder.getBean(ModelService.class);
        Model model = modelService.getById(modelId);
        if (null != model) {
            ProjectCategory projectCategory = this.projectCategoryService.getById(model.getProjectCategoryId());
            if (null != projectCategory) {
                List<Repository> repositoryList = this.repositoryService.getProjectRepository(egdUser, projectCategory.getProjectId());
                if (null != repositoryList && repositoryList.size() != 0) {
                    // TODO 这里写死了资源库和资源库目录，需要修正
                    repositoryId = repositoryList.get(0).getId();
                    dirId = "/数据建模/";
                    modelUpdatePolicyUpdateDTO.setRunLogLevel(LogLevelEnum.DETAILED.getCode());
                }
            }
        }
        if (Long.valueOf(0).longValue() == repositoryId.longValue() || StrUtil.isEmpty(dirId))
            throw new SweetMessageException("模型所属项目未指定资源库，请检查配置！");
        ModelUpdatePolicy modelUpdatePolicy = this.loadByModelId(egdUser, modelId);
        modelUpdatePolicy.setRepositoryId(Long.valueOf(repositoryId));
        modelUpdatePolicy.setDirId(dirId);
        BeanUtil.copyProperties(modelUpdatePolicyUpdateDTO, modelUpdatePolicy, new CopyOptions().setIgnoreNullValue(true));
        UpdateWrapper<ModelUpdatePolicy> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("model_id", modelId);
        return this.update(modelUpdatePolicy, updateWrapper);
    }
}
