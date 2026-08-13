package com.rpc.serialize;

/**
 * 序列化器接口
 */
public interface Serializer {

    /**
     * 序列化对象为字节数组
     */
    <T> byte[] serialize(T obj);

    /**
     * 从字节数组反序列化为对象
     */
    <T> T deserialize(byte[] data, Class<T> clazz);
}
