package com.egrand.sweetdata.kettle.server.script;

import com.egrand.sweetdata.core.exception.SweetMessageException;
import com.egrand.sweetdata.core.interceptor.TreeDTO;
import com.egrand.sweetdata.core.provider.script.ScriptProviderService;
import com.egrand.sweetdata.core.provider.script.dto.DiScriptGenerationDTO;
import com.egrand.sweetdata.core.provider.script.dto.DiScriptMoveDTO;
import com.egrand.sweetdata.core.provider.script.dto.DiScriptSaveDTO;
import com.egrand.sweetdata.core.provider.script.dto.DiScriptUpdateDTO;
import com.egrand.sweetdata.core.provider.script.vo.DiScriptVO;
import com.egrand.sweetdata.core.utils.DiCanstant;
import com.egrand.sweetdata.core.utils.FileUtil;
import com.egrand.sweetdata.kettle.server.utils.RepositoryUtil;
import org.pentaho.di.base.AbstractMeta;
import org.pentaho.di.core.database.DatabaseMeta;
import org.pentaho.di.core.exception.KettleXMLException;
import org.pentaho.di.core.plugins.PluginRegistry;
import org.pentaho.di.core.plugins.StepPluginType;
import org.pentaho.di.job.JobMeta;
import org.pentaho.di.repository.*;
import org.pentaho.di.repository.filerep.KettleFileRepository;
import org.pentaho.di.repository.kdr.KettleDatabaseRepository;
import org.pentaho.di.trans.TransHopMeta;
import org.pentaho.di.trans.TransMeta;
import org.pentaho.di.trans.step.StepMeta;
import org.pentaho.di.trans.steps.insertupdate.InsertUpdateMeta;
import org.pentaho.di.trans.steps.tableinput.TableInputMeta;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Kettle提供的脚本接口Service实现
 */
public class KettleScriptProviderServiceImpl implements ScriptProviderService {

    @Autowired
    private SyncScriptServiceFactory syncScriptServiceFactory;

    @Override
    public String add(DiScriptSaveDTO diScriptSaveDTO) throws Exception {
        AbstractRepository abstractRepository = RepositoryUtil.getAbstractRepository(diScriptSaveDTO.getRepId());
        RepositoryDirectoryInterface directory = abstractRepository.loadRepositoryDirectoryTree()
                .findDirectory(RepositoryUtil.getObjectId(abstractRepository, diScriptSaveDTO.getDirId()));
        ObjectId id;
        if (DiCanstant.TRANS.equals(diScriptSaveDTO.getType())) {
            id = abstractRepository.getTransformationID(diScriptSaveDTO.getName(), directory);
            if (null != id)
                throw new SweetMessageException("当前转换已存在！");
            TransMeta a = new TransMeta();
            a.setRepositoryDirectory(directory);
            a.setName(diScriptSaveDTO.getName());
            abstractRepository.save(a, diScriptSaveDTO.getName(), null);
            id = abstractRepository.getTransformationID(diScriptSaveDTO.getName(), directory);
        } else {
            id = abstractRepository.getJobId(diScriptSaveDTO.getName(), directory);
            if (null != id)
                throw new SweetMessageException("当前作业已存在！");
            JobMeta jobMeta = new JobMeta();
            jobMeta.setRepositoryDirectory(directory);
            jobMeta.setName(diScriptSaveDTO.getName());
            abstractRepository.save(jobMeta, diScriptSaveDTO.getName(), null);
            id = abstractRepository.getJobId(diScriptSaveDTO.getName(), directory);
        }
        return id.getId();
    }

    @Override
    public void update(DiScriptUpdateDTO diScriptUpdateDTO) throws Exception {
        // 获取抽象仓库
        AbstractRepository abstractRepository = RepositoryUtil.getAbstractRepository(diScriptUpdateDTO.getRepId());
        // 加载仓库目录树并找到目标目录
        RepositoryDirectoryInterface directory = abstractRepository.loadRepositoryDirectoryTree().
                findDirectory(RepositoryUtil.getObjectId(abstractRepository, diScriptUpdateDTO.getDirId()));
        // 根据脚本类型进行重命名操作
        if (DiCanstant.TRANS.equals(diScriptUpdateDTO.getType())) {
            // 若脚本类型为转换，则重命名转换
            abstractRepository.renameTransformation(new LongObjectId(Long.valueOf(diScriptUpdateDTO.getScriptId())),
                    directory, diScriptUpdateDTO.getName());
        } else {
            // 若脚本类型为作业，则重命名作业
            abstractRepository.renameJob(new LongObjectId(Long.valueOf(diScriptUpdateDTO.getScriptId())),
                    directory, diScriptUpdateDTO.getName());
        }
    }

