package com.egrand.sweetdata.web.service.listener;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.egrand.sweetdata.core.config.SweetDataProperties;
import com.egrand.sweetdata.core.dto.TransExecutorStepDTO;
import com.egrand.sweetdata.core.enums.RunResultEnum;
import com.egrand.sweetdata.core.enums.RunStatusEnum;
import com.egrand.sweetdata.core.event.ScriptEvent;
import com.egrand.sweetdata.core.provider.execute.enums.ScriptTypeEnum;
import com.egrand.sweetdata.core.provider.script.vo.DiScriptVO;
import com.egrand.sweetdata.core.utils.FileUtil;
import com.egrand.sweetdata.web.model.entity.*;
import com.egrand.sweetdata.web.service.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 脚本任务执行事件监听器
 */
@Component
@Slf4j
public class SweetScriptListener {

    @Autowired
    private ScriptMonitorService monitorService;

    @Autowired
    private ScriptService scriptService;

    @Autowired
    private ScriptRecordService scriptRecordService;

    @Autowired
    private ScriptStepRecordService scriptStepRecordService;

    @Autowired
    private QuartzService quartzService;

    @Autowired
    private SweetDataProperties sweetDataProperties;

    /**
     * 脚本开始事件
     * @param event 脚本事件
     */
    @EventListener(condition = "#event.type == 'Script' && #event.action == T(com.egrand.sweetdata.core.event.EventAction).SCRIPT_START")
    public void onScriptStartEvent(ScriptEvent event) {
        // do nothing
    }

    /**
     * 脚本停止事件
     * @param event 脚本事件
     */
    @EventListener(condition = "#event.type == 'Script' && #event.action == T(com.egrand.sweetdata.core.event.EventAction).SCRIPT_STOP")
    public void onScriptStopEvent(ScriptEvent event) {
        Long scriptId = event.getScriptId();
        Map<String, List<TransExecutorStepDTO>> transExecutorStepDTOMap = event.getExecutorSteps();
        Date executeTime = event.getExecuteTime();
        Date nextExecuteTime = event.getNextExecuteTime();
        String logText = event.getLogText();
        // 执行结束时间
        Date stopDate = new Date();
        // 输出日志到文件中,返回输出路径
        String logPath = writeStringToFile(String.valueOf(scriptId), logText);
        //通过下一次执行时间判断是不是一次性任务，如果是一次性任务，执行结束后，修改任务状态
        Script script = this.scriptService.getById(scriptId);
        Quartz quartz = quartzService.getById(script.getScriptQuartz());
        if (null == nextExecuteTime && null == quartz && StrUtil.isEmpty(script.getScriptQuartzCron())) {
            script.setScriptStatus(RunStatusEnum.STOP.getCode());
            scriptService.updateById(script);
        }
        // 修改监控表数据
        ScriptMonitor scriptMonitor = new ScriptMonitor();
        scriptMonitor.setMonitorScriptId(scriptId);
        scriptMonitor.setLastExecuteTime(executeTime);
        scriptMonitor.setNextExecuteTime(nextExecuteTime);
        monitorService.updateMonitor(scriptMonitor, true);

        // 添加作业执行记录
        ScriptRecord scriptRecord = new ScriptRecord();
        scriptRecord.setLogFilePath(logPath);
        scriptRecord.setRecordStatus(RunResultEnum.SUCCESS.getCode());
        scriptRecord.setRecordScriptId(scriptId);
        scriptRecord.setStartTime(executeTime);
        scriptRecord.setStopTime(stopDate);
        scriptRecordService.save(scriptRecord);

        // 添加脚本执行步骤记录
        if (null != transExecutorStepDTOMap && transExecutorStepDTOMap.size() != 0) {
            List<TransExecutorStepDTO> transExecutorStepDTOList = new ArrayList<>();
            if (script.getScriptType().equals(ScriptTypeEnum.TRANS.getCode())) {
                for (List<TransExecutorStepDTO> value : transExecutorStepDTOMap.values()) {
                    transExecutorStepDTOList = value;
                }
            }
            if (script.getScriptType().equals(ScriptTypeEnum.JOB.getCode())) {
                String scriptExtendedSetting = script.getScriptExtendedSetting();
                JSONObject settingJsonObject = JSONUtil.parseObj(scriptExtendedSetting);
                if (settingJsonObject.containsKey(DiScriptVO.PRIMARY_TRANS_NAME)
                        && transExecutorStepDTOMap.containsKey(settingJsonObject.getStr(DiScriptVO.PRIMARY_TRANS_NAME))) {
                    transExecutorStepDTOList = transExecutorStepDTOMap.get(settingJsonObject.getStr(DiScriptVO.PRIMARY_TRANS_NAME));
                }
            }
            List<ScriptStepRecord> scriptStepRecordList = new ArrayList<>();
            for (TransExecutorStepDTO transExecutorStepDTO : transExecutorStepDTOList) {
                ScriptStepRecord scriptStepRecord = new ScriptStepRecord();
                scriptStepRecord.setRecordId(scriptRecord.getId());
                scriptStepRecord.setScriptId(scriptId);
                BeanUtil.copyProperties(transExecutorStepDTO, scriptStepRecord, new CopyOptions().setIgnoreNullValue(true));
                scriptStepRecordList.add(scriptStepRecord);
            }
            this.scriptStepRecordService.saveBatch(scriptStepRecordList);
        }

    }

