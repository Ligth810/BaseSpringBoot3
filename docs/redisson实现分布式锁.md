## Redisson 分布式锁的使用示例

在 Spring Boot 项目中，通过配置类初始化 Redisson 客户端：

```java
@Configuration
public class RedissonConfig {

    //单节点模式
    @Bean
    public RedissonClient redissonClient() {
        Config config = new Config();
        // 这里建议通过yaml文件获取对应的redis配置信息
        config.useSingleServer().setAddress("redis://127.0.0.1:6379").setPassword("123456");
        return Redisson.create(config);
    }
    
    //哨兵模式
    @Bean
    public RedissonClient redissonClient() {
        CConfig config = new Config();
        config.useSentinelServers()
            .setMasterName("mymaster")
            //可以用"rediss://"来启用SSL连接
            .addSentinelAddress("127.0.0.1:26389", "127.0.0.1:26379")
            .addSentinelAddress("127.0.0.1:26319");

        RedissonClient redisson = Redisson.create(config);
    }
    
    //主从模式
    @Bean
    public RedissonClient redissonClient() {
        Config config = new Config();
        config.useMasterSlaveServers()
            //可以用"rediss://"来启用SSL连接
            .setMasterAddress("redis://127.0.0.1:6379")
            .addSlaveAddress("redis://127.0.0.1:6389", "redis://127.0.0.1:6332", "redis://127.0.0.1:6419")
            .addSlaveAddress("redis://127.0.0.1:6399");

        RedissonClient redisson = Redisson.create(config);
    }
    
    //集群模式
    @Bean
    public RedissonClient redissonClient() {
        Config config = new Config();
        config.useClusterServers()
            .setScanInterval(2000) // 集群状态扫描间隔时间，单位是毫秒
            // 可以用"rediss://"来启用SSL连接
            .addNodeAddress("redis://127.0.0.1:7000", "redis://127.0.0.1:7001")
            .addNodeAddress("redis://127.0.0.1:7002");
        RedissonClient redisson = Redisson.create(config);
    }
}
```

在业务代码中使用 Redisson 分布式锁：

```java
@Service
public class LockService {

    @Autowired
    private RedissonClient redissonClient;
	
    //tryLock加锁，非公平锁
    public void performTask() {
        RLock lock = redissonClient.getLock("myLock");
        try {
            // 尝试加锁，等待最多 10 秒，锁定时间为 30 秒（推荐大家去了解一下源码）
            if (lock.tryLock(10, 30, TimeUnit.SECONDS)) {
                try {
                    // 执行业务逻辑
                    System.out.println("获取锁成功，执行任务...");
                } finally {
                    lock.unlock();
                }
            } else {
                System.out.println("获取锁失败");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
    
    //看门狗加锁(普通使用)
    public void performTask() {
        RLock lock = redissonClient.getLock("myLock");
        lock.lock(); // 未指定超时时间，依赖看门狗自动续期
        try {
            // 执行业务逻辑
            System.out.println("获取锁成功，执行任务...");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }finally {
            lock.unlock();
        }
    }
    
    //公平锁加锁
    public void performTask() {
        // 获取公平锁对象 
		RLock fairLock = redissonClient.getFairLock("fairTaskLock");
        fairLock.lock(); // 未指定超时时间，依赖看门狗自动续期
        try {
            // 执行业务逻辑
            System.out.println("获取锁成功，执行任务...");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }finally {
            lock.unlock();
        }
    }
    
    //锁续期
    public void performTask() {
        RLock lock = redissonClient.getLock("manualRenewLock");
        try {
            lock.lock(10, TimeUnit.SECONDS); // 指定超时时间（禁用看门狗）
            // 手动续期（需在超时前调用）
            lock.expire(30, TimeUnit.SECONDS); 
            // 执行业务逻辑
            System.out.println("获取锁成功，执行任务...");
        } finally {
            lock.unlock();
        }
    }
}
```