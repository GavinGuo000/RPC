package com.rpc.protocol;

import java.io.Serializable;
import java.util.Arrays;

/**
 * RPC 请求封装
 */
public class RpcRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 请求唯一标识 */
    private long requestId;

    /** 服务接口名称 */
    private String serviceName;

    /** 方法名 */
    private String methodName;

    /** 参数类型列表 */
    private Class<?>[] parameterTypes;

    /** 参数值列表 */
    private Object[] parameters;

    public RpcRequest() {
    }

    public long getRequestId() {
        return requestId;
    }

    public void setRequestId(long requestId) {
        this.requestId = requestId;
    }

    public String getServiceName() {
        return serviceName;
    }

    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    public String getMethodName() {
        return methodName;
    }

    public void setMethodName(String methodName) {
        this.methodName = methodName;
    }

    public Class<?>[] getParameterTypes() {
        return parameterTypes;
    }

    public void setParameterTypes(Class<?>[] parameterTypes) {
        this.parameterTypes = parameterTypes;
    }

    public Object[] getParameters() {
        return parameters;
    }

    public void setParameters(Object[] parameters) {
        this.parameters = parameters;
    }

    @Override
    public String toString() {
        return "RpcRequest{" +
                "requestId=" + requestId +
                ", serviceName='" + serviceName + '\'' +
                ", methodName='" + methodName + '\'' +
                ", parameterTypes=" + Arrays.toString(parameterTypes) +
                '}';
    }
}