    /**
     * 脚本失败事件
     * @param event 脚本事件
     */
    @EventListener(condition = "#event.type == 'Script' && #event.action == T(com.egrand.sweetdata.core.event.EventAction).SCRIPT_FAILED")
    public void onScriptFailedEvent(ScriptEvent event) {
        Long scriptId = event.getScriptId();
        Date executeTime = event.getExecuteTime();
        Date nextExecuteTime = event.getNextExecuteTime();
        String logText = event.getLogText();
        Script script = this.scriptService.getById(scriptId);
        //发送邮件
        sendMail(script, logText);
        //webhooks
        sendWebHook(script, logText);
        //失败重试
        failRetry(script);
        // 执行结束时间
        Date stopDate = new Date();
        // 输出日志到文件中,返回输出路径
        String logPath = writeStringToFile(String.valueOf(scriptId), logText);
        //获取定时任务状态
        Quartz quartz = quartzService.getById(script.getScriptQuartz());
        //通过下一次执行时间判断是不是一次性任务，如果是一次性任务，执行结束后，修改任务状态
        if (null == nextExecuteTime && null == quartz && StrUtil.isEmpty(script.getScriptQuartzCron())) {
            script.setScriptStatus(RunStatusEnum.STOP.getCode());
            scriptService.updateById(script);
        }
        // 修改监控表数据
        ScriptMonitor scriptMonitor = new ScriptMonitor();
        scriptMonitor.setMonitorScriptId(scriptId);
        scriptMonitor.setLastExecuteTime(executeTime);
        scriptMonitor.setNextExecuteTime(nextExecuteTime);
        monitorService.updateMonitor(scriptMonitor, false);

        // 添加作业执行记录
        ScriptRecord scriptRecord = new ScriptRecord();
        scriptRecord.setLogFilePath(logPath);
        scriptRecord.setRecordStatus(RunResultEnum.FAIL.getCode());
        scriptRecord.setRecordScriptId(scriptId);
        scriptRecord.setStartTime(executeTime);
        scriptRecord.setStopTime(stopDate);
        scriptRecordService.save(scriptRecord);
    }

    /**
     * 输出日志到文件
     *
     * @param jobId   作业ID
     * @param logText 日志内容
     * @return 日志输出路径
     */
    private String writeStringToFile(String jobId, String logText) {
        String logPath = sweetDataProperties.logFilePath.concat("/").concat("job/").concat(jobId).concat("/").concat(String.valueOf(System.currentTimeMillis())).concat(".txt");
        try {
            FileUtil.writeStringToFile(new File(logPath), logText, sweetDataProperties.encoding.name(), false);
        } catch (IOException e) {
            String msg = "输出日志到文件失败";
            log.error(msg, e);
        }
        return logPath;
    }

