package com.egrand.sweetdata.web.controller;

import com.egrand.sweetdata.core.interceptor.ResultBody;
import com.egrand.sweetdata.core.page.QueryHelper;
import com.egrand.sweetdata.core.utils.StringUtil;
import com.egrand.sweetdata.web.model.entity.User;
import com.egrand.sweetdata.web.service.UserService;
import com.github.pagehelper.PageInfo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户管理API
 *
 */
@Api(tags = "用户管理")
@RestController
@RequestMapping("user")
public class UserController {
    
    @Autowired
    private UserService userService;
    
    /**
     * 添加用户
     * @param user
     * @return
     */
    @ApiOperation(value = "添加用户")
    @PostMapping("/add")
    public ResultBody<Boolean> add(@RequestBody User user) {
        userService.add(user);
        return ResultBody.ok();
    }

    /**
     * 通过id删除用户
     *
     * @param id 要删除的数据的id
     * @return
     */
    @ApiOperation(value = "通过id删除用户")
    @DeleteMapping("/delete")
    public ResultBody<Boolean> delete(@RequestParam("id") String id) {
        try {
            userService.delete(id);
        } catch (Exception e) {
            return ResultBody.failed();
        }
        return ResultBody.ok();
    }

    /**
     * 批量删除用户
     *
     * @param ids 要删除数据的{@link List}集合
     * @return
     */
    @ApiOperation(value = "批量删除用户")
    @DeleteMapping("/deleteBatch")
    public ResultBody<Boolean> deleteBatch(@RequestBody List<String> ids){
        userService.deleteBatch(ids);
        return ResultBody.ok();
    }

    /**
     * 更新用户
     * @param user
     * @return
     */
    @ApiOperation(value = "更新用户")
    @PutMapping("/update")
    public ResultBody<Boolean> update(@RequestBody User user){
        userService.update(user);
        return ResultBody.ok();
    }

    /**
     * 根据条件查询用户列表
     *
     * @param req {@link QueryHelper}
     * @return
     */
    @ApiOperation(value = "根据条件查询用户列表")
    @PostMapping("/findUserListByPage")
    public ResultBody<PageInfo<User>> findUserListByPage(@RequestBody QueryHelper<User> req){
        return ResultBody.<PageInfo<User>>ok().data(userService.findUserListByPage(req.getQuery(), req.getPage(),req.getRows()));
    }

    /**
     * 查询用户明细
     *
     * @param id 根据id查询
     * @return
     */
    @ApiOperation(value = "查询用户明细")
    @GetMapping("/getUserDetail")
    public ResultBody<User> getUserDetail(@RequestParam("id") String id){
        return ResultBody.<User>ok().data(userService.getUserDetail(id));
    }


    /**
     * 根据用户名查询用户信息
     *
     * @param username 用户名
     * @return
     */
    @ApiOperation(value = "查询用户明细")
    @GetMapping("/getUserByUsername")
    public ResultBody<User> getUserByUsername(@RequestParam("username") String username){
        User user = userService.getUserByAccount(username);
        return ResultBody.<User>ok().data(user);
    }

    /**
     * 验证账户是否存在
     *
     * @param username 账户名
     * @return 只能返回true或false
     */
    @ApiOperation(value = "验证账户是否存在")
    @PostMapping("/accountExist")
    public String accountExist(String username){
        if (StringUtil.isEmpty(username)) {
            return "true";
        } else {
            User user = userService.getUserByAccount(username);
            if (user != null) {
                return "false";
            } else {
                return "true";
            }
        }
    }
}
