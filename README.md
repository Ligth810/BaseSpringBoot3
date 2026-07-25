# SaTokenModules 项目脚手架介绍

## 📖 项目概述

**SaTokenModules** 是一个基于 **Spring Boot 3.5.7 + JDK 21** 的多模块企业级后端脚手架，采用前后端分离架构，集成了 Sa-Token 权限认证、MyBatis-Plus ORM、DeepSeek AI 大模型、Redisson 分布式锁、接口限流、幂等性防重、阿里云短信/OSS、邮箱服务、多种加解密工具、IP 地理定位等常用开发组件，开箱即用，适合快速搭建企业级后端服务或作为毕业设计基础框架。

## 🏗️ 技术栈

| 分类 | 技术 | 版本 |
|------|------|------|
| 基础框架 | Spring Boot | 3.5.7 |
| JDK | Java | 21（编译目标 22） |
| 权限认证 | Sa-Token + JWT | 1.44.0 |
| ORM | MyBatis-Plus | 3.5.5 |
| 分布式缓存 | Redis + Redisson | 3.50.0 |
| 本地缓存 | Caffeine | — |
| 分布式锁 | lock4j + Redisson | 2.2.7 |
| JWT | java-jwt | 4.4.0 |
| 数据库 | MySQL 8.x | — |
| 接口文档 | Knife4j + SpringDoc | 4.4.0 / 2.8.13 |
| 工具类 | Hutool | 5.8.38 |
| AI 模型 | DeepSeek Spring Boot Starter | 1.4.3 |
| 云服务 | 阿里云 OSS / 短信 | 3.17.4 / 2.0.0 |
| 邮件 | Jakarta Mail (Angus) | — |
| 加密 | BCrypt / AES / RSA / MD5 / SM2 / SM3 / SM4 | — |
| Excel | EasyExcel | 3.3.4 |
| 模板引擎 | Velocity / FreeMarker / Thymeleaf | — |
| 验证码 | Kaptcha | 2.3.2 |
| 服务器容器 | Undertow | — |
| IP 定位 | ip2region | 2.7.0 |

## 📁 模块结构

```
SaTokenModules/                         # 父工程（聚合 POM）
├── common/                             # 公共工具模块（核心工具类/配置）
├── system/                             # 系统配置模块（全局异常/权限路由）
├── api/                                # 基础 API 模块（验证码/短信/邮件/AI/定位等通用接口）
├── modules/                            # 业务模块聚合
│   └── user/                           # 用户业务模块
├── auth/                               # 启动模块（认证登录 + 主启动类）
└── pom.xml                             # 父 POM（统一依赖管理）
```

### 模块依赖关系

```
auth (启动模块) ──┬─> api ──> common
                  ├─> user ─┬─> common
                  │         └─> system
                  └─> system ──> common
```

- **auth** 模块作为主启动类所在模块，集成所有子模块
- 所有业务模块统一依赖 **common** 获取公共工具能力

## 📦 模块详解

### 1. common — 公共工具模块

**位置**: `common/src/main/java/com/example/common/`

| 子包 | 说明 |
|------|------|
| `captcha/` | Kaptcha 验证码配置（支持数学计算/多种干扰类型） |
| `constant/` | 全局常量定义 `GlobalConstants` |
| `deepseek/` | DeepSeek AI 配置 + WebClient 响应式配置 |
| `domain/` | 统一响应体 `R`、业务异常 `ServiceException` |
| `email/` | 邮件配置、属性类、邮件发送工具、业务类型枚举 |
| `encrypt/` | 加解密工具：AES / MD5 / RSA / SM2 / SM3 / SM4 / BCrypt |
| `enums/` | 通用枚举：状态码、消息、验证码类型、设备类型等 |
| `file/` | 文件工具、MIME 类型、Servlet 工具 |
| `idempotent/` | 接口幂等性防重复提交（注解 + AOP） |
| `jwt/` | JWT 工具类（与 Sa-Token 配合使用） |
| `knife4j/` | Knife4j 接口文档分组配置 |
| `mybatisPlus/` | MP 配置、增强 `BaseMapperPlus`、分页参数 `PageParam` |
| `ratelimiter/` | 接口限流（注解 + AOP，支持按用户/IP限流） |
| `redis/` | Redis/Redisson 配置、缓存管理器、工具类 `RedisUtils`/`CacheUtils` |
| `saToken/` | Sa-Token 配置、登录用户 `LoginUserDO`、登录助手 `LoginHelper` |
| `sms/` | 阿里云短信配置、AccessKey 属性、短信发送助手 |
| `tencentDW/` | 腾讯地图 WebService 配置与枚举 |
| `thread/` | 异步线程池、Undertow 高性能服务器配置 |
| `upload/` | 阿里云 OSS 文件上传工具 |
| `utils/` | 通用工具：Bean 拷贝、JSON、Spring 上下文、SQL、字符串、线程本地、UUID、反射、正则、日期、IP 定位、树形构建等 |

