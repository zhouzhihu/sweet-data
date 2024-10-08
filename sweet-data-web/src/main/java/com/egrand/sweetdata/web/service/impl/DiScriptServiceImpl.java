package com.egrand.sweetdata.web.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.egrand.sweetdata.core.interceptor.Result;
import com.egrand.sweetdata.core.interceptor.TreeDTO;
import com.egrand.sweetdata.kettle.server.utils.RepositoryUtil;
import com.egrand.sweetdata.core.utils.DiCanstant;
import com.egrand.sweetdata.web.service.DiScriptService;
import org.pentaho.di.job.JobMeta;
import org.pentaho.di.repository.*;
import org.pentaho.di.repository.filerep.KettleFileRepository;
import org.pentaho.di.repository.kdr.KettleDatabaseRepository;
import org.pentaho.di.trans.TransMeta;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 资源库脚本Service实现
 */
@Service
public class DiScriptServiceImpl implements DiScriptService {
    @Override
    public Result add(JSONObject json) throws Exception {
        Result result = new Result();
        AbstractRepository abstractRepository = RepositoryUtil.getAbstractRepository(json.getString("repId"));
        RepositoryDirectoryInterface directory = abstractRepository.loadRepositoryDirectoryTree().findDirectory(RepositoryUtil.getObjectId(abstractRepository, json.get("dirId")));
        ObjectId id;
        if (DiCanstant.TRANS.equals(json.getString("type"))) {
            id = abstractRepository.getTransformationID(json.getString("name"), directory);
            if (id == null) {
                TransMeta a = new TransMeta();
                a.setRepositoryDirectory(directory);
                a.setName(json.getString("name"));
                abstractRepository.save(a, json.getString("name"), null);
                id = abstractRepository.getTransformationID(json.getString("name"), directory);
            } else {
                result.setCode("9999");
                result.setMessage("当前转换已存在！");
            }
        } else {
            id = abstractRepository.getJobId(json.getString("name"), directory);
            if (id == null) {
                JobMeta jobMeta = new JobMeta();
                jobMeta.setRepositoryDirectory(directory);
                jobMeta.setName(json.getString("name"));
                abstractRepository.save(jobMeta, json.getString("name"), null);
                id = abstractRepository.getJobId(json.getString("name"), directory);
            } else {
                result.setCode("9999");
                result.setMessage("当前作业已存在！");
            }
        }
        result.setResult(id);
        return result;
    }

    @Override
    public void delete(String repId, String id, String type) throws Exception {
        AbstractRepository abstractRepository = RepositoryUtil.getAbstractRepository(repId);
        //RepositoryDirectoryInterface directory = abstractRepository.loadRepositoryDirectoryTree().findDirectory(new LongObjectId(json.getLong("dirId")));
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
    public void update(JSONObject jsonObject) throws Exception {
        // 获取抽象仓库
        AbstractRepository abstractRepository = RepositoryUtil.getAbstractRepository(jsonObject.getString("repId"));
        // 加载仓库目录树并找到目标目录
        RepositoryDirectoryInterface directory = abstractRepository.loadRepositoryDirectoryTree().findDirectory(RepositoryUtil.getObjectId(abstractRepository, jsonObject.getLong("dirId")));
        // 根据脚本类型进行重命名操作
        if (DiCanstant.TRANS.equals(jsonObject.getString("type"))) {
            // 若脚本类型为转换，则重命名转换
            abstractRepository.renameTransformation(new LongObjectId(jsonObject.getLong("scriptId")), directory, jsonObject.getString("name"));
        } else {
            // 若脚本类型为作业，则重命名作业
            abstractRepository.renameJob(new LongObjectId(jsonObject.getLong("scriptId")), directory, jsonObject.getString("name"));
        }
    }

    @Override
    public Result moveScript(JSONObject json) throws Exception {
        Result result = new Result();
        result.setCode("0000");
        result.setMessage("移动成功。");
        AtomicReference<Boolean> isMove = new AtomicReference<>(true);
        AbstractRepository abstractRepository = RepositoryUtil.getAbstractRepository(json.getString("repId"));
        RepositoryDirectoryInterface directory = abstractRepository.loadRepositoryDirectoryTree().findDirectory(RepositoryUtil.getObjectId(abstractRepository, json.getLong("dirId")));
        LongObjectId scriptId = new LongObjectId(Long.valueOf(json.getLong("scriptId")));
        //判断目标目录是否有重名
        List<RepositoryElementMetaInterface> jobAndTransformationObjects = abstractRepository.getJobAndTransformationObjects(directory.getObjectId(), false);
        if (DiCanstant.TRANS.equals(json.getString("type"))) {
            TransMeta transMeta = abstractRepository.loadTransformation(scriptId, null);
            jobAndTransformationObjects.forEach(meta -> {
                if (meta.getName().equals(transMeta.getName())) {
                    result.setCode("9999");
                    result.setMessage("移动失败，目标目录存在同名转换！");
                    isMove.set(false);
                }
            });
            if (isMove.get()) {
                abstractRepository.renameTransformation(scriptId, directory, null);
            }
        } else {
            JobMeta jobMeta = abstractRepository.loadJob(scriptId, null);
            jobAndTransformationObjects.forEach(meta -> {
                if (meta.getName().equals(jobMeta.getName())) {
                    result.setCode("9999");
                    result.setMessage("移动失败，目标目录存在同名作业！");
                    isMove.set(false);
                }
            });
            if (isMove.get()) {
                abstractRepository.renameJob(new LongObjectId(Long.valueOf(json.getLong("scriptId"))), directory, null);
            }
        }
        return result;
    }

    @Override
    public List<TreeDTO<String>> findDiScriptByCatagoryId(String id, String repId, Integer pageNum, Integer pageSize) {
        List<TreeDTO<String>> subdirectories = null;
        try {
            AbstractRepository abstractRepository = RepositoryUtil.getAbstractRepository(repId);
            RepositoryDirectoryInterface directory = abstractRepository.loadRepositoryDirectoryTree().findDirectory(RepositoryUtil.getObjectId(abstractRepository, id));
            subdirectories = RepositoryUtil.getElementTree(abstractRepository, directory, null);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return subdirectories;
    }
}
