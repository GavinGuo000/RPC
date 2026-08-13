package com.rpc.provider;

import com.rpc.api.HelloService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 示例服务实现
 */
public class HelloServiceImpl implements HelloService {

    private static final Logger log = LoggerFactory.getLogger(HelloServiceImpl.class);

    @Override
    public String hello(String name) {
        log.info("HelloService.hello called with: {}", name);
        return "Hello, " + name + "!";
    }

    @Override
    public int add(int a, int b) {
        log.info("HelloService.add called with: {} + {}", a, b);
        return a + b;
    }
}
