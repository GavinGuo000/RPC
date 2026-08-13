# 手写 Java RPC 框架

基于 Netty 从零手写实现的轻量级 RPC 框架，涵盖自定义协议、JSON 序列化、本地注册中心、负载均衡、动态代理等核心模块，帮助深入理解 RPC 框架的底层原理。

## 核心特性

- **自定义二进制协议** — 定长消息头 + 变长消息体，魔数校验防粘包
- **Netty 网络通信** — 基于 NIO 的高性能 TCP 长连接，复用 Channel
- **Jackson JSON 序列化** — 可扩展的序列化器工厂，支持自定义实现
- **本地文件注册中心** — 服务自动注册与发现，JSON 文件持久化
- **随机负载均衡** — 可插拔的负载均衡策略接口
- **JDK 动态代理** — 客户端透明调用，像使用本地方法一样调用远程服务
- **异步通信** — 基于 `CompletableFuture` 的非阻塞请求-响应匹配

## 技术栈

| 组件 | 版本 | 用途 |
|------|------|------|
| Java | 11+ | 基础语言 |
| Netty | 4.1.100 | 网络通信框架 |
| Jackson | 2.15.3 | JSON 序列化 |
| SLF4J + Logback | 2.0.9 / 1.4.11 | 日志 |
| JUnit 5 | 5.10.1 | 单元测试 |

## 项目结构

```
RPC/
├── pom.xml
└── src/
    ├── main/java/com/rpc/
    │   ├── protocol/              # 协议层
    │   │   ├── RpcMessage.java        自定义协议消息体
    │   │   ├── MessageType.java       消息类型枚举（REQUEST/RESPONSE）
    │   │   ├── RpcRequest.java        RPC 请求封装
    │   │   └── RpcResponse.java       RPC 响应封装
    │   ├── codec/                 # 编解码层
    │   │   ├── RpcMessageEncoder.java 消息编码器
    │   │   └── RpcMessageDecoder.java 消息解码器（处理粘包/拆包）
    │   ├── serialize/             # 序列化层
    │   │   ├── Serializer.java        序列化器接口
    │   │   ├── JsonSerializer.java     Jackson JSON 实现
    │   │   └── SerializerFactory.java 序列化器工厂
    │   ├── registry/              # 注册中心
    │   │   ├── ServiceInfo.java       服务信息（host/port/serviceName）
    │   │   ├── ServiceRegistry.java   注册中心接口
    │   │   └── LocalFileRegistry.java 本地文件注册实现
    │   ├── loadbalance/           # 负载均衡
    │   │   ├── LoadBalancer.java      负载均衡接口
    │   │   └── RandomLoadBalancer.java 随机策略实现
    │   ├── server/                # 服务端
    │   │   ├── RpcServer.java         Netty 服务端启动入口
    │   │   ├── RpcServerHandler.java  请求处理器（反射调用）
    │   │   └── ServiceProvider.java   服务实例注册管理
    │   ├── client/                # 客户端
    │   │   ├── RpcClient.java         Netty 客户端（连接池复用）
    │   │   ├── RpcClientHandler.java  响应处理器（Future 匹配）
    │   │   └── RpcClientProxy.java    JDK 动态代理
    │   └── common/                # 公共工具
    │       ├── RpcException.java      自定义异常
    │       └── IdGenerator.java       请求 ID 生成器
    └── test/java/com/rpc/
        ├── api/
        │   └── HelloService.java      示例服务接口
        ├── provider/
        │   └── HelloServiceImpl.java  示例服务实现
        └── example/
            ├── ServerMain.java        服务端启动入口
            └── ClientMain.java        客户端调用入口
```

## 协议设计

采用 **定长消息头 (19 Bytes) + 变长消息体** 的二进制协议：

```
| Magic(4B) | Version(1B) | MsgType(1B) | RequestId(8B) | SerializeType(1B) | BodyLength(4B) | Body(var) |
```

| 字段 | 长度 | 说明 |
|------|------|------|
| Magic | 4 字节 | 魔数 `0xCAFEBABE`，校验合法性 |
| Version | 1 字节 | 协议版本号 |
| MsgType | 1 字节 | 0 = 请求，1 = 响应 |
| RequestId | 8 字节 | 请求唯一标识（long） |
| SerializeType | 1 字节 | 序列化方式，0 = JSON |
| BodyLength | 4 字节 | 消息体字节长度 |
| Body | 可变 | JSON 序列化后的业务数据 |

## 快速开始

### 环境要求

- JDK 11+
- Maven 3.6+

### 1. 编译项目

```bash
mvn clean compile test-compile
```

### 2. 启动服务端

运行 `ServerMain`，注册 `HelloService` 并监听 9000 端口：

```bash
mvn exec:java -Dexec.mainClass="com.rpc.example.ServerMain" -Dexec.classpathScope=test
```

### 3. 启动客户端

另开终端，运行 `ClientMain` 发起远程调用：

```bash
mvn exec:java -Dexec.mainClass="com.rpc.example.ClientMain" -Dexec.classpathScope=test
```

预期输出：

```
=== Calling hello("World") ===
Result: Hello, World!
=== Calling add(3, 5) ===
Result: 8
=== Calling hello("RPC Framework") ===
Result: Hello, RPC Framework!
```

## 调用流程

```
客户端                                    服务端
  │                                        │
  │  1. 动态代理拦截方法调用                 │
  │  2. 从注册中心发现服务                   │
  │  3. 负载均衡选取实例                     │
  │  4. 编码 RpcRequest                    │
  │────────── TCP ──────────────────────>  │
  │                                        │  5. 解码请求
  │                                        │  6. 查找服务实现
  │                                        │  7. 反射调用方法
  │                                        │  8. 编码 RpcResponse
  │<────────── TCP ──────────────────────  │
  │  9. 解码响应                            │
  │ 10. 匹配 requestId                     │
  │ 11. CompletableFuture 返回结果          │
```

## 扩展点

框架设计预留了以下扩展接口：

- **`Serializer`** — 实现此接口可添加 Hessian2、Protobuf 等序列化方式
- **`LoadBalancer`** — 实现此接口可添加轮询、一致性哈希、最少连接等策略
- **`ServiceRegistry`** — 实现此接口可对接 ZooKeeper、Nacos、Consul 等注册中心
