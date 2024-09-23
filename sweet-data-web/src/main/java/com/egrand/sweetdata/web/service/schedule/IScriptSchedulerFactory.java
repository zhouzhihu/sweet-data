package com.egrand.sweetdata.web.service.schedule;

import com.egrand.sweetdata.web.model.entity.Script;
import org.springframework.context.ApplicationContext;

public interface IScriptSchedulerFactory {
    /**
     * 初始化
     * @param applicationContext
     */
    void init(ApplicationContext applicationContext) throws Exception;

    /**
     * 添加定时任务
     * @param script 执行脚本
     * @param cron 时间表达式
     * @return
     */
    boolean addCronJob(Script script, String cron);

    /**
     * 更新定时任务
     * @param script 执行脚本
     * @param cron 时间表达式
     * @return
     */
    boolean updateCronJob(Script script, String cron);

    /**
     * 删除定时任务
     * @param script 执行脚本
     * @return
     */
    boolean removeJob(Script script);
}
