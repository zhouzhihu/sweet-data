package com.egrand.sweetdata.kettle.server.repository.service;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.egrand.sweetdata.core.enums.GlobalStatusEnum;
import com.egrand.sweetdata.core.exception.SweetMessageException;
import com.egrand.sweetdata.core.interceptor.Result;
import com.egrand.sweetdata.core.interceptor.TreeDTO;
import com.egrand.sweetdata.core.provider.repository.entity.SweetRepository;
import com.egrand.sweetdata.core.provider.repository.service.RepositoryProviderService;
import com.egrand.sweetdata.kettle.server.utils.RepositoryUtil;
import org.pentaho.di.repository.AbstractRepository;
import org.pentaho.di.repository.LongObjectId;
import org.pentaho.di.repository.RepositoryDirectoryInterface;
import java.util.ArrayList;
import java.util.List;

/**
 * Kettle提供的资源库接口Service实现
 */
public class KettleRepositoryProviderServiceImpl implements RepositoryProviderService {

    @Override
    public List<TreeDTO<String>> findDiCateryByRep(String id) throws Exception {
        List<TreeDTO<String>> treeList = new ArrayList<>();
        AbstractRepository abstractRepository = RepositoryUtil.getAbstractRepository(id);
        // 获取当前的路径信息
        RepositoryDirectoryInterface rdi = abstractRepository.loadRepositoryDirectoryTree().findDirectory("");
        List<TreeDTO<String>> subdirectories = RepositoryUtil.getSubdirectories(new ArrayList<>(), rdi);
        treeList.addAll(subdirectories);
        return subdirectories;
    }

    @Override
    public Result addCategory(JSONObject json) throws Exception {
        Result result = new Result();
        AbstractRepository abstractRepository = RepositoryUtil.getAbstractRepository(json.getString("repId"));
        RepositoryDirectoryInterface directory;
        if (json.containsKey("dirId") && !StrUtil.isEmpty(json.getString("dirId"))) {
            directory = abstractRepository.loadRepositoryDirectoryTree().
                    findDirectory(RepositoryUtil.getObjectId(abstractRepository, json.get("dirId")));
        } else {
            directory = abstractRepository.getUserHomeDirectory();
        }
        RepositoryDirectoryInterface directoryChild = directory.findChild(json.getString("name"));
        if (directoryChild == null) {
            abstractRepository.createRepositoryDirectory(directory, json.getString("name"));
            result.setCode("0000");
            result.setMessage("创建成功！");
        } else {
            result.setCode("9999");
            result.setMessage("目录已存在！");
        }

        return result;
    }

    @Override
    public Result<Object> deleteCategory(String dirId, String repId) throws Exception {
        Result result = new Result();
        AbstractRepository abstractRepository = RepositoryUtil.getAbstractRepository(repId);
        RepositoryDirectoryInterface directory = abstractRepository.loadRepositoryDirectoryTree().
                findDirectory(RepositoryUtil.getObjectId(abstractRepository, dirId));
        List<RepositoryDirectoryInterface> children = directory.getChildren();
        if (children.size() == 0) {
            abstractRepository.deleteRepositoryDirectory(directory);
            result.setCode("0000");
            result.setMessage("删除成功！");
        } else {
            result.setCode("9999");
            result.setMessage("当前目录存在下级目录或脚本，不允许删除！");
        }
        return result;
    }

    @Override
    public void updateCategory(JSONObject json) throws Exception {
        // 获取AbstractRepository实例
        AbstractRepository abstractRepository = RepositoryUtil.getAbstractRepository(json.getString("repId"));
        // 加载仓库目录树并找到指定的目录
        RepositoryDirectoryInterface directory = abstractRepository.loadRepositoryDirectoryTree().
                findDirectory(RepositoryUtil.getObjectId(abstractRepository, json.getLong("dirId")));
        // 使用新名称重命名目录
        abstractRepository.renameRepositoryDirectory(new LongObjectId(json.getLong("dirId")),
                directory.getParent(), json.getString("name"));
    }

    @Override
    public TreeDTO<String> findRepTreeById(String id, String type) throws Exception {
        TreeDTO<String> treeDTO = new TreeDTO<>();
        // 连接资源库
        AbstractRepository repository = RepositoryUtil.getAbstractRepository(id);
        // 遍历获取资源库信息
        treeDTO = RepositoryUtil.getRepTreeList(treeDTO, repository, repository.loadRepositoryDirectoryTree().findDirectory("/"), type);
        return treeDTO;
    }

    @Override
    public void testConnection(SweetRepository sweetRepository) {
        // 连接资源库
        AbstractRepository abstractRepository = RepositoryUtil.connection(sweetRepository);
        // 判断是否链接成功
        if (abstractRepository == null || !abstractRepository.isConnected()) {
            throw new SweetMessageException(GlobalStatusEnum.KETTLE_ERROR, "链接资源库失败");
        }
    }

    @Override
    public JSONArray getDatabasesByRepId(String id) throws Exception {
        AbstractRepository repository = RepositoryUtil.getAbstractRepository(id);
        return RepositoryUtil.getDatabases(repository);
    }

    @Override
    public String createRepository(JSONObject jsonObject) throws Exception {
        //持久化数据库，将数据库连接信息创建到服务器端
        RepositoryUtil.create(jsonObject);
        JSONObject reposityInfo = new JSONObject();
        reposityInfo.put("name", jsonObject.getString("name"));
        reposityInfo.put("description", "default");
        reposityInfo.put("type", "KettleDatabaseRepository");//固定为创建数据库资源库
        JSONObject extraOptions = new JSONObject();
        extraOptions.put("database", jsonObject.getString("name"));
        reposityInfo.put("extraOptions", extraOptions);
        //初始化建表语句
        String createTableSQL = RepositoryUtil.initSQL(reposityInfo, false);
        //执行建表语句
        String executeResult = RepositoryUtil.execute(reposityInfo, createTableSQL);
        return executeResult;
    }
}
