package com.rpc.loadbalance;

import com.rpc.registry.ServiceInfo;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 随机负载均衡策略
 */
public class RandomLoadBalancer implements LoadBalancer {

    @Override
    public ServiceInfo select(List<ServiceInfo> serviceInfoList) {
        int index = ThreadLocalRandom.current().nextInt(serviceInfoList.size());
        return serviceInfoList.get(index);
    }
}
