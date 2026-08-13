package com.rpc.api;

/**
 * 示例服务接口
 */
public interface HelloService {

    /**
     * 打招呼
     */
    String hello(String name);

    /**
     * 计算两数之和
     */
    int add(int a, int b);
}
