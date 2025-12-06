package com.lzy.rpccore.bootstrap;

import com.lzy.rpccore.RpcApplication;
import com.lzy.rpccore.config.RegistryConfig;
import com.lzy.rpccore.config.RpcConfig;
import com.lzy.rpccore.model.ServiceMetaInfo;
import com.lzy.rpccore.model.ServiceRegisterInfo;
import com.lzy.rpccore.registry.LocalRegistry;
import com.lzy.rpccore.registry.Registry;
import com.lzy.rpccore.registry.RegistryFactory;
import com.lzy.rpccore.server.NetWorkServer;
import com.lzy.rpccore.server.tcp.VertxTcpServer;

import java.util.List;

public class ProviderBootstrap  {

    public static void init(List<ServiceRegisterInfo<?>> serviceRegisterInfoList){

        RpcApplication.init();

        final RpcConfig rpcConfig = RpcApplication.getRpcConfig();

        for(ServiceRegisterInfo<?> serviceRegisterInfo : serviceRegisterInfoList){
            String serviceName = serviceRegisterInfo.getServiceName();
            LocalRegistry.register(serviceName, serviceRegisterInfo.getImplClass());

            RegistryConfig registryConfig = rpcConfig.getRegistryConfig();
            Registry registry = RegistryFactory.getInstance(registryConfig.getRegistry());
            ServiceMetaInfo serviceMetaInfo = new ServiceMetaInfo();
            serviceMetaInfo.setServiceName(serviceName);
            serviceMetaInfo.setServiceHost(rpcConfig.getServerHost());
            serviceMetaInfo.setServicePort(rpcConfig.getServerPort());

            try{
                registry.register(serviceMetaInfo);
            } catch (Exception e) {
                throw new RuntimeException("服务注册失败",e);
            }
        }

        NetWorkServer tcpServer = new VertxTcpServer();
        tcpServer.doStart(rpcConfig.getServerPort());

    }
}
