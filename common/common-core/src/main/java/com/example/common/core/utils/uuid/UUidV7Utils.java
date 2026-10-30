package com.example.common.core.utils.uuid;

import com.github.f4b6a3.uuid.UuidCreator;
import java.nio.ByteBuffer;
import java.util.UUID;

public class UUidV7Utils {

    /**
     * 生成UUIDv7
     */
    public static UUID generateV7() {
        return UuidCreator.getTimeOrderedEpoch();
    }

    /**
     * UUID转字节数组（数据库存储优化）
     */
    public static byte[] toBytes(UUID uuid) {
        ByteBuffer bb = ByteBuffer.wrap(new byte[16]);
        bb.putLong(uuid.getMostSignificantBits());
        bb.putLong(uuid.getLeastSignificantBits());
        return bb.array();
    }

    /**
     * 字节数组转UUID
     */
    public static UUID fromBytes(byte[] bytes) {
        ByteBuffer bb = ByteBuffer.wrap(bytes);
        return new UUID(bb.getLong(), bb.getLong());
    }
}
