package com.example.user.bloomFilter;

import com.example.common.redis.bloomFilter.BloomFilterEnums;
import com.example.common.redis.bloomFilter.BloomFilterUtil;
import com.example.user.mapper.UserMapper;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RBloomFilter;
import org.springframework.context.annotation.Configuration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

@Slf4j
@Configuration
public class BloomFilterConfig {

    @Resource
    private UserMapper userMapper;

    /**
     * 初始化所有布隆过滤器
     */
    @PostConstruct
    public void init() {
        // 初始化用户布隆过滤器
        initUserBloomFilter();
        // 初始化其他布隆过滤器（例如系统布隆过滤器）
        initSystemBloomFilter();
        log.info("所有布隆过滤器初始化完成");
    }

    private void initUserBloomFilter() {
        RBloomFilter<String> bloomFilter = BloomFilterUtil.create(BloomFilterEnums.USER.getKey(), BloomFilterEnums.USER.getExpectedInsertions(), BloomFilterEnums.USER.getFalseProbability());
        List<String> userIdList = userMapper.selectUserIdList();
        userIdList.forEach(bloomFilter::add);
//        for (String userId : userIdList) {
//            bloomFilter.add(userId);
//        }
    }

    private void initSystemBloomFilter() {
        RBloomFilter<String> bloomFilter = BloomFilterUtil.initBloomFilter(BloomFilterEnums.SYSTEM.getExpectedInsertions(), BloomFilterEnums.SYSTEM.getFalseProbability());
        List<String> userIdList = userMapper.selectUserIdList();
        userIdList.forEach(bloomFilter::add);
//        for (String userId : userIdList) {
//            bloomFilter.add(userId);
//        }
    }

    /**
     * 初始化所有布隆过滤器
     */
//    @PostConstruct
//    public void init() {
//        // 构建数据提供者
//        Map<BloomFilterEnums, Supplier<List<String>>> dataProviders = new HashMap<>();
//        dataProviders.put(BloomFilterEnums.USER, () -> userMapper.selectUserIdList());
//        dataProviders.put(BloomFilterEnums.SYSTEM, () -> userMapper.selectUserIdList());
//        // 调用Util的初始化方法
//        BloomFilterUtil.initAllBloomFilters(dataProviders);
//        log.info("所有布隆过滤器初始化完成");
//    }
}
