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
import com.egrand.sweetdata.web.mapper.DataMetricIndicatorPolicyMapper;
import com.egrand.sweetdata.web.model.dto.DataMetricIndicatorPolicySaveDTO;
import com.egrand.sweetdata.web.model.entity.*;
import com.egrand.sweetdata.web.model.vo.DataMetricIndicatorPolicyVO;
import com.egrand.sweetdata.web.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 模型校验策略Service实现
 */
@Service
public class DataMetricIndicatorPolicyServiceImpl extends ServiceImpl<DataMetricIndicatorPolicyMapper, DataMetricIndicatorPolicy> implements DataMetricIndicatorPolicyService {

    @Autowired
    private RepositoryService repositoryService;

    @Autowired
    private RepositoryProviderService repositoryProviderService;

    @Override
    public DataMetricIndicatorPolicy loadByIndicatorId(EgdUser egdUser, Long indicatorId) {
        QueryWrapper<DataMetricIndicatorPolicy> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("indicator_id", indicatorId);
        return this.baseMapper.selectOne(queryWrapper);
    }

    @Override
    public void removeByIndicatorId(EgdUser egdUser, Long indicatorId) {
        QueryWrapper<DataMetricIndicatorPolicy> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("indicator_id", indicatorId);
        this.baseMapper.delete(queryWrapper);
    }

    @Override
    public DataMetricIndicatorPolicyVO getDataMetricIndicatorPolicy(EgdUser egdUser, Long id) {
        DataMetricIndicatorPolicyVO dataMetricIndicatorPolicyVO = new DataMetricIndicatorPolicyVO();
        dataMetricIndicatorPolicyVO.setIndicatorId(id);
        //查找指标校验基本配置
        DataMetricIndicatorPolicy dataMetricIndicatorPolicy = this.loadByIndicatorId(egdUser, id);
        if (null == dataMetricIndicatorPolicy)
            return dataMetricIndicatorPolicyVO;
        Repository repository = this.repositoryService.loadById(dataMetricIndicatorPolicy.getRepositoryId());
        if (null != repository)
            dataMetricIndicatorPolicy.setRepositoryName(repository.getRepName());
        try {
            if (null != dataMetricIndicatorPolicy.getRepositoryId() && StrUtil.isNotEmpty(dataMetricIndicatorPolicy.getDirId())) {
                RepositoryCategoryBaseDTO repositoryCategoryBaseDTO = new RepositoryCategoryBaseDTO();
                repositoryCategoryBaseDTO.setRepId(String.valueOf(dataMetricIndicatorPolicy.getRepositoryId()));
                repositoryCategoryBaseDTO.setDirId(dataMetricIndicatorPolicy.getDirId());
                List<String> resultList = this.repositoryProviderService.getCategory(repositoryCategoryBaseDTO);
                if (null != resultList && resultList.size() == 3)
                    dataMetricIndicatorPolicy.setDirName(resultList.get(1));
            }
        } catch (Exception e) {
            throw new SweetMessageException("资源库目录查询异常，执行失败！");
        }
        BeanUtil.copyProperties(dataMetricIndicatorPolicy, dataMetricIndicatorPolicyVO, new CopyOptions().setIgnoreNullValue(true));
        return dataMetricIndicatorPolicyVO;
    }

    @Override
    @Transactional
    public Boolean saveOrUpdateDataMetricIndicatorPolicy(EgdUser egdUser, Long indicatorId, DataMetricIndicatorPolicySaveDTO dataMetricIndicatorPolicySaveDTO) {
        // 根据模型获取项目默认资源库
        Long repositoryId = Long.valueOf(0);
        String dirId = "";
        DataMetricIndicatorService dataMetricIndicatorService = SpringContextHolder.getBean(DataMetricIndicatorService.class);
        DataMetricIndicator dataMetricIndicator = dataMetricIndicatorService.getById(indicatorId);
        if (null != dataMetricIndicator) {
            List<Repository> repositoryList = this.repositoryService.getProjectRepository(egdUser, dataMetricIndicator.getProjectId());
            if (null != repositoryList && repositoryList.size() != 0) {
                // TODO 这里写死了资源库和资源库目录，需要修正
                repositoryId = repositoryList.get(0).getId();
                dirId = "/指标校验/";
                dataMetricIndicatorPolicySaveDTO.setRunLogLevel(LogLevelEnum.DETAILED.getCode());
            }
        }
        if (Long.valueOf(0).longValue() == repositoryId.longValue() || StrUtil.isEmpty(dirId))
            throw new SweetMessageException("指标所属项目未指定资源库，请检查配置！");
        // 保存或更新指标校验策略
        DataMetricIndicatorPolicy dataMetricIndicatorPolicy = this.loadByIndicatorId(egdUser, indicatorId);
        if (null == dataMetricIndicatorPolicy) {
            dataMetricIndicatorPolicy = new DataMetricIndicatorPolicy();
            dataMetricIndicatorPolicy.setRepositoryId(Long.valueOf(repositoryId));
            dataMetricIndicatorPolicy.setDirId(dirId);
            BeanUtil.copyProperties(dataMetricIndicatorPolicySaveDTO, dataMetricIndicatorPolicy, new CopyOptions().setIgnoreNullValue(true));
            dataMetricIndicatorPolicy.setIndicatorId(indicatorId);
            this.save(dataMetricIndicatorPolicy);
        } else {
            BeanUtil.copyProperties(dataMetricIndicatorPolicySaveDTO, dataMetricIndicatorPolicy, new CopyOptions().setIgnoreNullValue(true));
            dataMetricIndicatorPolicy.setRepositoryId(Long.valueOf(repositoryId));
            dataMetricIndicatorPolicy.setDirId(dirId);
            UpdateWrapper<DataMetricIndicatorPolicy> updateWrapper = new UpdateWrapper<>();
            updateWrapper.eq("indicator_id", indicatorId);
            this.update(dataMetricIndicatorPolicy, updateWrapper);
        }
        return true;
    }
}
