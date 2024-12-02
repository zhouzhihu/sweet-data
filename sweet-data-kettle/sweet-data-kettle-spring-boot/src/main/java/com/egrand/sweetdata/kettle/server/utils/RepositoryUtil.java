package com.egrand.sweetdata.kettle.server.utils;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.egrand.sweetdata.core.provider.database.dto.DatasourceDTO;
import com.egrand.sweetdata.core.provider.database.service.DataBaseProviderService;
import com.egrand.sweetdata.kettle.server.database.DatabaseCodec;
import com.egrand.sweetdata.core.enums.GlobalStatusEnum;
import com.egrand.sweetdata.core.enums.RepTypeEnum;
import com.egrand.sweetdata.core.exception.SweetMessageException;
import com.egrand.sweetdata.core.interceptor.TreeDTO;
import com.egrand.sweetdata.core.provider.repository.entity.SweetRepository;
import com.egrand.sweetdata.core.provider.repository.service.SweetRepositoryService;
import com.egrand.sweetdata.core.utils.*;
import com.egrand.sweetdata.kettle.server.repository.pool.RepositoryObjectPool;
import lombok.extern.slf4j.Slf4j;
import org.pentaho.di.core.Const;
import org.pentaho.di.core.DBCache;
import org.pentaho.di.core.database.Database;
import org.pentaho.di.core.database.DatabaseMeta;
import org.pentaho.di.core.database.PartitionDatabaseMeta;
import org.pentaho.di.core.database.SqlScriptStatement;
import org.pentaho.di.core.exception.KettleDatabaseException;
import org.pentaho.di.core.exception.KettleException;
import org.pentaho.di.core.exception.KettleXMLException;
import org.pentaho.di.core.logging.KettleLogStore;
import org.pentaho.di.core.logging.LoggingObjectInterface;
import org.pentaho.di.core.logging.LoggingObjectType;
import org.pentaho.di.core.logging.SimpleLoggingObject;
import org.pentaho.di.core.plugins.PluginRegistry;
import org.pentaho.di.core.plugins.RepositoryPluginType;
import org.pentaho.di.core.row.RowMetaInterface;
import org.pentaho.di.i18n.BaseMessages;
import org.pentaho.di.repository.*;
import org.pentaho.di.repository.filerep.KettleFileRepository;
import org.pentaho.di.repository.filerep.KettleFileRepositoryMeta;
import org.pentaho.di.repository.kdr.KettleDatabaseRepository;
import org.pentaho.di.repository.kdr.KettleDatabaseRepositoryMeta;
import org.pentaho.di.ui.core.database.dialog.SQLEditor;
import org.pentaho.ui.database.Messages;
import org.springframework.util.StringUtils;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * kettle资源库工具类
 */
@Slf4j
public class RepositoryUtil {
    /**
     * 资源库缓存
     */
    private static final Map<String, AbstractRepository> DATABASE_REP = new ConcurrentHashMap<>();

    /**
     * 日志对象接口
     */
    public static final LoggingObjectInterface loggingObject = new SimpleLoggingObject("DatabaseController", LoggingObjectType.DATABASE, null);

    /**
     * 连接资源库
     *
     * @param sweetRepository 连接参数
     */
    public static AbstractRepository connection(SweetRepository sweetRepository) throws Exception {
        AbstractRepository repository = getRepository(sweetRepository.getIdStr());
        // 判断资源库是否在缓存中
        if (null != repository) {
            //判断资源库连接状态
            if (repository.isConnected()) {
                return repository;
            } else {
                log.warn("资源库链接已断开，即将进行重连！！！");
            }
        }
        repository = createConnection(sweetRepository);
        // 返回资源库
        return repository;
    }

    /**
     * 断开指定资源库
     *
     * @param repId 资源库ID
     */
    public static void disconnection(String repId) {
        AbstractRepository repository = getRepository(repId);
        // 判断资源库是否在缓存中
        if (null != repository) {
            // 断开连接
            repository.disconnect();
            repository.clearSharedObjectCache();
            // 清除缓存
            DATABASE_REP.remove(repId);
        }
    }

    /**
     * 断开所有资源库
     */
    public static void disconnectionAll() {
        if (CollectionUtil.isNotEmpty(DATABASE_REP)) {
            // 断开连接
            DATABASE_REP.values().forEach(repository -> {
                repository.disconnect();
                repository.clearSharedObjectCache();
            });
            // 清除缓存
            DATABASE_REP.clear();
        }
    }

