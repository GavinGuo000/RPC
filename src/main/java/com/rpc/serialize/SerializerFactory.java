package com.rpc.serialize;

import com.rpc.common.RpcException;

/**
 * 序列化器工厂，根据序列化类型编号返回对应的序列化器
 */
public class SerializerFactory {

    /** JSON 序列化类型编号 */
    public static final byte JSON_SERIALIZE_TYPE = 0;

    /**
     * 根据序列化类型获取序列化器
     */
    public static Serializer getSerializer(byte serializeType) {
        if (serializeType == JSON_SERIALIZE_TYPE) {
            return new JsonSerializer();
        }
        throw new RpcException("Unsupported serialize type: " + serializeType);
    }
}
