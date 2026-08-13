package com.rpc.server;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 服务提供者管理
 * 维护服务名到实现实例的映射，支持手动注册
 */
public class ServiceProvider {

    private static final Logger log = LoggerFactory.getLogger(ServiceProvider.class);

    /** 服务名 -> 服务实现实例 */
    private static final Map<String, Object> SERVICE_MAP = new ConcurrentHashMap<>();

    /**
     * 注册服务实现
     *
     * @param serviceName 服务接口名
     * @param serviceInstance 服务实现实例
     */
    public static void register(String serviceName, Object serviceInstance) {
        SERVICE_MAP.put(serviceName, serviceInstance);
        log.info("Registered service provider: {} -> {}", serviceName, serviceInstance.getClass().getName());
    }

    /**
     * 通过接口自动注册
     *
     * @param serviceInterface 服务接口 Class
     * @param serviceInstance 服务实现实例
     */
    public static void register(Class<?> serviceInterface, Object serviceInstance) {
        register(serviceInterface.getName(), serviceInstance);
    }

    /**
     * 获取服务实现实例
     */
    public static Object getService(String serviceName) {
        return SERVICE_MAP.get(serviceName);
    }

    /**
     * 获取所有已注册的服务名
     */
    public static Map<String, Object> getAllServices() {
        return SERVICE_MAP;
    }
}