    /**
     * 通过资源库ID获取资源库
     *
     * @param repId 资源库ID
     * @return {@link AbstractRepository}
     */
    private static AbstractRepository getRepository(String repId) {
        if (StrUtil.isEmpty(repId) || !DATABASE_REP.containsKey(repId))
            return null;
        return DATABASE_REP.getOrDefault(repId, null);
    }

    public static JSONArray getDatabases(Repository repository) throws KettleException {
        List<DatabaseMeta> databaseMetaList;
        JSONArray jsonArray = new JSONArray();
        if (repository instanceof KettleDatabaseRepository) {
            KettleDatabaseRepository kettleDatabaseRepository = (KettleDatabaseRepository) repository;
            databaseMetaList = kettleDatabaseRepository.getDatabases();
            databaseMetaList.forEach(databaseMeta -> jsonArray.add(DatabaseCodec.encode(databaseMeta)));
        } else if (repository instanceof KettleFileRepository) {
            KettleFileRepository kettleFileRepository = (KettleFileRepository) repository;
            databaseMetaList = kettleFileRepository.readDatabases();
            databaseMetaList.forEach(databaseMeta -> jsonArray.add(DatabaseCodec.encode(databaseMeta)));
        }
        return jsonArray;
    }

    /**
     * 通过repId从连接池中获取资源库
     *
     * @param repId 资源库id
     * @return {@link AbstractRepository}
     */
    public static AbstractRepository getAbstractRepository(String repId) throws Exception {
        ThreadLocal<com.egrand.sweetdata.kettle.server.repository.pool.RepositoryObject> objectThreadLocal = new ThreadLocal<>();
        RepositoryObjectPool repositoryObjectPool = SpringContextHolder.getBean("repositoryObjectPool");
        com.egrand.sweetdata.kettle.server.repository.pool.RepositoryObject repositoryObject = repositoryObjectPool.borrowObject(repId);
        AbstractRepository abstractRepository = repositoryObject.getRepository();
        SweetRepositoryService sweetRepositoryService = SpringContextHolder.getBean(SweetRepositoryService.class);
        SweetRepository sweetRepository = sweetRepositoryService.loadRepositoryById(repId);
        if (abstractRepository instanceof KettleFileRepository) {
            KettleFileRepository fileRepository = (KettleFileRepository) abstractRepository;
            if (!fileRepository.isConnected()) {
                fileRepository.disconnect();
                fileRepository.connect(sweetRepository.getRepUsername(), sweetRepository.getRepPassword());
                repositoryObject.setRepository(fileRepository);
            }
        } else if (abstractRepository instanceof KettleDatabaseRepository) {
            //链接资源库
            KettleDatabaseRepository repository = (KettleDatabaseRepository) abstractRepository;
            //判断数据库连接是否断开
            if (repository.getDatabase().getConnection().isClosed()) {
                log.info("资源库已断开，正在重连。");
                repository.init(repository.getRepositoryMeta());
                repository.disconnect();
                repository.connect(sweetRepository.getRepUsername(), sweetRepository.getRepPassword());
                repositoryObject.setRepository(repository);
            }
        }
        //将资源库对象放进本地线程变量
        objectThreadLocal.set(repositoryObject);
        //释放资源库对象
        repositoryObjectPool.returnObject(repId, objectThreadLocal.get());
        return abstractRepository;
    }

    /**
     * 根据资源库类型获取ObjectId，通常数据库资源库为整形，文件资源库为字符串类型
     *
     * @param abstractRepository
     * @param object
     * @return
     */
    public static ObjectId getObjectId(AbstractRepository abstractRepository, Object object) {
        ObjectId objectId = null;
        if (abstractRepository instanceof KettleDatabaseRepository) {
            objectId = new LongObjectId(Long.parseLong(object.toString()));
        } else if (abstractRepository instanceof KettleFileRepository) {
            objectId = new StringObjectId(object.toString());
        }
        return objectId;
    }

