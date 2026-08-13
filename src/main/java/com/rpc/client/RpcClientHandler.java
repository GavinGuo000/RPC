package com.rpc.client;

import com.rpc.common.RpcException;
import com.rpc.protocol.MessageType;
import com.rpc.protocol.RpcMessage;
import com.rpc.protocol.RpcResponse;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 客户端处理器
 * 接收服务端响应，通过 requestId 匹配到对应的 CompletableFuture 并返回结果
 */
public class RpcClientHandler extends SimpleChannelInboundHandler<RpcMessage> {

    private static final Logger log = LoggerFactory.getLogger(RpcClientHandler.class);

    /** 待响应的 Future 映射：requestId -> CompletableFuture */
    private static final Map<Long, CompletableFuture<RpcResponse>> PENDING_REQUESTS = new ConcurrentHashMap<>();

    /**
     * 注册一个待响应的 Future
     */
    public static CompletableFuture<RpcResponse> addPendingRequest(long requestId) {
        CompletableFuture<RpcResponse> future = new CompletableFuture<>();
        PENDING_REQUESTS.put(requestId, future);
        return future;
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, RpcMessage rpcMessage) throws Exception {
        if (rpcMessage.getMessageType() != MessageType.RESPONSE) {
            log.warn("Client received non-response message: {}", rpcMessage);
            return;
        }

        RpcResponse response = (RpcResponse) rpcMessage.getBody();
        long requestId = response.getRequestId();

        CompletableFuture<RpcResponse> future = PENDING_REQUESTS.remove(requestId);
        if (future != null) {
            future.complete(response);
            log.info("Received RPC response: requestId={}, code={}", requestId, response.getCode());
        } else {
            log.warn("No pending request for response: requestId={}", requestId);
        }
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
        log.error("Client handler exception", cause);
        ctx.close();
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) throws Exception {
        log.warn("Server connection lost, clearing pending requests");
        PENDING_REQUESTS.forEach((id, future) ->
                future.completeExceptionally(new RpcException("Server connection lost")));
        PENDING_REQUESTS.clear();
        super.channelInactive(ctx);
    }
}
