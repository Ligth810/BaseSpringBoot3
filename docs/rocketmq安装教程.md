# [Apache RocketMQ在Windows下的保姆级安装教程（含可视化界面安装） - 教程](https://www.cnblogs.com/slgkaifa/p/19218191)

## 前言

Apache RocketMQ是阿里巴巴开源的分布式消息中间件，具有高性能、高可靠、高实时、分布式特性。本教程将详细介绍如何在Windows环境下安装RocketMQ及其可视化管理工具。
![在这里插入图片描述](https://i-blog.csdnimg.cn/direct/8225af2724f24226b02f42784d6e8a74.png#pic_center)

## 环境准备

### 系统要求

- Windows 10/11 或 Windows Server
- JDK 1.8 或以上版本
- 至少4GB内存

### 软件下载清单

1. JDK 1.8+
2. RocketMQ 二进制包
3. RocketMQ Console 1.0.0可视化工具

本教程使用的是JDK1.8，RocketMQ是5.3.3版本，RocketMQ Console是1.0.0版本

| JDK 版本 | RocketMQ Console 版本 |
| -------- | --------------------- |
| JDK 17   | 2.1.0                 |
| JDK 8    | 1.0.0                 |

## 第一步：安装配置JDK

访问Oracle官网或使用OpenJDK下载JDK 1.8或更高版本：[Oracle官网](https://www.oracle.com/cn/java/technologies/downloads/#java8)
可以参考这篇文章：[JDK8保姆级安装教程](https://blog.csdn.net/weixin_66401877/article/details/149647952?spm=1001.2014.3001.5501)

安装完成后，打开命令提示符，输入：

```bash
java -version
javac -version
```

![在这里插入图片描述](https://i-blog.csdnimg.cn/direct/5ba04645e0e5415dbcb331a4ca85691b.png)

## 第二步：下载安装RocketMQ

### 2.1 下载RocketMQ

访问Apache RocketMQ官网：[点击跳转](https://rocketmq.apache.org/download/)

选择最新稳定版本的Binary包下载。

![在这里插入图片描述](https://i-blog.csdnimg.cn/direct/f0a438489dac4280aeff69f603c336fa.png)

### 2.2 解压安装

1. 将下载的压缩包解压到指定目录，如：`C:\rocketmq`

![在这里插入图片描述](https://i-blog.csdnimg.cn/direct/5752bc6cd3be4e2b9d21ce3274a9c483.png)

1. 目录结构说明：
   - `bin`：可执行文件目录
   - `conf`：配置文件目录
   - `lib`：依赖库目录

### 2.3 配置环境变量

1. 新建系统变量：
   - 变量名：`ROCKETMQ_HOME`
   - 变量值：RocketMQ安装路径（如：`C:\rocketmq`）

![在这里插入图片描述](https://i-blog.csdnimg.cn/direct/a1aaea41e22c4790b26ea3e0645a4237.png)
![在这里插入图片描述](https://i-blog.csdnimg.cn/direct/cc071a2fbff84af2a77a3d647455257d.png)

1. 在Path中添加：`%ROCKETMQ_HOME%\bin`
   ![在这里插入图片描述](https://i-blog.csdnimg.cn/direct/2c7d313f61304ad3833ad67402e878ff.png)
   ![在这里插入图片描述](https://i-blog.csdnimg.cn/direct/ef8b81f3cd914706bd7afe215cdf047b.png)

## 第三步：启动RocketMQ

### 3.1 启动Name Server

1. 打开命令提示符，切换到RocketMQ的bin目录：

```bash
cd C:\rocketmq\bin
```

1. 启动Name Server：

```bash
start mqnamesrv.cmd
```

![在这里插入图片描述](https://i-blog.csdnimg.cn/direct/7055bb691bfc4ec0aec73bfc4d02ea7e.png)

启动成功后会看到类似信息：

```mipsasm
The Name Server boot success. serializeType=JSON, address 0.0.0.0:9876
```

### 3.2 启动Broker

1. 新开一个命令提示符窗口，同样切换到bin目录
2. 启动Broker：

```bash
start mqbroker.cmd -n 127.0.0.1:9876 autoCreateTopicEnable=true
```

![在这里插入图片描述](https://i-blog.csdnimg.cn/direct/48bd6774b9264e7aa243ad61179457eb.png)

启动成功后会看到类似信息：

```mipsasm
The broker[10_206_16_15, 10.206.16.15:10911] boot success. serializeType=JSON and name server is 127.0.0.1:9876
```

### 3.3 验证服务状态

新开一个命令提示符窗口，执行`jps`命令检查Java进程，确认Name Server和Broker都在运行：

```bash
jps
```

![在这里插入图片描述](https://i-blog.csdnimg.cn/direct/e421ea113eaf42f387532f9a510e9dca.png)

应该能看到：

- `NamesrvStartup`
- `BrokerStartup`

## 第四步：安装RocketMQ Console可视化工具（详细版-源码编译）

### 4.1 下载RocketMQ Dashboard源码

#### 4.1.1 访问官方GitHub仓库

访问RocketMQ Dashboard的GitHub发行版页面：

```bash
https://github.com/apache/rocketmq-dashboard/releases
```

#### 4.1.2 下载源码

进入到RocketMQ Dashboard的发行页面后，滑到最底部找到`rocketmq-dashboard-1.0.0`下载zip文件
![在这里插入图片描述](https://i-blog.csdnimg.cn/direct/caf67fafa9814df7837be4a050a1d22b.png)
下载完成后进行解压到指定目录，这里我直接解压到了C盘
![在这里插入图片描述](https://i-blog.csdnimg.cn/direct/4f3e45a43ad74e5ea5e81f74441db82c.png)

### 4.2 安装Maven

#### 4.2.1 下载Maven

访问Apache Maven官网：https://maven.apache.org/download.cgi

下载最新版本的`Binary zip archive`。
![在这里插入图片描述](https://i-blog.csdnimg.cn/direct/a5b1389d45c14b1e99c438a6acd474ad.png)

#### 4.2.2 安装配置Maven

解压Maven到指定目录，如：`C:\apache-maven-3.9.11`

![在这里插入图片描述](https://i-blog.csdnimg.cn/direct/ac10fd0430634f81a8520d824f706592.png)
解压完成后配置环境变量
新建系统变量：`MAVEN_HOME` = `C:\apache-maven-3.9.11`
![在这里插入图片描述](https://i-blog.csdnimg.cn/direct/2f82f10f0ec04a3b829ae966d9d01b8a.png)

在Path中添加：`%MAVEN_HOME%\bin`

![在这里插入图片描述](https://i-blog.csdnimg.cn/direct/c3616d8ce21e4e5598edaa4b1ac48ac5.png)
验证Maven安装：

```bash
mvn -version
```

![在这里插入图片描述](https://i-blog.csdnimg.cn/direct/179c4540d4e9481f9353e85991582980.png)

#### 4.2.3 配置Maven国内镜像

编辑`C:\apache-maven-3.9.11\conf\settings.xml`文件，在`<mirrors>`标签内添加：

```xml
<mirror>
<id>alimaven</id>
<name>aliyun maven</name>
<url>http://maven.aliyun.com/nexus/content/groups/public/</url>
<mirrorOf>central</mirrorOf>
</mirror>
```

### 4.3 编译RocketMQ Dashboard

打开命令提示符，切换到项目根目录：

```bash
cd C:\rocketmq-dashboard-rocketmq-dashboard-1.0.0
```

查看项目结构

```bash
dir
```

![在这里插入图片描述](https://i-blog.csdnimg.cn/direct/da2ed3e09a2f4833847640e92e7a28ee.png)

可以看到项目包含：

- `pom.xml`：Maven项目配置文件
- `src`：源代码目录
- `README.md`：项目说明文档

随后运行Maven编译命令：

```bash
mvn clean package -Dmaven.test.skip=true
```

参数说明：

- `clean`：清理之前的编译结果
- `package`：打包项目
- `-Dmaven.test.skip=true`：跳过测试（加快编译速度）

编译过程中会看到Maven下载依赖包：

![在这里插入图片描述](https://i-blog.csdnimg.cn/direct/0f9913bf67a544048360b50a58d94dd5.png)

编译成功后会看到：

```bash
[INFO] Replacing main artifact with repackaged archive
[INFO] ------------------------------------------------------------------------
[INFO] BUILD SUCCESS
[INFO] ------------------------------------------------------------------------
[INFO] Total time:  51.656 s
[INFO] Finished at: 2025-10-17T17:11:14+08:00
[INFO] ------------------------------------------------------------------------
```

![在这里插入图片描述](https://i-blog.csdnimg.cn/direct/44cbea84757b48dfa783cbaabb5c50db.png)

#### 4.3.6 查找生成的JAR包

编译完成后，在`target`目录下会生成JAR包：

```bash
cd target
dir *.jar
```

![在这里插入图片描述](https://i-blog.csdnimg.cn/direct/0cf2f534b0e94eb987076a8f212f1647.png)

### 4.4 创建Console工作目录

#### 4.4.1 创建专用目录

在C盘创建Console工作目录：

```bash
C:\rocketmq-console
```

#### 4.4.2 复制JAR包

将编译好的JAR包复制到工作目录`C:\rocketmq-console`：
![在这里插入图片描述](https://i-blog.csdnimg.cn/direct/2bd0c04f37d6490bbfa04e0ad40a0b38.png)

### 4.5 配置Console

#### 4.5.1 创建配置文件

在`C:\rocketmq-console`目录下创建`application.properties`文件：

#### 4.5.2 基础配置

添加以下配置内容：

```properties
# 服务端口
server.port=8080
# RocketMQ Name Server地址
rocketmq.config.namesrvAddr=127.0.0.1:9876
# 数据存储路径
rocketmq.config.dataPath=C:/rocketmq-console/data
# 是否启用登录验证
rocketmq.config.loginRequired=false
# 时区设置
spring.jackson.time-zone=GMT+8
# 日志级别
logging.level.root=INFO
logging.level.org.apache.rocketmq=DEBUG
# 编码设置
server.servlet.encoding.charset=UTF-8
server.servlet.encoding.enabled=true
server.servlet.encoding.force=true
```

![在这里插入图片描述](https://i-blog.csdnimg.cn/direct/d7c5c521bd9845589353750fcfe677da.png)

#### 4.5.3 高级配置（可选）

如果需要更多功能，可以添加：

```properties
# 集群模式配置（多个Name Server）
# rocketmq.config.namesrvAddr=192.168.1.100:9876;192.168.1.101:9876
# 消息轨迹配置
# rocketmq.config.msgTrackTopicName=RMQ_SYS_TRACE_TOPIC
# VIP通道配置
# rocketmq.config.enableVIPChannel=false
# 访问控制配置
# rocketmq.config.accessKey=rocketmq2
# rocketmq.config.secretKey=12345678
# 是否启用Dashboard数据收集
# rocketmq.config.enableDashBoardCollect=true
```

### 4.6 启动Console

打开命令提示符，切换到Console目录：

```bash
cd  C:\rocketmq-console
```

启动Console：

```bash
java -jar rocketmq-dashboard-1.0.0.jar
```

启动成功后会看到：

![在这里插入图片描述](https://i-blog.csdnimg.cn/direct/4b9273e8cb4d4528a9c6a08ce003c0fd.png)

### 4.7 访问Web界面

启动成功后，打开浏览器访问：

```bash
http://localhost:8080
```

成功访问后会看到RocketMQ Dashboard的主界面：

![在这里插入图片描述](https://i-blog.csdnimg.cn/direct/3773987bd9c44955bfd0ba8ef7f464aa.png)

### 4.8 功能验证

#### 4.8.1 检查Name Server连接

在"运维"菜单中可以看到Name Server的连接状态：

![在这里插入图片描述](https://i-blog.csdnimg.cn/direct/8bc5335ef1964f3aa83bd5f03eaf4c94.png)

#### 4.8.2 查看Broker集群

在"集群"菜单中可以看到Broker的详细信息：

![在这里插入图片描述](https://i-blog.csdnimg.cn/direct/26fc2b20fe2f424c81b5e1707483a926.png)

#### 4.8.3 创建测试Topic

点击"主题"菜单后点击"新增/修改"按钮

填写Topic配置：

- Topic名称：`TestTopic`
- 集群名称：`DefaultCluster`
- 读队列数：4
- 写队列数：4

![在这里插入图片描述](https://i-blog.csdnimg.cn/direct/60e0118fdd82461d922820d6c624e17c.png)

点击"提交"完成创建
![在这里插入图片描述](https://i-blog.csdnimg.cn/direct/afe3e36614674feaaf0360a36b18b0c0.png)

## 总结

本教程详细介绍了在Windows环境下完整安装和配置Apache RocketMQ及其可视化管理工具的全过程。从环境准备开始，涵盖了JDK安装配置、RocketMQ二进制包下载解压、环境变量设置，到Name Server和Broker的启动验证。特别是在RocketMQ Console可视化工具的安装部分，采用了源码编译的方式，包括Maven环境搭建、项目编译打包、配置文件创建等关键步骤。通过本教程的学习，可以成功搭建起一个完整的RocketMQ开发环境，并通过Web界面直观地管理和监控消息队列系统，为后续的分布式消息中间件开发和运维工作奠定坚实基础。整个安装过程图文并茂，步骤清晰，适合初学者按步骤操作实践。

\---