package com.egrand.sweetdata.web.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.egrand.sweetdata.web.mapper.ModelTableMapper;
import com.egrand.sweetdata.web.model.entity.ModelTable;
import com.egrand.sweetdata.web.service.ModelTableService;
import org.springframework.stereotype.Service;

/**
 * 表格模型Service实现
 */
@Service
public class ModelTableServiceImpl extends ServiceImpl<ModelTableMapper, ModelTable> implements ModelTableService {

}
