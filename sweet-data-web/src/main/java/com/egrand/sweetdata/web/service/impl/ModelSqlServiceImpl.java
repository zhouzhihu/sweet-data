package com.egrand.sweetdata.web.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.egrand.sweetdata.web.mapper.ModelSqlMapper;
import com.egrand.sweetdata.web.model.entity.ModelSql;
import com.egrand.sweetdata.web.service.ModelSqlService;
import org.springframework.stereotype.Service;

/**
 * SQL模型Service实现
 */
@Service
public class ModelSqlServiceImpl extends ServiceImpl<ModelSqlMapper, ModelSql> implements ModelSqlService {
}
