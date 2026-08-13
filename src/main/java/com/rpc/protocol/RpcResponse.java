package com.rpc.protocol;

import java.io.Serializable;

/**
 * RPC 响应封装
 */
public class RpcResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 对应的请求 ID */
    private long requestId;

    /** 响应状态码：200=成功，500=异常 */
    private int code;

    /** 响应消息（异常时为错误信息） */
    private String message;

    /** 返回结果 */
    private Object result;

    public RpcResponse() {
    }

    /**
     * 构造成功响应
     */
    public static RpcResponse success(long requestId, Object result) {
        RpcResponse response = new RpcResponse();
        response.setRequestId(requestId);
        response.setCode(200);
        response.setMessage("success");
        response.setResult(result);
        return response;
    }

    /**
     * 构造失败响应
     */
    public static RpcResponse fail(long requestId, String errorMessage) {
        RpcResponse response = new RpcResponse();
        response.setRequestId(requestId);
        response.setCode(500);
        response.setMessage(errorMessage);
        return response;
    }

    public long getRequestId() {
        return requestId;
    }

    public void setRequestId(long requestId) {
        this.requestId = requestId;
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Object getResult() {
        return result;
    }

    public void setResult(Object result) {
        this.result = result;
    }

    public boolean isSuccess() {
        return code == 200;
    }

    @Override
    public String toString() {
        return "RpcResponse{" +
                "requestId=" + requestId +
                ", code=" + code +
                ", message='" + message + '\'' +
                ", result=" + result +
                '}';
    }
}
