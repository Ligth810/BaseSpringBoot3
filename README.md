<div align="center">

# SaTokenModules

**基于 Spring Boot 3 + JDK 21 的多模块企业级后端脚手架**

[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.7-brightgreen)](https://spring.io/projects/spring-boot)
[![JDK](https://img.shields.io/badge/JDK-21-blue)](https://www.oracle.com/java/technologies/downloads/)
[![Sa-Token](https://img.shields.io/badge/Sa--Token-1.44.0-orange)](https://sa-token.cc)
[![MyBatis-Plus](https://img.shields.io/badge/MyBatis--Plus-3.5.5-cyan)](https://baomidou.com)
[![License](https://img.shields.io/badge/License-MIT-green)](./LICENSE)

开箱即用 · 模块化设计 · 高性能 · 分布式就绪

</div>

---

## 目录

- [项目简介](#项目简介)
- [技术栈](#技术栈)
- [模块结构](#模块结构)
  - [模块概览](#模块概览)
  - [依赖关系](#依赖关系)
  - [模块详解](#模块详解)
- [核心特性](#核心特性)
  - [权限认证 Sa-Token](#权限认证-sa-token)
  - [分布式锁](#分布式锁)
  - [接口限流](#接口限流)
  - [幂等性防重](#幂等性防重)
  - [加密算法](#加密算法)
  - [AI 大模型集成](#ai-大模型集成)
  - [消息服务](#消息服务)
  - [对象存储](#对象存储)
  - [消息队列 RocketMQ](#消息队列-rocketmq)
  - [日志记录](#日志记录)
- [配置说明](#配置说明)
- [快速开始](#快速开始)
  - [环境要求](#环境要求)
  - [启动步骤](#启动步骤)
- [接口文档](#接口文档)
- [目录导航](#目录导航)
- [许可证](#许可证)

---

## 项目简介

**SaTokenModules** 是一个基于 Spring Boot 3.5.7 + JDK 21 的多模块企业级后端脚手架，采用前后端分离架构。项目集成了 Sa-Token 权限认证、MyBatis-Plus ORM、DeepSeek AI 大模型、RocketMQ 消息队列、Redisson 分布式锁、接口限流、幂等性防重、布隆过滤器、操作日志记录、阿里云短信/OSS、邮箱服务、多种加解密工具（国密 SM2/SM3/SM4）、Excel 导入导出、IP 地理定位等常用开发组件，所有能力开箱即用，适合作为毕业设计项目或中小型企业级后端服务的基础框架。

---

## 技术栈

| 分类 | 技术 | 版本 |
|:---:|:---:|:---:|
| 基础框架 | Spring Boot | 3.5.7 |
| JDK | Java | 21 |
| 权限认证 | Sa-Token + JWT | 1.44.0 |
| ORM | MyBatis-Plus | 3.5.5 |
| 对象映射 | MapStruct-Plus | 1.5.2 |
| 数据库 | MySQL 8.x | — |
| 分布式缓存 | Redis + Redisson | 3.50.0 |
| 本地缓存 | Caffeine | — |
| 分布式锁 | lock4j + Redisson | 2.2.7 |
| 消息队列 | RocketMQ | 2.3.6 |
| AI 模型 | DeepSeek Spring Boot Starter | 1.4.3 |
| 接口文档 | Knife4j + SpringDoc | 4.4.0 / 2.8.13 |
| 工具类 | Hutool | 5.8.38 |
| 云服务 | 阿里云 OSS / 短信 | 3.17.4 / 2.0.0 |
| 邮件 | Jakarta Mail (Angus) | — |
| 加密 | BCrypt / AES / RSA / MD5 / SM2 / SM3 / SM4 | — |
| Excel | EasyExcel | 3.3.4 |
| 模板引擎 | Velocity / FreeMarker / Thymeleaf | — |
| 验证码 | Kaptcha | 2.3.2 |
| 服务器容器 | Undertow | — |
| IP 定位 | ip2region | 2.7.0 |

---

## 模块结构

### 模块概览

```
SaTokenModules/                      # 父工程（聚合 POM）
├── common/                          # 公共工具模块 — 核心工具类、配置、加密、缓存、日志等
├── system/                          # 系统配置模块 — Sa-Token 路由配置、认证异常处理
├── api/                             # 基础 API 模块 — 事件日志领域对象与服务接口
├── modules/                         # 业务模块聚合
│   ├── user/                        # 用户业务模块 — 用户 CRUD、跨语言调用、布隆过滤器、MQ 消费者
│   ├── log/                         # 日志管理模块 — 系统日志、事件日志记录与查询
│   └── common-utils/                # 通用工具模块 — 验证码/短信/邮件/AI/定位/上传/MQ 等通用接口
├── auth/                            # 启动模块 — 认证登录 + 主启动类 + 全局配置
├── pom.xml                          # 父 POM（统一依赖版本管理）
└── README.md                        # 项目说明文档
```

### 依赖关系

```
auth (启动模块) ──┬─> common-utils ─┬─> api ──> common
                  ├─> user        ─┬─> common
                  │               ├─> system
                  │               └─> api
                  ├─> log         ─┬─> common
                  │               ├─> system
                  │               └─> api
                  └─> system      ──> common
```

- **auth** 模块作为主启动类所在模块，聚合集成所有子模块
- **common** 为最底层模块，提供公共工具能力，无任何业务依赖
- **system**、**api** 均仅依赖 common，作为上层模块的基础
- **user**、**log**、**common-utils** 为业务/功能模块，统一依赖 common + system + api
- **common-utils** 模块聚合了原 api 模块的通用接口能力（验证码、短信、邮件、AI 等）

### 模块详解

#### common — 公共工具模块

> 位置：`common/src/main/java/com/example/common/`

| 子包 | 说明 |
|------|------|
| `bloomFilter/` | 布隆过滤器工具（枚举 + 工具类） |
| `captcha/` | Kaptcha 验证码配置（数学/字符/多种干扰类型） |
| `core/constant/` | 全局常量（`GlobalConstants`、`RegexConstants`） |
| `core/domain/` | 统一响应体 `R<T>` |
| `core/enums/` | 通用枚举（状态码、消息、验证码类型、设备类型、AI 聊天等） |
| `core/exception/` | 异常体系（业务异常、文件异常、用户异常、SSE 异常、服务异常等） |
| `core/factory/` | YAML 属性源工厂 |
| `core/utils/` | 通用工具集合 → 加密工具、IP 定位、JWT、OSS、雪花 ID、反射、正则、日期、JSON、Bean 拷贝、树形构建、字符串、线程本地、无符号数生成等 |
| `deepseek/` | DeepSeek AI 配置 + WebClient 响应式配置 |
| `email/` | 邮件配置、属性、发送工具、业务类型枚举 |
| `excel/` | EasyExcel 增强封装 — 注解合并、字典格式化、监听器、下拉选项、导入导出工具 |
| `file/` | 文件工具、MIME 类型、Servlet 工具 |
| `idempotent/` | 接口幂等性防重复提交（注解 + AOP） |
| `knife4j/` | Knife4j 接口文档分组配置、OpenApi 处理器 |
| `log/` | 操作日志记录（注解 `@Log` + AOP 切面 + 异步日志服务） |
| `mybatisPlus/` | MP 配置、增强 `BaseMapperPlus`、分页参数 `PageParam`、异常处理 |
| `ratelimiter/` | 接口限流（注解 + AOP，支持按用户/IP/默认限流） |
| `redis/` | Redis/Redisson 配置、缓存管理器、工具类 `RedisUtils`/`CacheUtils` |
| `saToken/` | Sa-Token 配置、登录用户 `LoginUserDO`、登录助手 `LoginHelper`、自定义 DAO |
| `security/` | 安全属性配置 |
| `sms/` | 阿里云短信配置、AccessKey 属性、短信发送助手、异常处理 |
| `ssl/` | HTTPS 配置（证书属性、自动配置） |
| `tencentDW/` | 腾讯地图 WebService 配置与枚举 |
| `thread/` | 异步线程池、Undertow 高性能服务器、虚拟线程配置 |
| `web/` | XSS 过滤、重复请求包装、全局异常处理、Web 拦截器 |

#### system — 系统配置模块

> 位置：`system/src/main/java/com/example/system/`

| 子包 | 说明 |
|------|------|
| `config/SaTokenConfig.java` | Sa-Token 路由拦截白名单配置 |
| `exception/SaTokenExceptionHandler.java` | Sa-Token 认证异常统一处理 |

#### api — 基础 API 模块

> 位置：`api/src/main/java/com/example/api/`

| 子包 | 说明 |
|------|------|
| `log/domain/Do/EventLogDo.java` | 事件日志领域对象 |
| `log/dto/EventLogDto.java` | 事件日志数据传输对象 |
| `log/service/EventLogForUtilService.java` | 事件日志工具服务接口（供其他模块调用） |

#### modules/user — 用户业务模块

> 位置：`modules/user/src/main/java/com/example/user/`

| 子包 | 说明 |
|------|------|
| `bloomFilter/` | 布隆过滤器配置（`BloomFilterConfig`） |
| `consumer/` | `JYUserConsumerService` — RocketMQ 消息消费者示例 |
| `controller/` | `UserController`（用户 CRUD）、`CalculateController`（Python FastAPI 跨语言调用） |
| `mapper/` | `UserMapper` + `UserTypeMapper`（MyBatis-Plus 数据访问层） |
| `pojo/Do/` | 领域对象（`UserDo`、`UserTypeDo`） |
| `pojo/dto/` | 数据传输对象（用户查询、注册、更新、FastAPI 参数） |
| `pojo/vo/` | 视图对象（用户详情、FastAPI 响应） |
| `service/` | `UserService`/`PythonService` 接口及实现 |

#### modules/log — 日志管理模块

> 位置：`modules/log/src/main/java/com/example/log/`

| 子包 | 说明 |
|------|------|
| `controller/` | `SystemLogController`（系统日志查询）、`EventLogController`（事件日志查询） |
| `mapper/` | `SystemLogMapper` + `EventLogMapper`（MyBatis-Plus 数据访问层） |
| `pojo/Do/` | `SystemLogDo` 系统日志领域对象 |
| `pojo/dto/systemLog/` | `GetSystemLogPageDto`、`SystemLogDto` 数据传输对象 |
| `pojo/dto/eventLog/` | `GetEventLogPageListDto` 事件日志查询 DTO |
| `pojo/vo/systemLog/` | `SystemLogVo` 系统日志视图对象 |
| `pojo/vo/eventLog/` | `GetEventLogPageListVo`、`MostPopularAreaVO` 事件日志视图对象 |
| `service/` | `SystemLogService`、`EventLogService`、`EventLogForUtilServiceImpl` 接口及实现 |

#### modules/common-utils — 通用工具模块

> 位置：`modules/common-utils/src/main/java/com/example/utilsApi/`

| 子包 | Controller / Service | 功能 |
|------|---------------------|------|
| `AIChat/controller/` | `AIController` | DeepSeek AI 对话接口 |
| `AIChat/service/` | `AIService` / `AIServiceImpl` | AI 对话业务逻辑 |
| `captcha/controller/` | `CaptchaController` | 基础字符验证码 |
| | `MathCaptchaController` | 数学计算验证码 |
| | `LineCaptchaController` | 线段干扰验证码 |
| | `CircleCaptchaController` | 圆圈干扰验证码 |
| | `ShearCaptchaController` | 扭曲干扰验证码 |
| `sms/controller/` | `SmsController` | 阿里云短信验证码发送 |
| `email/controller/` | `EmailController` | 邮箱验证码发送（支持 HTML 模板） |
| `ip/controller/` | `IPController` | IP 地理定位查询 |
| `tencentDWF/controller/` | `TencentDWFController` | 腾讯地图 IP 地理定位 |
| `upload/` | `FileUploadController` | 文件上传（阿里云 OSS） |
| `rocketmq/` | `MessageSendController` / `ConsumerService` / `ProducerService` | RocketMQ 消息发送与消费 |

#### auth — 认证启动模块

> 位置：`auth/src/main/java/com/example/auth/`

- **启动类**：`SaTokenApplication.java`（根包 `com.example`）
- **配置文件**：`application.yml`（主配置）、`application-dev.yml`（开发环境）、`application-prod.yml`（生产环境）
- **Controller**：
  - `PasswordLoginController` — 账号密码登录/登出
  - `SmsLoginController` — 短信验证码登录
- **DTO**：`PasswordLoginDto`、`PhoneLoginDto`
- **Service**：`PasswordLoginService`、`SmsLoginService` 接口及实现
- **Utils**：`PasswordLoginUtil`、`PhoneLoginUtil` 登录业务工具
- **静态资源**：`ip2region.xdb`（IP 定位离线库）、`springboothttps.p12`（HTTPS 证书）

---

## 核心特性

### 权限认证 Sa-Token

脚手架已预置 Sa-Token + JWT + Redis 完整方案：

```yaml
sa-token:
  token-name: satoken
  timeout: 2592000              # 30 天有效期
  active-timeout: -1             # 永不冻结
  is-concurrent: true            # 允许同账号多地登录
  is-share: false                # 每次登录生成新 token
  token-style: uuid
  jwt-secret-key: your-secret    # JWT 签名密钥
```

- **登录用户模型**：`LoginUserDO` 封装用户 ID、权限等信息
- **Redis 存储**：Token 存储于 Redis + Redisson，支持分布式会话
- **权限控制**：通过 `system/config/SaTokenConfig.java` 配置路由拦截白名单
- **登录助手**：`LoginHelper` 封装登录/登出/获取当前用户操作
- **自定义 DAO**：`PlusSaTokenDao` 自定义 Token 持久化

### 分布式锁

基于 lock4j + Redisson 实现声明式分布式锁：

```yaml
lock4j:
  acquire-timeout: 3000    # 获取锁超时时间
  expire: 30000             # 锁过期时间
```

```java
@Lock4j(key = "lock:key", acquireTimeout = 3000, expire = 30000)
public R<?> doSomething() {
    // 业务逻辑
}
```

### 接口限流

基于注解 + AOP 的接口限流，支持三种维度：

```java
@RateLimiter(count = 10, time = 60, limitType = LimitType.IP)
@GetMapping("/test")
public R<?> test() { ... }
```

| 限流类型 | 说明 |
|---------|------|
| `LimitType.IP` | 按 IP 地址限流 |
| `LimitType.USER` | 按用户限流 |
| `LimitType.DEFAULT` | 默认全局限流 |

### 幂等性防重

防止接口重复提交（如表单连点、网络重试）：

```java
@RepeatSubmit(interval = 5000)
@PostMapping("/save")
public R<?> save() { ... }
```

### 加密算法

内置多种加解密工具，覆盖主流安全场景：

| 算法 | 工具类 | 用途 |
|------|--------|------|
| AES | `AESUtils` / `AESEncrypt` | 对称加密，支持配置密钥/IV（CBC 模式） |
| MD5 | `Md5Util` | 不可逆散列摘要 |
| RSA | `RsaUtil` / `RsaUtils` | 非对称加密、签名验签、密钥对生成 |
| SM2 | `SM2Util` | 国密非对称加密（BouncyCastle） |
| SM3 | `Sm3Util` | 国密哈希摘要 |
| SM4 | `Sm4Utils` | 国密对称加密（BouncyCastle） |
| BCrypt | `PwdUtils` | 密码哈希存储（自适应加盐） |

### AI 大模型集成

集成 DeepSeek AI 对话能力，支持双 API 模式切换：

```yaml
# 魔塔社区 API（默认）
deepseek:
  api-key: your-key
  base-url: https://api-inference.modelscope.cn/v1
  model: deepseek-ai/DeepSeek-V4-Pro

# DeepSeek 官方 API
# deepseek:
#   api-key: your-key
#   base-url: https://api.deepseek.com/v1
#   model: deepseek-v4-flash
```

- 支持 WebClient 响应式调用
- 支持流式对话接口
- 提供 `AIChatEnum` 枚举管理 AI 相关常量

### 消息服务

#### 短信（阿里云）
```yaml
aliyun:
  accessKeyId: your-key
  accessKeySecret: your-secret
```

#### 邮件（SMTP / SSL）
```yaml
spring.mail:
  host: smtp.qq.com
  port: 465
  ssl-enable: true
```
- 支持 HTML 模板邮件（FreeMarker 渲染）
- 支持多种业务类型（注册验证码、找回密码等）

### 对象存储

通过 `AliOssUtil` 实现阿里云 OSS 文件上传/删除：

```java
@Autowired
private AliOssUtil aliOssUtil;

String url = aliOssUtil.upload(file);
```

### 消息队列 RocketMQ

集成 RocketMQ 实现异步消息处理：

```yaml
rocketmq:
  name-server: 127.0.0.1:9876
  producer:
    group: producer_group
    send-message-timeout: 3000
  consumer:
    message-model: CLUSTERING
```

- 生产者：`ProducerService` 发送消息
- 消费者：`ConsumerService` / `JYUserConsumerService` 消费消息
- 示例 Controller：`MessageSendController`

### 日志记录

基于 `@Log` 注解 + AOP 切面 + 异步日志服务的操作日志方案：

```java
@Log(title = "新增用户", businessType = BusinessType.INSERT)
@PostMapping("/add")
public R<?> addUser() { ... }
```

- `@Log` 注解：支持操作标题、业务类型、操作类型等元数据
- `LogAspect` 切面：自动拦截标注注解的方法，记录操作日志
- `AsyncLogService`：异步写入日志，不阻塞业务主流程
- 系统日志管理：`modules/log` 模块提供系统日志与事件日志的分页查询接口

---

## 配置说明

核心配置文件位于 `auth/src/main/resources/`：

| 文件 | 说明 |
|------|------|
| `application.yml` | 主配置（Sa-Token、Redis、Redisson、MyBatis-Plus、日志、验证码等） |
| `application-dev.yml` | 开发环境配置（数据库、Redis、邮件、AI、OSS 等密钥） |
| `application-prod.yml` | 生产环境配置 |
| `ip2region.xdb` | IP 定位离线数据库 |
| `springboothttps.p12` | HTTPS 证书 |

### 主配置项一览

| 配置项 | 说明 |
|--------|------|
| `server.port` | 服务端口（默认 8084） |
| `server.undertow.*` | Undertow 容器参数 |
| `server.ssl.*` | HTTPS 证书配置（默认关闭） |
| `spring.threads.virtual` | 虚拟线程开关（默认开启） |
| `spring.datasource.*` | MySQL HikariCP 连接池 |
| `spring.data.redis.*` | Redis Lettuce 连接池 |
| `spring.servlet.multipart.*` | 文件上传大小限制 |
| `spring.mail.*` | 邮件服务 SMTP |
| `springdoc.*` / `knife4j.*` | 接口文档 |
| `redisson.*` | Redisson 单节点配置 |
| `rocketmq.*` | RocketMQ 生产者/消费者配置 |
| `lock4j.*` | 分布式锁参数 |
| `sa-token.*` | Sa-Token 权限认证 |
| `security.excludes` | Sa-Token 排除路径 |
| `aes.encryption.*` | AES 密钥/IV 配置 |
| `aliyun.*` | 阿里云 AccessKey |
| `deepseek.*` | AI 模型配置 |
| `tencendw.*` | 腾讯地图 Key |
| `captcha.*` | 验证码类型/长度配置 |
| `mybatis-plus.*` | ORM 与 SQL 日志 |
| `thread-pool.*` | 异步线程池（虚拟线程开启时关闭） |
| `logging.*` | 日志输出路径与级别 |

---

## 快速开始

### 环境要求

| 软件 | 版本要求 |
|------|---------|
| JDK | 21+ |
| Maven | 3.6+ |
| MySQL | 8.0+ |
| Redis | 6.0+ |
| RocketMQ（可选） | 5.x |

### 启动步骤

**1. 克隆项目**
```bash
git clone <repository-url>
cd SaTokenModules
```

**2. 修改配置**

编辑 `auth/src/main/resources/application-dev.yml`，修改以下配置：
- MySQL 数据库连接地址 / 用户名 / 密码
- Redis 地址 / 密码
- 阿里云 AccessKey（短信/OSS）
- 邮箱授权码
- DeepSeek API Key
- 腾讯地图 Key
- RocketMQ NameServer 地址（如不使用可忽略）

**3. 初始化数据库**

创建数据库并导入表结构（数据库名默认 `bishe`）：
```sql
CREATE DATABASE bishe DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
```

**4. 编译项目**
```bash
mvn clean install -DskipTests
```

**5. 启动应用**
```bash
# 方式一：Maven 命令
cd auth
mvn spring-boot:run

# 方式二：IDE 中直接运行主类
# 运行 SaTokenApplication.java
```

**6. 验证启动**

访问接口文档：`http://localhost:8084/doc.html`

---

## 接口文档

集成 Knife4j + SpringDoc OpenAPI 3，按模块分组展示接口：

| 地址 | 说明 |
|------|------|
| `http://localhost:8084/doc.html` | Knife4j 增强文档（中文，推荐） |
| `http://localhost:8084/swagger-ui.html` | 原生 Swagger UI |
| `http://localhost:8084/v3/api-docs` | OpenAPI JSON 规范 |

文档分组：
- **common-utils** — 通用接口（验证码、短信、邮件、AI、定位、上传、MQ）
- **Auth** — 认证接口（密码登录、短信登录）
- **user** — 业务接口（用户管理、跨语言调用）
- **log** — 日志接口（系统日志、事件日志查询）

---

## 目录导航

| 想找什么 | 文件位置 |
|---------|---------|
| 统一返回体 | `common/core/domain/R.java` |
| 全局异常处理 | `common/web/handler/GlobalExceptionHandler.java` |
| Sa-Token 路由白名单 | `system/config/SaTokenConfig.java` |
| 登录入口（密码） | `auth/controller/PasswordLoginController.java` |
| 登录入口（短信） | `auth/controller/SmsLoginController.java` |
| Sa-Token 核心配置 | `common/saToken/config/SaTokenConfiguration.java` |
| 登录助手 | `common/saToken/utils/LoginHelper.java` |
| 用户 CRUD | `modules/user/controller/UserController.java` |
| AI 对话接口 | `modules/common-utils/AIChat/controller/AIController.java` |
| 验证码接口 | `modules/common-utils/captcha/controller/` |
| 短信接口 | `modules/common-utils/sms/controller/SmsController.java` |
| 邮件接口 | `modules/common-utils/email/controller/EmailController.java` |
| IP 定位接口 | `modules/common-utils/ip/controller/IPController.java` |
| 文件上传接口 | `modules/common-utils/upload/FileUploadController.java` |
| RocketMQ 示例 | `modules/common-utils/rocketmq/MessageSendController.java` |
| 系统日志接口 | `modules/log/controller/SystemLogController.java` |
| 事件日志接口 | `modules/log/controller/EventLogController.java` |
| 操作日志注解 | `common/log/annotation/Log.java` |
| 分布式锁 | `@Lock4j` 注解 + `common/redis/` |
| 接口限流 | `common/ratelimiter/annotation/RateLimiter.java` |
| 幂等性防重 | `common/idempotent/annotation/RepeatSubmit.java` |
| 加密工具汇总 | `common/core/utils/encrypt/EncryptUtils.java` |
| Redis 工具 | `common/redis/utils/RedisUtils.java` |
| IP 定位工具 | `common/core/utils/ip/AddressUtils.java` |
| 布隆过滤器 | `common/bloomFilter/BloomFilterUtil.java` |
| Excel 工具 | `common/excel/utils/ExcelUtil.java` |
| XSS 过滤 | `common/web/filter/XssFilter.java` |
| 主启动类 | `auth/SaTokenApplication.java` |
| 主配置文件 | `auth/src/main/resources/application.yml` |

---

## 许可证

本项目基于 [MIT License](./LICENSE) 开源。