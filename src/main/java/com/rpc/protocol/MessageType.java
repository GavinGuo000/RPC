package com.rpc.protocol;

/**
 * 消息类型枚举
 */
public enum MessageType {

    /** RPC 请求 */
    REQUEST(0),

    /** RPC 响应 */
    RESPONSE(1);

    private final int code;

    MessageType(int code) {
        this.code = code;
    }

    public int getCode() {
        return code;
    }

    public static MessageType fromCode(int code) {
        for (MessageType type : values()) {
            if (type.code == code) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown message type code: " + code);
    }
}
