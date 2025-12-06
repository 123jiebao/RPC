package com.lzy.rpccore.fault.tolerant;

import com.lzy.rpccore.model.RpcRequest;
import com.lzy.rpccore.model.RpcResponse;
import com.lzy.rpccore.proxy.MockServiceProxy;
import com.lzy.rpccore.proxy.ServiceProxyFactory;
import lombok.extern.slf4j.Slf4j;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Map;

@Slf4j
public class FailBackTolerantStrategy implements TolerantStrategy {
    @Override
    public RpcResponse doTolerant(Map<String, Object> context, Exception e) {
        log.warn("RPC调用失败，触发降级为本地Mock。异常：{}", e.getMessage(), e);

        RpcResponse rpcResponse = new RpcResponse();

        RpcRequest rpcRequest = (RpcRequest) context.getOrDefault("request", null);
        if (rpcRequest == null) {
            log.error("降级失败：context 中缺少 rpcRequest");
            rpcResponse.setMessage("RPC调用失败，且无法降级（请求信息缺失）");
            return rpcResponse;
        }

        Class<?> interfaceClass;
        try {
            interfaceClass = Class.forName(rpcRequest.getServiceName());
        } catch (ClassNotFoundException classEx) {
            log.error("降级失败：找不到接口类 {}", rpcRequest.getServiceName());
            rpcResponse.setMessage("服务接口不存在");
            return rpcResponse;
        }


        try {
            Object proxy = Proxy.newProxyInstance(
                    interfaceClass.getClassLoader(),
                    new Class[]{interfaceClass},
                    new MockServiceProxy()
            );

            Method method = interfaceClass.getMethod(rpcRequest.getMethodName(), rpcRequest.getParameterTypes());
            Object mockResult = method.invoke(proxy, rpcRequest.getArgs());
            rpcResponse.setData(mockResult);
        } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException ex) {
            log.error("降级调用执行失败", e);
            rpcResponse.setMessage("RPC调用失败，且降级失败：" + e.getMessage());
            return rpcResponse;
        }

        return rpcResponse;
    }
}
