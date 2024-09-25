package com.egrand.sweetdata.web.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.egrand.sweetdata.web.model.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
    /**
     * 根据注解删除用户
     * @param id 用户ID
     * @return
     */
    int deleteByPrimaryKey(String id);

    /**
     * 插入用户信息
     * @param record 用户信息
     * @return
     */
    int insert(User record);

    /**
     * 获取用户信息
     * @param id 用户ID
     * @return
     */
    User selectByPrimaryKey(String id);

    /**
     * 更新用户信息
     * @param record 用户信息
     * @return
     */
    int updateByPrimaryKeySelective(User record);
}