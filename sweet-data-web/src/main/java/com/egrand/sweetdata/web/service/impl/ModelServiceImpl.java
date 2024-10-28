package com.egrand.sweetdata.web.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.egrand.sweetdata.core.enums.ModelTypeEnum;
import com.egrand.sweetdata.core.exception.SweetMessageException;
import com.egrand.sweetdata.core.utils.StringUtil;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.mapper.ModelMapper;
import com.egrand.sweetdata.web.model.dto.ModelMetaDataSaveDTO;
import com.egrand.sweetdata.web.model.dto.ModelMetaDataUpdateDTO;
import com.egrand.sweetdata.web.model.dto.ModelSaveDTO;
import com.egrand.sweetdata.web.model.dto.ModelUpdateDTO;
import com.egrand.sweetdata.web.model.entity.*;
import com.egrand.sweetdata.web.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class ModelServiceImpl extends ServiceImpl<ModelMapper, Model> implements ModelService {

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private ModelMetaDataService modelMetaDataService;

    @Autowired
    private ModelTableService modelTableService;

    @Autowired
    private ModelSqlService modelSqlService;

    @Autowired
    private ModelFileService modelFileService;

    @Autowired
    private ModelInterfaceService modelInterfaceService;

    @Override
    public Model save(EgdUser egdUser, ModelSaveDTO modelSaveDTO) {
        Model model = BeanUtil.toBean(modelSaveDTO, Model.class);
        String modelId = StringUtil.generateUniqueId();
        model.setId(modelId);
        model.setAddTime(new Date());
        model.setAddUser(egdUser.getId());
        model.setEditTime(new Date());
        model.setEditUser(egdUser.getId());
        super.save(model);
        List<ModelMetaDataSaveDTO> modelMetaDataSaveDTOList = modelSaveDTO.getModelMetaDataSaveDTOList();
        if (null != modelMetaDataSaveDTOList && modelMetaDataSaveDTOList.size() != 0) {
            List<ModelMetaData> modelMetaDataList = new ArrayList<>();
            modelMetaDataSaveDTOList.forEach(modelMetaDataSaveDTO -> {
                ModelMetaData modelMetaData = BeanUtil.toBean(modelMetaDataSaveDTO, ModelMetaData.class);
                modelMetaData.setId(StringUtil.generateUniqueId());
                modelMetaData.setModelId(modelId);
                modelMetaDataList.add(modelMetaData);
            });
            this.modelMetaDataService.saveBatch(modelMetaDataList);
        }
        ModelTypeEnum modelTypeEnum = ModelTypeEnum.getEnum(model.getModelType());
        if (modelTypeEnum != null) {
            switch (modelTypeEnum) {
                case TABLE:
                    ModelTable modelTable = JSONUtil.toBean(modelSaveDTO.getExtendParams(), ModelTable.class);
                    modelTable.setModelId(model.getId());
                    this.modelTableService.save(modelTable);
                    break;
                case SQL:
                    ModelSql modelSql = JSONUtil.toBean(modelSaveDTO.getExtendParams(), ModelSql.class);
                    modelSql.setModelId(model.getId());
                    this.modelSqlService.save(modelSql);
                    break;
                case FILE:
                    ModelFile modelFile = JSONUtil.toBean(modelSaveDTO.getExtendParams(), ModelFile.class);
                    modelFile.setModelId(model.getId());
                    this.modelFileService.save(modelFile);
                    break;
                case INTERFACE:
                    break;
            }
        }
        return model;
    }

    @Override
    public List<Model> save(EgdUser egdUser, List<ModelSaveDTO> modelSaveDTOList) {
        List<Model> modelList = new ArrayList<>();
        for (ModelSaveDTO modelSaveDTO : modelSaveDTOList) {
            modelList.add(this.save(egdUser, modelSaveDTO));
        }
        return modelList;
    }

    @Override
    public Boolean update(EgdUser egdUser, String id, ModelUpdateDTO modelUpdateDTO) {
        Model model = super.getById(id);
        if (model == null) {
            throw new SweetMessageException("数据模型不存在");
        }
        model.setEditTime(new Date());
        model.setEditUser(egdUser.getId());
        BeanUtil.copyProperties(modelUpdateDTO, model, new CopyOptions().setIgnoreNullValue(true));
        super.updateById(model);
        List<ModelMetaDataUpdateDTO> modelMetaDataUpdateDTOList = modelUpdateDTO.getModelMetaDataUpdateDTOList();
        if (null != modelMetaDataUpdateDTOList && modelMetaDataUpdateDTOList.size() != 0) {
            // 计算需要删除数据模型结构
            List<String> delModelMetaDataIdList = new ArrayList<>();
            List<ModelMetaData> modelMetaDataList = this.modelMetaDataService.listByModelId(egdUser, id);
            modelMetaDataList.forEach(modelMetaData -> {
                boolean isHave = false;
                for (int i = 0; i < modelMetaDataUpdateDTOList.size(); i++) {
                    ModelMetaDataUpdateDTO modelMetaDataUpdateDTO = modelMetaDataUpdateDTOList.get(i);
                    if (modelMetaData.getId().equals(modelMetaDataUpdateDTO.getId()))
                        isHave = true;
                }
                if (!isHave) {
                    delModelMetaDataIdList.add(modelMetaData.getId());
                }
            });
            this.modelMetaDataService.removeByIds(delModelMetaDataIdList);
            // 计算需要更新和增加的数据模型结构
            List<ModelMetaData> addModelMetaDataList = new ArrayList<>();
            modelMetaDataUpdateDTOList.forEach(modelMetaDataUpdateDTO -> {
                if (StrUtil.isNotEmpty(modelMetaDataUpdateDTO.getId())) {
                    // 存在则更新数据模型结构
                    ModelMetaData modelMetaData = this.modelMetaDataService.getById(modelMetaDataUpdateDTO.getId());
                    if (null != modelMetaData) {
                        BeanUtil.copyProperties(modelMetaDataUpdateDTO, modelMetaData, new CopyOptions().setIgnoreNullValue(true));
                        this.modelMetaDataService.updateById(modelMetaData);
                    }
                } else {
                    // 不存在则增加数据模型结构
                    ModelMetaData modelMetaData = BeanUtil.toBean(modelMetaDataUpdateDTO, ModelMetaData.class);
                    modelMetaData.setId(StringUtil.generateUniqueId());
                    modelMetaData.setModelId(id);
                    addModelMetaDataList.add(modelMetaData);
                }
            });
            this.modelMetaDataService.saveBatch(addModelMetaDataList);
        } else {
            this.modelMetaDataService.deleteByModelId(egdUser, id);
        }
        return true;
    }

    @Override
    public Boolean delete(EgdUser egdUser, List<String> ids) {
        super.removeByIds(ids);
        ids.forEach(id -> this.modelMetaDataService.deleteByModelId(egdUser, id));
        return true;
    }

    @Override
    public List<Model> list(EgdUser egdUser) {
        return super.list();
    }

    @Override
    public IPage<Model> getPageByCategory(EgdUser egdUser, Page<Model> page, String categoryId) {
        LambdaQueryWrapper<Model> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Model::getProjectCategoryId, categoryId);
        return this.baseMapper.selectPage(page, queryWrapper);
    }

    @Override
    public IPage<Model> getPageByProject(EgdUser egdUser, Page<Model> page, String projectId) {
        return this.modelMapper.getPageByProject(page, projectId);
    }
}