    /**
     * 创建资源库链接
     *
     * @param sweetRepository
     * @return
     */
    private static AbstractRepository createConnection(SweetRepository sweetRepository) throws Exception {
        // 不存在就创建资源库
        AbstractRepository repository = null;
        RepTypeEnum repTypeEnum = RepTypeEnum.getEnum(sweetRepository.getRepType());
        if (repTypeEnum != null) {
            switch (repTypeEnum) {
                case FILE:
                    repository = createFileRepository(sweetRepository);
                    break;
                case DB:
                    repository = createDatabaseRepository(sweetRepository);
                    break;
                default:
                    throw new IllegalStateException("Unexpected value: " + sweetRepository.getRepType());
            }
        }
        return repository;
    }

    /**
     * 连接到文件资源库
     *
     * @param sweetRepository 连接参数
     */
    public static AbstractRepository createFileRepository(SweetRepository sweetRepository) {
        // 判断文件是否存在
        String baseDir = FileUtil.replaceSeparator(sweetRepository.getRepBasePath());
        if (StringUtil.isEmpty(baseDir) || !new File(baseDir).exists()) {
            throw new SweetMessageException(GlobalStatusEnum.KETTLE_ERROR, "文件资源库不存在");
        }
        // 文件资源库元数据
        KettleFileRepositoryMeta frm = new KettleFileRepositoryMeta();
        frm.setBaseDirectory(baseDir);
        frm.setName(sweetRepository.getRepName());
        // 初始化资源库
        KettleFileRepository rep = new KettleFileRepository();
        rep.init(frm);
        // 开始连接资源库
        try {
            rep.connect(sweetRepository.getRepUsername(), sweetRepository.getRepPassword());
        } catch (KettleException e) {
            String msg = "连接文件资源库失败";
            log.error(msg, e);
            throw new SweetMessageException(GlobalStatusEnum.KETTLE_ERROR, msg);
        }
        // 缓存资源库信息
        if (StrUtil.isNotEmpty(sweetRepository.getIdStr())) {
            DATABASE_REP.put(sweetRepository.getIdStr(), rep);
        }
        return rep;
    }

    /**
     * 连接到数据库资源库
     *
     * @param sweetRepository 连接参数
     */
    public static AbstractRepository createDatabaseRepository(SweetRepository sweetRepository) throws Exception {
        // 获取数据连接元
        DataBaseProviderService dataBaseProviderService = SpringContextHolder.getBean(DataBaseProviderService.class);
        DatasourceDTO datasourceDTO = sweetRepository.toDatasourceDTO();
        String dsUrl = dataBaseProviderService.getDataBaseUrl(datasourceDTO);
        datasourceDTO.setDsUrl(dsUrl);
        DatabaseMeta databaseMeta = new DatabaseMeta(dataBaseProviderService.getDataBaseXml(datasourceDTO));
        // 数据库资源库元
        KettleDatabaseRepositoryMeta repositoryMeta = new KettleDatabaseRepositoryMeta();
        repositoryMeta.setConnection(databaseMeta);
        repositoryMeta.setName(sweetRepository.getRepName());
        // 初始化并连接到数据库资源库
        KettleDatabaseRepository repository = new KettleDatabaseRepository();
        repository.init(repositoryMeta);
        // 开始连接资源库
        try {
            repository.connect(sweetRepository.getRepUsername(), sweetRepository.getRepPassword());
        } catch (KettleException e) {
            String msg = "连接数据库资源库失败";
            log.error(msg, e);
            throw new SweetMessageException(GlobalStatusEnum.KETTLE_ERROR, msg);
        }
        // 缓存资源库信息
        if (sweetRepository.getIdStr() != null) {
            DATABASE_REP.put(sweetRepository.getIdStr(), repository);
        }
        return repository;
    }

    /**
     * @param treeDTO    数据封装对象
     * @param repository 资源库
     * @param rdi        当前路径
     * @param objectType 脚本类型
     * @return
     */
    public static TreeDTO<String> getRepTreeList(TreeDTO<String> treeDTO, Repository repository, RepositoryDirectoryInterface rdi, String objectType) {
        if (!repository.isConnected()) {
            log.info("连接已断开");
        }
        treeDTO = transTree((RepositoryDirectory) rdi);
        //获取子集并添加到父级对象中
        try {
            if ("0".equals(objectType)) {
                treeDTO.setChildren(getElementTree(repository, rdi, RepositoryObjectType.JOB));
            } else if ("1".equals(objectType)) {
                treeDTO.setChildren(getElementTree(repository, rdi, RepositoryObjectType.TRANSFORMATION));
            } else {
                treeDTO.setChildren(getElementTree(repository, rdi, null));
            }
        } catch (KettleException e) {
            throw new RuntimeException(e);
        }
        int childrenSize = rdi.getChildren().size();
        if (childrenSize > 0) {
            for (int i = 0; i < childrenSize; i++) {
                RepositoryDirectory subDir = rdi.getSubdirectory(i);
                TreeDTO<String> childrenTreeDTO = new TreeDTO<>();
                childrenTreeDTO = getRepTreeList(childrenTreeDTO, repository, subDir, objectType);
                //添加子集，需先取出子集对象
                List<TreeDTO<String>> children = treeDTO.getChildren();
                children.add(childrenTreeDTO);
                treeDTO.setChildren(children);
            }
        }
        return treeDTO;
    }

