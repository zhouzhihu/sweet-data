package com.egrand.sweetdata.web.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.egrand.sweetdata.web.mapper.DatabaseTypeMapper;
import com.egrand.sweetdata.web.model.entity.DatabaseType;
import com.egrand.sweetdata.web.service.DatabaseTypeService;
import org.springframework.stereotype.Service;

@Service
public class DatabaseTypeServiceImpl extends ServiceImpl<DatabaseTypeMapper, DatabaseType> implements DatabaseTypeService {
}
