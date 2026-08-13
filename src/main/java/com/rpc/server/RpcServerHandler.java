package com.rpc.server;

import com.rpc.protocol.MessageType;
import com.rpc.protocol.RpcMessage;
import com.rpc.protocol.RpcRequest;
import com.rpc.protocol.RpcResponse;
import com.rpc.serialize.SerializerFactory;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * 服务端处理器
 * 接收 RPC 请求，通过反射调用目标服务方法，返回响应
 */
public class RpcServerHandler extends SimpleChannelInboundHandler<RpcMessage> {

    private static final Logger log = LoggerFactory.getLogger(RpcServerHandler.class);

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, RpcMessage rpcMessage) throws Exception {
        if (rpcMessage.getMessageType() != MessageType.REQUEST) {
            log.warn("Server received non-request message: {}", rpcMessage);
            return;
        }

        RpcRequest request = (RpcRequest) rpcMessage.getBody();
        log.info("Received RPC request: {}", request);

        RpcResponse response = handleRequest(request);

        // 构造响应消息
        RpcMessage responseMessage = new RpcMessage(
                MessageType.RESPONSE,
                response.getRequestId(),
                SerializerFactory.JSON_SERIALIZE_TYPE,
                response
        );
        ctx.writeAndFlush(responseMessage);
    }

    /**
     * 处理 RPC 请求：查找服务实现，反射调用目标方法
     */
    private RpcResponse handleRequest(RpcRequest request) {
        long requestId = request.getRequestId();

        // 查找服务实现
        Object serviceInstance = ServiceProvider.getService(request.getServiceName());
        if (serviceInstance == null) {
            String errorMsg = "Service not found: " + request.getServiceName();
            log.error(errorMsg);
            return RpcResponse.fail(requestId, errorMsg);
        }

        try {
            // 通过反射获取方法并调用
            Method method = serviceInstance.getClass().getMethod(
                    request.getMethodName(),
                    request.getParameterTypes()
            );
            Object result = method.invoke(serviceInstance, request.getParameters());
            log.info("Service call success: {}.{} -> {}",
                    request.getServiceName(), request.getMethodName(), result);
            return RpcResponse.success(requestId, result);
        } catch (NoSuchMethodException e) {
            String errorMsg = "Method not found: " + request.getMethodName();
            log.error(errorMsg, e);
            return RpcResponse.fail(requestId, errorMsg);
        } catch (InvocationTargetException e) {
            String errorMsg = "Method invocation failed: " + e.getTargetException().getMessage();
            log.error(errorMsg, e);
            return RpcResponse.fail(requestId, errorMsg);
        } catch (Exception e) {
            String errorMsg = "Internal server error: " + e.getMessage();
            log.error(errorMsg, e);
            return RpcResponse.fail(requestId, errorMsg);
        }
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
        log.error("Server handler exception", cause);
        ctx.close();
    }
}
