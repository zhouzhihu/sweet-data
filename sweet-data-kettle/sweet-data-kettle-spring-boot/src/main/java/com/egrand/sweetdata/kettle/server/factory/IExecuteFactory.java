package com.egrand.sweetdata.kettle.server.factory;

import com.egrand.sweetdata.kettle.server.factory.entity.SweetScript;

import java.util.Date;

public interface IExecuteFactory {
    /**
     * 执行脚本
     * @param sweetScript 运行脚本
     * @param executeTime 本次运行时间
     * @param nextExecuteTime 下次运行时间
     */
    void execute(SweetScript sweetScript, Date executeTime, Date nextExecuteTime);
}