### 2. system — 系统配置模块

**位置**: `system/src/main/java/com/example/system/`

| 子包 | 说明 |
|------|------|
| `config/SaTokenConfig.java` | Sa-Token 路由拦截白名单配置 |
| `exception/SaTokenExceptionHandler.java` | Sa-Token 认证异常统一处理 |
| `exception/ServiceExceptionHandler.java` | 业务异常/参数校验异常全局处理 |

### 3. api — 基础接口模块

**位置**: `api/src/main/java/com/example/api/`

| 子包 | Controller | 功能 |
|------|-----------|------|
| `AIChat/` | `ChatController` | DeepSeek AI 对话接口（含流式支持） |
| `captcha/` | `CaptchaController` | 基础验证码生成 |
| | `MathCaptchaController` | 数学计算验证码 |
| | `LineCaptchaController` | 线段干扰验证码 |
| | `CircleCaptchaController` | 圆圈干扰验证码 |
| | `ShearCaptchaController` | 扭曲干扰验证码 |
| `sms/` | `SmsController` | 阿里云短信验证码发送 |
| `email/` | `EmailController` | 邮箱验证码发送（支持 HTML 模板） |
| `tencentDWF/` | `TencentDWFController` | 腾讯地图 IP 地理定位 |
| `upload/` | `FileUploadController` | 文件上传（阿里云 OSS） |

### 4. auth — 认证启动模块

**位置**: `auth/src/main/java/com/example/auth/`

- **启动类**: `SaTokenApplication.java`（根包 `com.example`）
- **配置文件**: `application.yml`（所有模块共享配置）
- **Controller**:
    - `PasswordLoginController` — 账号密码登录/登出
    - `SmsLoginController` — 短信验证码登录
- **Dto**: `PasswordLoginDto`, `PhoneLoginDto`
- **Service**: 密码登录服务、短信登录服务
- **Utils**: `PasswordLoginUtil`, `PhoneLoginUtil` 登录业务工具
- **静态资源**: `ip2region.xdb` IP 定位离线数据库

### 5. modules/user — 用户业务模块

**位置**: `modules/user/src/main/java/com/example/user/`

| 组件 | 说明 |
|------|------|
| `UserController` | 用户 CRUD 接口（分页查询/新增/修改/删除） |
| `CalculateController` | 调用 Python FastAPI 服务示例（跨语言调用） |
| `UserMapper` + `UserMapper.xml` | 用户数据访问层 |
| `pojo/Do/UserDo` | 用户领域对象（实体） |
| `pojo/dto/` | 数据传输对象（用户查询参数、FastAPI 参数） |
| `pojo/vo/` | 视图对象（FastAPI 响应） |
| `UserService` + `UserServiceImpl` | 用户业务逻辑 |
| `PythonService` + `PythonServiceImpl` | Python FastAPI 调用服务 |

## 🔐 权限认证（Sa-Token）

脚手架已预置 Sa-Token + JWT + Redis 方案：

```yaml
sa-token:
  token-name: satoken
  timeout: 2592000        # 30 天有效期
  active-timeout: -1      # 永不冻结
  is-concurrent: true     # 允许同账号多地登录
  is-share: false         # 每次登录生成新 token
  token-style: uuid
  jwt-secret-key-enabled: true   # 启用 JWT 签名
```

- **登录用户模型**: `LoginUserDO` 封装用户 ID、权限等信息
- **Redis 存储**: Token 存储于 Redis + Redisson，支持分布式会话
- **权限控制**: 通过 `system/config/SaTokenConfig.java` 配置路由拦截白名单
- **登录助手**: `LoginHelper` 封装登录/登出/获取当前用户操作

## 🗄️ 数据库与 ORM

