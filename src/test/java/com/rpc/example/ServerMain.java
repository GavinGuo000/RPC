package com.rpc.example;

import com.rpc.api.HelloService;
import com.rpc.provider.HelloServiceImpl;
import com.rpc.server.RpcServer;
import com.rpc.server.ServiceProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 服务端启动入口
 *
 * 1. 注册 HelloService 实现
 * 2. 写入本地注册文件
 * 3. 启动 Netty 服务端
 */
public class ServerMain {

    private static final Logger log = LoggerFactory.getLogger(ServerMain.class);

    public static void main(String[] args) throws InterruptedException {
        String host = "127.0.0.1";
        int port = 9000;

        // 注册服务实现
        HelloService helloService = new HelloServiceImpl();
        ServiceProvider.register(HelloService.class, helloService);
        log.info("Registered HelloService implementation");

        // 启动 RPC 服务端
        RpcServer server = new RpcServer(host, port);
        log.info("Starting RPC Server on {}:{}", host, port);
        server.start();
    }
}
