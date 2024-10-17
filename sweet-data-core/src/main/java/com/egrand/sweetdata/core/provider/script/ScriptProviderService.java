package com.egrand.sweetdata.core.provider.script;

import com.alibaba.fastjson.JSONObject;
import com.egrand.sweetdata.core.interceptor.Result;
import com.egrand.sweetdata.core.interceptor.TreeDTO;

import java.util.List;

/**
 * 需要第三方脚本实现该接口，Sweet Data调用接口获取第三方脚本数据，用于完成脚本展示和其它业务逻辑实现；
 */
public interface ScriptProviderService {
    /**
     * 添加转换或作业
     * @param json 转换或作业信息
     * @return
     * @throws Exception
     */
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

    /**
     * 更新转换或作业
     * @param jsonObject 转换或作业
     * @throws Exception
     */
    void update(JSONObject jsonObject) throws Exception;

    /**
     * 移动转换或作业
     * @param jsonObject 转换或作业
     * @return
     * @throws Exception
     */
    Result moveScript(JSONObject jsonObject) throws Exception;

    /**
     * 查询资源库目录下的转换或作业
     * @param id        分类ID
     * @param repId     资源库ID
     * @param pageNum   页数
     * @param pageSize  页记录数
     * @return
     */
    List<TreeDTO<String>> findDiScriptByCatagoryId(String id, String repId, Integer pageNum, Integer pageSize);
}