    /**
     * 获取当前目录下的子目录信息
     *
     * @param rdi 当前目录
     * @return {@link List}
     */
    public static List<TreeDTO<String>> getSubdirectories(List<TreeDTO<String>> treeList, RepositoryDirectoryInterface rdi) {
        //将父级目录添加至返回数组中
        treeList.add(transTree((RepositoryDirectory) rdi));
        // 获取子目录的数量
        int subDirSize = rdi.getNrSubdirectories();
        if (subDirSize > 0) {
            for (int i = 0; i < subDirSize; i++) {
                RepositoryDirectory subDir = rdi.getSubdirectory(i);
                treeList = getSubdirectories(treeList, subDir);
            }
        }
        return treeList;
    }

    private static TreeDTO transTree(RepositoryDirectory subDir) {
        TreeDTO<String> tree = new TreeDTO<>();
        tree.setId(subDir.getObjectId().getId());
        tree.setText(subDir.getName());
        tree.setLeaf(false);
        tree.setExpand(true);
        tree.setExtra(subDir.getPath());
        //需判断父级是否为空
        String pid = subDir.getParent() == null ? null : subDir.getParent().getObjectId().toString();
        tree.setPid("0".equals(pid) ? "0" : pid);
        return tree;
    }

    /**
     * 获取当前目录下的转换和作业
     *
     * @param repository 资源库
     * @param rdi        当前目录
     * @param objectType 查询指定脚本类型
     * @return {@link List}
     * @throws KettleException 异常
     */
    public static List<TreeDTO<String>> getElementTree(Repository repository, RepositoryDirectoryInterface rdi, RepositoryObjectType objectType) throws KettleException {
        List<TreeDTO<String>> treeList = new ArrayList<>();
        List<RepositoryElementMetaInterface> list = repository.getJobAndTransformationObjects(rdi.getObjectId(), false);
        if (null != list) {
            String rdiPath = rdi.getPath();
            list.forEach(element -> {
                if (objectType == null || objectType.equals(element.getObjectType())) {
                    TreeDTO<String> tree = new TreeDTO<>();
                    tree.setId(element.getObjectType().getTypeDescription() + "@" + rdi.getObjectId().getId() + "@" + element.getObjectId().getId());
                    //tree.setId(element.getObjectId().getId());
                    tree.setText(element.getName());
                    tree.setIcon("jstree-file");
                    tree.setPid(rdi.getObjectId().getId());
                    tree.setLeaf(true);
                    tree.setExpand(false);
                    tree.setObjectType(element.getObjectType().getTypeDescription());
                    if (rdiPath.endsWith(FileUtil.separator)) {
                        tree.setExtra(rdiPath.concat(element.getName()));
                    } else {
                        tree.setExtra(rdiPath.concat(FileUtil.separator).concat(element.getName()));
                    }
                    treeList.add(tree);
                }
            });
        }
        return treeList;
    }

    /***
     * 创建资源库流程：
     * 1、持久化数据库信息（承载资源库的数据库） function create（）
     * 2、根据数据库，初始化创库脚本          function initSQL（）
     * 3、执行数据库初始化SQL语句            function execute（）
     */

    /**
     *
     * 持久化数据库信息
     * 新增资源库之前，需先持久化数据库
     * @param database 数据库Meta
     * @throws KettleException
     */
    public static void create(DatabaseMeta database) throws KettleException {
        RepositoriesMeta repositories = new RepositoriesMeta();
        if (repositories.readData()) {
            DatabaseMeta previousMeta = repositories.searchDatabase(database.getName());
            if (previousMeta != null) {
                repositories.removeDatabase(repositories.indexOfDatabase(previousMeta));
            }
            repositories.addDatabase(database);
            repositories.writeData();
        }
    }

