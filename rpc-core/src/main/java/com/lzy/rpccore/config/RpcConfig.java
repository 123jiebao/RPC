package com.lzy.rpccore.config;

import com.lzy.rpccore.fault.retry.RetryStrategyKeys;
import com.lzy.rpccore.fault.tolerant.TolerantStrategyKeys;
import com.lzy.rpccore.loadbalancer.LoadBalancerKeys;
import com.lzy.rpccore.serializer.SerializerKeys;
import lombok.Data;


@Data
public class RpcConfig {

    private String name = "rpc";

    private String version = "1.0";

    private String serverHost = "localhost";

    private Integer serverPort = 8080;

    private boolean mock = false;

    private String serializer = SerializerKeys.JDK;

    private String loadBalancer = LoadBalancerKeys.ROUND_ROBIN;

    private String retryStrategy = RetryStrategyKeys.NO;

    private String tolerantStrategy = TolerantStrategyKeys.FAIL_FAST;

    private RegistryConfig registryConfig = new RegistryConfig();

}
