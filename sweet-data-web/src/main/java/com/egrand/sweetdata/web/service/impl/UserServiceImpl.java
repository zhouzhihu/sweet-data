package com.egrand.sweetdata.web.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.egrand.sweetdata.core.utils.StringUtil;
import com.egrand.sweetdata.core.config.SweetDataProperties;
import com.egrand.sweetdata.web.mapper.UserMapper;
import com.egrand.sweetdata.web.model.entity.User;
import com.egrand.sweetdata.web.service.UserService;
import com.github.pagehelper.PageInfo;
import org.apache.shiro.crypto.hash.Sha256Hash;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户管理Service实现
 */
@Service
public class UserServiceImpl implements UserService {

    @Autowired
    UserMapper userMapper;

    @Autowired
    private SweetDataProperties sweetDataProperties;

    @Transactional(rollbackFor = Exception.class)
    public void add(User user) {
        // 密码加密
        user.setPassword(new Sha256Hash(user.getPassword(), sweetDataProperties.getSalt(), sweetDataProperties.getHashIterations()).toString());
        user.setAddTime(new Date());
        user.setId(StringUtil.generateUniqueId());
        userMapper.insert(user);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(String id) throws Exception {
        User user = userMapper.selectByPrimaryKey(id);
        if (user ==null) {
            throw new Exception("删除对象不存在");
        }
        if ("admin".equals(user.getAccount())) {
            throw new Exception("无法删除管理员账户");
        }
        userMapper.deleteByPrimaryKey(user.getId());
    }
    @Transactional(rollbackFor = Exception.class)
    public void deleteBatch(List<String> ids) {
        List<User> KUsers = userMapper.selectBatchIds(ids);
        List<User> collect = KUsers.stream().filter(user -> !"admin".equals(user.getAccount())).collect(Collectors.toList());
        userMapper.deleteBatchIds(collect);
    }

    @Transactional(rollbackFor = Exception.class)
    public void update(User usereq) {
        User user = userMapper.selectByPrimaryKey(usereq.getId());
        usereq.setEditTime(new Date());
        if (user !=null) {
            // 密码加密
            if (!StringUtil.isEmpty(usereq.getPassword())) {
                usereq.setPassword(new Sha256Hash(usereq.getPassword(), sweetDataProperties.getSalt(), sweetDataProperties.getHashIterations()).toString());
            }
            userMapper.updateByPrimaryKeySelective(usereq);
        }
    }

    public PageInfo<User> findUserListByPage(User query, Integer page, Integer rows) {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        if ( query != null) {
            //TODO 待完善条件查询
            queryWrapper.orderByDesc("ADD_TIME");
        }
        List<User> list = userMapper.selectList(queryWrapper);
        PageInfo<User> pageInfo = new PageInfo<>(list);
        return pageInfo;
    }

    public User getUserDetail(String id) {
        User user =userMapper.selectById(id);
        if (user ==null){
            return null;
        }
        return user;
    }

    public User getUserByAccount(String account) {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        if ( account != null) {
            queryWrapper.eq("ACCOUNT",account);
        }
        return userMapper.selectOne(queryWrapper);
    }

    public static void main(String[] args) {
        System.out.println(new Sha256Hash("admin", "kettle-salt", 10).toString());
    }

}
