package com.egrand.sweetdata.web.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.egrand.sweetapi.core.model.ApiInfo;
import com.egrand.sweetdata.api.model.dto.ApiSaveDTO;
import com.egrand.sweetdata.api.model.entity.Api;
import com.egrand.sweetdata.api.service.ApiService;
import com.egrand.sweetdata.core.exception.SweetMessageException;
import com.egrand.sweetdata.core.provider.database.service.DatabaseQueryProviderService;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.mapper.ModelApiMapper;
import com.egrand.sweetdata.web.model.dto.ModelApiSaveDTO;
import com.egrand.sweetdata.web.model.entity.Model;
import com.egrand.sweetdata.web.model.entity.ModelApi;
import com.egrand.sweetdata.web.model.vo.ModelApiVO;
import com.egrand.sweetdata.web.service.ModelApiService;
import com.egrand.sweetdata.web.service.ModelService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Arrays;
import java.util.List;

/**
 * 模型API服务Service实现
 */
@Slf4j
@Service
public class ModelApiServiceImpl extends ServiceImpl<ModelApiMapper, ModelApi> implements ModelApiService {

    @Autowired
    private ApiService apiService;

    @Autowired
    private ModelService modelService;

    @Autowired
    private DatabaseQueryProviderService databaseQueryProviderService;

    @Override
    @Transactional
    public ModelApiVO save(EgdUser egdUser, ModelApiSaveDTO modelApiSaveDTO) {
        Api api;
        try {
            api = this.saveApi(modelApiSaveDTO);
        } catch (Exception e) {
            throw new SweetMessageException(e.getMessage());
        }
        // 先删除模型API，然后新增模型API
        QueryWrapper<ModelApi> queryWrapper = new QueryWrapper<>();
        queryWrapper.in("api_id", api.getId());
        this.remove(queryWrapper);
        ModelApi modelApi = new ModelApi();
        modelApi.setApiId(api.getId());
        modelApi.setModelId(modelApiSaveDTO.getModelId());
        modelApi.setModelColumns(modelApiSaveDTO.getModelColumns());
        modelApi.setModelFilters(JSONUtil.toJsonStr(modelApiSaveDTO.getModelFilters()));
        this.save(modelApi);
        // 构建返回值
        ModelApiVO modelApiVO = new ModelApiVO();
        ApiInfo apiInfo = this.apiService.getApiInfo(api.getId(), false);
        BeanUtil.copyProperties(apiInfo, modelApiVO, new CopyOptions().setIgnoreNullValue(true));
        modelApiVO.setApiId(api.getId());
        modelApiVO.setModelColumns(modelApiSaveDTO.getModelColumns());
        modelApiVO.setModelFilters(JSONUtil.toJsonStr(modelApiSaveDTO.getModelFilters()));
        modelApiVO.setModelId(modelApiSaveDTO.getModelId());
        return modelApiVO;
    }

    @Override
    public ModelApiVO loadByApiId(EgdUser egdUser, Long apiId) {
        QueryWrapper<ModelApi> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("api_id", apiId);
        ModelApi modelApi = this.getOne(queryWrapper);
        // 构建返回值
        ModelApiVO modelApiVO = new ModelApiVO();
        ApiInfo apiInfo = this.apiService.getApiInfo(apiId, false);
        BeanUtil.copyProperties(apiInfo, modelApiVO, new CopyOptions().setIgnoreNullValue(true));
        modelApiVO.setApiId(apiId);
        modelApiVO.setModelColumns(modelApi.getModelColumns());
        modelApiVO.setModelFilters(JSONUtil.toJsonStr(modelApi.getModelFilters()));
        modelApiVO.setModelId(modelApi.getModelId());
        return modelApiVO;
    }

    @Override
    @Transactional
    public Boolean delete(EgdUser egdUser, List<Long> apiIdList) {
        this.apiService.delete(apiIdList);
        QueryWrapper<ModelApi> queryWrapper = new QueryWrapper<>();
        queryWrapper.in("api_id", apiIdList);
        this.remove(queryWrapper);
        return true;
    }

    private Api saveApi(ModelApiSaveDTO modelApiSaveDTO) throws Exception {
        String columns = modelApiSaveDTO.getModelColumns();
        if (StrUtil.isEmpty(columns))
            throw new SweetMessageException("未指定要显示的字段！");
        if (StrUtil.isEmpty(modelApiSaveDTO.getScript())) {
            Model model = this.modelService.getById(modelApiSaveDTO.getModelId());
            if (null == model)
                throw new SweetMessageException("模型不存在！");
            String script = this.databaseQueryProviderService.getPageScriptByTableName(model.getDatabaseCode(), model.getTableName(),
                    Arrays.asList(columns.split(",")), modelApiSaveDTO.getModelFilters());
            modelApiSaveDTO.setScript(script);
        }
        // 保存API
        ApiSaveDTO apiSaveDTO = new ApiSaveDTO();
        BeanUtil.copyProperties(modelApiSaveDTO, apiSaveDTO, new CopyOptions().setIgnoreNullValue(true));
        Api api = this.apiService.save(apiSaveDTO);
        return api;
    }
}
