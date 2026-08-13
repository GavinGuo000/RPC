package com.rpc.server;

import com.rpc.codec.RpcMessageDecoder;
import com.rpc.codec.RpcMessageEncoder;
import com.rpc.registry.LocalFileRegistry;
import com.rpc.registry.ServiceInfo;
import com.rpc.registry.ServiceRegistry;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

/**
 * RPC 服务端
 * 基于 Netty 启动 TCP 服务，监听并处理 RPC 请求
 */
public class RpcServer {

    private static final Logger log = LoggerFactory.getLogger(RpcServer.class);

    private final String host;
    private final int port;
    private final ServiceRegistry registry;

    public RpcServer(String host, int port) {
        this.host = host;
        this.port = port;
        this.registry = new LocalFileRegistry();
    }

    public RpcServer(String host, int port, ServiceRegistry registry) {
        this.host = host;
        this.port = port;
        this.registry = registry;
    }

    /**
     * 启动服务端
     */
    public void start() throws InterruptedException {
        // 将所有已注册的服务发布到注册中心
        publishServices();

        EventLoopGroup bossGroup = new NioEventLoopGroup(1);
        EventLoopGroup workerGroup = new NioEventLoopGroup();

        try {
            ServerBootstrap bootstrap = new ServerBootstrap();
            bootstrap.group(bossGroup, workerGroup)
                    .channel(NioServerSocketChannel.class)
                    .option(ChannelOption.SO_BACKLOG, 128)
                    .childOption(ChannelOption.SO_KEEPALIVE, true)
                    .childOption(ChannelOption.TCP_NODELAY, true)
                    .childHandler(new ChannelInitializer<SocketChannel>() {
                        @Override
                        protected void initChannel(SocketChannel ch) {
                            ChannelPipeline pipeline = ch.pipeline();
                            pipeline.addLast(new RpcMessageDecoder());
                            pipeline.addLast(new RpcMessageEncoder());
                            pipeline.addLast(new RpcServerHandler());
                        }
                    });

            ChannelFuture future = bootstrap.bind(host, port).sync();
            log.info("RPC Server started on {}:{}", host, port);

            future.channel().closeFuture().sync();
        } finally {
            bossGroup.shutdownGracefully();
            workerGroup.shutdownGracefully();
        }
    }

    /**
     * 将 ServiceProvider 中所有已注册的服务发布到注册中心
     */
    private void publishServices() {
        Map<String, Object> allServices = ServiceProvider.getAllServices();
        for (String serviceName : allServices.keySet()) {
            ServiceInfo serviceInfo = new ServiceInfo(serviceName, host, port);
            registry.register(serviceInfo);
            log.info("Published service to registry: {}", serviceInfo);
        }
    }
}
