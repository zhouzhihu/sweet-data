package com.egrand.sweetdata.web.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.egrand.sweetdata.web.model.entity.Category;
import com.egrand.sweetdata.web.model.entity.Script;

public interface CategoryService extends IService<Category> {

    Page<Category> findCategoryListByPage(Category category, Integer page, Integer rows);

    Page<Script> findListByPageSimple(String cid, String name, Integer pageNum, Integer pageSize, Integer type);
}