    /**
     * 生成数据库初始化数据库脚本
     *
     * @param reposityInfo 资源库信息
     * @param upgrade      是否重建（true:已存在则重新创建，false:不重新创建）
     * @throws IOException
     * @throws KettleException
     */
    public static String initSQL(JSONObject reposityInfo, Boolean upgrade) throws IOException, KettleException {
        //url参数：reposityInfo={"name":"2","description":"3","type":"KettleDatabaseRepository","extraOptions":{"database":"kettle-test\t"}}&upgrade=false
        //JSONObject jsonObject = JSONObject.parseObject(reposityInfo);
        StringBuffer sql = new StringBuffer();
        KettleDatabaseRepositoryMeta repositoryMeta = (KettleDatabaseRepositoryMeta) RepositoryUtil.decode(reposityInfo);
        if (repositoryMeta.getConnection() != null) {
            KettleDatabaseRepository rep = (KettleDatabaseRepository) PluginRegistry.getInstance().loadClass(RepositoryPluginType.class, repositoryMeta, Repository.class);
            rep.init(repositoryMeta);

            ArrayList<String> statements = new ArrayList<String>();
            rep.connectionDelegate.connect(true, true);
            rep.createRepositorySchema(null, upgrade, statements, true);


            sql.append("-- Repository creation/upgrade DDL: ").append(Const.CR);
            sql.append("--").append(Const.CR);
            sql.append("-- Nothing was created nor modified in the target repository database.").append(Const.CR);
            sql.append("-- Hit the OK button to execute the generated SQL or Close to reject the changes.").append(Const.CR);
            sql.append("-- Please note that it is possible to change/edit the generated SQL before execution.").append(Const.CR);
            sql.append("--").append(Const.CR);
            for (String statement : statements) {
                statement = statement.replace("'N'", "'0'");
                statement = statement.replace("'Y'", "'1'");
                if (statement.endsWith(";")) {
                    //mysql没有BOOLEAN,会自动转换成tinyint类型，所以需要在插入的时候，将N,Y转换
                    sql.append(statement).append(Const.CR);
                } else {
                    sql.append(statement).append(";").append(Const.CR).append(Const.CR);
                }
            }
        }
        //log.info(sql.toString());
        //返回SQL
        return sql.toString();
        //JsonUtils.success(StringEscapeHelper.encode());
    }

