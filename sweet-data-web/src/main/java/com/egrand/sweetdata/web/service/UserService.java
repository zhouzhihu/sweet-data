package com.egrand.sweetdata.web.service;

import com.egrand.sweetdata.web.model.entity.User;
import com.github.pagehelper.PageInfo;

import java.util.List;

public interface UserService {
    void add(User user);
    void delete(String id) throws Exception;
    void deleteBatch(List<String> ids);
    void update(User usereq);
    PageInfo<User> findUserListByPage(User query, Integer page, Integer rows);
    User getUserDetail(String id);
    User getUserByAccount(String account);

}
