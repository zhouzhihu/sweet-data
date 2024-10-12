package com.egrand.sweetdata.web.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.egrand.sweetdata.web.mapper.DatabaseAccessTypeMapper;
import com.egrand.sweetdata.web.model.entity.DatabaseAccessType;
import com.egrand.sweetdata.web.service.DatabaseAccessTypeService;
import org.springframework.stereotype.Service;

/**
 * 数据库访问模式Service实现
 */
@Service
public class DatabaseAccessTypeServiceImpl extends ServiceImpl<DatabaseAccessTypeMapper, DatabaseAccessType> implements DatabaseAccessTypeService {
}
