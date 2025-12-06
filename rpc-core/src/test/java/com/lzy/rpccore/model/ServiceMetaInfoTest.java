package com.lzy.rpccore.model;

import org.junit.Test;

public class ServiceMetaInfoTest {

    @Test
    public void extractServiceKey() {
        String serviceNodeKey = "com.lzy.rpc.service.UserService/127.0.0.1:8080";
        String serviceKey = ServiceMetaInfo.extractServiceKey(serviceNodeKey);
        System.out.println(serviceKey);
    }
}