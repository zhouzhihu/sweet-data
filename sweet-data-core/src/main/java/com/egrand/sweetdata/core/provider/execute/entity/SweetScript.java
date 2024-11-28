package com.egrand.sweetdata.core.provider.execute.entity;


public abstract class SweetScript {

    /**
     * 脚本ID
     * @return
     */
    public abstract Long getId();

    /**
     * 脚本执行类型(rep:资源库方式运行;file:文件方式运行;ftp:FTP方式运行)
     * @return
     */
    public abstract String getExecuteType();

    /**
     * 脚本类型(脚本类型（0：作业；1：转换）)
     * @return
     */
    public abstract String getScriptType();


    /**
     * 作业的资源库ID
     * @return
     */
    public abstract String getScriptRepositoryIdStr();

    /**
     * 脚本保存路径（可以是资源库中的路径也可以是服务器中保存作业文件的路径）
     * @return
     */
    public abstract String getScriptPath();

    /**
     * 脚本名称
     * @return
     */
    public abstract String getScriptName();

    /**
     * 日志级别(Basic，Detailed，Error，Debug，Minimal，Rowlevel）
     * @return
     */
    public abstract String getScriptLogLevel();

    /**
     * 参数
     * @return
     */
    public abstract String getScriptParams();

    /**
     * 同步策略(T+n)
     * @return
     */
    public abstract String getSyncStrategy();
}
