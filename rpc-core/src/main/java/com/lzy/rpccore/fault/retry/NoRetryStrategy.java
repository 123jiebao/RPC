package com.lzy.rpccore.fault.retry;

import com.lzy.rpccore.model.RpcResponse;

import java.util.concurrent.Callable;

public class NoRetryStrategy implements RetryStrategy {
    @Override
    public RpcResponse doRetry(Callable<RpcResponse> callable) throws Exception {
       return callable.call();
    }
}
