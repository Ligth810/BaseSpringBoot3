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
  - [common 子模块详解](#common-子模块详解)
  - [业务模块详解](#业务模块详解)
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

**SaTokenModules** 是一个基于 Spring Boot 3.5.7 + JDK 21 的多模块企业级后端脚手架，采用前后端分离架构。项目以**精细化模块拆分**为设计理念，将公共能力拆分为 20+ 独立子模块（每个子模块职责单一、可独立复用），业务模块按需依赖。集成了 Sa-Token 权限认证、MyBatis-Plus ORM、DeepSeek AI 大模型、RocketMQ 消息队列、Redisson 分布式锁、接口限流、幂等性防重、布隆过滤器、操作日志记录、阿里云短信/OSS、邮箱服务、多种加解密工具（国密 SM2/SM3/SM4）、Excel 导入导出、IP 地理定位等常用开发组件，所有能力开箱即用，适合作为毕业设计项目或中小型企业级后端服务的基础框架。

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
SaTokenModules/                          # 父工程（聚合 POM + 统一依赖版本管理）
├── common/                              # 公共能力聚合模块（含 20 个子模块）
│   ├── common-bom/                      #   BOM 依赖版本管理
│   ├── common-core/                     #   核心工具类（常量、枚举、异常、加密、JWT、OSS、IP定位、布隆过滤器）
│   ├── common-captcha/                  #   Kaptcha 验证码配置
│   ├── common-deepseek/                 #   DeepSeek AI 配置 + WebClient
│   ├── common-mail/                     #   邮件服务（SMTP / SSL）
│   ├── common-excel/                    #   EasyExcel 增强封装
│   ├── common-file/                     #   文件工具 / MIME 类型
│   ├── common-idempotent/               #   幂等性防重（注解 + AOP）
│   ├── common-knife4j/                  #   Knife4j / SpringDoc 接口文档配置
│   ├── common-log/                     #   操作日志记录（注解 + AOP + 异步服务）
│   ├── common-mybatisPlus/              #   MyBatis-Plus 配置与增强
│   ├── common-redis/                    #   Redis / Redisson 配置与工具
│   ├── common-ratelimiter/               #   接口限流（注解 + AOP）
│   ├── common-satoken/                  #   Sa-Token 配置、登录助手
│   ├── common-security/                 #   安全属性配置
│   ├── common-sms/                      #   阿里云短信
│   ├── common-ssl/                      #   HTTPS 证书配置
│   ├── common-tencent/                  #   腾讯地图 WebService
│   ├── common-thread/                   #   线程池、虚拟线程、Undertow 服务器
│   └── common-web/                      #   XSS 过滤、全局异常处理、Web 拦截器
├── system/                              # 系统配置模块 — Sa-Token 路由白名单、认证异常处理
├── api/                                 # 基础 API 模块 — 事件日志领域对象与服务接口
├── modules/                             # 业务模块聚合
│   ├── user/                            #   用户业务模块 — 用户 CRUD、跨语言调用、布隆过滤器、MQ 消费者
│   ├── log-api/                         #   日志管理模块 — 系统日志、事件日志记录与查询
│   └── utils-api/                       #   通用工具 API 模块 — 验证码/短信/邮件/AI/定位/上传/MQ 等
├── auth/                                # 启动模块 — 认证登录 + 主启动类 + 全局配置
├── pom.xml                              # 父 POM（统一依赖版本管理）
└── README.md                            # 项目说明文档
```

### 依赖关系

```
auth (启动模块) ──┬─> common-bom ──> 所有 common-* 子模块
                  ├─> utils-api ──┬─> common-bom
                  │               ├─> system
                  │               └─> api
                  ├─> user      ──┬─> common-bom
                  │               ├─> system
                  │               └─> api
                  ├─> log-api   ──┬─> common-bom
                  │               ├─> system
                  │               └─> api
                  └─> system    ──> api

common (聚合) ──> api
modules (聚合) ──> common-bom + system
```

- **auth** 模块作为主启动类所在模块，聚合集成所有子模块
- **common-bom** 作为 BOM 模块，统一管理 common 下所有子模块的依赖版本，业务模块只需引入 common-bom 即可获得全部 common 能力
- **api** 为最底层业务 API 模块，提供事件日志领域对象和服务接口，无业务依赖
- **system** 仅依赖 api，提供 Sa-Token 路由配置和认证异常处理
- **user**、**log-api**、**utils-api** 为业务模块，统一依赖 common-bom + system + api

### common 子模块详解

#### common-bom — BOM 依赖管理

> 位置：`common/common-bom/`

统一管理所有 common-* 子模块的依赖版本，业务模块只需引入此 BOM 即可获得全部公共能力，无需逐个声明子模块依赖。

#### common-core — 核心工具模块

> 位置：`common/common-core/src/main/java/com/example/common/core/`

| 包路径 | 说明 |
|--------|------|
| `constant/` | 全局常量（`Constants`、`GlobalConstants`、`RegexConstants`） |
| `domain/` | 统一响应体 `R<T>` |
| `enums/` | 通用枚举（状态码、消息、验证码类型、设备类型、AI 聊天等） |
| `exception/base/` | 异常体系基类 `BaseException` |
| `exception/file/` | 文件相关异常（`FileException`、文件名/大小超限） |
| `exception/user/` | 用户相关异常（`UserException`、`CaptchaException`、`CaptchaExpireException`） |
| `exception/` | 通用异常（`ServiceException`、`SseException`、`UtilException`） |
| `factory/` | YAML 属性源工厂 |
| `utils/` | 通用工具集合（Bean 拷贝、日期、JSON、Stream、反射、正则、树形构建、字符串、线程本地、雪花 ID、无符号数生成、Spring 上下文等） |
| `utils/bloomFilter/` | 布隆过滤器工具（`BloomFilterUtil` + 枚举） |
| `utils/encrypt/` | 加密工具（详见 [加密算法](#加密算法)） |
| `utils/ip/` | IP 地理定位工具（`AddressUtils`、`RegionUtils`） |
| `utils/jwt/` | JWT 工具（`JwtUtil`） |
| `utils/oss/` | 阿里云 OSS 工具（`AliOssUtil`） |

#### common-redis — Redis / Redisson

> 位置：`common/common-redis/src/main/java/com/example/common/redis/`

| 子包 | 说明 |
|------|------|
| `config/` | Redis 基础配置、Redisson 配置、缓存配置 |
| `config/properties/` | Redisson 自定义属性 |
| `handler/` | Key 前缀处理器、Redis 异常处理器 |
| `manager/` | Spring Cache 管理器增强 |
| `utils/` | Redis 操作工具 `RedisUtils`、缓存工具 `CacheUtils` |

#### common-satoken — Sa-Token 权限认证

> 位置：`common/common-satoken/src/main/java/com/example/common/satoken/`

| 子包 | 说明 |
|------|------|
| `config/` | Sa-Token 基础配置 `SaTokenConfiguration` |
| `core/dao/` | 自定义 Token DAO `PlusSaTokenDao` |
| `domain/` | 登录用户模型 `LoginUserDO` |
| `utils/` | 登录助手 `LoginHelper`（封装登录/登出/获取当前用户操作） |

#### common-log — 操作日志

> 位置：`common/common-log/src/main/java/com/example/common/log/`

| 子包 | 说明 |
|------|------|
| `annotation/` | `@Log` 操作日志注解 |
| `aspect/` | `LogAspect` AOP 切面（自动拦截标注注解的方法） |
| `domain/` | 系统日志领域对象 `SystemLog` |
| `enums/` | 日志类型、业务类型、操作类型、业务状态、日志频率枚举 |
| `service/` | 异步日志服务 `AsyncLogService` |
| `util/` | 日志工具 `LogUtil` |

#### common-mybatisPlus — MyBatis-Plus 增强

> 位置：`common/common-mybatisPlus/src/main/java/com/example/common/mybatisPlus/`

| 子包 | 说明 |
|------|------|
| `config/` | MP 基础配置 `MyBatisPlusConfig` |
| `handler/` | MyBatis 异常处理器 |
| `mapper/` | 增强 `BaseMapperPlus`（扩展 MP 自带 Mapper） |
| `page/` | 分页参数 `PageParam` |

#### common-web — Web 通用

> 位置：`common/common-web/src/main/java/com/example/common/web/`

| 子包 | 说明 |
|------|------|
| `config/` | 过滤器配置 `FilterConfig`、静态资源配置 `ResourcesConfig` |
| `config/properties/` | XSS 过滤属性 |
| `filter/` | XSS 过滤器（`XssFilter` + `XssHttpServletRequestWrapper`）、重复请求包装、可重复读取过滤器 |
| `handler/` | 全局异常处理器 `GlobalExceptionHandler` |
| `interceptor/` | Web 调用耗时拦截器 |

#### common-ratelimiter — 接口限流

> 位置：`common/common-ratelimiter/src/main/java/com/example/common/ratelimiter/`

| 子包 | 说明 |
|------|------|
| `annotation/` | `@RateLimiter` 限流注解 |
| `aspectj/` | `RateLimiterAspect` AOP 切面 |
| `config/` | 限流配置 |
| `enums/` | 限流类型枚举（IP / USER / DEFAULT） |

#### common-idempotent — 幂等性防重

> 位置：`common/common-idempotent/src/main/java/com/example/common/idempotent/`

| 子包 | 说明 |
|------|------|
| `annotation/` | `@RepeatSubmit` 防重注解 |
| `aspectj/` | `RepeatSubmitAspect` AOP 切面 |
| `config/` | 幂等性配置 |

#### common-captcha — 验证码

> 位置：`common/common-captcha/src/main/java/com/example/common/captcha/`

| 类 | 说明 |
|----|------|
| `CaptchaConfig` | Kaptcha 基础配置（字符/多种干扰类型） |
| `CalculateKaptchaConfig` | 数学计算验证码配置 |
| `CaptchaProperties` | 验证码类型/长度自定义属性 |

#### common-sms — 阿里云短信

> 位置：`common/common-sms/src/main/java/com/example/common/sms/`

| 子包 | 说明 |
|------|------|
| `config/` | 短信自动配置、客户端配置 |
| `core/dao/` | 短信 DAO 接口与默认实现 |
| `handler/` | 短信异常处理器 |
| `utils/` | 短信发送助手 `AliyunSmsHelper` |
| `properties/` | AccessKey 属性 |

#### common-mail — 邮件服务

> 位置：`common/common-mail/src/main/java/com/example/common/mail/`

| 子包 | 说明 |
|------|------|
| `config/` | SMTP / SSL 邮件配置 |
| `constant/` | 邮件业务类型枚举 |
| `properties/` | 邮件属性配置 |
| `utils/` | 邮件发送工具 `MailUtils` |

#### common-deepseek — DeepSeek AI

> 位置：`common/common-deepseek/src/main/java/com/example/common/deepseek/`

| 类 | 说明 |
|----|------|
| `DeepSeekProperties` | AI 模型配置属性（API Key、Base URL、Model） |
| `WebClientConfig` | WebClient 响应式配置 |

#### common-redis — Redis / Redisson

> 位置：`common/common-redis/`（详见上文）

#### common-excel — EasyExcel 封装

> 位置：`common/common-excel/src/main/java/com/example/common/excel/`

| 子包 | 说明 |
|------|------|
| `annotation/` | `@CellMerge`（单元格合并）、`@ExcelDictFormat`（字典格式化）、`@ExcelEnumFormat`（枚举格式化） |
| `convert/` | 自定义转换器（大数字、字典、枚举） |
| `core/` | 核心组件（监听器、结果封装、下拉选项、合并策略、导出处理器） |
| `utils/` | 导入导出工具 `ExcelUtil` |

#### common-knife4j — 接口文档

> 位置：`common/common-knife4j/src/main/java/com/example/common/knife4j/`

| 子包 | 说明 |
|------|------|
| `config/` | SpringDoc / Knife4j 配置（按模块分组展示） |
| `config/properties/` | Swagger 自定义属性 |
| `handler/` | OpenAPI 处理器（自动补充接口元信息） |

#### common-thread — 线程与服务器

> 位置：`common/common-thread/src/main/java/com/example/common/thread/`

| 类 | 说明 |
|----|------|
| `AsyncConfig` | 异步线程池配置 |
| `ThreadPoolConfig` | 普通线程池配置 |
| `ThreadPoolProperties` | 线程池参数属性 |
| `VirtualThreadConfig` / `VirtualThreadUtils` | 虚拟线程配置与工具（JDK 21 新特性） |
| `UndertowConfig` | Undertow 高性能服务器配置 |
| `ApplicationConfig` | 应用级综合配置 |

#### common-file — 文件工具

> 位置：`common/common-file/src/main/java/com/example/common/file/`

包含 `FileUtils`（文件操作）、`MimeTypeUtils`（MIME 类型判断）、`ServletUtils`（Servlet 请求相关）。

#### common-ssl — HTTPS 配置

> 位置：`common/common-ssl/src/main/java/com/example/common/ssl/`

包含 `HttpsProperties`（证书路径/密码配置）和 `HttpsConfig`（自动 HTTPS 配置）。

#### common-security — 安全配置

> 位置：`common/common-security/src/main/java/com/example/common/security/`

包含 `SecurityConfig` 和 `SecurityProperties`（自定义排除路径等安全属性）。

#### common-tencent — 腾讯地图

> 位置：`common/common-tencent/src/main/java/com/example/common/tencent/`

包含 `TencentDWProperties`（Key 配置）和 `TencentDWEnum`（WebService 接口枚举）。

---

### 业务模块详解

#### system — 系统配置模块

> 位置：`system/src/main/java/com/example/system/`

| 类 | 说明 |
|----|------|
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
| `bloomFilter/` | 布隆过滤器配置 `BloomFilterConfig` |
| `consumer/` | `JYUserConsumerService` — RocketMQ 消息消费者示例 |
| `controller/` | `UserController`（用户 CRUD）、`CalculateController`（Python FastAPI 跨语言调用） |
| `mapper/` | `UserMapper` + `UserTypeMapper`（MyBatis-Plus 数据访问层） |
| `pojo/Do/` | 领域对象（`UserDo`、`UserTypeDo`） |
| `pojo/dto/user/` | 用户 DTO（查询、注册、更新） |
| `pojo/dto/fastApi/` | FastAPI 参数 DTO |
| `pojo/vo/user/` | 用户视图对象 |
| `pojo/vo/fastApi/` | FastAPI 响应视图对象 |
| `service/` | `UserService` / `PythonService` 接口及实现 |

#### modules/log-api — 日志管理模块

> 位置：`modules/log-api/src/main/java/com/example/logApi/`

| 子包 | 说明 |
|------|------|
| `controller/` | `SystemLogController`（系统日志查询）、`EventLogController`（事件日志查询） |
| `mapper/` | `SystemLogMapper` + `EventLogMapper`（MyBatis-Plus 数据访问层） |
| `pojo/Do/` | `SystemLogDo` 系统日志领域对象 |
| `pojo/dto/systemLog/` | 系统日志查询/录入 DTO |
| `pojo/dto/eventLog/` | 事件日志查询 DTO |
| `pojo/vo/systemLog/` | 系统日志视图对象 |
| `pojo/vo/eventLog/` | 事件日志视图对象（含热门区域统计） |
| `service/` | `SystemLogService`、`EventLogService`、`EventLogForUtilServiceImpl` 接口及实现 |

#### modules/utils-api — 通用工具 API 模块

> 位置：`modules/utils-api/src/main/java/com/example/apiUtils/`

| 子包 | Controller / Service | 功能 |
|------|---------------------|------|
| `AIChat/controller/` | `AIController` | DeepSeek AI 对话接口 |
| `AIChat/service/` | `AIService` / `AIServiceImpl` | AI 对话业务逻辑 |
| `AIChat/dto/` | `ChatRequest` | AI 请求 DTO |
| `AIChat/vo/` | `ChatResponse` | AI 响应视图对象 |
| `captcha/controller/` | `CaptchaController` | 基础字符验证码 |
| | `MathCaptchaController` | 数学计算验证码 |
| | `LineCaptchaController` | 线段干扰验证码 |
| | `CircleCaptchaController` | 圆圈干扰验证码 |
| | `ShearCaptchaController` | 扭曲干扰验证码 |
| `captcha/service/` | 对应 Service 接口及 Impl | 各类验证码生成逻辑 |
| `sms/controller/` | `SmsController` | 阿里云短信验证码发送 |
| `sms/service/` | `SmsService` / `SmsServiceImpl` | 短信发送业务逻辑 |
| `email/controller/` | `EmailController` | 邮箱验证码发送（支持 HTML 模板） |
| `email/service/` | `EmailService` / `EmailServiceImpl` | 邮件发送业务逻辑 |
| `email/util/` | `EmailTemplateUtil` | 邮件 HTML 模板渲染工具 |
| `ip/controller/` | `IPController` | IP 地理定位查询 |
| `tencentDWF/controller/` | `TencentDWFController` | 腾讯地图 IP 地理定位 |
| `tencentDWF/service/` | `TencentDWFService` / `TencentDWFServiceImpl` | 腾讯地图调用逻辑 |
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

- **登录用户模型**：`LoginUserDO`（`common-satoken` 模块）封装用户 ID、权限等信息
- **Redis 存储**：Token 存储于 Redis + Redisson，支持分布式会话
- **权限控制**：通过 `system/config/SaTokenConfig.java` 配置路由拦截白名单
- **登录助手**：`LoginHelper`（`common-satoken` 模块）封装登录/登出/获取当前用户操作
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

内置多种加解密工具，覆盖主流安全场景，代码位于 `common-core/common/utils/encrypt/`：

| 算法 | 工具类 | 路径 | 用途 |
|------|--------|------|------|
| AES | `AESUtils` / `AESEncrypt` | `encrypt/AES/` | 对称加密，支持配置密钥/IV（CBC 模式） |
| MD5 | `Md5Util` | `encrypt/MD5/` | 不可逆散列摘要 |
| RSA | `RsaUtil` / `RsaUtils` | `encrypt/RSA/` | 非对称加密、签名验签、密钥对生成 |
| SM2 | `SM2Util` | `encrypt/SM2/` | 国密非对称加密（BouncyCastle） |
| SM3 | `Sm3Util` | `encrypt/SM3/` | 国密哈希摘要 |
| SM4 | `Sm4Utils` | `encrypt/SM4/` | 国密对称加密（BouncyCastle） |
| BCrypt | `PwdUtils` | `encrypt/` | 密码哈希存储（自适应加盐） |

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
- 代码位于 `common-deepseek` 模块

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

通过 `AliOssUtil`（`common-core/common/utils/oss/`）实现阿里云 OSS 文件上传/删除：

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

基于 `@Log` 注解 + AOP 切面 + 异步日志服务的操作日志方案（代码位于 `common-log` 模块）：

```java
@Log(title = "新增用户", businessType = BusinessType.INSERT)
@PostMapping("/add")
public R<?> addUser() { ... }
```

- `@Log` 注解：支持操作标题、业务类型、操作类型等元数据
- `LogAspect` 切面：自动拦截标注注解的方法，记录操作日志
- `AsyncLogService`：异步写入日志，不阻塞业务主流程
- 系统日志管理：`modules/log-api` 模块提供系统日志与事件日志的分页查询接口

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
| `spring.threads.virtual` | 虚拟线程开关（默认开启，JDK 21 新特性） |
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
- **utils-api** — 通用接口（验证码、短信、邮件、AI、定位、上传、MQ）
- **Auth** — 认证接口（密码登录、短信登录）
- **user** — 业务接口（用户管理、跨语言调用）
- **log-api** — 日志接口（系统日志、事件日志查询）

---

## 目录导航

| 想找什么 | 文件位置 |
|---------|---------|
| 统一返回体 | `common/common-core/.../core/domain/R.java` |
| 全局异常处理 | `common/common-web/.../handler/GlobalExceptionHandler.java` |
| Sa-Token 路由白名单 | `system/.../config/SaTokenConfig.java` |
| 登录入口（密码） | `auth/.../controller/PasswordLoginController.java` |
| 登录入口（短信） | `auth/.../controller/SmsLoginController.java` |
| Sa-Token 核心配置 | `common/common-satoken/.../config/SaTokenConfiguration.java` |
| 登录助手 | `common/common-satoken/.../utils/LoginHelper.java` |
| 用户 CRUD | `modules/user/.../controller/UserController.java` |
| AI 对话接口 | `modules/utils-api/.../AIChat/controller/AIController.java` |
| 验证码接口 | `modules/utils-api/.../captcha/controller/` |
| 短信接口 | `modules/utils-api/.../sms/controller/SmsController.java` |
| 邮件接口 | `modules/utils-api/.../email/controller/EmailController.java` |
| IP 定位接口 | `modules/utils-api/.../ip/controller/IPController.java` |
| 文件上传接口 | `modules/utils-api/.../upload/FileUploadController.java` |
| RocketMQ 示例 | `modules/utils-api/.../rocketmq/MessageSendController.java` |
| 系统日志接口 | `modules/log-api/.../controller/SystemLogController.java` |
| 事件日志接口 | `modules/log-api/.../controller/EventLogController.java` |
| 操作日志注解 | `common/common-log/.../annotation/Log.java` |
| 分布式锁 | `@Lock4j` 注解（lock4j-redisson-starter） |
| 接口限流 | `common/common-ratelimiter/.../annotation/RateLimiter.java` |
| 幂等性防重 | `common/common-idempotent/.../annotation/RepeatSubmit.java` |
| 加密工具汇总 | `common/common-core/.../utils/encrypt/EncryptUtils.java` |
| Redis 工具 | `common/common-redis/.../utils/RedisUtils.java` |
| IP 定位工具 | `common/common-core/.../utils/ip/AddressUtils.java` |
| 布隆过滤器 | `common/common-core/.../utils/bloomFilter/BloomFilterUtil.java` |
| Excel 工具 | `common/common-excel/.../utils/ExcelUtil.java` |
| XSS 过滤 | `common/common-web/.../filter/XssFilter.java` |
| MyBatis-Plus 增强 | `common/common-mybatisPlus/.../mapper/BaseMapperPlus.java` |
| 虚拟线程配置 | `common/common-thread/.../VirtualThreadConfig.java` |
| 主启动类 | `auth/.../SaTokenApplication.java` |
| 主配置文件 | `auth/src/main/resources/application.yml` |

---

## 许可证

本项目基于 [MIT License](./LICENSE) 开源。