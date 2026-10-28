## 一、Redis 的淘汰策略有哪些？

Redis 提供了以下八种数据淘汰策略，分为**主动淘汰**和**被动淘汰**两种场景。这些策略主要由 `maxmemory-policy` 参数配置，决定了当内存不足时如何选择要删除的键。

根据您提供的图片内容，提取的文字如下：

---

**Redis 的缓存淘汰策略（Eviction Policy）** 用于在内存不足时（达到 `maxmemory` 限制）选择哪些键（key）被删除以释放空间。其策略通过 `maxmemory-policy` 配置，以下是 Redis 支持的淘汰策略及其核心逻辑：



Redis 淘汰策略分为 **键范围** 和 **淘汰算法** 两个维度：

#### 键范围
- **allkeys-\***：所有键都可能被淘汰（包括未设置过期时间的键）。
- **volatile-\***：仅淘汰设置了过期时间（TTL）的键。

#### 淘汰算法
- **LRU (Least Recently Used)**：淘汰最久未使用的键。
- **LFU (Least Frequently Used)**：淘汰访问频率最低的键（Redis 4.0+）。
- **TTL**：淘汰剩余过期时间最短的键。
- **Random**：随机淘汰。



#### 1. noeviction

- **描述**：不淘汰任何数据。当内存不足时，新写入操作会返回错误（OOM，Out Of Memory）。
- **适用场景**：适用于数据绝对不能丢失的场景，例如金融系统中的关键数据。
- **特点**：内存满后，写操作失败，读操作不受影响。

#### 2. allkeys-lru

- **描述**：对所有键使用 **LRU（Least Recently Used，最近最少使用）** 算法，优先淘汰最近最少使用的键。
- **适用场景**：适用于热点数据频繁访问的场景，例如缓存系统。
- **特点**：通过访问时间判断键的“活跃度”，优先删除不活跃的键。

#### 3. allkeys-lfu

- **描述**：对所有键使用 **LFU（Least Frequently Used，最不经常使用）** 算法，优先淘汰访问频率最低的键。
- **适用场景**：适合数据访问频率差异较大的场景，优先保留高频访问的数据。
- **特点**：基于访问频率而非单一时间戳，适合长期运行的系统。

#### 4. allkeys-random

- **描述**：从所有键中**随机**选择键进行淘汰。
- **适用场景**：适用于对数据无明显访问模式的场景，或者测试环境。
- **特点**：实现简单，性能开销低，但可能误删高价值数据。

#### 5. volatile-lru

- **描述**：仅对设置了过期时间（TTL）的键使用 LRU 算法进行淘汰。
- **适用场景**：适用于部分键有明确生命周期的场景，例如临时缓存。
- **特点**：不会影响未设置过期时间的键，适合混合数据场景。

#### 6. volatile-lfu

- **描述**：仅对设置了过期时间的键使用 LFU 算法进行淘汰。
- **适用场景**：与 volatile-lru 类似，但更注重访问频率。
- **特点**：结合了 TTL 和访问频率的双重筛选。

#### 7. volatile-random

- **描述**：从设置了过期时间的键中随机选择键进行淘汰。
- **适用场景**：适用于设置了 TTL 的键无明显访问模式的场景。
- **特点**：简单高效，但随机性可能导致重要数据被删除。

#### 8. volatile-ttl

- **描述**：从设置了过期时间的键中，优先淘汰剩余存活时间（TTL）最短的键。
- **适用场景**：适用于希望优先清理即将过期的键的场景。
- **特点**：基于过期时间排序，逻辑清晰，适合短生命周期数据。

#### 配置方式

在 Redis 配置文件（`redis.conf`）中或通过 `CONFIG SET` 命令设置：

```sql
sql

 代码解读
复制代码CONFIG SET maxmemory-policy allkeys-lru
```

默认策略为 `noeviction`。

### Fast 模式和 Slow 模式是淘汰策略吗？

#### 答案：不是淘汰策略

Fast 模式和 Slow 模式并不是 Redis 的淘汰策略，而是 Redis 在执行内存淘汰时的**算法运行模式**，决定了淘汰算法的执行效率和精度。它们由 `maxmemory-eviction-tenacity` 参数控制（Redis 7.0 及以上版本引入）。

#### 理解 Fast 模式和 Slow 模式

- **Fast 模式**：
  - **特点**：快速执行，采样较少的数据（通常是少量随机样本）。
  - **优点**：性能开销低，适合高并发场景。
  - **缺点**：精度较低，可能导致次优的淘汰选择。
  - **适用场景**：对淘汰精度要求不高，但需要快速响应的场景。
- **Slow 模式**：
  - **特点**：采样更多的数据，执行更精确的算法（如 LRU/LFU 的完整计算）。
  - **优点**：淘汰选择更准确，能更好地保留高价值数据。
  - **缺点**：性能开销较高，可能影响响应速度。
  - **适用场景**：对数据保留精度要求高的场景。

#### 参数控制

`maxmemory-eviction-tenacity` 的值范围为 0 到 100：

- **0**：始终使用 Fast 模式。
- **100**：始终使用 Slow 模式。
- **中间值**（如 10、50）：根据内存压力动态选择 Fast 或 Slow 模式，值越大越倾向于 Slow 模式。





