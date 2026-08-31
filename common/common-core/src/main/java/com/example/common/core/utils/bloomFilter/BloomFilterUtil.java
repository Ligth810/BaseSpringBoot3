package com.example.common.core.utils.bloomFilter;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RBloomFilter;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Component;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

@Slf4j
@Component
public class BloomFilterUtil {

    @Resource
    private RedissonClient redissonClient;

    private final Map<String, RBloomFilter<String>> bloomFilterMap = new HashMap<>();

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

    /**
     * 删除布隆过滤器（慎用，会清空所有数据）
     */
    public void delete(String filterName) {
        RBloomFilter<?> filter = redissonClient.getBloomFilter(filterName);
        filter.delete();
        log.warn("布隆过滤器 [{}] 已被删除", filterName);
    }

    /**
     * 检查布隆过滤器是否已存在
     *
     * @param filterName 过滤器名称
     * @return true-存在，false-不存在
     */
    public boolean exists(String filterName) {
        try {
            RBloomFilter<Object> bloomFilter = redissonClient.getBloomFilter(filterName);
            return bloomFilter.isExists();
        } catch (Exception e) {
            log.error("检查布隆过滤器是否存在异常: {}", filterName, e);
            return false;
        }
    }

    /**
     * 初始化所有布隆过滤器
     * 会先删除已存在的过滤器，然后重新创建并加载数据
     *
     * @param dataProviders 数据提供者映射，key为枚举，value为数据提供函数
     */
    public void initAllBloomFilters(Map<BloomFilterEnums, Supplier<List<String>>> dataProviders) {
        log.info("开始初始化所有布隆过滤器，共 {} 个", dataProviders.size());
        for (Map.Entry<BloomFilterEnums, Supplier<List<String>>> entry : dataProviders.entrySet()) {
            BloomFilterEnums enumConfig = entry.getKey();
            Supplier<List<String>> dataSupplier = entry.getValue();
            initSingleBloomFilter(enumConfig, dataSupplier);
        }
    }

    /**
     * 初始化单个布隆过滤器
     *
     * @param enumConfig  布隆过滤器枚举配置
     * @param dataSupplier 数据提供者
     */
    private void initSingleBloomFilter(BloomFilterEnums enumConfig, Supplier<List<String>> dataSupplier) {
        String filterName = enumConfig.getKey();
        // 1. 检查并删除已存在的过滤器
        RBloomFilter<String> existingFilter = redissonClient.getBloomFilter(filterName);
        if (existingFilter.isExists()) {
            existingFilter.delete();
        }
        // 2. 创建新的布隆过滤器
        RBloomFilter<String> bloomFilter = redissonClient.getBloomFilter(filterName);
        bloomFilter.tryInit(enumConfig.getExpectedInsertions(), enumConfig.getFalseProbability());
        // 3. 加载数据
        List<String> dataList = dataSupplier.get();
        if (dataList != null && !dataList.isEmpty()) {
            dataList.forEach(bloomFilter::add);
//            for (String data : dataList) {
//                bloomFilter.add(data);
//            }
        }
        // 4. 缓存到本地Map
        bloomFilterMap.put(filterName, bloomFilter);
    }
}