    @Override
    public Boolean move(DiScriptMoveDTO diScriptMoveDTO) throws Exception {
        AtomicReference<Boolean> isMove = new AtomicReference<>(true);
        AbstractRepository abstractRepository = RepositoryUtil.getAbstractRepository(diScriptMoveDTO.getRepId());
        RepositoryDirectoryInterface directory = abstractRepository.loadRepositoryDirectoryTree().
                findDirectory(RepositoryUtil.getObjectId(abstractRepository, diScriptMoveDTO.getDirId()));
        LongObjectId scriptId = new LongObjectId(Long.valueOf(diScriptMoveDTO.getScriptId()));
        //判断目标目录是否有重名
        List<RepositoryElementMetaInterface> jobAndTransformationObjects = abstractRepository.
                getJobAndTransformationObjects(directory.getObjectId(), false);
        if (DiCanstant.TRANS.equals(diScriptMoveDTO.getType())) {
            TransMeta transMeta = abstractRepository.loadTransformation(scriptId, null);
            jobAndTransformationObjects.forEach(meta -> {
                if (meta.getName().equals(transMeta.getName())) {
                    isMove.set(false);
                }
            });
            if (isMove.get()) {
                abstractRepository.renameTransformation(scriptId, directory, null);
                return true;
            }
            return false;
        } else {
            JobMeta jobMeta = abstractRepository.loadJob(scriptId, null);
            jobAndTransformationObjects.forEach(meta -> {
                if (meta.getName().equals(jobMeta.getName())) {
                    isMove.set(false);
                }
            });
            if (isMove.get()) {
                abstractRepository.renameJob(new LongObjectId(Long.valueOf(diScriptMoveDTO.getScriptId())), directory, null);
                return true;
            }
            return false;
        }
    }

    @Override
    public void delete(String repId, String id, String type) throws Exception {
        AbstractRepository abstractRepository = RepositoryUtil.getAbstractRepository(repId);
        if (DiCanstant.TRANS.equals(type)) {
            if(abstractRepository instanceof KettleFileRepository)
                abstractRepository.deleteTransformation(new StringObjectId(id));
            if (abstractRepository instanceof KettleDatabaseRepository)
                abstractRepository.deleteTransformation(new LongObjectId(Long.valueOf(id)));
        } else {
            if(abstractRepository instanceof KettleFileRepository)
                abstractRepository.deleteJob(new StringObjectId(id));
            if (abstractRepository instanceof KettleDatabaseRepository)
                abstractRepository.deleteJob(new LongObjectId(Long.valueOf(id)));
        }
    }

