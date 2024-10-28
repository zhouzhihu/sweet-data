package com.egrand.sweetdata.web.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.egrand.sweetdata.web.mapper.ModelInterfaceMapper;
import com.egrand.sweetdata.web.model.entity.ModelInterface;
import com.egrand.sweetdata.web.service.ModelInterfaceService;
import org.springframework.stereotype.Service;

/**
 * 接口模型Service实现
 */
@Service
public class ModelInterfaceServiceImpl extends ServiceImpl<ModelInterfaceMapper, ModelInterface> implements ModelInterfaceService {
}
