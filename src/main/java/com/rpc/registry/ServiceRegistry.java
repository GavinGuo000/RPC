package com.rpc.registry;

import java.util.List;

/**
 * 注册中心接口
 */
public interface ServiceRegistry {

    /**
     * 注册服务
     */
    void register(ServiceInfo serviceInfo);

    /**
     * 发现服务，返回指定服务名的所有实例列表
     */
    List<ServiceInfo> discover(String serviceName);

    /**
     * 注销服务
     */
    void unregister(ServiceInfo serviceInfo);
}