- **MyBatis-Plus** 作为 ORM 框架
- **HikariCP** 高性能连接池
- **逻辑删除** 字段 `deleted`（0=未删除，1=已删除）
- **主键自增** 策略 `id-type: auto`
- **下划线转驼峰** 自动映射
- 提供增强版 `BaseMapperPlus<T>` 统一通用 Mapper
- 提供 `PageParam` 分页参数基类
- SQL 日志输出（开发调试）

## 🔒 加密算法

内置多种加解密工具，覆盖主流安全场景：

| 算法 | 工具类 | 用途 |
|------|--------|------|
| **AES** | `AESUtils` / `AESEncrypt` | 对称加密，支持配置密钥/IV（CBC 模式） |
| **MD5** | `Md5Util` | 不可逆散列摘要 |
| **RSA** | `RsaUtil` / `RsaUtils` | 非对称加密、签名验签、密钥对生成 |
| **SM2** | `SM2Util` | 国密非对称加密（BouncyCastle） |
| **SM3** | `Sm3Util` | 国密哈希摘要 |
| **SM4** | `Sm4Utils` | 国密对称加密（BouncyCastle） |
| **BCrypt** | `PwdUtils` | 密码哈希存储（自适应加盐） |

## 🔄 分布式与高可用

### 分布式锁（lock4j + Redisson）

```yaml
lock4j:
  acquire-timeout: 3000   # 获取锁超时时间
  expire: 30000           # 锁过期时间
```

### 接口限流

```java
@RateLimiter(count = 10, time = 60, limitType = LimitType.IP)
@GetMapping("/test")
public R<?> test() { ... }
```

- 支持按 **IP** / **用户** / **默认** 三种限流维度
- 基于注解 + AOP，零侵入使用

### 幂等性防重

```java
@RepeatSubmit(interval = 5000)
@PostMapping("/save")
public R<?> save() { ... }
```

- 防止同一请求重复提交
- 可配置时间间隔（毫秒）

## ✉️ 三方服务

### 短信（阿里云）
```yaml
aliyun:
  accessKeyId: your-key
  accessKeySecret: your-secret
```

### 邮件（QQ 邮箱 SMTP / SSL）
```yaml
spring.mail:
  host: smtp.qq.com
  port: 465
  ssl-enable: true
```
- 支持 HTML 模板邮件（FreeMarker 渲染）

### 对象存储（阿里云 OSS）
通过 `AliOssUtil` 实现文件上传/删除

### DeepSeek AI 对话
```yaml
deepseek:
  api-key: your-key
  base-url: https://api-inference.modelscope.cn/v1
  model: deepseek-ai/DeepSeek-V4-Pro
```
- 支持官方 API 与魔塔社区 API 双模式切换

### 腾讯地图 IP 定位
```yaml
tencendw:
  key: your-key
  url: https://apis.map.qq.com/ws/location/v1/ip
```

## 📄 接口文档

- **Knife4j + SpringDoc OpenAPI 3**
- Knife4j 访问地址: `http://localhost:8084/doc.html`
- 按模块分组: `api` / `Auth` / `user`
- Swagger UI: `http://localhost:8084/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8084/v3/api-docs`

## 🖥️ 服务器与性能

- **Undertow** 高性能 Web 容器（替代 Tomcat）
- **虚拟线程** 支持（JDK 21+，`spring.threads.virtual.enabled: true`）
- **Netty** 连接超时/空闲配置
- **优雅停机** `shutdown: graceful`
- **异步线程池** 可配置（默认使用虚拟线程时关闭）

## 📝 配置文件说明

**核心配置文件**: `auth/src/main/resources/application.yml`

| 配置项 | 说明 |
|--------|------|
| `server.port: 8084` | 服务端口 |
| `server.undertow.*` | Undertow 容器参数 |
| `spring.threads.virtual` | 虚拟线程开关 |
| `spring.datasource.*` | MySQL HikariCP 连接池 |
| `spring.data.redis.*` | Redis Lettuce 连接池 |
| `spring.servlet.multipart.*` | 文件上传大小限制 |
| `spring.mail.*` | 邮件服务 SMTP |
| `springdoc.*` / `knife4j.*` | 接口文档 |
| `redisson.*` | Redisson 单节点配置 |
| `lock4j.*` | 分布式锁参数 |
| `sa-token.*` | Sa-Token 权限认证 |
| `aes.encryption.*` | AES 密钥/IV 配置 |
| `aliyun.*` | 阿里云 AccessKey |
| `deepseek.*` | AI 模型配置 |
| `captcha.*` | 验证码类型/长度配置 |
| `tencendw.*` | 腾讯地图 Key |
| `mybatis-plus.*` | ORM 与 SQL 日志 |
| `thread-pool.*` | 异步线程池（虚拟线程关闭时使用） |
| `logging.*` | 日志输出路径与级别 |

