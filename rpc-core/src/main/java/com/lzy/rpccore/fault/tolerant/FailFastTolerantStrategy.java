package com.lzy.rpccore.fault.tolerant;

import com.lzy.rpccore.model.RpcResponse;

import java.util.Map;

public class FailFastTolerantStrategy implements TolerantStrategy {
    @Override
    public RpcResponse doTolerant(Map<String, Object> context, Exception e) {
        throw new RuntimeException("RPC调用失败，异常信息为：", e);
    }
}