## 二、 Redis 数据过期后的删除策略是什么？

Redis 数据过期主要有两种删除策略，分别为**定期删除、惰性删除**两种（默认是两种方法结合）：

- **定期删除**：Redis 每隔一定时间（默认是 100 毫秒）会随机检查一定数量的键，如果发现过期键，则将其删除。这种方式能够在后台持续清理过期数据，防止内存膨胀。
- **惰性删除**：在每次访问键时，Redis 检查该键是否已过期，如果已过期，则将其删除。这种策略保证了在使用过程中只删除不再需要的数据，但在不访问过期键时不会立即清除。



## 三、什么是缓存穿透、击穿、雪崩，分别怎么解决？

缓存穿透：高并发时，查询数据在缓存中不存在，查询数据库，结果数据库中也不存在，大量请求导致数据库宕机。

解决方法：布隆过滤器

    @Component
    public class BloomFilterInit {
        @Autowired
        private RedissonClient redissonClient;
        
        // 预计存100万数据，误判率1%
        private static final long EXPECTED_INSERTIONS = 1000000L;
        private static final double FALSE_PROBABILITY = 0.01;
    
        @PostConstruct
        public void init() {
            RBloomFilter<String> bloomFilter = redissonClient.getBloomFilter("productBloom");
            // 尝试初始化，如果已存在则跳过（避免重启时重置）
            if (!bloomFilter.isExists()) {
                bloomFilter.tryInit(EXPECTED_INSERTIONS, FALSE_PROBABILITY);
                // 批量异步加载所有商品ID（实际用分页查库，这里示意）
                List<String> allProductIds = productService.getAllIds(); 
                for (String id : allProductIds) {
                    bloomFilter.add(id);
                }
            }
        }
    }
```
public Product getProduct(String productId) {
    RBloomFilter<String> bloomFilter = redissonClient.getBloomFilter("productBloom");
    
    // 第一步：布隆过滤器判断（关键拦截点）
    if (!bloomFilter.contains(productId)) {
        log.warn("非法ID被拦截: {}", productId);
        return null;  // 直接返回，不查Redis和DB
    }

    // 第二步：查Redis缓存
    String cacheKey = "product:" + productId;
    Product product = redisTemplate.opsForValue().get(cacheKey);
    if (product != null) {
        return product;
    }

    // 第三步：查数据库（此时ID一定"可能存在"，但仍有小概率误判）
    product = productMapper.selectById(productId);
    if (product != null) {
        redisTemplate.opsForValue().set(cacheKey, product, 1, TimeUnit.HOURS);
    } else {
        // 兜底：缓存空值（防止误判穿透），过期时间设短一些
        redisTemplate.opsForValue().set(cacheKey, "", 5, TimeUnit.MINUTES);
    }
    return product;
}
```

缓存击穿：高并发时，当一个 key 非常热点（类似于爆款），在不停的扛着大并发，当这个 key 在失效的瞬间，持续的大并发就穿破缓存，直接请求数据库并设置到缓存中，导致性能下降。

解决方法：永不过期、加锁排队

```
加锁排队
public List<ProductCategory> findProductCategory(){
	String key="product:product-category";
	Object obj = redisTemplate.opsForValue().get(key);
	if(obj==null){
		synchronized(this){
			// 进入synchronized一定要先查询一次缓存，避免上一个线程更新了数据库
			obj = redisTemplate.opsForValue().get(key);
			if(obj!=null){
				return (List<ProductCategory>) obj;
			}
			List<ProductCategory> productCategoryList = productCategoryMapper.selectProductCategory();
			redisTemplate.opsForValue().set(key, productCategoryList, 1, TimeUnit.HOURS);
		}
		return productCategoryList;
	}else{
		return (List<ProductCategory>) obj;
	}
}
```

缓存雪崩：高并发时，大量缓存同时过期，大量请求导致数据库宕机。

解决方法：随机过期时间+加锁排队

```
public List<ProductCategory> findProductCategory(){
	String key="product:product-category";
	Object obj = redisTemplate.opsForValue().get(key);
	if(obj==null){
		synchronized(this){
			// 进入synchronized一定要先查询一次缓存，避免上一个线程更新了数据库
			obj = redisTemplate.opsForValue().get(key);
			if(obj!=null){
				return (List<ProductCategory>) obj;
			}
			List<ProductCategory> productCategoryList = productCategoryMapper.selectProductCategory();
			Duration expire = Duration.ofHours(2L).plus(Duration.ofSeconds((int) (Math.random() * 60)));
			redisTemplate.opsForValue().set(key, productCategoryList, expire);
		}
		return productCategoryList;
	}else{
		return (List<ProductCategory>) obj;
	}
}
```

假设宕机，提前预防，解决方法：集群加哨兵模式



## 四、缓存和数据库怎么保证一致性？

肯定不能用先删除缓存再更新数据库，一定是先更新数据库再删除缓存。商品扣减中，两个线程，线程A要对商品数量减一，删掉缓存后，还没更新数据库，线程B进来了，发现缓存空空如也，马上又将数据库更新到缓存来了，拿到了旧数据，减一，发现和线程A更新数据库的值一样，明明要减二，结果只减了一
