package com.egrand.sweetdata.web.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.egrand.sweetdata.core.interceptor.Result;
import com.egrand.sweetdata.core.page.QueryHelper;
import com.egrand.sweetdata.core.utils.StringUtil;
import com.egrand.sweetdata.web.model.entity.Quartz;
import com.egrand.sweetdata.web.service.QuartzService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

/**
 * 定时任务管理API
 */
@Api(tags = "定时任务管理")
@RequestMapping("/dataCollection/quartz")
@RestController
public class QuartzController {

    @Autowired
    QuartzService quartzService;

    /**
     * 添加定时任务
     *
     * @param quartz
     * @return
     */
    @ApiOperation(value = "添加定时任务")
    @PostMapping("/add")
    Result add(@RequestBody Quartz quartz) {
        quartz.setId(StringUtil.generateUniqueId());
        quartz.setAddTime(new Date());
        boolean result = quartzService.save(quartz);
        if (!result) {
            return Result.error("9999", "新增失败");
        }
        return Result.ok();
    }

    /**
     * 通过id删除定时任务
     *
     * @param id 要删除的数据的id
     * @return
     */
    @ApiOperation(value = "通过id删除定时任务")
    @DeleteMapping("/delete")
    Result delete(@RequestParam("id") String id) {
        boolean result = quartzService.removeById(id);
        if (!result) {
            return Result.error("9999", "删除失败");
        }
        return Result.ok();
    }

    /**
     * 批量删除定时任务
     *
     * @param ids 要删除数据的{@link List}集
     * @return
     */
    @ApiOperation(value = "批量删除定时任务")
    @DeleteMapping("/deleteBatch")
    Result deleteBatch(@RequestBody List<String> ids) {
        boolean result = quartzService.removeByIds(ids);
        if (!result) {
            return Result.error("9999", "删除失败");
        }
        return Result.ok();
    }

    /**
     * 更新定时任务
     *
     * @param quartz
     * @return
     */
    @ApiOperation(value = "更新定时任务")
    @PutMapping("/update")
    Result update(@RequestBody Quartz quartz) {
        boolean result = quartzService.updateById(quartz);
        if (!result) {
            return Result.error("9999", "更新失败");
        }
        return Result.ok();
    }

    /**
     * 根据条件查询定时任务列表
     * @param kQuartzQueryHelper
     * @return
     */
    @ApiOperation(value = "根据条件查询定时任务列表")
    @PostMapping("/findQuartzListByPage")
    Result<Page<Quartz>> findQuartzListByPage(@RequestBody QueryHelper<Quartz> kQuartzQueryHelper) {
        Page<Quartz> quartzList = quartzService.findListByPage(kQuartzQueryHelper.getQuery(), kQuartzQueryHelper.getPage(), kQuartzQueryHelper.getRows());
        return Result.ok(quartzList);
    }

    /**
     * 查询定时任务明细
     *
     * @param id 根据id查询
     * @return
     */
    @ApiOperation(value = "查询定时任务明细")
    @GetMapping("/getQuartzDetail")
    Result<Quartz> getQuartzDetail(@RequestParam("id") String id) {
        Quartz quartz = quartzService.getById(id);
        return Result.ok(quartz);
    }

    /**
     * 查询定时任务列表
     *
     * @return
     */
    @ApiOperation(value = "查询定时任务列表")
    @GetMapping("/findQuartzList")
    Result<List<Quartz>> findQuartzList() {
        List<Quartz> list = quartzService.list();
        return Result.ok(list);
    }
}
