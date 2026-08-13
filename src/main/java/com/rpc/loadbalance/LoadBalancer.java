package com.rpc.loadbalance;

import com.rpc.registry.ServiceInfo;

import java.util.List;

/**
 * 负载均衡策略接口
 */
public interface LoadBalancer {

    /**
     * 从服务实例列表中选择一个
     */
    ServiceInfo select(List<ServiceInfo> serviceInfoList);
}
