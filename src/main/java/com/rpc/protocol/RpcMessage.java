package com.rpc.protocol;

/**
 * RPC 协议消息体（请求/响应的统一封装）
 *
 * 协议格式：
 * | Magic(4B) | Version(1B) | MsgType(1B) | RequestId(8B) | SerializeType(1B) | BodyLength(4B) | Body |
 * 消息头总长度：19 字节
 */
public class RpcMessage {

    /** 魔数，用于快速识别合法消息 */
    public static final int MAGIC_NUMBER = 0xCAFEBABE;

    /** 协议版本 */
    public static final byte VERSION = 1;

    /** 消息头固定长度（字节） */
    public static final int HEADER_LENGTH = 19;

    /** 消息类型：请求 or 响应 */
    private MessageType messageType;

    /** 请求唯一标识 */
    private long requestId;

    /** 序列化方式编号：0=JSON */
    private byte serializeType;

    /** 消息体（业务数据对象：RpcRequest 或 RpcResponse） */
    private Object body;

    public RpcMessage() {
    }

    public RpcMessage(MessageType messageType, long requestId, byte serializeType, Object body) {
        this.messageType = messageType;
        this.requestId = requestId;
        this.serializeType = serializeType;
        this.body = body;
    }

    public MessageType getMessageType() {
        return messageType;
    }

    public void setMessageType(MessageType messageType) {
        this.messageType = messageType;
    }

    public long getRequestId() {
        return requestId;
    }

    public void setRequestId(long requestId) {
        this.requestId = requestId;
    }

    public byte getSerializeType() {
        return serializeType;
    }

    public void setSerializeType(byte serializeType) {
        this.serializeType = serializeType;
    }

    public Object getBody() {
        return body;
    }

    public void setBody(Object body) {
        this.body = body;
    }

    @Override
    public String toString() {
        return "RpcMessage{" +
                "messageType=" + messageType +
                ", requestId=" + requestId +
                ", serializeType=" + serializeType +
                ", body=" + body +
                '}';
    }
}
