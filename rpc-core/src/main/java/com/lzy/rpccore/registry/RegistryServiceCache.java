package com.lzy.rpccore.registry;

import com.lzy.rpccore.model.ServiceMetaInfo;

import java.util.List;

public class RegistryServiceCache {

    List<ServiceMetaInfo> serviceCache;

    void writeCache(List<ServiceMetaInfo> newserviceCache) {
        this.serviceCache = newserviceCache;
    }

    List<ServiceMetaInfo> readCache(){
        return this.serviceCache;
    }

    void clearCache(){
        this.serviceCache = null;
    }
}
