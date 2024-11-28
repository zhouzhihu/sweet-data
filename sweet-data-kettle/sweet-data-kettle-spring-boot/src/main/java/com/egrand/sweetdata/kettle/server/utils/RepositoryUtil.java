package com.egrand.sweetdata.kettle.server.utils;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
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
    public static AbstractRepository connection(SweetRepository sweetRepository) {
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

    /**
     * 创建资源库链接
     *
     * @param sweetRepository
     * @return
     */
    private static AbstractRepository createConnection(SweetRepository sweetRepository) {
        // 不存在就创建资源库
        AbstractRepository repository = null;
        RepTypeEnum repTypeEnum = RepTypeEnum.getEnum(sweetRepository.getRepType());
        if (repTypeEnum != null) {
            switch (repTypeEnum) {
                case FILE:
                    repository = fileRepository(sweetRepository);
                    break;
                case DB:
                    repository = databaseRepository(sweetRepository);
                    break;
                default:
                    throw new IllegalStateException("Unexpected value: " + sweetRepository.getRepType());
            }
        }
        return repository;
    }

    /**
     * 连接到数据库资源库
     *
     * @param sweetRepository 连接参数
     */
    private static AbstractRepository databaseRepository(SweetRepository sweetRepository) {
        // 获取数据连接元
        DatabaseMeta dataMeta = new DatabaseMeta(sweetRepository.getDbName(), sweetRepository.getDbType(), sweetRepository.getDbAccess(),
                sweetRepository.getDbHost(), sweetRepository.getDbName(),
                sweetRepository.getDbPort(), sweetRepository.getDbUsername(), sweetRepository.getDbPassword());
        // 设置连接池
        /*databaseMeta.setUsingConnectionPool(true);
        databaseMeta.setInitialPoolSize(20);
        databaseMeta.setMaximumPoolSize(100);*/
        //连接池其他属性
        dataMeta.setAttributes(setProperties(dataMeta.getAttributes(), dataMeta.getPluginId()));
        // 数据库资源库元
        KettleDatabaseRepositoryMeta repositoryMeta = new KettleDatabaseRepositoryMeta();
        repositoryMeta.setConnection(dataMeta);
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
     * 设置数据库属性，同客户端数据库配置界面
     *
     * @return
     */
    private static Properties setProperties(Properties properties, String databaseType) {
        //properties.setProperty("PORT_NUMBER", "3306");
        //** 一般 **//*
        //使用结果流游标
        properties.setProperty("STREAM_RESULTS", "");
        //** -------------------------------------------------------------------- **//*

        /** 高级配置 **/
        //支持时间戳数据类型
        //properties.setProperty("SUPPORTS_TIMESTAMP_DATA_TYPE", "Y");
        //支持布尔数据类型
        //properties.setProperty("SUPPORTS_BOOLEAN_DATA_TYPE", "Y");
        //标识符使用引号括起来
        properties.setProperty("QUOTE_ALL_FIELDS", "N");
        //强制标识符为小写
        properties.setProperty("FORCE_IDENTIFIERS_TO_LOWERCASE", "N");
        //强制标识符大写
        properties.setProperty("FORCE_IDENTIFIERS_TO_UPPERCASE", "N");
        //properties.setProperty("PRESERVE_RESERVED_WORD_CASE", "");
        //默认模式名，在没有其他模式名时启用
        //properties.setProperty("PREFERRED_SCHEMA_NAME", "");
        //连接成功以后要执行的SQL，多条使用分号隔开
        //properties.setProperty("SQL_CONNECT", "");
        /** -------------------------------------------------------------------- **/

        /** 选项 命名参数**/
        if (databaseType.equals("MYSQL")) {
            //最小交互数据量，如设置为10的话，查询100条数据，需要和数据库交互10次
            properties.setProperty("EXTRA_OPTION_MYSQL.defaultFetchSize", "500");
            properties.setProperty("EXTRA_OPTION_MYSQL.useCursorFetch", "true");
            //配置字符集
            properties.setProperty("EXTRA_OPTION_MYSQL.characterEncoding", "utf8");
            //不使用SSL连接MYSQL
            properties.setProperty("EXTRA_OPTION_MYSQL.useSSL", "false");
            // 配置断线自动重新链接
            //properties.setProperty("EXTRA_OPTION_MYSQL.autoReconnect", "true");
            //验证数据库连接的查询语句
            properties.setProperty("POOLING_validationQuery", "select 2");
        } else if (databaseType.equals("OEACLE")) {
            //验证数据库连接的查询语句
            properties.setProperty("POOLING_validationQuery", "select 1 from dual");
        }
        /** -------------------------------------------------------------------- **/

        /**连接池配置,布尔类型必须使用n/y，不区分大小写**/
        //是否使用连接池
        properties.setProperty("USE_POOLING", "Y");
        //初始化连接数目
        properties.setProperty("POOLING_INITIAL_POOL_SIZE", "10");
        //允许最大连接数
        properties.setProperty("POOLING_MAXIMUM_POOL_SIZE", "200");
        //控制 PoolGuard 是否允许访问底层连接
        //properties.setProperty("POOLING_accessToUnderlyingConnectionAllowed", "");
        //连接池创建的默认连接目录
        //properties.setProperty("POOLING_defaultCatalog", "");
        //是否只读
        properties.setProperty("POOLING_defaultReadOnly", "N");
        //此池创建的连接的默认 TransactionIsolation 状态。
        //properties.setProperty("POOLING_defaultTransactionIsolation", "");
        //启动池时创建的初始连接数。
        //properties.setProperty("POOLING_initialSize", "");
        //是否自动提交
        properties.setProperty("POOLING_defaultAutoCommit", "Y");
        //连接池支持的最大连接数
        properties.setProperty("POOLING_maxActive", "80");
        //连接池中最多可空闲maxIdle个连接
        properties.setProperty("POOLING_maxIdle", "10");
        //可以同时从语句池中分配的打开语句的最大数量，或者为零表示无限制。
        properties.setProperty("POOLING_maxOpenPreparedStatements", "0");
        //连接池中连接用完时,新的请求等待时间,毫秒，-1，表示无限等待，直到超时为止
        properties.setProperty("POOLING_maxWait", "-1");
        //连接池中最小空闲连接数，当连接数少于此值时，连接池会创建连接来补充到该值的数量
        properties.setProperty("POOLING_minIdle", "10");
        //为此池启用准备好的语句池
        //properties.setProperty("POOLING_poolPreparedStatements", "");
        //标记以在超过 removeAbandonedTimeout 时删除放弃的连接
        //properties.setProperty("POOLING_removeAbandoned", "");
        //可以删除放弃的连接之前的超时时间（以秒为单位）。
        //properties.setProperty("POOLING_removeAbandonedTimeout", "");
        //申请连接时执行validationQuery检测连接是否有效，做了这个配置会降低性能。
        properties.setProperty("POOLING_testOnBorrow", "Y");
        //归还连接时执行validationQuery检测连接是否有效，做了这个配置会降低性能
        properties.setProperty("POOLING_testOnReturn", "N");
        //建议配置为Y，不影响性能，并且保证安全性。申请连接的时候检测，如果空闲时间大于timeBetweenEvictionRunsMillis，执行validationQuery检测连接是否有效。
        properties.setProperty("POOLING_testWhileIdle", "N");
        //空闲对象驱逐线程运行之间休眠的毫秒数。 当为非肯定时，不会运行空闲的对象驱逐线程
        //properties.setProperty("POOLING_timeBetweenEvictionRunsMillis", "");
        /** -------------------------------------------------------------------- **/
        /** 集群配置 **/
        //是否为集群
        //properties.setProperty("IS_CLUSTERED", "N");
        return properties;
    }

    /**
     * 连接到文件资源库
     *
     * @param sweetRepository 连接参数
     */
    private static AbstractRepository fileRepository(SweetRepository sweetRepository) {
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
        if (sweetRepository.getIdStr() != null) {
            DATABASE_REP.put(sweetRepository.getIdStr(), rep);
        }
        return rep;
    }

    /**
     * 批量连接资源库
     *
     * @param list 连接参数列表
     */
    public static void connectionBatch(List<SweetRepository> list) {
        list.forEach(RepositoryUtil::connection);
    }

    /**
     * 断开指定资源库
     *
     * @param repId 资源库ID
     */
    public static void disconnection(String repId) {
        // 检查资源库是否存在
        if (DATABASE_REP.containsKey(repId)) {
            AbstractRepository repository = DATABASE_REP.get(repId);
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
     * 持久化数据库信息
     * 新增资源库之前，需先持久化数据库
     *
     * @param databaseInfo //{"name":"test","type":"MYSQL","access":0,"hostname":"120.79.236.37","databaseName":"kettle-test","port":"3306","username":"kettle-test","password":"YwMTH7ZBKxsB6ePf","supportBooleanDataType":true,"supportTimestampDataType":true,"preserveReservedCaseCheck":true,"extraOptions":[],"usingConnectionPool":"N","initialPoolSize":"5","maximumPoolSize":"10","partitioned":"N","partitionInfo":[]}
     * @throws IOException
     * @throws KettleException
     */
    public static void create(JSONObject databaseInfo) throws IOException, KettleException {
        JSONObject result = new JSONObject();
        DatabaseMeta database = checkDatabase(databaseInfo, result);
        if (result.size() > 0) {
            //返回错误信息
            //JsonUtils.fail(result.toString());
            return;
        }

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

    public static JSONObject encode(RepositoryMeta repositoryMeta) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("name", repositoryMeta.getName());
        jsonObject.put("description", repositoryMeta.getDescription());
        jsonObject.put("type", repositoryMeta.getId());

        if (repositoryMeta instanceof KettleDatabaseRepositoryMeta) {
            KettleDatabaseRepositoryMeta input = (KettleDatabaseRepositoryMeta) repositoryMeta;
            JSONObject extraOptions = new JSONObject();
            extraOptions.put("database", input.getConnection().getName());
            jsonObject.put("extraOptions", extraOptions);
        } else if (repositoryMeta instanceof KettleFileRepositoryMeta) {
            KettleFileRepositoryMeta input = (KettleFileRepositoryMeta) repositoryMeta;

            JSONObject extraOptions = new JSONObject();
            extraOptions.put("basedir", input.getBaseDirectory());
            extraOptions.put("hidingHidden", input.isHidingHiddenFiles() ? "Y" : "N");
            extraOptions.put("readOnly", input.isReadOnly() ? "Y" : "N");
            jsonObject.put("extraOptions", extraOptions);
        }

        return jsonObject;
    }

    public static RepositoryMeta decode(JSONObject jsonObject) throws KettleException {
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

    public static DatabaseMeta checkDatabase(JSONObject databaseInfo, JSONObject result) throws KettleDatabaseException, IOException {
        DatabaseMeta database = DatabaseCodec.decode(databaseInfo);

        if (database.isUsingConnectionPool()) {
            String parameters = "";
            JSONArray pool_params = databaseInfo.getJSONArray("pool_params");
            if (pool_params != null) {
                for (int i = 0; i < pool_params.size(); i++) {
                    JSONObject jsonObject2 = pool_params.getJSONObject(i);
                    Boolean enabled = jsonObject2.getBoolean("enabled");
                    String parameter = jsonObject2.getString("name");
                    String value = jsonObject2.getString("defValue");

                    if (!enabled) {
                        continue;
                    }

                    if (!StringUtils.hasText(value)) {
                        parameters = parameters.concat(parameter).concat(System.getProperty("line.separator"));
                    }
                }

            }

            if (parameters.length() > 0) {
                String message = Messages.getString("DataHandler.USER_INVALID_PARAMETERS").concat(parameters);
                result.put("message", message);
                return database;
            }
        }

        String[] remarks = database.checkParameters();
        String message = "";

        if (remarks.length != 0) {
            for (int i = 0; i < remarks.length; i++) {
                message = message.concat("* ").concat(remarks[i]).concat(System.getProperty("line.separator"));
            }
            result.put("message", message);

            return database;
        }

        return database;
    }

    public static JSONArray getDatabases(Repository repository) throws KettleException {
        List<DatabaseMeta> databaseMetaList = null;
        JSONArray jsonArray = new JSONArray();
        if (repository instanceof KettleDatabaseRepository) {
            KettleDatabaseRepository kettleDatabaseRepository = (KettleDatabaseRepository) repository;
            databaseMetaList = kettleDatabaseRepository.getDatabases();
            databaseMetaList.forEach(databaseMeta -> {
                jsonArray.add(DatabaseCodec.encode(databaseMeta));
            });
        } else if (repository instanceof KettleFileRepository) {
            KettleFileRepository kettleFileRepository = (KettleFileRepository) repository;
            databaseMetaList = kettleFileRepository.readDatabases();
            databaseMetaList.forEach(databaseMeta -> {
                jsonArray.add(DatabaseCodec.encode(databaseMeta));
            });
        }
        return jsonArray;
    }
}
