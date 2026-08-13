package com.rpc.client;

import com.rpc.codec.RpcMessageDecoder;
import com.rpc.codec.RpcMessageEncoder;
import com.rpc.common.RpcException;
import com.rpc.protocol.MessageType;
import com.rpc.protocol.RpcMessage;
import com.rpc.protocol.RpcResponse;
import com.rpc.serialize.SerializerFactory;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

/**
 * RPC 客户端
 * 基于 Netty 建立 TCP 连接，发送请求并异步等待响应
 */
public class RpcClient {

    private static final Logger log = LoggerFactory.getLogger(RpcClient.class);

    private final EventLoopGroup eventLoopGroup = new NioEventLoopGroup();

    /** 连接缓存：host:port -> Channel */
    private final Map<String, Channel> channelCache = new ConcurrentHashMap<>();

    /**
     * 发送 RPC 请求并等待响应
     */
    public CompletableFuture<RpcResponse> sendRequest(RpcMessage rpcMessage, String host, int port) {
        long requestId = rpcMessage.getRequestId();

        // 注册待响应的 Future
        CompletableFuture<RpcResponse> future = RpcClientHandler.addPendingRequest(requestId);

        try {
            Channel channel = getChannel(host, port);
            channel.writeAndFlush(rpcMessage).addListener((ChannelFutureListener) channelFuture -> {
                if (channelFuture.isSuccess()) {
                    log.debug("Send request success: requestId={}", requestId);
                } else {
                    future.completeExceptionally(channelFuture.cause());
                    log.error("Send request failed: requestId={}", requestId, channelFuture.cause());
                }
            });
        } catch (Exception e) {
            future.completeExceptionally(e);
            log.error("Send request exception: requestId={}", requestId, e);
        }

        return future;
    }

    /**
     * 获取或创建到指定地址的 Channel
     */
    private Channel getChannel(String host, int port) throws InterruptedException {
        String key = host + ":" + port;
        Channel channel = channelCache.get(key);

        if (channel != null && channel.isActive()) {
            return channel;
        }

        synchronized (this) {
            channel = channelCache.get(key);
            if (channel != null && channel.isActive()) {
                return channel;
            }

            Bootstrap bootstrap = new Bootstrap();
            bootstrap.group(eventLoopGroup)
                    .channel(NioSocketChannel.class)
                    .option(ChannelOption.TCP_NODELAY, true)
                    .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, 5000)
                    .handler(new ChannelInitializer<SocketChannel>() {
                        @Override
                        protected void initChannel(SocketChannel ch) {
                            ChannelPipeline pipeline = ch.pipeline();
                            pipeline.addLast(new RpcMessageDecoder());
                            pipeline.addLast(new RpcMessageEncoder());
                            pipeline.addLast(new RpcClientHandler());
                        }
                    });

            ChannelFuture future = bootstrap.connect(host, port).sync();
            channel = future.channel();
            channelCache.put(key, channel);
            log.info("Connected to server {}:{}", host, port);
        }

        return channel;
    }

    /**
     * 关闭客户端，释放资源
     */
    public void close() {
        channelCache.values().forEach(Channel::close);
        channelCache.clear();
        eventLoopGroup.shutdownGracefully();
    }
}
