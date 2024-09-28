package com.egrand.sweetdata.web.service;

import com.egrand.sweetdata.web.model.EgdUser;
import com.egrand.sweetdata.web.model.entity.User;
import com.github.pagehelper.PageInfo;

import java.util.List;

/**
 * 用户管理Service
 */
public interface UserService {
    /**
     * 添加用户
     * @param egdUser 当前用户
     * @param user 用户信息
     */
    void add(EgdUser egdUser, User user);

    /**
     * 删除用户
     * @param id 用户ID
     * @throws Exception
     */
    void delete(String id) throws Exception;

    /**
     * 批量删除用户
     * @param ids 用户ID集合
     */
    void deleteBatch(List<String> ids);

    /**
     * 更新用户
     * @param egdUser 当前用户
     * @param usereq 用户信息
     */
    void update(EgdUser egdUser, User usereq);

    /**
     * 获取用户分页信息
     * @param query 搜索条件
     * @param page 页码
     * @param rows 每页记录数
     * @return
     */
    PageInfo<User> findUserListByPage(User query, Integer page, Integer rows);

    /**
     * 获取用户详情
     * @param id 用户ID
     * @return
     */
    User getUserDetail(String id);

    /**
     * 根据用户帐号获取用户详情
     * @param account 用户帐号
     * @return
     */
    User getUserByAccount(String account);

}
