package com.lzy.rpccore.fault.tolerant;

import com.lzy.rpccore.model.RpcResponse;

import java.util.Map;

public interface TolerantStrategy {

    RpcResponse doTolerant(Map<String, Object> context, Exception e);
}
