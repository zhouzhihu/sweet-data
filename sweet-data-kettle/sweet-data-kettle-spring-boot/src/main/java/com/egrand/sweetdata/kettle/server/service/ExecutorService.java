package com.egrand.sweetdata.kettle.server.service;

import com.egrand.sweetdata.kettle.vo.ExecutorParam;
import org.pentaho.di.core.exception.KettleException;
import org.pentaho.di.core.exception.KettleMissingPluginsException;
import org.pentaho.di.core.exception.KettleXMLException;
import org.pentaho.di.repository.AbstractRepository;

/**
 * 执行Service接口
 */
public interface ExecutorService {

    /**
     * 异步执行文件
     * @param fullPathName 执行文件路径
     * @param executorParam 执行参数
     * @param executeCallback 项目执行回调
     */
    void asyncExecuteByFile(String fullPathName, ExecutorParam executorParam, ExecuteCallback executeCallback)
            throws KettleXMLException, KettleMissingPluginsException;

    /**
     * 执行文件
     * @param fullPathName 执行文件路径
     * @param executorParam 执行参数
     * @param executeCallback 项目执行回调
     */
    void executeByFile(String fullPathName, ExecutorParam executorParam, ExecuteCallback executeCallback)
            throws KettleXMLException, KettleMissingPluginsException;

    /**
     * 异步执行运行资源库中资源
     * @param rep          资源库对象
     * @param repPath      文件在资源库中路径（Job/Trans）
     * @param fileName     文件名称
     * @param executorParam 执行参数
     * @param executeCallback 项目执行回调
     */
    void asyncExecuteByRepository(AbstractRepository rep, String repPath, String fileName,
                                  ExecutorParam executorParam, ExecuteCallback executeCallback) throws KettleException;

    /**
     * 运行资源库中资源
     * @param rep          资源库对象
     * @param repPath      文件在资源库中路径（Job/Trans）
     * @param fileName     文件名称
     * @param executorParam 执行参数
     * @param executeCallback 项目执行回调
     */
    void executeByRepository(AbstractRepository rep, String repPath, String fileName,
                             ExecutorParam executorParam, ExecuteCallback executeCallback) throws KettleException;

    /**
     * 暂停或者恢复执行器
     * @param executorId 执行器id
     * @return 返回是否处于暂停中状态
     */
    boolean pauseResume(String executorId);

    /**
     * 停止执行器
     * @param executorId 执行器id
     */
    boolean stop(String executorId);

    /**
     * 判断执行器是否在缓存中
     * @param executorId 执行器id
     * @return
     */
    boolean checkExists(String executorId);
}
