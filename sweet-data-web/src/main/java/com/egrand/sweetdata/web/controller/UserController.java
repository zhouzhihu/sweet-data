package com.egrand.sweetdata.web.controller;

import com.egrand.sweetdata.core.exception.SweetMessageException;
import com.egrand.sweetdata.core.interceptor.Result;
import com.egrand.sweetdata.core.page.QueryHelper;
import com.egrand.sweetdata.core.utils.StringUtil;
import com.egrand.sweetdata.web.annotation.EgdCurUser;
import com.egrand.sweetdata.web.model.EgdUser;
import com.egrand.sweetdata.web.model.entity.User;
import com.egrand.sweetdata.web.service.UserService;
import com.github.pagehelper.PageInfo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "用户管理API")
@RestController
@RequestMapping("/sweetData/user")
public class UserController {
    @Autowired
    UserService userService;
    /**
     * 添加用户
     * @param user
     * @return
     */
    @ApiOperation(value = "添加用户")
    @PostMapping("/add")
    Result add(@EgdCurUser EgdUser egdUser, @RequestBody User user){
        userService.add(egdUser, user);
        return Result.ok();
    }

    /**
     * 通过id删除用户
     *
     * @param id 要删除的数据的id
     * @return {@link Result}
     */
    @ApiOperation(value = "通过id删除用户")
    @DeleteMapping("/delete")
    Result delete(@RequestParam("id") String id){
        try {
            userService.delete(id);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
        return Result.ok();
    }

    /**
     * 批量删除用户
     *
     * @param ids 要删除数据的{@link List}集
     * @return {@link Result}
     */
    @ApiOperation(value = "批量删除用户")
    @DeleteMapping("/deleteBatch")
    Result deleteBatch(@RequestBody List<String> ids){
        userService.deleteBatch(ids);
        return Result.ok();
    }

    /**
     * 更新用户
     * @param User
     * @return
     */
    @ApiOperation(value = "更新用户")
    @PutMapping("/update")
    Result update(@EgdCurUser EgdUser egdUser, @RequestBody User User){
        userService.update(egdUser, User);
        return Result.ok();
    }

    /**
     * 根据条件查询用户列表
     *
     * @param req {@link QueryHelper}
     * @return {@link Result}
     */
    @ApiOperation(value = "根据条件查询用户列表")
    @PostMapping("/findUserListByPage")
    Result<PageInfo<User>> findUserListByPage(@RequestBody QueryHelper<User> req){
        return Result.ok(userService.findUserListByPage(req.getQuery(), req.getPage(),req.getRows()));

    }

    /**
     * 查询用户明细
     *
     * @param id 根据id查询
     * @return {@link Result}
     */
    @ApiOperation(value = "查询用户明细")
    @GetMapping("/getUserDetail")
    Result<User> getUserDetail(@RequestParam("id") String id){
        return Result.ok(userService.getUserDetail(id));
    }


    /**
     * 根据用户名查询用户信息
     *
     * @param username 用户名
     * @return {@link Result}
     */
    @ApiOperation(value = "查询用户明细")
    @GetMapping("/getUserByUsername")
    Result<User> getUserByUsername(@RequestParam("username") String username){
        User User = userService.getUserByAccount(username);
        if (User != null) {
            return Result.ok(User);
        } else {
            throw new SweetMessageException("用户信息不存在");
        }
    }

    /**
     * 验证账户是否存在
     *
     * @param username 账户名
     * @return 只能返回true或false
     */
    @ApiOperation(value = "验证账户是否存在")
    @PostMapping("/accountExist")
    String accountExist(String username){
        if (StringUtil.isEmpty(username)) {
            return "true";
        } else {
            User User = userService.getUserByAccount(username);
            if (User != null) {
                return "false";
            } else {
                return "true";
            }
        }
    }
}