    /***
     * TODO 发送邮件
     * @param script
     */
    private void sendMail(Script script, String logText) {
//        MailUtils mailUtils = SpringContextUtil.getBean(MailUtils.class);
//        if (mailUtils.isStart()) {
//            MailAccount account = mailUtils.createSendConfig();
//            String mailMessage = "采集任务执行失败，任务名：" + script.getScriptName() + ",错误信息：" + logText + ",失败时间：" + DateUtil.currentDateTimeStr();
//            log.info("邮件收件人：" + mailUtils.getRecipient() + "\n邮件内容：" + mailMessage);
//            String send = MailUtil.send(account, CollUtil.newArrayList(mailUtils.getRecipient()), "数据采集平台-任务失败通知", mailMessage, false);
//            log.info(send);
//        }
    }

    /**
     * TODO 调用webhooks
     *
     * @param script
     */
    private void sendWebHook(Script script, String logText) {
//        WebHooks webHooks = SpringContextUtil.getBean(WebHooks.class);
//        if (webHooks.isStart()) {
//            JSONObject text = new JSONObject();
//            JSONObject param = new JSONObject();
//            //消息内容
//            text.put("content", "采集任务：" + script.getScriptName() + "，执行失败\n" + logText + "\n失败时间" + DateUtil.currentDateTimeStr());
//            param.put("msgtype", "text");
//            param.put("text", text);
//            if (StringUtils.isNotEmpty(webHooks.getDingtalk())) {
//                HttpRequest request = HttpUtil.
//                        createPost(webHooks.getDingtalk()).
//                        contentType(MediaType.APPLICATION_JSON_VALUE).
//                        body(param.toJSONString());
//                request.execute();
//            }
//            if (StringUtils.isNotEmpty(webHooks.getWechat())) {
//                HttpRequest request = HttpUtil.
//                        createPost(webHooks.getWechat()).
//                        contentType(MediaType.APPLICATION_JSON_VALUE).
//                        body(param.toJSONString());
//                request.execute();
//            }
//        }
    }

    /**
     * TODO 失败重试
     *
     * @param script
     * @throws Exception
     */
    private void failRetry(Script script) {
//        FailRetryLogService kFailRetryLogService = SpringContextUtil.getBean(KFailRetryLogService.class);
//        String failLogText = "";
//        //判断是否有失败重试
//        if ("1".equals(script.getFailRetryType())) {
//
//        } else if ("2".equals(script.getFailRetryType())) {
//            if (script.getFailRetryScriptId().startsWith("job")) {
//                failLogText = JobExecute.run(RepositoryUtil.getAbstractRepository(script.getScriptRepositoryId())
//                        , script.getFailRetryScriptPath(), script.getFailRetryScriptName()
//                        , null, (Map) JSON.parse(script.getFailRetryParams())
//                        , LogLevel.getLogLevelForCode(script.getScriptLogLevel()));
//            } else {
//                failLogText = TransExecute.run(RepositoryUtil.getAbstractRepository(script.getScriptRepositoryId())
//                        , script.getFailRetryScriptPath(), script.getFailRetryScriptName()
//                        , null, (Map) JSON.parse(script.getFailRetryParams())
//                        , LogLevel.getLogLevelForCode(script.getScriptLogLevel()), script.getId());
//            }
//        }
//        KFailRetryLog kFailRetryLog = new KFailRetryLog();
//        kFailRetryLog.setId(IdUtil.simpleUUID());
//        kFailRetryLog.setExecuteTime(new Date());
//        kFailRetryLog.setFailRetryScriptId(script.getId());
//        kFailRetryLog.setFailRetryRecordId(recordId);
//        kFailRetryLog.setFailRetryLog(failLogText);
//        kFailRetryLogService.save(kFailRetryLog);
    }
}
