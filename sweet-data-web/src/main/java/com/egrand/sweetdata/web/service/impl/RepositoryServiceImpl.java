package com.egrand.sweetdata.web.service.impl;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.egrand.sweetdata.core.provider.repository.entity.SweetRepository;
import com.egrand.sweetdata.core.provider.repository.vo.RepositoryVO;
import com.egrand.sweetdata.kettle.server.properties.SweetKettleProperties;
import com.egrand.sweetdata.core.enums.GlobalStatusEnum;
import com.egrand.sweetdata.core.exception.SweetMessageException;
import com.egrand.sweetdata.core.interceptor.Result;
import com.egrand.sweetdata.core.interceptor.TreeDTO;
import com.egrand.sweetdata.kettle.server.utils.RepositoryUtil;
import com.egrand.sweetdata.core.utils.BeanUtil;
import com.egrand.sweetdata.core.utils.FileUtil;
import com.egrand.sweetdata.core.utils.StringUtil;
import com.egrand.sweetdata.web.mapper.RepositoryMapper;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.model.RepositoryUrlInfo;
import com.egrand.sweetdata.web.model.entity.Repository;
import com.egrand.sweetdata.web.service.RepositoryService;
import com.github.pagehelper.PageInfo;
import org.pentaho.di.repository.AbstractRepository;
import org.pentaho.di.repository.LongObjectId;
import org.pentaho.di.repository.RepositoryDirectoryInterface;
import org.pentaho.di.repository.RepositoryObjectType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 资源库Service实现
 */
@Service
public class RepositoryServiceImpl extends ServiceImpl<RepositoryMapper, Repository> implements RepositoryService {

    @Autowired
    private RepositoryMapper repRepository;

    @Autowired
    private SweetKettleProperties sweetKettleProperties;

    public Repository loadById(String id) {
        return repRepository.selectById(id);
    }

    @Override
    public SweetRepository loadRepositoryById(String id) {
        return repRepository.selectById(id);
    }

    @Override
    public RepositoryUrlInfo getRepositoryUrlInfoById(String id) {
        Repository kRepository = repRepository.selectById(id);
        RepositoryUrlInfo repDto = null;
        if (kRepository != null) {
            repDto = BeanUtil.copyProperties(kRepository, RepositoryUrlInfo.class);
        }
        repDto.setUrl(sweetKettleProperties.getSpoonUrl());
        return repDto;
    }

    @Override
    public RepositoryUrlInfo getEncryptionUrl(String id, int type, String scriptId) {
        // 通过id查询KRepository对象
        Repository kRepository = repRepository.selectById(id);

        // 创建DiRespository对象
        RepositoryUrlInfo repDto = null;

        // 如果KRepository对象不为空，则将其属性复制到repDto对象中
        if (kRepository != null) {
            repDto = BeanUtil.copyProperties(kRepository, RepositoryUrlInfo.class);
        }

        // 构建加密URL
        String encryptionUrl = "rep=" + repDto.getRepName() + "&user=" + repDto.getRepUsername() + "&pass=" + repDto.getRepPassword();

        // 根据类型添加脚本id
        if (type == 1) {
            encryptionUrl = encryptionUrl + "&trans=" + scriptId;
        } else {
            encryptionUrl = encryptionUrl + "&job=" + scriptId;
        }

        // 清空密码和用户名
        repDto.setRepPassword("");
        repDto.setRepUsername("");

        // 加密URL
        //encryptionUrl = SecUtil.encrypt(encryptionUrl.trim());

        // 设置最终的URL地址
        repDto.setUrl(sweetKettleProperties.getSpoonUrl() + "?" + encryptionUrl);

        // 返回加密后的DiRespository对象
        return repDto;
    }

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
            directory = abstractRepository.loadRepositoryDirectoryTree().findDirectory(RepositoryUtil.getObjectId(abstractRepository, json.get("dirId")));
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
        RepositoryDirectoryInterface directory = abstractRepository.loadRepositoryDirectoryTree().findDirectory(RepositoryUtil.getObjectId(abstractRepository, dirId));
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
        RepositoryDirectoryInterface directory = abstractRepository.loadRepositoryDirectoryTree().findDirectory(RepositoryUtil.getObjectId(abstractRepository, json.getLong("dirId")));

        // 使用新名称重命名目录
        abstractRepository.renameRepositoryDirectory(new LongObjectId(json.getLong("dirId")), directory.getParent(), json.getString("name"));
    }

    public void add(EgdUser egdUser, Repository repository) {
        repository.setId(StringUtil.generateUniqueId());
        repository.setAddTime(new Date());
        repository.setAddUser(egdUser.getId());
        repository.setEditTime(new Date());
        repository.setEditUser(egdUser.getId());
        // 添加资源库
        repository.setRepBasePath(FileUtil.replaceSeparator(repository.getRepBasePath()));
        repRepository.insert(repository);
    }

    public void delete(String id) {
        repRepository.deleteById(id);
    }

    public void update(Repository repository) {
        repRepository.updateById(repository);
    }

    public PageInfo<Repository> findRepListByPage(Repository repository, Integer page, Integer rows) {
        LambdaQueryWrapper<Repository> queryWrapper = new LambdaQueryWrapper<>();
        if (repository != null) {
            queryWrapper.orderByDesc(Repository::getEditTime);
            queryWrapper.eq(Repository::getRepName, repository.getRepName());
        }
        List<Repository> kRepositories = repRepository.selectList(queryWrapper);
        PageInfo<Repository> pageInfo = new PageInfo<>(kRepositories);
        return pageInfo;
    }

    public List<Repository> findRepList() {
        return repRepository.selectList(new QueryWrapper<>());
    }

    public TreeDTO<String> findRepTreeById(String id, RepositoryObjectType objectType) throws Exception {
        Repository kRepository = repRepository.selectById(id);
        TreeDTO<String> treeDTO = new TreeDTO<>();
        if (kRepository != null) {
            // 连接资源库
            AbstractRepository repository = RepositoryUtil.getAbstractRepository(id);
            // 遍历获取资源库信息
            treeDTO = RepositoryUtil.getRepTreeList(treeDTO, repository, repository.loadRepositoryDirectoryTree().findDirectory("/"), objectType);
        }
        return treeDTO;
    }

    public void testConnection(Repository repository) {
        // 连接资源库
        AbstractRepository abstractRepository = RepositoryUtil.connection(repository);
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
    public List<String> listIds() {
        return repRepository.listIds();
    }

    @Override
    public List<RepositoryVO> getProjectRepository(EgdUser egdUser, String projectId) {
        LambdaQueryWrapper<Repository> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByDesc(Repository::getEditTime);
        queryWrapper.eq(Repository::getProjectId, projectId);
        List<Repository> repositoryList = repRepository.selectList(queryWrapper);
        if (null == repositoryList || repositoryList.size() == 0)
            return null;
        List<RepositoryVO> repositoryVOList = new ArrayList<>();
        for (Repository repository : repositoryList) {
            RepositoryVO repositoryVO = new RepositoryVO();
            BeanUtil.copyProperties(repository, repositoryVO);
            repositoryVOList.add(repositoryVO);
        }
        return repositoryVOList;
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