    @Override
    public List<TreeDTO<String>> findDiScriptByCategoryId(String repId, String categoryId) {
        List<TreeDTO<String>> subdirectories = null;
        try {
            AbstractRepository abstractRepository = RepositoryUtil.getAbstractRepository(repId);
            RepositoryDirectoryInterface directory = abstractRepository.loadRepositoryDirectoryTree().
                    findDirectory(RepositoryUtil.getObjectId(abstractRepository, categoryId));
            subdirectories = RepositoryUtil.getElementTree(abstractRepository, directory, null);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return subdirectories;
    }

    @Override
    public DiScriptVO generation(DiScriptGenerationDTO diScriptGenerationDTO) throws Exception {
        AbstractRepository abstractRepository = RepositoryUtil.getAbstractRepository(diScriptGenerationDTO.getRepId());
        RepositoryDirectoryInterface directory = abstractRepository.loadRepositoryDirectoryTree()
                .findDirectory(RepositoryUtil.getObjectId(abstractRepository, diScriptGenerationDTO.getDirId()));
//        ObjectId id = abstractRepository.getTransformationID(diScriptGenerationDTO.getName(), directory);
//        if (null != id)
//            throw new SweetMessageException("当前转换已存在！");
        SyncScriptService syncScriptService = syncScriptServiceFactory.getSyncScriptService(diScriptGenerationDTO);
        if (null == syncScriptService)
            throw new SweetMessageException("转换脚本实现不存在，转换错误！");
        AbstractMeta a = syncScriptService.generate(abstractRepository, diScriptGenerationDTO);
        a.setRepositoryDirectory(directory);
        a.setName(diScriptGenerationDTO.getName());
        abstractRepository.save(a, diScriptGenerationDTO.getName(), null);
        DiScriptVO diScriptVO = new DiScriptVO();
        ObjectId id;
        if (a instanceof TransMeta) {
            diScriptVO.setScriptType("1");
            id = abstractRepository.getTransformationID(diScriptGenerationDTO.getName(), directory);
        } else {
            id = abstractRepository.getJobId(diScriptGenerationDTO.getName(), directory);
            diScriptVO.setScriptType("0");
        }
        diScriptVO.setScriptId(id.getId());
        diScriptVO.setScriptName(a.getName());
        String rdiPath = a.getRepositoryDirectory().getPath();
        if (rdiPath.endsWith(FileUtil.separator)) {
            diScriptVO.setScriptPath(rdiPath.concat(a.getName()));
        } else {
            diScriptVO.setScriptPath(rdiPath.concat(FileUtil.separator).concat(a.getName()));
        }
        return diScriptVO;
    }

    /**
     * 两个库中的表名
     */
    public static String source_tablename = "test";
    public static String target_tablename = "target";

    /**
     * 数据库连接信息,适用于DatabaseMeta其中 一个构造器DatabaseMeta(String xml)
     */
    public static final String[] databasesXML = {
            "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" + "<connection>" + "<name>10.1.10.188</name>"
                    + "<server>10.1.10.188</server>" + "<type>MYSQL</type>" + "<access>Native</access>"
                    + "<database>egd-kettle</database>" + "<port>3306</port>" + "<username>root</username>"
                    + "<password>123456</password>" + "</connection>",
            "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" + "<connection>" + "<name>10.1.10.144</name>"
                    + "<server>10.1.10.144</server>" + "<type>MSSQLNATIVE</type>" + "<access>Native</access>"
                    + "<database>kettle_db</database>" + "<port>1433</port>" + "<username>sa</username>"
                    + "<password>wiki2012..</password>" + "</connection>" };

    /**
     * 生成一个转化,把一个数据库中的数据转移到另一个数据库中,只有两个步骤,第一个是表输入,第二个是表插入与更新操作
     *
     * @return
     * @throws KettleXMLException
     */
    public TransMeta generateMyOwnTrans() throws KettleXMLException {
        TransMeta transMeta = new TransMeta();
        // 设置转化的名称
        transMeta.setName("insert_update");
        // 添加转换的数据库连接
        for (int i = 0; i < databasesXML.length; i++) {
            DatabaseMeta databaseMeta = new DatabaseMeta(databasesXML[i]);
            transMeta.addDatabase(databaseMeta);
        }
        // registry是给每个步骤生成一个标识Id用
        PluginRegistry registry = PluginRegistry.getInstance();
        // 第一个表输入步骤(TableInputMeta)
        TableInputMeta tableInput = new TableInputMeta();
        String tableInputPluginId = registry.getPluginId(StepPluginType.class, tableInput);
        // 给表输入添加一个DatabaseMeta连接数据库
        DatabaseMeta database_source = transMeta.findDatabase("10.1.10.144");
        tableInput.setDatabaseMeta(database_source);
        String select_sql = "SELECT ID, NAME FROM " + source_tablename;
        tableInput.setSQL(select_sql);
        // 添加TableInputMeta到转换中
        StepMeta tableInputMetaStep = new StepMeta(tableInputPluginId, "源表输入", tableInput);
        // 给步骤添加在spoon工具中的显示位置
        tableInputMetaStep.setDraw(true);
        tableInputMetaStep.setLocation(100, 100);
        transMeta.addStep(tableInputMetaStep);
        // ******************************************************************
        // 第二个步骤插入与更新
        InsertUpdateMeta insertUpdateMeta = new InsertUpdateMeta();
        String insertUpdateMetaPluginId = registry.getPluginId(StepPluginType.class, insertUpdateMeta);
        // 添加数据库连接
        DatabaseMeta database_kettle = transMeta.findDatabase("10.1.10.188");
        insertUpdateMeta.setDatabaseMeta(database_kettle);
        // 设置操作的表
        insertUpdateMeta.setTableName(target_tablename);
        // 设置用来查询的关键字
        insertUpdateMeta.setKeyLookup(new String[] { "ID" });
        insertUpdateMeta.setKeyStream(new String[] { "ID" });
        insertUpdateMeta.setKeyStream2(new String[] { "" });// 一定要加上
        insertUpdateMeta.setKeyCondition(new String[] { "=" });
        // 设置要更新的字段
        String[] updatelookup = { "ID", "NAME" };
        String[] updateStream = { "ID", "NAME" };
        Boolean[] updateOrNot = { false, true };
        insertUpdateMeta.setUpdateLookup(updatelookup);
        insertUpdateMeta.setUpdateStream(updateStream);
        insertUpdateMeta.setUpdate(updateOrNot);
        // 添加步骤到转换中
        StepMeta insertUpdateStep = new StepMeta(insertUpdateMetaPluginId, "目标插入或更新", insertUpdateMeta);
        insertUpdateStep.setDraw(true);
        insertUpdateStep.setLocation(250, 100);
        transMeta.addStep(insertUpdateStep);
        // ******************************************************************

        // ******************************************************************
        // 添加hop把两个步骤关联起来
        transMeta.addTransHop(new TransHopMeta(tableInputMetaStep, insertUpdateStep));
        return transMeta;
    }
}
