package com.egrand.sweetdata.web.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.egrand.sweetdata.web.model.entity.Script;

import java.util.List;

public interface ScriptMapper extends BaseMapper<Script> {

      /**
       * 根据条件查询转换列表
       * @param kScript
       * @return
       */
      List<Script> selectAll(Script kScript);

      /**
       * 计算个数
       * @return
       */
      List<Script> taskCount();

}
