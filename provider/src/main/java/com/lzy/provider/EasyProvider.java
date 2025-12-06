package com.lzy.provider;

import com.lzy.common.service.UserService;
import com.lzy.rpccore.registry.LocalRegistry;
import com.lzy.rpccore.server.NetWorkServer;
import com.lzy.rpccore.server.http.VertxHttpServer;

public class EasyProvider {

    public static void main(String[] args) {

        LocalRegistry.register(UserService.class.getName(), UserServiceImpl.class);

        NetWorkServer httpServer = new VertxHttpServer();
        httpServer.doStart(8080);
    }
}
