package com.lzy.rpccore.proxy;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.net.NetUtil;
import com.lzy.rpccore.RpcApplication;
import com.lzy.rpccore.config.RpcConfig;
import com.lzy.rpccore.constant.RpcConstant;
import com.lzy.rpccore.fault.retry.RetryStrategy;
import com.lzy.rpccore.fault.retry.RetryStrategyFactory;
import com.lzy.rpccore.fault.tolerant.TolerantStrategy;
import com.lzy.rpccore.fault.tolerant.TolerantStrategyFactory;
import com.lzy.rpccore.loadbalancer.LoadBalancer;
import com.lzy.rpccore.loadbalancer.LoadBalancerFactory;
import com.lzy.rpccore.model.RpcRequest;
import com.lzy.rpccore.model.RpcResponse;
import com.lzy.rpccore.model.ServiceMetaInfo;
import com.lzy.rpccore.registry.Registry;
import com.lzy.rpccore.registry.RegistryFactory;
import com.lzy.rpccore.server.tcp.VertxTcpClient;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

public class ServiceProxy implements InvocationHandler {
    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {

        String serviceName = method.getDeclaringClass().getName();
        RpcRequest rpcRequest = RpcRequest.builder()
                .serviceName(serviceName)
                .methodName(method.getName())
                .parameterTypes(method.getParameterTypes())
                .args(args)
                .build();

        try{
            RpcConfig rpcConfig = RpcApplication.getRpcConfig();
            Registry registry = RegistryFactory.getInstance(rpcConfig.getRegistryConfig().getRegistry());
            ServiceMetaInfo serviceMetaInfo = new ServiceMetaInfo();
            serviceMetaInfo.setServiceName(serviceName);
            serviceMetaInfo.setServiceVersion(RpcConstant.DEFAULT_SERVICE_VERSION);
            List<ServiceMetaInfo> serviceMetaInfoList = registry.serviceDiscovery(serviceMetaInfo.getServiceKey());
            if(CollUtil.isEmpty(serviceMetaInfoList)){
                throw new RuntimeException("未找到服务");
            }

            LoadBalancer loadBalancer = LoadBalancerFactory.getInstance(rpcConfig.getLoadBalancer());
            Map<String, Object> requestParams = new HashMap<>();
            requestParams.put("method", method.getName());
            requestParams.put("clientId", "client-" + NetUtil.getLocalMacAddress().hashCode());
            ServiceMetaInfo selectedServiceMetaInfo = loadBalancer.select(requestParams, serviceMetaInfoList);

            // rpc 请求
            RpcResponse rpcResponse;
            try {

                RetryStrategy retryStrategy = RetryStrategyFactory.getInstance(rpcConfig.getRetryStrategy());
                AtomicInteger callCount = new AtomicInteger(0);

                rpcResponse = retryStrategy.doRetry(() -> {
                    int currentCount = callCount.incrementAndGet(); // 原子递增
                    System.out.println("第 " + currentCount + " 次调用");

                    // 前2次调用主动抛出异常
                    if (currentCount < 6) {
                        throw new RuntimeException("模拟网络异常，第 " + currentCount + " 次失败");
                    }

                    // 第3次及以后正常执行
                    return VertxTcpClient.doRequest(rpcRequest, selectedServiceMetaInfo);
                });


            } catch (Exception e) {
                TolerantStrategy tolerantStrategy = TolerantStrategyFactory.getInstance(rpcConfig.getTolerantStrategy());
                Map<String, Object> context = new HashMap<>();
                context.put("request", rpcRequest);
                rpcResponse = tolerantStrategy.doTolerant(context, e);
            }

            return rpcResponse.getData();

        }catch (Exception e){
            e.printStackTrace();
        }

        return null;
    }
}
