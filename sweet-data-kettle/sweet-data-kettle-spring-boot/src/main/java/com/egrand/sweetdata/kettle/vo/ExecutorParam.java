package com.egrand.sweetdata.kettle.vo;

import com.egrand.sweetdata.core.provider.execute.enums.RunTypeEnum;
import com.egrand.sweetdata.core.provider.execute.enums.ScriptTypeEnum;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.pentaho.di.repository.AbstractRepository;

import java.util.Date;
import java.util.Map;

/**
 * 项目执行对象
 */
@Data
@NoArgsConstructor
public class ExecutorParam {

    /**
     * 请求编号
     */
    private String requestId;

    /**
     * 执行器id
     */
    private String executorId;

    /**
     * 运行类型
     */
    private RunTypeEnum runType;

    /**
     * 脚本类型
     */
    private ScriptTypeEnum scriptType;

    /**
     * 运行仓库
     */
    private AbstractRepository rep;

    /**
     * 日志级别，Nothing,Error,Minimal,Basic,Detailed,Debug,Rowlevel
     */
    private String logLevel;

    /**
     * 是否启用安全模式
     */
    private boolean safeModeEnabled;

    /**
     * 从这个步骤开始执行
     */
    private String startWithThisStepName;

    /**
     * 运行到此步骤
     */
    private String runToThisStepName;

    /**
     * 运行此步骤
     */
    private String runThisStepName;

    /**
     * 项目执行开始时间
     */
    private Date startTime;

    /**
     * 开启数据预览
     */
    private boolean preview;

    /**
     * 数据预览行数
     */
    private int previewSize;

    /**
     * 数据预览行数
     */
    private String previewModel;

    /**
     * 变量
     */
    private Map<String, String> variables;

}
