package com.egrand.sweetdata.web.service;

import com.alibaba.fastjson.JSONObject;
import com.egrand.sweetdata.core.interceptor.Result;
import com.egrand.sweetdata.core.interceptor.TreeDTO;

import java.util.List;

public interface DiScriptService {

    Result add(JSONObject json) throws Exception;

    /**
     * 根据给定的repId、id和type删除一个转换或作业
     *
     * @param repId 仓库的标识符
     * @param id    要删除的对象的标识符
     * @param type  要删除的对象的类型（"TRANS"表示转换，其他值表示作业）
     * @throws Exception 如果删除过程中发生错误
     */
    void delete(String repId, String id, String type) throws Exception;

    void update(JSONObject jsonObject) throws Exception;

    Result moveScript(JSONObject jsonObject) throws Exception;

    List<TreeDTO<String>> findDiScriptByCatagoryId(String id, String repId, Integer pageNum, Integer pageSize);
}
