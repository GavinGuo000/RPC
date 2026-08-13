package com.rpc.codec;

import com.rpc.protocol.MessageType;
import com.rpc.protocol.RpcMessage;
import com.rpc.protocol.RpcRequest;
import com.rpc.protocol.RpcResponse;
import com.rpc.serialize.Serializer;
import com.rpc.serialize.SerializerFactory;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * RPC 消息解码器
 * 从字节流中解析出 RpcMessage 对象，处理粘包/拆包
 */
public class RpcMessageDecoder extends ByteToMessageDecoder {

    private static final Logger log = LoggerFactory.getLogger(RpcMessageDecoder.class);

    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) throws Exception {
        // 消息头长度为 19 字节，不够则等待
        if (in.readableBytes() < RpcMessage.HEADER_LENGTH) {
            return;
        }

        // 标记当前读位置，用于回退
        in.markReaderIndex();

        // 读取消息头
        int magicNumber = in.readInt();
        if (magicNumber != RpcMessage.MAGIC_NUMBER) {
            throw new IllegalArgumentException("Invalid magic number: " + Integer.toHexString(magicNumber));
        }

        byte version = in.readByte();
        byte messageTypeCode = in.readByte();
        long requestId = in.readLong();
        byte serializeType = in.readByte();
        int bodyLength = in.readInt();

        // 消息体数据不足，回退等待
        if (in.readableBytes() < bodyLength) {
            in.resetReaderIndex();
            return;
        }

        // 读取消息体
        byte[] bodyBytes = new byte[bodyLength];
        in.readBytes(bodyBytes);

        // 反序列化消息体
        Serializer serializer = SerializerFactory.getSerializer(serializeType);
        MessageType messageType = MessageType.fromCode(messageTypeCode);
        Object body;
        if (messageType == MessageType.REQUEST) {
            body = serializer.deserialize(bodyBytes, RpcRequest.class);
        } else {
            body = serializer.deserialize(bodyBytes, RpcResponse.class);
        }

        RpcMessage rpcMessage = new RpcMessage(messageType, requestId, serializeType, body);
        out.add(rpcMessage);

        log.debug("Decode message: type={}, requestId={}, bodyLength={}",
                messageType, requestId, bodyLength);
    }
}