## 🚀 快速开始

### 环境要求
- **JDK 21+**（推荐使用 JDK 22）
- **Maven 3.6+**
- **MySQL 8.0+**
- **Redis 6.0+**

### 启动步骤
1. **修改配置** — 编辑 `auth/src/main/resources/application.yml`：
   - 数据库 URL / 用户名 / 密码
   - Redis 地址 / 密码
   - 阿里云 AccessKey（短信/OSS）
   - 邮箱授权码
   - DeepSeek API Key
   - 腾讯地图 Key

2. **初始化数据库** — 创建数据库 `bishe`（或修改配置中的数据库名），导入用户表结构。

3. **编译项目**
   ```bash
   mvn clean install
   ```

4. **启动应用**
   ```bash
   cd auth
   mvn spring-boot:run
   ```
   或在 IDE 中直接运行 `SaTokenApplication.java` 主类。

5. **访问接口文档** — 浏览器打开 `http://localhost:8084/doc.html`

## 🎯 脚手架特色总结

| 能力 | 说明 |
|------|------|
| 🔐 **开箱即用的权限认证** | Sa-Token + JWT + Redis，零编码实现登录态管理 |
| 📦 **多模块解耦设计** | common/api/system/auth/modules 分层清晰，职责明确 |
| 🤖 **AI 大模型集成** | 内置 DeepSeek 对话能力（支持双 API 切换） |
| ✉️ **丰富的消息渠道** | 短信 / 邮箱 / 5 种验证码 一站式支持 |
| 🔒 **多套加密方案** | AES/RSA/SM2/SM3/SM4/MD5/BCrypt 覆盖主流场景 |
| ☁️ **云服务对接** | 阿里云 OSS 文件存储 + 短信服务 + 腾讯地图 |
| 🔄 **分布式能力** | Redisson 分布式锁 + lock4j 注解 + 多级缓存 |
| ⚡ **高可用保障** | 接口限流 + 幂等性防重 + 高性能 Undertow 容器 |
| 🧵 **虚拟线程支持** | JDK 21 虚拟线程开箱即用，大幅提升吞吐量 |
| 🌐 **IP 地理定位** | ip2region 离线库 + 腾讯地图在线双重支持 |
| 📄 **完善的文档工具** | Knife4j 分组展示各模块接口 |
| ⚙️ **响应式能力** | 集成 WebFlux + WebClient，支持异步调用 |
| 📊 **Excel 支持** | EasyExcel 实现导入导出 |
| 🐍 **跨语言调用示例** | 内置 Python FastAPI 调用示例 |

## 📌 目录导航速查

| 想找什么 | 文件位置 |
|---------|---------|
| 统一返回体 | `common/domain/R.java` |
| 全局异常处理 | `system/exception/ServiceExceptionHandler.java` |
| Sa-Token 路由白名单 | `system/config/SaTokenConfig.java` |
| 登录入口（密码） | `auth/controller/PasswordLoginController.java` |
| 登录入口（短信） | `auth/controller/SmsLoginController.java` |
| Sa-Token 核心配置 | `common/saToken/config/SaTokenConfiguration.java` |
| 登录助手 | `common/saToken/utils/LoginHelper.java` |
| 用户 CRUD | `modules/user/controller/UserController.java` |
| DeepSeek AI 聊天 | `api/AIChat/controller/ChatController.java` |
| 分布式锁 | `@Lock4j` 注解 + `common/redis/` |
| 接口限流 | `common/ratelimiter/annotation/RateLimiter.java` |
| 幂等性防重 | `common/idempotent/annotation/RepeatSubmit.java` |
| 加密工具汇总 | `common/encrypt/EncryptUtils.java` |
| Redis 工具 | `common/redis/utils/RedisUtils.java` |
| IP 定位 | `common/utils/ip/AddressUtils.java` |
| 主启动类 | `auth/SaTokenApplication.java` |
| 主配置文件 | `auth/src/main/resources/application.yml` |

> **说明**: 这是一个面向后端开发的模块化脚手架，适合作为毕业设计项目或中小型项目的基础框架。您可以根据实际业务需求，在 `modules/` 下继续添加新的业务模块（如 `order`、`product` 等），复用 `common` 中的公共能力即可快速开发。