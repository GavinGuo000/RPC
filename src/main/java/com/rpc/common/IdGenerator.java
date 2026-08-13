package com.rpc.common;

import java.util.concurrent.atomic.AtomicLong;

/**
 * 请求 ID 生成器，基于 AtomicLong 保证线程安全
 */
public class IdGenerator {

    private static final AtomicLong ID = new AtomicLong(0);

    /**
     * 获取下一个唯一请求 ID
     */
    public static long nextId() {
        return ID.incrementAndGet();
    }
}
