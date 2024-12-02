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
import com.egrand.sweetdata.web.mapper.ModelValidatePolicyMapper;
import com.egrand.sweetdata.web.model.dto.ModelValidatePolicySaveDTO;
import com.egrand.sweetdata.web.model.entity.Model;
import com.egrand.sweetdata.web.model.entity.ModelValidatePolicy;
import com.egrand.sweetdata.web.model.entity.ProjectCategory;
import com.egrand.sweetdata.web.model.entity.Repository;
import com.egrand.sweetdata.web.model.vo.ModelValidatePolicyVO;
import com.egrand.sweetdata.web.service.ModelService;
import com.egrand.sweetdata.web.service.ModelValidatePolicyService;
import com.egrand.sweetdata.web.service.ProjectCategoryService;
import com.egrand.sweetdata.web.service.RepositoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

/**
 * 模型校验策略Service实现
 */
@Service
public class ModelValidatePolicyServiceImpl extends ServiceImpl<ModelValidatePolicyMapper, ModelValidatePolicy> implements ModelValidatePolicyService {

    @Autowired
    private RepositoryService repositoryService;

    @Autowired
    private RepositoryProviderService repositoryProviderService;
    @Autowired
    private ProjectCategoryService projectCategoryService;

    @Override
    public ModelValidatePolicy loadByModelId(EgdUser egdUser, Long modelId) {
        QueryWrapper<ModelValidatePolicy> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("model_id", modelId);
        return this.baseMapper.selectOne(queryWrapper);
    }

    @Override
    public void removeByModelId(EgdUser egdUser, Long modelId) {
        QueryWrapper<ModelValidatePolicy> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("model_id", modelId);
        this.baseMapper.delete(queryWrapper);
    }

    @Override
    public ModelValidatePolicyVO getModelValidatePolicy(EgdUser egdUser, Long id) {
        ModelValidatePolicyVO modelValidatePolicyVO = new ModelValidatePolicyVO();
        modelValidatePolicyVO.setModelId(id);
        //查找模型校验基本配置
        ModelValidatePolicy modelValidatePolicy = this.loadByModelId(egdUser, id);
        if (null == modelValidatePolicy)
            return modelValidatePolicyVO;
        Repository repository = this.repositoryService.loadById(modelValidatePolicy.getRepositoryId());
        if (null != repository)
            modelValidatePolicy.setRepositoryName(repository.getRepName());
        try {
            if (null != modelValidatePolicy.getRepositoryId() && StrUtil.isNotEmpty(modelValidatePolicy.getDirId())) {
                RepositoryCategoryBaseDTO repositoryCategoryBaseDTO = new RepositoryCategoryBaseDTO();
                repositoryCategoryBaseDTO.setRepId(String.valueOf(modelValidatePolicy.getRepositoryId()));
                repositoryCategoryBaseDTO.setDirId(modelValidatePolicy.getDirId());
                List<String> resultList = this.repositoryProviderService.getCategory(repositoryCategoryBaseDTO);
                if (null != resultList && resultList.size() == 3)
                    modelValidatePolicy.setDirName(resultList.get(1));
            }
        } catch (Exception e) {
            throw new SweetMessageException("资源库目录查询异常，执行失败！");
        }
        BeanUtil.copyProperties(modelValidatePolicy, modelValidatePolicyVO, new CopyOptions().setIgnoreNullValue(true));
        return modelValidatePolicyVO;
    }

    @Override
    @Transactional
    public Boolean saveOrUpdateModelValidatePolicy(EgdUser egdUser, Long modelId, ModelValidatePolicySaveDTO modelValidatePolicySaveDTO) {
        // 如果前端未设置资源库，则加载模型所属项目的默认仓库
        if (StrUtil.isEmpty(modelValidatePolicySaveDTO.getRepositoryId())) {
            // 根据模型获取项目默认资源库
            ModelService modelService = SpringContextHolder.getBean(ModelService.class);
            Model model = modelService.getById(modelId);
            if (null != model) {
                ProjectCategory projectCategory = this.projectCategoryService.getById(model.getProjectCategoryId());
                if (null != projectCategory) {
                    List<Repository> repositoryList = this.repositoryService.getProjectRepository(egdUser, projectCategory.getProjectId());
                    if (null != repositoryList && repositoryList.size() != 0) {
                        // TODO 这里写死了资源库和资源库目录，需要修正
                        modelValidatePolicySaveDTO.setRepositoryId(repositoryList.get(0).getIdStr());
                        modelValidatePolicySaveDTO.setDirId("/数据校验/");
                        modelValidatePolicySaveDTO.setRunLogLevel(LogLevelEnum.DETAILED.getCode());
                    }
                }
            }
            if (StrUtil.isEmpty(modelValidatePolicySaveDTO.getRepositoryId()))
                throw new SweetMessageException("模型所属项目未指定资源库，请检查配置！");
        }
        // 保存或更新模型校验策略
        ModelValidatePolicy modelValidatePolicy = this.loadByModelId(egdUser, modelId);
        if (null == modelValidatePolicy) {
            modelValidatePolicy = new ModelValidatePolicy();
            BeanUtil.copyProperties(modelValidatePolicySaveDTO, modelValidatePolicy, new CopyOptions().setIgnoreNullValue(true));
            modelValidatePolicy.setModelId(modelId);
            this.save(modelValidatePolicy);
        } else {
            BeanUtil.copyProperties(modelValidatePolicySaveDTO, modelValidatePolicy, new CopyOptions().setIgnoreNullValue(true));
            UpdateWrapper<ModelValidatePolicy> updateWrapper = new UpdateWrapper<>();
            updateWrapper.eq("model_id", modelId);
            this.update(modelValidatePolicy, updateWrapper);
        }
        return true;
    }
}
