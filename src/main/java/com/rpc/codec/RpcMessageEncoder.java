package com.rpc.codec;

import com.rpc.protocol.MessageType;
import com.rpc.protocol.RpcMessage;
import com.rpc.serialize.Serializer;
import com.rpc.serialize.SerializerFactory;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToByteEncoder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * RPC 消息编码器
 * 将 RpcMessage 编码为字节流写入 Channel
 *
 * 协议格式：
 * | Magic(4B) | Version(1B) | MsgType(1B) | RequestId(8B) | SerializeType(1B) | BodyLength(4B) | Body |
 */
public class RpcMessageEncoder extends MessageToByteEncoder<RpcMessage> {

    private static final Logger log = LoggerFactory.getLogger(RpcMessageEncoder.class);

    @Override
    protected void encode(ChannelHandlerContext ctx, RpcMessage msg, ByteBuf out) throws Exception {
        // 序列化消息体
        Serializer serializer = SerializerFactory.getSerializer(msg.getSerializeType());
        byte[] bodyBytes = serializer.serialize(msg.getBody());

        // 写入消息头
        out.writeInt(RpcMessage.MAGIC_NUMBER);          // Magic 4B
        out.writeByte(RpcMessage.VERSION);               // Version 1B
        out.writeByte(msg.getMessageType().getCode());   // MsgType 1B
        out.writeLong(msg.getRequestId());                // RequestId 8B
        out.writeByte(msg.getSerializeType());           // SerializeType 1B
        out.writeInt(bodyBytes.length);                  // BodyLength 4B

        // 写入消息体
        out.writeBytes(bodyBytes);

        log.debug("Encode message: type={}, requestId={}, bodyLength={}",
                msg.getMessageType(), msg.getRequestId(), bodyBytes.length);
    }
}
