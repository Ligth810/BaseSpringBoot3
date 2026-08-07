package com.example.common.bloomFilter;

import jakarta.annotation.Resource;
import org.redisson.api.RBloomFilter;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Component;

@Component
public class BloomFilterUtil {

    @Resource
    private RedissonClient redissonClient;

    /**
     * 创建布隆过滤器
     *
     * @param filterName         过滤器名称
     * @param expectedInsertions 预测插入数量
     * @param falsePositiveRate  误判率
     */
    public <T> RBloomFilter<T> create(String filterName, long expectedInsertions, double falsePositiveRate) {
        if (filterName == null || filterName.isEmpty()) {
            return initBloomFilter(expectedInsertions, falsePositiveRate);
        }
        RBloomFilter<T> bloomFilter = redissonClient.getBloomFilter(filterName);
        bloomFilter.tryInit(expectedInsertions, falsePositiveRate);
        return bloomFilter;
    }

    // 初始化布隆过滤器
    public <T> RBloomFilter<T> initBloomFilter(long expectedInsertions, double falseProbability) {
        RBloomFilter<T> bloomFilter = redissonClient.getBloomFilter(BloomFilterEnums.SYSTEM.getKey());
        bloomFilter.tryInit(expectedInsertions, falseProbability);
        return bloomFilter;
    }
}
