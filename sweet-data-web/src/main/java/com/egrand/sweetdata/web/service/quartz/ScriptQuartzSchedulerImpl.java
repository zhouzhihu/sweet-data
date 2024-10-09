package com.egrand.sweetdata.web.service.quartz;

import com.egrand.sweetdata.core.enums.GlobalStatusEnum;
import com.egrand.sweetdata.core.provider.execute.enums.ScriptTypeEnum;
import com.egrand.sweetdata.core.exception.SweetMessageException;
import com.egrand.sweetdata.core.utils.StringUtil;
import com.egrand.sweetdata.web.model.entity.Script;
import com.egrand.sweetdata.web.service.schedule.IScriptScheduler;
import com.google.common.collect.ImmutableMap;
import lombok.extern.slf4j.Slf4j;
import org.quartz.*;
import org.quartz.impl.StdSchedulerFactory;
import org.springframework.stereotype.Component;

/**
 * Quartz定时任务实现
 */
@Component
@Slf4j
public class ScriptQuartzSchedulerImpl implements IScriptScheduler {

    private static final SchedulerFactory SCHEDULER_FACTORY = new StdSchedulerFactory();
    
    @Override
    public boolean addCronJob(Script script, String cron) {
        // 获取定时任务需要的参数
        QuartzDTO dto = getQuartzDTO(script, cron);
        // 判断定时任务是否存在
        String triggerState = getTriggerState(dto.getTriggerName(), dto.getTriggerGroupName());
        if (Trigger.TriggerState.NONE.name().equals(triggerState)) {
            JobDetail jobDetail = getJobDetail(dto.getJobName(), dto.getJobGroupName(), dto.getJobDataMap(), dto.getJobClass());
            CronTrigger cronTrigger = getCronTrigger(dto.getTriggerName(), dto.getTriggerGroupName(), dto.getCron());
            // 启动调度任务
            startScheduler(jobDetail, cronTrigger);
        }
        return true;
    }

    @Override
    public boolean updateCronJob(Script script, String cron) {
        try {
            // 获取调度任务实例
            Scheduler scheduler = SCHEDULER_FACTORY.getScheduler();
            // 获取原来触发器
            TriggerKey triggerKey = TriggerKey.triggerKey(this.getTriggerName(script), this.getTriggerGroupName(script));
            CronTrigger trigger = (CronTrigger) scheduler.getTrigger(triggerKey);
            if (trigger != null) {
                String oldTime = trigger.getCronExpression();
                if (!oldTime.equalsIgnoreCase(cron)) {
                    CronTrigger cronTrigger = getCronTrigger(this.getTriggerName(script), this.getTriggerGroupName(script), cron);
                    // 修改一个任务的触发时间
                    scheduler.rescheduleJob(triggerKey, cronTrigger);
                }
            }
        } catch (SchedulerException e) {
            String msg = "修改调度任务触发时间失败";
            log.error(msg, e);
            throw new SweetMessageException(GlobalStatusEnum.QUARTZ_ERROR, msg);
        }
        return true;
    }

    @Override
    public boolean removeJob(Script script) {
        // 获取定时任务需要的参数
        QuartzDTO dto = getQuartzDTO(script, null);
        // 定时任务不存在就不处理
        String triggerState = getTriggerState(dto.getTriggerName(), dto.getTriggerGroupName());
        if (Trigger.TriggerState.NONE.name().equals(triggerState)) {
            return true;
        }
        try {
            Scheduler scheduler = SCHEDULER_FACTORY.getScheduler();
            TriggerKey triggerKey = TriggerKey.triggerKey(dto.getTriggerName(), dto.getTriggerGroupName());
            // 停止触发器
            scheduler.pauseTrigger(triggerKey);
            // 移除触发器
            scheduler.unscheduleJob(triggerKey);

            JobKey jobKey = JobKey.jobKey(dto.getJobName(), dto.getJobGroupName());
            // 停止任务
            scheduler.interrupt(jobKey);
            // 删除任务
            scheduler.deleteJob(jobKey);
        } catch (SchedulerException e) {
            String msg = "停止定时任务失败";
            log.error(msg, e);
            throw new SweetMessageException(GlobalStatusEnum.QUARTZ_ERROR, msg);
        }
        return true;
    }

    @Override
    public String getSchedulerType() {
        return "Quartz";
    }

    /**
     * 启动调度任务
     *
     * @param jobDetail 执行任务
     * @param trigger   触发器
     */
    private void startScheduler(JobDetail jobDetail, Trigger trigger) {
        try {
            // 获取调度任务实例
            Scheduler scheduler = SCHEDULER_FACTORY.getScheduler();
            // 绑定触发器和调度任务
            scheduler.scheduleJob(jobDetail, trigger);
            // 启动
            scheduler.start();
        } catch (SchedulerException e) {
            String msg = "启动调度任务失败";
            log.error(msg, e);
            throw new SweetMessageException(GlobalStatusEnum.QUARTZ_ERROR, msg);
        }
    }

