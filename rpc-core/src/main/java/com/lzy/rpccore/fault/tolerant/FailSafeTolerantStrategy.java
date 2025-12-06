package com.lzy.rpccore.fault.tolerant;

import com.lzy.rpccore.model.RpcResponse;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;

@Slf4j
public class FailSafeTolerantStrategy implements TolerantStrategy {
    @Override
    public RpcResponse doTolerant(Map<String, Object> context, Exception e) {
        log.info("静默处理异常", e);
        RpcResponse response = new RpcResponse();
        response.setMessage("调用失败，已静默处理（Fail-Safe）");
        response.setException(e);
        return response;
    }
}
