package com.egrand.sweetdata.web.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.egrand.sweetdata.web.mapper.CategoryMapper;
import com.egrand.sweetdata.web.mapper.ScriptMapper;
import com.egrand.sweetdata.web.model.entity.Category;
import com.egrand.sweetdata.web.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 任务分类管理Service实现
 */
@Service
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category> implements CategoryService {

    @Autowired
    CategoryMapper categoryMapper;

    @Autowired
    ScriptMapper scriptMapper;

    public Page<Category> findCategoryListByPage(Category category, Integer page, Integer rows) {
        QueryWrapper<Category> queryWrapper = new QueryWrapper<>();
        if (category != null) {
            queryWrapper.orderByDesc("edit_time");
            queryWrapper.like("category_name", category.getCategoryName());
        }
        Page<Category> result = categoryMapper.selectPage(new Page<Category>(page, rows), queryWrapper);
        return result;
    }
}