    /**
     * 根据定时策略和作业组装执行参数
     *
     * @param script 作业信息
     * @param cron   定时策略
     * @return {@link QuartzDTO}
     */
    private QuartzDTO getQuartzDTO(Script script, String cron) {
        QuartzDTO dto = new QuartzDTO();
        dto.setJobName(this.getJobName(script));
        dto.setJobGroupName(this.getJobGroupName(script));
        dto.setTriggerName(this.getTriggerName(script));
        dto.setTriggerGroupName(this.getTriggerGroupName(script));
        if (StringUtil.hasText(cron)) {
            dto.setCron(cron);
        }
        dto.setJobClass(ScriptQuartz.class);
        dto.setJobDataMap(new JobDataMap(ImmutableMap.of("id", script.getId())));
        return dto;
    }

    /**
     * 获取JOB名称
     * @param script
     * @return
     */
    private String getJobName(Script script) {
        String scriptType = "JOB";
        if (script.getScriptType().equals(ScriptTypeEnum.TRANS.getCode())) {
            scriptType = "TRANS";
        }
        return scriptType + "@" + script.getId();
    }

    /**
     * 获取Job组名称
     * @param script
     * @return
     */
    private String getJobGroupName(Script script) {
        String categoryId = script.getCategoryId() == null ? "-" : String.valueOf(script.getCategoryId());
        String scriptType = "JOB";
        if (script.getScriptType().equals(ScriptTypeEnum.TRANS.getCode())) {
            scriptType = "TRANS";
        }
        return scriptType + "_GROUP@" + categoryId + "@" + script.getId();
    }

    /**
     * 获取Trigger名称
     * @param script
     * @return
     */
    private String getTriggerName(Script script) {
        String scriptType = "JOB";
        if (script.getScriptType().equals(ScriptTypeEnum.TRANS.getCode())) {
            scriptType = "TRANS";
        }
        return scriptType + "_TRIGGER@" + script.getId();
    }

    /**
     * 获取Trigger组名称
     * @param script
     * @return
     */
    private String getTriggerGroupName(Script script) {
        String categoryId = script.getCategoryId() == null ? "-" : String.valueOf(script.getCategoryId());
        String scriptType = "JOB";
        if (script.getScriptType().equals(ScriptTypeEnum.TRANS.getCode())) {
            scriptType = "TRANS";
        }
        return scriptType + "_TRIGGER_GROUP@" + categoryId + "@" + script.getId();
    }
    
    /**
     * 获取触发器状态
     *
     * @param triggerName      触发器名
     * @param triggerGroupName 触发器分组名
     * @return 状态
     * NONE: 不存在
     * NORMAL: 正常
     * PAUSED: 暂停
     * COMPLETE:完成
     * ERROR : 错误
     * BLOCKED : 阻塞
     */
    private String getTriggerState(String triggerName, String triggerGroupName) {
        TriggerKey triggerKey = TriggerKey.triggerKey(triggerName, triggerGroupName);
        try {
            Scheduler scheduler = SCHEDULER_FACTORY.getScheduler();
            Trigger.TriggerState triggerState = scheduler.getTriggerState(triggerKey);
            return triggerState.name();
        } catch (SchedulerException e) {
            String msg = "获取触发器状态失败";
            log.error(msg, e);
            throw new SweetMessageException(GlobalStatusEnum.QUARTZ_ERROR, msg);
        }
    }

    /**
     * 任务执行实例
     *
     * @param jobName      任务名称
     * @param jobGroupName 任务分组名
     * @param jobDataMap   执行参数
     * @param jobClass     执行类-实现了{@code org.quartz.Job}接口的类
     * @return {@link JobDetail}
     */
    private JobDetail getJobDetail(String jobName, String jobGroupName, JobDataMap jobDataMap, Class<? extends Job> jobClass) {
        // 获取任务执行类的实例
        JobBuilder jobBuilder = JobBuilder.newJob(jobClass);
        // 添加任务名，任务组
        jobBuilder.withIdentity(jobName, jobGroupName);
        // 添加任务执行的参数
        if (jobDataMap != null && jobDataMap.size() > 0) {
            jobBuilder.setJobData(jobDataMap);
        }
        // 获取job执行实例
        return jobBuilder.build();
    }

    /**
     * cron触发器
     *
     * @param triggerName      触发器名
     * @param triggerGroupName 触发器分组名
     * @param cron             定时策略
     * @return {@link CronTrigger}
     */
    private CronTrigger getCronTrigger(String triggerName, String triggerGroupName, String cron) {
        // 触发器
        TriggerBuilder<Trigger> triggerBuilder = TriggerBuilder.newTrigger();
        // 触发器名,触发器组
        triggerBuilder.withIdentity(triggerName, triggerGroupName);
        // 触发器时间设定
        triggerBuilder.withSchedule(CronScheduleBuilder.cronSchedule(cron));
        // 从当前时间判断触发
//        triggerBuilder.startNow();
        // 创建Trigger对象
        return (CronTrigger) triggerBuilder.build();
    }
}
