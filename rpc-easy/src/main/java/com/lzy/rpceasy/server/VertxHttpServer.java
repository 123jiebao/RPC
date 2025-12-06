package com.lzy.rpceasy.server;

import io.vertx.core.Vertx;

public class VertxHttpServer implements HttpServer{
    @Override
    public void doStart(int port) {
        Vertx vertx = Vertx.vertx();

        io.vertx.core.http.HttpServer server = vertx.createHttpServer();

        server.requestHandler(new HttpServerHandler());

        server.listen(port, result -> {
            if (result.succeeded()) {
                System.out.println("服务器启动成功，监听端口：" + port);
            }else{
                System.out.println("服务器启动失败：" + result.cause().getMessage());
            }
        });
    }
}
