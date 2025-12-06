package com.lzy.rpccore.registry;

import com.lzy.rpccore.config.RegistryConfig;
import com.lzy.rpccore.model.ServiceMetaInfo;

import java.util.List;


public interface Registry {

    void init(RegistryConfig registryConfig);

    void register(ServiceMetaInfo serviceMetaInfo) throws Exception;

    void unRegister(ServiceMetaInfo serviceMetaInfo);

    List<ServiceMetaInfo> serviceDiscovery(String serviceKey);

    void destroy();

    void heartBeat();

    void watch(String serviceNodeKey);
}
