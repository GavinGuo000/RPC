package com.rpc.client;

import com.rpc.common.IdGenerator;
import com.rpc.common.RpcException;
import com.rpc.loadbalance.LoadBalancer;
import com.rpc.loadbalance.RandomLoadBalancer;
import com.rpc.protocol.MessageType;
import com.rpc.protocol.RpcMessage;
import com.rpc.protocol.RpcRequest;
import com.rpc.protocol.RpcResponse;
import com.rpc.registry.LocalFileRegistry;
import com.rpc.registry.ServiceInfo;
import com.rpc.registry.ServiceRegistry;
import com.rpc.serialize.SerializerFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * RPC 客户端动态代理
 * 拦截接口方法调用，封装为 RPC 请求发送给服务端
 */
public class RpcClientProxy implements InvocationHandler {

    private static final Logger log = LoggerFactory.getLogger(RpcClientProxy.class);

    private final RpcClient rpcClient;
    private final ServiceRegistry registry;
    private final LoadBalancer loadBalancer;

    public RpcClientProxy(RpcClient rpcClient) {
        this.rpcClient = rpcClient;
        this.registry = new LocalFileRegistry();
        this.loadBalancer = new RandomLoadBalancer();
    }

    public RpcClientProxy(RpcClient rpcClient, ServiceRegistry registry, LoadBalancer loadBalancer) {
        this.rpcClient = rpcClient;
        this.registry = registry;
        this.loadBalancer = loadBalancer;
    }

    /**
     * 创建服务接口的代理对象
     */
    @SuppressWarnings("unchecked")
    public <T> T createProxy(Class<T> serviceInterface) {
        return (T) Proxy.newProxyInstance(
                serviceInterface.getClassLoader(),
                new Class<?>[]{serviceInterface},
                this
        );
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        // 构建 RPC 请求
        RpcRequest request = new RpcRequest();
        request.setRequestId(IdGenerator.nextId());
        request.setServiceName(method.getDeclaringClass().getName());
        request.setMethodName(method.getName());
        request.setParameterTypes(method.getParameterTypes());
        request.setParameters(args);

        log.info("Invoke RPC call: {}.{}({})", request.getServiceName(), request.getMethodName(), args);

        // 从注册中心发现服务
        List<ServiceInfo> serviceInfoList = registry.discover(request.getServiceName());

        // 负载均衡选择一个服务实例
        ServiceInfo serviceInfo = loadBalancer.select(serviceInfoList);
        log.info("Selected service instance: {}", serviceInfo);

        // 构造协议消息
        RpcMessage rpcMessage = new RpcMessage(
                MessageType.REQUEST,
                request.getRequestId(),
                SerializerFactory.JSON_SERIALIZE_TYPE,
                request
        );

        // 发送请求并等待响应
        CompletableFuture<RpcResponse> future = rpcClient.sendRequest(
                rpcMessage, serviceInfo.getHost(), serviceInfo.getPort());

        RpcResponse response = future.get();

        // 检查响应状态
        if (!response.isSuccess()) {
            throw new RpcException("RPC call failed: " + response.getMessage());
        }

        return response.getResult();
    }
}
