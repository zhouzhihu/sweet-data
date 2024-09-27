package com.egrand.sweetdata.web.service.impl;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.egrand.sweetdata.core.enums.GlobalStatusEnum;
import com.egrand.sweetdata.core.exception.SweetMessageException;
import com.egrand.sweetdata.core.interceptor.Result;
import com.egrand.sweetdata.core.interceptor.TreeDTO;
import com.egrand.sweetdata.core.repository.RepositoryUtil;
import com.egrand.sweetdata.core.utils.BeanUtil;
import com.egrand.sweetdata.core.config.SweetDataProperties;
import com.egrand.sweetdata.core.utils.FileUtil;
import com.egrand.sweetdata.core.utils.StringUtil;
import com.egrand.sweetdata.web.mapper.RepositoryMapper;
import com.egrand.sweetdata.web.model.EgdUser;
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
    private SweetDataProperties sweetDataProperties;

    public Repository loadById(String id) {
        return repRepository.selectById(id);
    }

    @Override
    public RepositoryUrlInfo getRepositoryUrlInfoById(String id) {
        Repository kRepository = repRepository.selectById(id);
        RepositoryUrlInfo repDto = null;
        if (kRepository != null) {
            repDto = BeanUtil.copyProperties(kRepository, RepositoryUrlInfo.class);
        }
        repDto.setUrl(sweetDataProperties.getSpoonUrl());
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
        repDto.setUrl(sweetDataProperties.getSpoonUrl() + "?" + encryptionUrl);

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

    public void deleteBatch(List<String> ids) {
        repRepository.deleteBatchIds(ids);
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
        /*Page<KRepository> result = repRepository.selectPage(new Page<KRepository>(page, rows), queryWrapper);
        return result;*/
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


    public List<TreeDTO<String>> findTransRepTreegridById(String id, String dirPath) throws Exception {
        AbstractRepository repository = RepositoryUtil.getAbstractRepository(id);
        // 遍历获取资源库信息
        List<TreeDTO<String>> repositoryTreeList = RepositoryUtil.getRepositoryTreeListTj(repository, dirPath);
        //repository.disconnect();
        return dataFormat(repositoryTreeList);
        //return repositoryTreeList;
    }

    public void testConnection(Repository repository) {
        // 连接资源库
        AbstractRepository abstractRepository = RepositoryUtil.connection(repository);
        // 判断是否链接成功
        if (abstractRepository == null || !abstractRepository.isConnected()) {
            throw new SweetMessageException(GlobalStatusEnum.KETTLE_ERROR, "链接资源库失败");
        }
    }

    /*public KRepository getByRepName(String repName) {
        QueryWrapper<KRepository> queryWrapper = new QueryWrapper<>();
        queryWrapper.like("NAME", repName);
        List<KRepository> userList = repRepository.selectList(queryWrapper);
    }*/


    /**
     * 数据格式转化
     *
     * @param repositoryTreeList
     */
    private List<TreeDTO<String>> dataFormat(List<TreeDTO<String>> repositoryTreeList) {
        List<TreeDTO<String>> resultList = new ArrayList<>();
        repositoryTreeList.forEach(treeDTO -> {
            String id = treeDTO.getId();
            List<TreeDTO<String>> children = treeDTO.getChildren();
            if (children != null) {
                children.forEach(childrenTree -> {
                    String id1 = childrenTree.getId();
                    if (childrenTree.getChildren() != null) {
                        //末级脚本
                        childrenTree.getChildren().forEach(childrens -> {
                            childrens.setPid(id1);
                            childrens.setChildren(null);
                            resultList.add(childrens);
                        });
                    }
                    childrenTree.setChildren(null);
                    resultList.add(childrenTree);
                    childrenTree.setPid(id);
                });
            }
            treeDTO.setChildren(null);
            resultList.add(treeDTO);
        });
        return resultList;
    }

//    public List<TreeDTO<String>> initTransRep(String id, String dirPath) throws Exception {
//        Repository kRepository = repRepository.selectById(id);
//        if (kRepository != null) {
//            AbstractRepository repository = RepositoryUtil.getAbstractRepository(id);
//            if (!repository.isConnected()) {
//                try {
//                    repository.connect(kRepository.getRepUsername(), kRepository.getRepPassword());
//                } catch (KettleException e) {
//                    e.printStackTrace();
//                }
//            }
//            // 初始化资源库
//            try {
//                List<String> collect = Arrays.asList(DiCanstant.REPOSITORY_CONSTANT);
//                RepositoryDirectoryInterface rdi = repository.loadRepositoryDirectoryTree().findDirectory(dirPath);
//                collect.forEach(s -> {
//                    RepositoryDirectoryInterface directory = rdi.findDirectory(s);
//                    if (directory == null) {
//                        try {
//                            repository.createRepositoryDirectory(rdi, s);
//                        } catch (KettleException e) {
//                            e.printStackTrace();
//                        }
//                    }
//                });
//                // 遍历获取资源库信息
//                List<TreeDTO<String>> repositoryTreeList = RepositoryUtil.getRepositoryTreeListTj(repository, dirPath);
//                repositoryTreeList.forEach(sl -> {
//                    dataRepositoryFormat(sl, sl.getId());
//                });
//                List<DiCategory> categoryList = new ArrayList<>();
//                List<DiScript> scripts = new ArrayList<>();
//                for (int i = 0; i < repositoryTreeList.size(); i++) {
//                    TreeDTO<String> t = repositoryTreeList.get(i);
//                    categoryList.addAll(getCategoryChild(t, collect, id, String.format("%03d", i + 1)));
//                }
//                repositoryTreeList.forEach(t -> {
//                    scripts.addAll(getScriptChild(t, collect, id));
//                });
//                // 先清除对应repId的数据
////                List<DiCategory> byRepId = diCategoryMapper.findByRepIdOrderByCode(String.valueOf(id));
//                diCategoryMapper.deleteByRepId(String.valueOf(id));
////                List<DiScript> scriptList = diScriptMapper.findByRepId(String.valueOf(id));
//                diScriptMapper.deleteByRepId(String.valueOf(id));
//                // 将资源库的脚本导入数据库
//                diCategoryMapper.insertAll(categoryList);
//                if (scripts.size() > 0) {
//                    diScriptMapper.insertAll(scripts);
//                }
//                //repository.disconnect();
//                List<TreeDTO<String>> treeDTOS1 = dataFormat(repositoryTreeList);
//                return dataFormat(repositoryTreeList);
//            } catch (Exception e) {
//                String msg = "初始化资源库信息失败";
//                e.printStackTrace();
//                throw new SweetMessageException(GlobalStatusEnum.KETTLE_ERROR, msg);
//            }
//            //return repositoryTreeList;
//        } else {
//            return null;
//        }
//    }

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

    /**
     * 数据格式转化
     *
     * @param tList
     */
    private static void dataRepositoryFormat(TreeDTO<String> tList, String id) {
        List<TreeDTO<String>> children = tList.getChildren();
        if (children != null) {
            children.forEach(childrenTree -> {
                childrenTree.setPid(id);
                dataRepositoryFormat(childrenTree, childrenTree.getId());
            });

        }

    }

//    private static List<DiCategory> getCategoryChild(TreeDTO<String> t, List<String> collect, String id, String s) {
//        List<DiCategory> cs = new ArrayList<>();
//        if (t.getIcon() == null) {
//            DiCategory d = new DiCategory();
//            d.setCode(s);
//            diFormate(d, t, collect, id);
//            cs.add(d);
//            if (t.getChildren() != null) {
//                List<TreeDTO<String>> children = t.getChildren();
//                for (int i = 0; i < children.size(); i++) {
//                    TreeDTO<String> c = children.get(i);
//                    cs.addAll(getCategoryChild(c, collect, id, s + String.format("%03d", i + 1)));
//                }
//            }
//        }
//        return cs;
//    }
//
//    private static void diFormate(DiCategory d, TreeDTO t, List<String> s, String id) {
//        if (Objects.nonNull(t)) {
//            d.setId(StringUtil.generateUniqueId());
//            d.setCategoryId(t.getId());
//            d.setCategoryPid(t.getPid());
//            d.setName(t.getText());
//            d.setRepId(id + "");
//            d.setPath(t.getExtra() + "");
//            if (s.contains(t.getText()) && StringUtils.isEmpty(t.getPid())) {
//                d.setIsDefault("1");
//            } else {
//                d.setIsDefault("0");
//            }
//        }
//    }
//
//    private static List<DiScript> getScriptChild(TreeDTO<String> t, List<String> collect, String id) {
//        List<DiScript> cs = new ArrayList<>();
//        if (t.getIcon() != null) {
//            DiScript d = new DiScript();
//            scriptFormate(d, t, collect, id);
//            cs.add(d);
//        }
//        if (t.getChildren() != null) {
//            t.getChildren().forEach(c -> {
//                cs.addAll(getScriptChild(c, collect, id));
//            });
//        }
//        return cs;
//    }
//
//    private static void scriptFormate(DiScript d, TreeDTO t, List<String> s, String id) {
//        if (Objects.nonNull(t)) {
//            d.setCreateDate(new Date());
//            String uuid = UUID.randomUUID().toString();
//            uuid = uuid.replaceAll("-", "");
//            d.setId(uuid);
//            d.setPath(t.getExtra() + "");
//            String scriptType = "0";
//            if (t.getObjectType().equals("transformation")) {
//                scriptType = "1";
//            }
//            d.setType(scriptType);
//            d.setRepId(id + "");
//            d.setName(t.getText());
//            String id1 = t.getId();
//            String substring = id1.substring(id1.indexOf("@") + 1, id1.lastIndexOf("@"));
//            String substring1 = id1.substring(id1.lastIndexOf("@") + 1, id1.length());
//            d.setCategoryId(t.getPid());
//            d.setScriptId(substring1);
//        }
//    }

//    /**
//     * 根据资源库ID，返回资源库连接对象
//     *
//     * @param id
//     * @return
//     */
//    public AbstractRepository getRepositoryById(String id) {
//        Repository kRepository = repRepository.selectById(id);
//        AbstractRepository repository = null;
//        if (kRepository != null) {
//            // 连接资源库
//            repository = RepositoryUtil.connection(kRepository);
//            if (!repository.isConnected()) {
//                try {
//                    repository.connect(kRepository.getRepUsername(), kRepository.getRepPassword());
//                } catch (KettleException e) {
//                    e.printStackTrace();
//                }
//            }
//        }
//        return repository;
//    }
}
