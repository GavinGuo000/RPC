package com.rpc.example;

import com.rpc.api.HelloService;
import com.rpc.client.RpcClient;
import com.rpc.client.RpcClientProxy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 客户端调用入口
 *
 * 1. 创建 RPC 客户端
 * 2. 通过动态代理创建 HelloService 代理对象
 * 3. 像调用本地方法一样调用远程服务
 */
public class ClientMain {

    private static final Logger log = LoggerFactory.getLogger(ClientMain.class);

    public static void main(String[] args) {
        RpcClient rpcClient = new RpcClient();

        try {
            // 创建动态代理
            RpcClientProxy proxy = new RpcClientProxy(rpcClient);
            HelloService helloService = proxy.createProxy(HelloService.class);

            // 调用远程服务 - hello
            log.info("=== Calling hello(\"World\") ===");
            String result = helloService.hello("World");
            log.info("Result: {}", result);

            // 调用远程服务 - add
            log.info("=== Calling add(3, 5) ===");
            int sum = helloService.add(3, 5);
            log.info("Result: {}", sum);

            // 多次调用验证
            log.info("=== Calling hello(\"RPC Framework\") ===");
            String result2 = helloService.hello("RPC Framework");
            log.info("Result: {}", result2);

        } finally {
            rpcClient.close();
        }
    }
}
