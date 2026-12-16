### 第一步：拉取镜像并创建网络

```
docker pull apache/rocketmq:5.3.2
docker network create rocketmq
```

### 第二步：启动 NameServer

```
docker run -d \
  --restart=always \
  --name rmqnamesrv \
  --network rocketmq \
  -p 9876:9876 \
  apache/rocketmq:5.3.2 sh mqnamesrv
```

验证启动成功：

```
docker logs -f rmqnamesrv
```

看到 `The Name Server boot success..` 即可。

### 第三步：准备 broker.conf

```
mkdir -p /home/rocketmq/broker/conf
echo "brokerIP1=172.20.10.7" > /home/rocketmq/broker/conf/broker.conf
```

### 第四步：启动 Broker

```
docker run -d \
  --restart=always \
  --name rmqbroker \
  --network rocketmq \
  -p 10911:10911 -p 10909:10909 \
  -e "NAMESRV_ADDR=rmqnamesrv:9876" \
  -v /home/rocketmq/broker/conf/broker.conf:/home/rocketmq/rocketmq-5.3.2/conf/broker.conf \
  apache/rocketmq:5.3.2 sh mqbroker \
  -c /home/rocketmq/rocketmq-5.3.2/conf/broker.conf
```

验证启动成功：

```
docker logs -f rmqbroker
```

看到 `The broker boot success..` 即可。

### 第五步：验证集群状态

```
docker exec -it rmqbroker bash
sh mqadmin clusterList -n rmqnamesrv:9876
```

能看到 broker 信息，说明 nameserver 和 broker 已通过自定义网络正常通信。

### 防火墙放行（如果需要外部访问）

```
firewall-cmd --zone=public --add-port=9876/tcp --permanent
firewall-cmd --zone=public --add-port=10911/tcp --permanent
firewall-cmd --zone=public --add-port=10909/tcp --permanent
firewall-cmd --reload
```

### 创建 Dashboard 容器

```
docker pull apacherocketmq/rocketmq-dashboard:latest

docker run -d \
  --restart=always \
  --name rocketmq-dashboard \
  --network rocketmq \
  -p 8080:8082 \
  -e "JAVA_OPTS=-Drocketmq.namesrv.addr=rmqnamesrv:9876" \
  apacherocketmq/rocketmq-dashboard:latest
```

### 设置容器是否自启

```
docker update --restart=always 容器名
docker update --restart=no 容器名
```