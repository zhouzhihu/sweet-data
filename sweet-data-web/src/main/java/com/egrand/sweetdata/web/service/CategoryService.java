package com.egrand.sweetdata.web.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.egrand.sweetdata.web.model.entity.Category;

/**
 * 任务分类管理Service
 */
public interface CategoryService extends IService<Category> {

    /**
     * 分页加载分类
     * @param category 搜索条件
     * @param page 第几页
     * @param rows 每页显示记录数
     * @return
     */
    Page<Category> findCategoryListByPage(Category category, Integer page, Integer rows);
}