    /***
     * 创建资源库，执行创表语句
     * @param reposityInfo  initSQL方法中的同名参数
     * @param script        initSQL方法中返回值，SQL语句
     * @throws Exception
     */
    public static String execute(JSONObject reposityInfo, String script) throws Exception {
        //JSONObject jsonObject = JSONObject.parseObject(reposityInfo);
        String result = "";
        KettleDatabaseRepositoryMeta repositoryMeta = (KettleDatabaseRepositoryMeta) RepositoryUtil.decode(reposityInfo);
        if (repositoryMeta.getConnection() != null) {
            KettleDatabaseRepository rep = (KettleDatabaseRepository) PluginRegistry.getInstance().loadClass(RepositoryPluginType.class, repositoryMeta, Repository.class);
            rep.init(repositoryMeta);

            DatabaseMeta connection = repositoryMeta.getConnection();
            StringBuffer message = new StringBuffer();

            Database db = new Database(loggingObject, connection);
            boolean first = true;
            PartitionDatabaseMeta[] partitioningInformation = connection.getPartitioningInformation();

            for (int partitionNr = 0; first
                    || (partitioningInformation != null && partitionNr < partitioningInformation.length); partitionNr++) {
                first = false;
                String partitionId = null;
                if (partitioningInformation != null && partitioningInformation.length > 0) {
                    partitionId = partitioningInformation[partitionNr].getPartitionId();
                }
                try {
                    db.connect(partitionId);
                    List<SqlScriptStatement> statements = connection.getDatabaseInterface().getSqlScriptStatements(StringEscapeHelper.decode(script));

                    int nrstats = 0;
                    for (SqlScriptStatement sql : statements) {
                        if (sql.isQuery()) {
                            // A Query

                            nrstats++;
                            List<Object[]> rows = db.getRows(sql.getStatement(), 1000);
                            RowMetaInterface rowMeta = db.getReturnRowMeta();
                            if (rows.size() > 0) {
//	                      PreviewRowsDialog prd =
//	                        new PreviewRowsDialog( shell, ci, SWT.NONE, BaseMessages.getString(
//	                          PKG, "SQLEditor.ResultRows.Title", Integer.toString( nrstats ) ), rowMeta, rows );
//	                      prd.open();
                            } else {
//	                      MessageBox mb = new MessageBox( shell, SWT.ICON_INFORMATION | SWT.OK );
//	                      mb.setMessage( BaseMessages.getString( PKG, "SQLEditor.NoRows.Message", sql ) );
//	                      mb.setText( BaseMessages.getString( PKG, "SQLEditor.NoRows.Title" ) );
//	                      mb.open();
                            }
                        } else {

                            // A DDL statement
                            nrstats++;
                            int startLogLine = KettleLogStore.getLastBufferLineNr();
                            try {

                                db.execStatement(sql.getStatement());

                                message.append(BaseMessages.getString(SQLEditor.class, "SQLEditor.Log.SQLExecuted", sql));
                                message.append(Const.CR);

                                // Clear the database cache, in case we're using one...
                                if (DBCache.getInstance() != null) {
                                    DBCache.getInstance().clear(connection.getName());
                                }

                                // mark the statement in green in the dialog...
                                //
                                sql.setOk(true);
                            } catch (Exception dbe) {
                                sql.setOk(false);
                                String error = BaseMessages.getString(SQLEditor.class, "SQLEditor.Log.SQLExecError", sql, dbe.toString());
                                message.append(error).append(Const.CR);
                            } finally {
                                int endLogLine = KettleLogStore.getLastBufferLineNr();
                                sql.setLoggingText(KettleLogStore.getAppender().getLogBufferFromTo(
                                        db.getLogChannelId(), true, startLogLine, endLogLine).toString());
                                sql.setComplete(true);
                            }
                        }
                    }

                    message.append(BaseMessages.getString(SQLEditor.class, "SQLEditor.Log.StatsExecuted", Integer.toString(nrstats)));
                    if (partitionId != null) {
                        message.append(BaseMessages.getString(SQLEditor.class, "SQLEditor.Log.OnPartition", partitionId));
                    }
                    message.append(Const.CR);
                } finally {
                    db.disconnect();
                }
            }
            result = message.toString();
        }
        return result;

    }

    private static RepositoryMeta decode(JSONObject jsonObject) throws KettleException {
        String id = jsonObject.containsKey("type") ? jsonObject.getString("type") : "";
        RepositoryMeta repositoryMeta = PluginRegistry.getInstance().loadClass(RepositoryPluginType.class, id, RepositoryMeta.class);
        repositoryMeta.setName(jsonObject.containsKey("name") ? jsonObject.getString("name") : "");
        repositoryMeta.setDescription(jsonObject.containsKey("description") ? jsonObject.getString("description") : "");

        if (repositoryMeta instanceof KettleDatabaseRepositoryMeta) {
            KettleDatabaseRepositoryMeta kettleDatabaseRepositoryMeta = (KettleDatabaseRepositoryMeta) repositoryMeta;

            RepositoriesMeta input = new RepositoriesMeta();
            if (input.readData()) {
                JSONObject extraOptions = jsonObject.containsKey("extraOptions") ? jsonObject.getJSONObject("extraOptions") : null;
                DatabaseMeta connection = input.searchDatabase(extraOptions.containsKey("database") ? extraOptions.getString("database") : null);
                kettleDatabaseRepositoryMeta.setConnection(connection);
            }
        } else if (repositoryMeta instanceof KettleFileRepositoryMeta) {
            KettleFileRepositoryMeta input = (KettleFileRepositoryMeta) repositoryMeta;

            JSONObject extraOptions = jsonObject.containsKey("extraOptions") ? jsonObject.getJSONObject("extraOptions") : null;
            input.setBaseDirectory(extraOptions.containsKey("hidingHidden") ? extraOptions.getString("basedir") : "");
            input.setReadOnly("Y".equalsIgnoreCase(extraOptions.containsKey("readOnly") ? extraOptions.getString("readOnly") : null));
            input.setHidingHiddenFiles("Y".equalsIgnoreCase(extraOptions.containsKey("hidingHidden") ? extraOptions.getString("hidingHidden") : null));
        }

        return repositoryMeta;
    }
}
