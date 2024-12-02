package com.egrand.sweetdata.kettle.server.repository.service;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.egrand.sweetdata.core.enums.GlobalStatusEnum;
import com.egrand.sweetdata.core.enums.RepTypeEnum;
import com.egrand.sweetdata.core.exception.SweetMessageException;
import com.egrand.sweetdata.core.interceptor.TreeDTO;
import com.egrand.sweetdata.core.provider.database.dto.DatasourceDTO;
import com.egrand.sweetdata.core.provider.database.service.DataBaseProviderService;
import com.egrand.sweetdata.core.provider.repository.dto.RepositoryCategoryOperateDTO;
import com.egrand.sweetdata.core.provider.repository.dto.RepositoryCategoryBaseDTO;
import com.egrand.sweetdata.core.provider.repository.entity.SweetRepository;
import com.egrand.sweetdata.core.provider.repository.service.RepositoryProviderService;
import com.egrand.sweetdata.kettle.server.utils.RepositoryUtil;
import org.pentaho.di.core.database.DatabaseMeta;
import org.pentaho.di.repository.AbstractRepository;
import org.pentaho.di.repository.RepositoryDirectoryInterface;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;

/**
 * Kettle提供的资源库接口Service实现
 */
public class KettleRepositoryProviderServiceImpl implements RepositoryProviderService {

    @Autowired
    private DataBaseProviderService dataBaseProviderService;

    @Override
    public List<TreeDTO<String>> findCategoryByRepId(String repId) throws Exception {
        List<TreeDTO<String>> treeList = new ArrayList<>();
        AbstractRepository abstractRepository = RepositoryUtil.getAbstractRepository(repId);
        // 获取当前的路径信息
        RepositoryDirectoryInterface rdi = abstractRepository.loadRepositoryDirectoryTree().findDirectory("");
        List<TreeDTO<String>> subdirectories = RepositoryUtil.getSubdirectories(new ArrayList<>(), rdi);
        treeList.addAll(subdirectories);
        return subdirectories;
    }

    @Override
    public Boolean addCategory(RepositoryCategoryOperateDTO repositoryCategoryOperateDTO) throws Exception {
        AbstractRepository abstractRepository = RepositoryUtil.getAbstractRepository(repositoryCategoryOperateDTO.getRepId());
        RepositoryDirectoryInterface directory;
        if (!StrUtil.isEmpty(repositoryCategoryOperateDTO.getDirId())) {
            directory = abstractRepository.loadRepositoryDirectoryTree().
                    findDirectory(RepositoryUtil.getObjectId(abstractRepository, repositoryCategoryOperateDTO.getDirId()));
        } else {
            directory = abstractRepository.getUserHomeDirectory();
        }
        RepositoryDirectoryInterface directoryChild = directory.findChild(repositoryCategoryOperateDTO.getName());
        if (null != directoryChild)
            throw new SweetMessageException("目录已存在！");
        abstractRepository.createRepositoryDirectory(directory, repositoryCategoryOperateDTO.getName());
        return true;
    }

    @Override
    public Boolean deleteCategory(RepositoryCategoryBaseDTO repositoryCategoryBaseDTO) throws Exception {
        AbstractRepository abstractRepository = RepositoryUtil.getAbstractRepository(repositoryCategoryBaseDTO.getRepId());
        RepositoryDirectoryInterface directory = abstractRepository.loadRepositoryDirectoryTree().
                findDirectory(RepositoryUtil.getObjectId(abstractRepository, repositoryCategoryBaseDTO.getDirId()));
        List<RepositoryDirectoryInterface> children = directory.getChildren();
        if (null != children && children.size() != 0)
            throw new SweetMessageException("当前目录存在下级目录或脚本，不允许删除！");
        abstractRepository.deleteRepositoryDirectory(directory);
        return true;
    }

    @Override
    public Boolean updateCategory(RepositoryCategoryOperateDTO repositoryCategoryOperateDTO) throws Exception {
        // 获取AbstractRepository实例
        AbstractRepository abstractRepository = RepositoryUtil.getAbstractRepository(repositoryCategoryOperateDTO.getRepId());
        // 加载仓库目录树并找到指定的目录
        RepositoryDirectoryInterface directory = abstractRepository.loadRepositoryDirectoryTree().
                findDirectory(RepositoryUtil.getObjectId(abstractRepository, repositoryCategoryOperateDTO.getDirId()));
        // 使用新名称重命名目录
        abstractRepository.renameRepositoryDirectory(RepositoryUtil.getObjectId(abstractRepository, repositoryCategoryOperateDTO.getDirId()),
                directory.getParent(), repositoryCategoryOperateDTO.getName());
        return true;
    }

    @Override
    public List<String> getCategory(RepositoryCategoryBaseDTO repositoryCategoryBaseDTO) throws Exception {
        AbstractRepository abstractRepository = RepositoryUtil.getAbstractRepository(repositoryCategoryBaseDTO.getRepId());
        RepositoryDirectoryInterface directory = abstractRepository.loadRepositoryDirectoryTree().
                findDirectory(RepositoryUtil.getObjectId(abstractRepository, repositoryCategoryBaseDTO.getDirId()));
        if (null != directory) {
            List<String> result = new ArrayList<>();
            result.add(directory.getObjectId().getId());
            result.add(directory.getName());
            result.add(directory.getPath());
            return result;
        }
        return null;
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
    public void testConnection(SweetRepository sweetRepository) throws Exception {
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
    public Boolean createRepository(SweetRepository sweetRepository) throws Exception {
        RepTypeEnum repTypeEnum = RepTypeEnum.getEnum(sweetRepository.getRepType());
        if (repTypeEnum != null) {
            switch (repTypeEnum) {
                case FILE:
                    RepositoryUtil.createFileRepository(sweetRepository);
                    break;
                case DB:
                    DatasourceDTO datasourceDTO = sweetRepository.toDatasourceDTO();
                    String dsUrl = this.dataBaseProviderService.getDataBaseUrl(datasourceDTO);
                    datasourceDTO.setDsUrl(dsUrl);
                    DatabaseMeta databaseMeta = new DatabaseMeta(this.dataBaseProviderService.getDataBaseXml(datasourceDTO));
                    //持久化数据库，将数据库连接信息创建到服务器端
                    RepositoryUtil.create(databaseMeta);
                    JSONObject reposityInfo = new JSONObject();
                    reposityInfo.put("name", sweetRepository.getRepName());
                    reposityInfo.put("description", "default");
                    //固定为创建数据库资源库
                    reposityInfo.put("type", "KettleDatabaseRepository");
                    JSONObject extraOptions = new JSONObject();
                    extraOptions.put("database", sweetRepository.getRepName());
                    reposityInfo.put("extraOptions", extraOptions);
                    //初始化建表语句
                    String createTableSQL = RepositoryUtil.initSQL(reposityInfo, false);
                    //执行建表语句
                    RepositoryUtil.execute(reposityInfo, createTableSQL);
                    RepositoryUtil.createDatabaseRepository(sweetRepository);
                    break;
                default:
                    throw new IllegalStateException("Unexpected value: " + sweetRepository.getRepType());
            }
        }
        return null;
    }
}
