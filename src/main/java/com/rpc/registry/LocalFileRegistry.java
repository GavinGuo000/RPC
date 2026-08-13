package com.rpc.registry;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rpc.common.RpcException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 本地文件注册中心实现
 * 将服务信息持久化到本地 JSON 文件
 */
public class LocalFileRegistry implements ServiceRegistry {

    private static final Logger log = LoggerFactory.getLogger(LocalFileRegistry.class);
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private static final String REGISTRY_FILE = "rpc-registry.json";

    /** 内存缓存：serviceName -> List<ServiceInfo> */
    private final Map<String, List<ServiceInfo>> serviceMap = new ConcurrentHashMap<>();

    /** 注册文件路径 */
    private final String filePath;

    public LocalFileRegistry() {
        this(System.getProperty("user.dir") + File.separator + REGISTRY_FILE);
    }

    public LocalFileRegistry(String filePath) {
        this.filePath = filePath;
        loadFromFile();
    }

    @Override
    public void register(ServiceInfo serviceInfo) {
        serviceMap.computeIfAbsent(serviceInfo.getServiceName(), k -> new ArrayList<>());
        List<ServiceInfo> list = serviceMap.get(serviceInfo.getServiceName());
        if (!list.contains(serviceInfo)) {
            list.add(serviceInfo);
            log.info("Registered service: {}", serviceInfo);
            saveToFile();
        }
    }

    @Override
    public List<ServiceInfo> discover(String serviceName) {
        List<ServiceInfo> list = serviceMap.get(serviceName);
        if (list == null || list.isEmpty()) {
            throw new RpcException("No service found for: " + serviceName);
        }
        return Collections.unmodifiableList(list);
    }

    @Override
    public void unregister(ServiceInfo serviceInfo) {
        List<ServiceInfo> list = serviceMap.get(serviceInfo.getServiceName());
        if (list != null) {
            list.remove(serviceInfo);
            if (list.isEmpty()) {
                serviceMap.remove(serviceInfo.getServiceName());
            }
            log.info("Unregistered service: {}", serviceInfo);
            saveToFile();
        }
    }

    /**
     * 从文件加载注册信息
     */
    private void loadFromFile() {
        File file = new File(filePath);
        if (!file.exists()) {
            return;
        }
        try {
            Map<String, List<ServiceInfo>> data = OBJECT_MAPPER.readValue(file,
                    new TypeReference<Map<String, List<ServiceInfo>>>() {});
            serviceMap.putAll(data);
            log.info("Loaded registry from file: {}", filePath);
        } catch (IOException e) {
            log.warn("Failed to load registry file, starting with empty registry", e);
        }
    }

    /**
     * 保存注册信息到文件
     */
    private void saveToFile() {
        try {
            OBJECT_MAPPER.writerWithDefaultPrettyPrinter()
                    .writeValue(new File(filePath), serviceMap);
        } catch (IOException e) {
            throw new RpcException("Failed to save registry to file", e);
        }
    }
}
