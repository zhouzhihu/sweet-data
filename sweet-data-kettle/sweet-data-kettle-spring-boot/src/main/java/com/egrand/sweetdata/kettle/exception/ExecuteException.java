package com.egrand.sweetdata.kettle.exception;


import com.egrand.sweetdata.kettle.server.service.executor.Executor;

/**
 * 执行异常.
 *
 */
public class ExecuteException extends Exception {

    private final Executor executor;

    public ExecuteException(Executor executor) {
        this.executor = executor;
    }

    public Executor getExecutor() {
        return executor;
    }
}
