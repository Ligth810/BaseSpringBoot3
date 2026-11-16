<div align="center">

# SaTokenModules

**基于 Spring Boot 3 + JDK 21 的多模块企业级后端脚手架**

[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.7-brightgreen)](https://spring.io/projects/spring-boot)
[![JDK](https://img.shields.io/badge/JDK-21-blue)](https://www.oracle.com/java/technologies/downloads/)
[![Sa-Token](https://img.shields.io/badge/Sa--Token-1.44.0-orange)](https://sa-token.cc)
[![MyBatis-Plus](https://img.shields.io/badge/MyBatis--Plus-3.5.18-cyan)](https://baomidou.com)
[![Spring AI](https://img.shields.io/badge/Spring%20AI-1.1.8-lightgrey)](https://spring.io/projects/spring-ai)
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
  - [消息推送 SSE / WebSocket](#消息推送-sse--websocket)
  - [消息服务](#消息服务)
  - [对象存储](#对象存储)
  - [消息队列 RocketMQ](#消息队列-rocketmq)
  - [日志记录](#日志记录)
  - [MCP 数据库工具](#mcp-数据库工具)
  - [JSON 序列化](#json-序列化)
  - [多数据源与 SQL 分析](#多数据源与-sql-分析)
- [配置说明](#配置说明)
- [快速开始](#快速开始)
  - [环境要求](#环境要求)
  - [启动步骤](#启动步骤)
- [接口文档](#接口文档)
- [目录导航](#目录导航)
- [许可证](#许可证)

---

## 项目简介

**SaTokenModules** 是一个基于 Spring Boot 3.5.7 + JDK 21 的多模块企业级后端脚手架，采用前后端分离架构。项目以**精细化模块拆分**为设计理念，将公共能力拆分为 21 个独立子模块（每个子模块职责单一、可独立复用），业务模块按需依赖。集成了 Sa-Token 权限认证、MyBatis-Plus ORM、DeepSeek AI 大模型、Spring AI MCP、RocketMQ 消息队列、Redisson 分布式锁、SSE / WebSocket 消息推送、接口限流、幂等性防重、布隆过滤器、操作日志记录、阿里云短信/OSS、邮箱服务、多种加解密工具（国密 SM2/SM3/SM4）、JSON 序列化增强、多数据源、Excel 导入导出、IP 地理定位等常用开发组件，所有能力开箱即用，适合作为毕业设计项目或中小型企业级后端服务的基础框架。

---

## 技术栈

| 分类 | 技术 | 版本 |
|:---:|:---:|:---:|
| 基础框架 | Spring Boot | 3.5.7 |
| JDK | Java | 21 |
| 权限认证 | Sa-Token + JWT | 1.44.0 |
| ORM | MyBatis-Plus | 3.5.18 |
| 对象映射 | MapStruct-Plus | 1.5.2 |
| 数据库 | MySQL 8.x | — |
| 多数据源 | dynamic-datasource | 4.3.1 |
| SQL 分析 | p6spy | 3.9.1 |
| 分布式缓存 | Redis + Redisson | 3.50.0 |
| 本地缓存 | Caffeine | — |
| 分布式锁 | lock4j + Redisson | 2.2.7 |
| 消息队列 | RocketMQ | 2.3.6 |
| 消息推送 | SSE / WebSocket | — |
| AI 模型 | DeepSeek Spring Boot Starter | 1.4.3 |
| AI 工具 | Spring AI (MCP Server) | 1.1.8 |
| 接口文档 | Knife4j + SpringDoc | 4.5.0 / 2.8.13 |
| 工具类 | Hutool | 5.8.47 |
| 云服务 | 阿里云 OSS / 短信 | 3.17.4 / 2.0.0 |
| 邮件 | Jakarta Mail (Angus) | — |
| 加密 | BCrypt / AES / RSA / MD5 / SHA256 / SM2 / SM3 / SM4 | — |
| Excel | EasyExcel | 3.3.4 |
| 模板引擎 | Velocity / FreeMarker / Thymeleaf | — |
| 验证码 | Kaptcha | 2.3.2 |
| 服务器容器 | Undertow | — |
| IP 定位 | ip2region | 3.3.7 |

---

## 模块结构

### 模块概览

```
SaTokenModules/                          # 父工程（聚合 POM + 统一依赖版本管理）
├── common/                              # 公共能力聚合模块（含 21 个子模块）
│   ├── common-bom/                      #   BOM 依赖版本管理
│   ├── common-core/                     #   核心工具类（常量、枚举、异常、通用工具、加解密、JWT、IP 定位、雪花 ID 等）
│   ├── common-captcha/                  #   Kaptcha 验证码配置
│   ├── common-deepseek/                 #   DeepSeek AI 配置 + WebClient
│   ├── common-excel/                    #   EasyExcel 增强封装
│   ├── common-file/                     #   文件工具 / MIME 类型 / 阿里云 OSS
│   ├── common-idempotent/               #   幂等性防重（注解 + AOP）
│   ├── common-json/                     #   Jackson JSON 序列化增强（大数字 / 日期处理）
│   ├── common-knife4j/                  #   Knife4j / SpringDoc 接口文档配置
│   ├── common-log/                      #   操作日志记录（注解 + AOP + 异步服务）
│   ├── common-mail/                     #   邮件服务（SMTP / SSL）
│   ├── common-mybatisPlus/              #   MyBatis-Plus 配置与增强
│   ├── common-push/                     #   统一消息推送（SSE / WebSocket / RocketMQ 订阅）
│   ├── common-ratelimiter/              #   接口限流（注解 + AOP）
│   ├── common-redis/                    #   Redis / Redisson 配置、布隆过滤器
│   ├── common-satoken/                  #   Sa-Token 配置、登录助手、认证异常处理
│   ├── common-security/                 #   安全属性配置（鉴权排除路径、全部 URL 收集器）
│   ├── common-sms/                      #   阿里云短信
│   ├── common-tencent/                  #   腾讯地图 WebService
│   ├── common-thread/                   #   线程池、虚拟线程工具
│   └── common-web/                      #   XSS 过滤、全局异常、Web 拦截器、Undertow 服务器
├── system/                              # 系统配置模块 — Sa-Token 路由白名单
├── api/                                 # 基础 API 模块 — 事件日志领域对象、消息推送服务接口
├── modules/                             # 业务模块聚合
│   ├── user/                            #   用户业务模块 — 用户 CRUD、跨语言调用、布隆过滤器、MQ 消费者
│   ├── system-api/                      #   系统接口模块 — 短信/邮件/AI/定位/上传/MQ/消息推送/限流示例等
│   ├── system-log/                      #   日志管理模块 — 系统日志、事件日志记录与查询
│   ├── captcha/                         #   验证码接口模块 — 字符/数学/干扰验证码
│   ├── mcp/                             #   MCP 数据库工具模块 — 表结构/数据查询（Spring AI MCP）
│   └── base-data/                       #   基础数据模块 — 地区行政区划、房价数据查询
├── auth/                                # 启动模块 — 认证登录 + 主启动类 + 全局配置
├── docs/                                # 项目文档（自定义配置说明、面试题整理）
├── pom.xml                              # 父 POM（统一依赖版本管理）
└── README.md                            # 项目说明文档
```

### 依赖关系

```
auth (启动模块) ──┬─> user
                  ├─> system-log
                  ├─> system-api
                  ├─> mcp
                  ├─> base-data
                  ├─> captcha
                  └─> common-captcha + mysql-connector-j

modules (业务聚合) ──┬─> common-bom + system + rocketmq-spring-boot-starter
                     ├─> user
                     ├─> system-log
                     ├─> system-api  ──> common-mail / common-sms / common-tencent / common-deepseek / common-push / common-ratelimiter / api
                     ├─> mcp         ──> spring-ai-starter-mcp-server-webmvc
                     ├─> base-data
                     └─> captcha     ──> common-captcha + common-mail

system ──> common-bom + common-security
api    ──> common-knife4j + common-mybatisPlus + common-core
common (聚合) ──> 21 个 common-* 子模块
```

- **auth** 模块作为主启动类所在模块，聚合集成全部业务模块，是应用入口
- **common-bom** 作为 BOM 模块，统一管理 common 下核心子模块（core/excel/file/idempotent/knife4j/log/mybatisPlus/redis/satoken/thread/web/ratelimiter）的依赖版本；业务模块只需引入 common-bom 即可获得这些基础能力
- **mail / sms / deepseek / tencent / captcha / push / json / security** 等可选能力由具体模块按需单独引入
- **api** 为最底层业务 API 模块，提供事件日志领域对象、消息推送服务接口，只依赖 common 基础能力
- **system** 仅依赖 common-bom + common-security，提供 Sa-Token 路由拦截配置
- **user**、**system-api**、**system-log**、**captcha**、**mcp**、**base-data** 为业务模块，由 modules 聚合统一继承 common-bom + system

> 说明：父 POM 的 groupId 为 `org.example`，各子模块按需设置了 `com.example.*` 形式的 groupId（如 `com.example.user`、`com.example.systemLog`、`com.example.common-bom` 等）。

### common 子模块详解

#### common-bom — BOM 依赖管理

> 位置：`common/common-bom/`

统一管理 common 下核心子模块的依赖版本，业务模块引入此 BOM 即可获得公共基础能力，无需逐个声明子模块依赖。

#### common-core — 核心工具模块

> 位置：`common/common-core/src/main/java/com/example/common/core/`

| 包路径 | 说明 |
|--------|------|
| `constant/` | 全局常量（`Constants`、`GlobalConstants`、`RegexConstants`、`CacheNames`、`HttpStatus`） |
| `domain/` | 统一响应体 `R<T>` |
| `enums/` | 通用枚举（状态码、消息、验证码类型、设备类型、AI 聊天、推送类型等） |
| `exception/base/` | 异常体系基类 `BaseException` |
| `exception/file/` | 文件相关异常（`FileException`、文件名/大小超限） |
| `exception/user/` | 用户相关异常（`UserException`、`CaptchaException`、`CaptchaExpireException`） |
| `exception/` | 通用异常（`ServiceException`、`SseException`、`UtilException`） |
| `factory/` | YAML 属性源工厂、正则模式池工厂 |
| `utils/` | 通用工具集合（Bean 拷贝、日期、JSON、MapStruct、消息、网络、对象、Spring 上下文、SQL、流、字符串、树形构建、校验等） |
| `utils/encrypt/` | 加密工具（详见 [加密算法](#加密算法)） |
| `utils/ip/` | IP 地理定位工具（`AddressUtils`、`RegionUtils`） |
| `utils/jwt/` | JWT 工具（`JwtUtil`、`JJwtUtil`） |
| `utils/reflect/` | 反射工具 `ReflectUtils` |
| `utils/regex/` | 正则工具 `RegexUtils`、`RegexValidator` |
| `utils/snowflake/generator/` | 雪花 ID 生成器 `SnowflakeIdGenerator` |
| `utils/snowflake/utils/` | 雪花 ID 工具（`IdUtils`、`SnowflakeUtils`） |
| `utils/threadLocal/` | 线程本地变量工具 `ThreadLocalUtil` |
| `utils/uuid/` | UUID 工具（`UUidUtils`、`UUidV7Utils`） |

#### common-redis — Redis / Redisson

> 位置：`common/common-redis/src/main/java/com/example/common/redis/`

| 子包 | 说明 |
|------|------|
| `config/` | Redis 基础配置、缓存配置 |
| `config/properties/` | Redisson 自定义属性 |
| `handler/` | Key 前缀处理器、Redis 异常处理器 |
| `manager/` | Spring Cache 管理器增强 |
| `utils/` | Redis 操作工具 `RedisUtils`、缓存工具 `CacheUtils` |
| `bloomFilter/` | 布隆过滤器工具（`BloomFilterUtil` + `BloomFilterEnums`） |

#### common-satoken — Sa-Token 权限认证

> 位置：`common/common-satoken/src/main/java/com/example/common/satoken/`

| 子包 | 说明 |
|------|------|
| `config/` | Sa-Token 基础配置 `SaTokenConfiguration` |
| `core/dao/` | 自定义 Token DAO `PlusSaTokenDao` |
| `domain/` | 登录用户模型 `LoginUserDO` |
| `handler/` | 认证异常统一处理 `SaTokenExceptionHandler` |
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
| `enums/` | 数据库类型、数据权限范围枚举 |
| `handler/` | MyBatis 异常处理器 |
| `helper/` | 数据库辅助工具 `DataBaseHelper` |
| `mapper/` | 增强 `BaseMapperPlus`（扩展 MP 自带 Mapper） |
| `page/` | 分页参数 `PageParam` |
| `utils/` | 主键生成工具 `IdGeneratorUtil` |

#### common-web — Web 通用

> 位置：`common/common-web/src/main/java/com/example/common/web/`

| 子包 | 说明 |
|------|------|
| `config/` | 应用级配置 `ApplicationConfig`、过滤器配置 `FilterConfig`、静态资源 `ResourcesConfig`、Undertow 服务器配置 `UndertowConfig` |
| `config/properties/` | XSS 过滤属性 |
| `filter/` | XSS 过滤器（`XssFilter` + `XssHttpServletRequestWrapper`）、可重复读取请求包装（`RepeatableFilter` + `RepeatedlyRequestWrapper`） |
| `handler/` | 全局异常处理器 `GlobalExceptionHandler` |
| `interceptor/` | Web 调用耗时拦截器 `PlusWebInvokeTimeInterceptor` |

#### common-ratelimiter — 接口限流

> 位置：`common/common-ratelimiter/src/main/java/com/example/common/ratelimiter/`

| 子包 | 说明 |
|------|------|
| `annotation/` | `@RateLimiter` 限流注解 |
| `aspectj/` | `RateLimiterAspect` AOP 切面 |
| `config/` | 限流配置 |
| `enums/` | 限流类型枚举（IP / CLUSTER / DEFAULT） |

#### common-idempotent — 幂等性防重

> 位置：`common/common-idempotent/src/main/java/com/example/common/idempotent/`

| 子包 | 说明 |
|------|------|
| `annotation/` | `@RepeatSubmit` 防重注解 |
| `aspectj/` | `RepeatSubmitAspect` AOP 切面 |
| `config/` | 幂等性配置 `IdempotentConfig` |

#### common-captcha — 验证码

> 位置：`common/common-captcha/src/main/java/com/example/common/captcha/`

| 子包 | 说明 |
|------|------|
| `config/` | `CaptchaConfig` 基础配置、`CalculateKaptchaConfig` 数学计算验证码配置 |
| `enums/` | 验证码类型 `CaptchaType`、干扰类型 `CaptchaCategory` |
| `generator/` | 无符号数学验证码生成器 `UnsignedMathGenerator` |
| `properties/` | 验证码类型/长度自定义属性 |

#### common-sms — 阿里云短信

> 位置：`common/common-sms/src/main/java/com/example/common/sms/`

| 类 | 说明 |
|----|------|
| `AliyunAccessKeyProperties` | AccessKey 属性配置 |
| `AliyunSmsClientConfig` | 短信客户端配置 |
| `AliyunSmsHelper` | 短信发送助手 |

#### common-mail — 邮件服务

> 位置：`common/common-mail/src/main/java/com/example/common/mail/`

| 子包 | 说明 |
|------|------|
| `config/` | SMTP / SSL 邮件配置 `MailConfiguration` |
| `config/properties/` | 邮件属性 `MailProperties` |
| `constant/` | 邮件业务类型枚举 `EmailBusinessType` |
| `utils/` | 邮件发送工具 `MailUtils` |

#### common-deepseek — DeepSeek AI

> 位置：`common/common-deepseek/src/main/java/com/example/common/deepseek/`

| 类 | 说明 |
|----|------|
| `DeepSeekProperties` | AI 模型配置属性（API Key、Base URL、Model、chat-endpoint、max-tokens、temperature） |
| `WebClientConfig` | WebClient 响应式配置 |

#### common-excel — EasyExcel 封装

> 位置：`common/common-excel/src/main/java/com/example/common/excel/`

| 子包 | 说明 |
|------|------|
| `annotation/` | `@CellMerge`（单元格合并）、`@ExcelDictFormat`（字典格式化）、`@ExcelEnumFormat`（枚举格式化） |
| `convert/` | 自定义转换器（大数字 `ExcelBigNumberConvert`、字典 `ExcelDictConvert`、枚举 `ExcelEnumConvert`） |
| `core/` | 核心组件（监听器、结果封装、下拉选项、合并策略、导出处理器） |
| `utils/` | 导入导出工具 `ExcelUtil` |

#### common-knife4j — 接口文档

> 位置：`common/common-knife4j/src/main/java/com/example/common/knife4j/`

| 子包 | 说明 |
|------|------|
| `config/` | SpringDoc 配置 `SpringDocConfig` |
| `config/properties/` | SpringDoc 自定义属性 `SpringDocProperties` |
| `core/customizer/` | Javadoc 操作自定义器 `JavadocOperationCustomizer` |
| `core/model/` | Sa-Token 安全元数据模型 `SaTokenSecurityMetadata` |
| `core/resolver/` | 注解元数据解析器（抽象基类 `AbstractMetadataJavadocResolver`、Javadoc `JavadocResolver`、Sa-Token 注解 `SaTokenAnnotationMetadataJavadocResolver`） |
| `handler/` | OpenAPI 处理器 `OpenApiHandler`（自动补充接口元信息） |

#### common-thread — 线程与异步

> 位置：`common/common-thread/src/main/java/com/example/common/thread/`

| 子包 | 说明 |
|------|------|
| `config/` | 异步线程池 `AsyncConfig`、普通线程池 `ThreadPoolConfig` |
| `properties/` | 线程池参数属性 `ThreadPoolProperties` |
| `utils/` | 线程工具 `ThreadUtils`、虚拟线程工具 `VirtualThreadUtils`（JDK 21 新特性） |

#### common-file — 文件工具与对象存储

> 位置：`common/common-file/src/main/java/com/example/common/file/`

| 类 / 子包 | 说明 |
|-----------|------|
| `FileUtils.java` | 文件操作工具 |
| `MimeTypeUtils.java` | MIME 类型判断 |
| `oss/AliOssUtil.java` | 阿里云 OSS 上传/删除工具 |

#### common-json — JSON 序列化

> 位置：`common/common-json/src/main/java/com/example/common/json/`

| 子包 | 说明 |
|------|------|
| `config/` | Jackson 序列化配置 `JacksonConfig` |
| `handler/` | 大数字序列化器 `BigNumberSerializer`、自定义日期反序列化器 `CustomDateDeserializer` |

#### common-push — 统一消息推送

> 位置：`common/common-push/src/main/java/com/example/common/push/`

| 子包 | 说明 |
|------|------|
| `annotation/` | `@ConditionalOnMessageTransport` 按传输方式条件装配 |
| `condition/` | 传输方式条件判断 `MessageTransportCondition` |
| `config/` | 消息自动配置 `MessageAutoConfiguration`、SSE 配置 `MessageSseConfiguration`、WebSocket 配置 `MessageWebSocketConfiguration` |
| `constant/` | 消息常量 `MessageConstants` |
| `controller/` | SSE 连接控制器 `SseController` |
| `core/` | 会话管理器（`PushSessionManager`、`SseEmitterSessionManager`、`WebSocketSessionManager`） |
| `dto/` | 推送参数 `PushDTO` |
| `enums/` | 传输方式枚举 `MessageTransportEnum`（SSE / WebSocket） |
| `handler/` | WebSocket 处理器 `PlusWebSocketHandler` |
| `helper/` | 推送工具 `PushHelper`（点对点 / 全局广播 / 批量发布） |
| `interceptor/` | WebSocket 握手拦截器 |
| `listener/` | 消息主题订阅监听器 `MessageTopicListener`（RocketMQ 广播分发） |
| `properties/` | 推送配置 `MessageProperties`（开关、传输方式、路径、超时等） |

#### common-security — 安全配置

> 位置：`common/common-security/src/main/java/com/example/common/security/`

| 子包 | 说明 |
|------|------|
| `config/SecurityConfig.java` | 安全配置（鉴权排除路径注入 Sa-Token） |
| `config/handler/AllUrlHandler.java` | 全部 URL 收集器 |
| `config/properties/SecurityProperties.java` | 安全属性（鉴权排除路径等） |

#### common-tencent — 腾讯地图

> 位置：`common/common-tencent/src/main/java/com/example/common/tencent/`

包含 `TencentDWProperties`（Key/URL 配置）和 `TencentDWEnum`（WebService 接口枚举）。

---

### 业务模块详解

#### system — 系统配置模块

> 位置：`system/src/main/java/com/example/system/`

| 类 | 说明 |
|----|------|
| `config/SaTokenConfig.java` | Sa-Token 路由拦截白名单配置（注册全局过滤器） |

#### api — 基础 API 模块

> 位置：`api/src/main/java/com/example/api/`

| 子包 | 说明 |
|------|------|
| `domain/bo/EventLogBo.java` | 事件日志业务对象 |
| `domain/bo/PushPayloadDTO.java` | 消息推送载荷 |
| `domain/entity/EventLogEntity.java` | 事件日志领域实体 |
| `service/EventLogForUtilService.java` | 事件日志工具服务接口（供其他模块调用） |
| `service/MessageService.java` | 通用消息推送服务接口 |

#### modules/user — 用户业务模块

> 位置：`modules/user/src/main/java/com/example/user/`

| 子包 | 说明 |
|------|------|
| `bloomFilter/` | 布隆过滤器配置 `BloomFilterConfig` |
| `consumer/` | `JYUserConsumerService` — RocketMQ 消息消费者示例 |
| `controller/` | `UserController`（用户 CRUD）、`CalculateController`（Python FastAPI 跨语言调用） |
| `entity/` | 领域实体（`UserEntity`、`UserTypeEntity`） |
| `mapper/` | `UserMapper` + `UserTypeMapper`（MyBatis-Plus 数据访问层） |
| `bo/user/` | 用户业务对象（查询、注册、更新） |
| `bo/fastApi/` | FastAPI 参数业务对象 |
| `vo/user/` | 用户视图对象 |
| `vo/fastApi/` | FastAPI 响应视图对象 |
| `service/` | `UserService` / `PythonService` 接口及实现 |

#### modules/system-api — 系统接口模块

> 位置：`modules/system-api/src/main/java/com/example/systemApi/`

| 类 / 子包 | 说明 |
|-----------|------|
| `controller/` | ChatController、SmsController、MailController、IPController、LocationController、FileUploadController、MessageSendController、RedisRateLimiterController、SysMessageController、WebSocketController |
| `bo/chat/ChatRequest.java` | AI 对话请求业务对象 |
| `bo/sms/SendCodeBo.java` | 短信验证码发送业务对象 |
| `bo/mail/SendEmailCodeBo.java` | 邮件验证码发送业务对象 |
| `entity/SysMessage.java` | 系统消息实体 |
| `mapper/SysMessageMapper.java` | 系统消息数据访问层 |
| `service/` | ChatService、SmsService、MailService、LocationService、ISysMessageService 接口及实现 |
| `vo/chat/` | AI 对话响应视图对象 `ChatResponse` |
| `vo/location/` | 腾讯地图定位视图对象（`LocationVo`、`LocationFWVo`、`LocationResponse`） |
| `vo/message/` | 系统消息视图对象（`SysMessageVo`、`SysMessageBoxVo`） |
| `rocketmq/producer/` | `ProducerService` — RocketMQ 消息生产者 |
| `rocketmq/consumer/` | `ConsumerService` — RocketMQ 消息消费者 |
| `utils/EmailTemplateUtil.java` | 邮件 HTML 模板渲染工具 |

#### modules/system-log — 日志管理模块

> 位置：`modules/system-log/src/main/java/com/example/systemLog/`

| 子包 | 说明 |
|------|------|
| `controller/` | `SystemLogController`（系统日志查询）、`EventLogController`（事件日志查询） |
| `entity/` | `SystemLogEntity` 系统日志领域实体 |
| `mapper/` | `SystemLogMapper` + `EventLogMapper`（MyBatis-Plus 数据访问层） |
| `bo/systemLog/` | 系统日志业务对象（查询、录入） |
| `bo/eventLog/` | 事件日志查询业务对象 |
| `vo/systemLog/` | 系统日志视图对象 `SystemLogVo` |
| `vo/eventLog/` | 事件日志视图对象（含 `MostPopularAreaVo` 热门区域统计） |
| `service/` | `SystemLogService`、`EventLogService`、`EventLogForUtilServiceImpl` 接口及实现 |

#### modules/captcha — 验证码接口模块

> 位置：`modules/captcha/src/main/java/com/example/captcha/`

| 子包 | 说明 |
|------|------|
| `controller/` | `CaptchaController`（基础字符验证码）、`MathCaptchaController`（数学计算）、`LineCaptchaController`（线段干扰）、`CircleCaptchaController`（圆圈干扰）、`ShearCaptchaController`（扭曲干扰） |
| `service/` | `CaptchaService`、`MathCaptchaService`、`LineCaptchaService`、`CircleCaptchaService`、`ShearCaptchaService` 接口及 Impl |

#### modules/mcp — MCP 数据库工具模块

> 位置：`modules/mcp/src/main/java/com/example/mcp/`

| 子包 | 说明 |
|------|------|
| `controller/` | `TableController` — 数据库表名称/结构/SQL 查询接口 |
| `service/` | `TableService` / `TableServiceImpl` — 基于 JdbcTemplate + `@Tool` 注解（Spring AI MCP Server）暴露的数据库工具 |

#### modules/base-data — 基础数据模块

> 位置：`modules/base-data/src/main/java/com/example/baseData/`

| 子包 | 说明 |
|------|------|
| `controller/` | `BaseRegionController`（地区行政区划查询）、`HousingPriceController`（房价数据查询） |
| `entity/` | `BaseRegionEntity` 地区实体、`HousingPriceEntity` 房价实体 |
| `mapper/` | `BaseRegionMapper` + `HousingPriceMapper`（MyBatis-Plus 数据访问层） |
| `bo/GetFjPageListBo.java` | 房价分页查询业务对象 |
| `vo/GetFjxqByIdVo.java` | 房价详情视图对象 |
| `service/` | `BaseRegionService`、`HousingPriceService` 接口及实现 |

#### auth — 认证启动模块

> 位置：`auth/src/main/java/com/example/auth/`

- **启动类**：`SaTokenApplication.java`（根包 `com.example`）
- **配置文件**：`application.yml`（主配置）、`application-dev.yml`（开发环境）、`application-prod.yml`（生产环境）
- **Controller**：
  - `PasswordLoginController` — 账号密码登录/登出
  - `SmsLoginController` — 短信验证码登录
- **BO**：`PasswordLoginBo`、`PhoneLoginBo`
- **Service**：`PasswordLoginService`、`SmsLoginService` 接口及实现
- **Utils**：`PasswordLoginUtil`、`PhoneLoginUtil` 登录业务工具
- **静态资源**：`ip2region_v4.xdb`（IP 定位离线库）、`springboothttps.p12`（HTTPS 证书）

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
  max-login-count: 100           # 同一账号最大登录数量
  token-style: uuid
  jwt-secret-key: your-secret    # JWT 签名密钥
```

- **登录用户模型**：`LoginUserDO`（`common-satoken` 模块）封装用户 ID、权限等信息
- **Redis 存储**：Token 存储于 Redis + Redisson，支持分布式会话
- **权限控制**：通过 `system/config/SaTokenConfig.java` 配置路由拦截白名单
- **登录助手**：`LoginHelper`（`common-satoken` 模块）封装登录/登出/获取当前用户操作
- **自定义 DAO**：`PlusSaTokenDao` 自定义 Token 持久化
- **异常处理**：`SaTokenExceptionHandler`（`common-satoken` 模块）统一处理认证异常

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
| `LimitType.IP` | 按请求者 IP 地址限流 |
| `LimitType.CLUSTER` | 按集群实例限流（多后端实例互不影响） |
| `LimitType.DEFAULT` | 默认全局限流 |

### 幂等性防重

防止接口重复提交（如表单连点、网络重试）：

```java
@RepeatSubmit(interval = 5000)
@PostMapping("/save")
public R<?> save() { ... }
```

### 加密算法

内置多种加解密工具，覆盖主流安全场景，统一入口 `EncryptUtils` 位于 `common-core/common/utils/encrypt/`：

| 算法 | 工具类 | 路径 | 用途 |
|------|--------|------|------|
| AES | `AESUtils` / `AESEncrypt` | `encrypt/AES/` | 对称加密，支持配置密钥/IV（CBC 模式） |
| MD5 | `Md5Util` | `encrypt/MD5/` | 不可逆散列摘要 |
| SHA256 | `EncryptUtils` | `encrypt/` | 安全散列摘要 |
| RSA | `RsaUtils` | `encrypt/RSA/` | 非对称加密、签名验签、密钥对生成 |
| SM2 | `SM2Util` | `encrypt/SM2/` | 国密非对称加密（BouncyCastle） |
| SM3 | `Sm3Util` | `encrypt/SM3/` | 国密哈希摘要 |
| SM4 | `Sm4Utils` | `encrypt/SM4/` | 国密对称加密（BouncyCastle） |
| BCrypt | `PwdUtils` | `encrypt/` | 密码哈希存储（自适应加盐） |

`EncryptUtils` 作为统一门面，提供 Base64 / AES / SM4 / SM2 / RSA / MD5 / SHA256 / SM3 的一站式静态方法。

### AI 大模型集成

集成 DeepSeek AI 对话能力，支持双 API 模式切换：

```yaml
# 魔塔社区 API（默认）
deepseek:
  api-key: your-key
  base-url: https://api-inference.modelscope.cn/v1
  model: deepseek-ai/DeepSeek-V4-Pro
  chat-endpoint: /chat/completions
  max-tokens: 50000
  temperature: 0.7

# DeepSeek 官方 API
# deepseek:
#   api-key: your-key
#   base-url: https://api.deepseek.com/v1
#   model: deepseek-v4-flash
```

- 支持 WebClient 响应式调用
- 支持流式对话接口
- 代码位于 `common-deepseek` 模块，接口位于 `modules/system-api` 的 `ChatController`

### 消息推送 SSE / WebSocket

基于 `common-push` 模块实现统一消息推送，支持 SSE 与 WebSocket 两种传输方式，可自由切换：

```yaml
message:
  enabled: true            # 是否启用消息推送
  transport: sse           # 传输方式：sse / websocket
  path: /resource/message  # 统一访问路径
  allowed-origins: ["*"]   # WebSocket 允许的跨域来源
```

- **统一门面**：`PushHelper` 提供点对点发送、全局广播、批量发布能力
- **会话管理**：`PushSessionManager` / `SseEmitterSessionManager` / `WebSocketSessionManager`
- **RocketMQ 订阅分发**：`MessageTopicListener` 订阅消息主题，收到消息后按用户分发或全局广播
- **业务服务**：`MessageService`（`api` 模块）定义统一推送接口，供各模块调用
- 代码位于 `common-push` 模块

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

通过 `AliOssUtil`（`common-file/oss/`）实现阿里云 OSS 文件上传/删除：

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
- 系统日志管理：`modules/system-log` 模块提供系统日志与事件日志的分页查询接口

### MCP 数据库工具

基于 Spring AI MCP Server 集成，将数据库查询能力暴露为 AI 可调用的工具（`@Tool` 注解），接口位于 `modules/mcp` 模块：

- `getTableNames` — 获取数据库表名称列表
- `getTableInfo` — 获取数据库表结构信息
- `getDataBySql` — 使用 SQL 语句查询数据（仅允许 SELECT）
- `executeUpdateBySql` — 执行 SQL 更新操作（INSERT / UPDATE / DELETE）

### JSON 序列化

`common-json` 模块基于 Jackson 提供序列化增强：大数字转字符串避免 JS 精度丢失、自定义日期反序列化。

### 多数据源与 SQL 分析

- **dynamic-datasource**：支持主从、多数据源动态切换（`spring.datasource.dynamic.*`）
- **p6spy**：SQL 性能分析插件（开发环境开启，生产环境建议关闭）

---

## 配置说明

核心配置文件位于 `auth/src/main/resources/`：

| 文件 | 说明 |
|------|------|
| `application.yml` | 主配置（Sa-Token、Redis、Redisson、MyBatis-Plus、日志、验证码、消息推送、RocketMQ 等） |
| `application-dev.yml` | 开发环境配置（数据库、Redis、邮件、AI、OSS、短信、腾讯地图等密钥） |
| `application-prod.yml` | 生产环境配置 |
| `ip2region_v4.xdb` | IP 定位离线数据库 |
| `springboothttps.p12` | HTTPS 证书 |

### 主配置项一览

| 配置项 | 说明 |
|--------|------|
| `server.port` | 服务端口（默认 8084） |
| `server.undertow.*` | Undertow 容器参数 |
| `server.ssl.*` | HTTPS 证书配置（默认关闭） |
| `spring.threads.virtual` | 虚拟线程开关（默认开启，JDK 21 新特性） |
| `spring.datasource.dynamic.*` | dynamic-datasource 多数据源配置 |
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
| `message.*` | 消息推送配置（开关、传输方式、路径） |
| `aliyun.*` | 阿里云 AccessKey |
| `deepseek.*` | AI 模型配置 |
| `tencendw.*` | 腾讯地图 Key/URL |
| `captcha.*` | 验证码类型/长度配置 |
| `mybatis-plus.*` | ORM 与 SQL 日志 |
| `thread-pool.*` | 异步线程池（虚拟线程开启时关闭） |
| `xss.*` | XSS 过滤开关与排除路径 |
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

> 说明：仓库未内置 SQL 脚本，业务表结构（用户表、日志表、消息表、地区表、房价表等）需根据各模块 Mapper 自行创建。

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
- **Auth** — 认证接口（密码登录、短信登录）
- **user** — 业务接口（用户管理、跨语言调用）
- **captcha** — 验证码接口
- **systemApi** — 系统接口（短信、邮件、AI、定位、上传、MQ、消息推送、限流示例）
- **systemLog** — 日志接口（系统日志、事件日志查询）
- **mcp** — MCP 数据库工具接口
- **baseData** — 基础数据接口（地区行政区划、房价查询）

---

## 目录导航

| 想找什么 | 文件位置 |
|---------|---------|
| 统一返回体 | `common/common-core/.../core/domain/R.java` |
| 全局异常处理 | `common/common-web/.../handler/GlobalExceptionHandler.java` |
| Sa-Token 路由白名单 | `system/.../config/SaTokenConfig.java` |
| Sa-Token 认证异常处理 | `common/common-satoken/.../handler/SaTokenExceptionHandler.java` |
| 登录入口（密码） | `auth/.../controller/PasswordLoginController.java` |
| 登录入口（短信） | `auth/.../controller/SmsLoginController.java` |
| Sa-Token 核心配置 | `common/common-satoken/.../config/SaTokenConfiguration.java` |
| 登录助手 | `common/common-satoken/.../utils/LoginHelper.java` |
| 用户 CRUD | `modules/user/.../controller/UserController.java` |
| AI 对话接口 | `modules/system-api/.../controller/ChatController.java` |
| 验证码接口 | `modules/captcha/.../controller/` |
| 短信接口 | `modules/system-api/.../controller/SmsController.java` |
| 邮件接口 | `modules/system-api/.../controller/MailController.java` |
| IP 定位接口 | `modules/system-api/.../controller/IPController.java` |
| 腾讯地图定位接口 | `modules/system-api/.../controller/LocationController.java` |
| 文件上传接口 | `modules/system-api/.../controller/FileUploadController.java` |
| RocketMQ 示例 | `modules/system-api/.../controller/MessageSendController.java` |
| 系统日志接口 | `modules/system-log/.../controller/SystemLogController.java` |
| 事件日志接口 | `modules/system-log/.../controller/EventLogController.java` |
| MCP 数据库工具 | `modules/mcp/.../controller/TableController.java` |
| 基础数据接口 | `modules/base-data/.../controller/` |
| 操作日志注解 | `common/common-log/.../annotation/Log.java` |
| 分布式锁 | `@Lock4j` 注解（lock4j-redisson-starter） |
| 接口限流 | `common/common-ratelimiter/.../annotation/RateLimiter.java` |
| 幂等性防重 | `common/common-idempotent/.../annotation/RepeatSubmit.java` |
| 加密工具汇总 | `common/common-core/.../utils/encrypt/EncryptUtils.java` |
| Redis 工具 | `common/common-redis/.../utils/RedisUtils.java` |
| IP 定位工具 | `common/common-core/.../utils/ip/AddressUtils.java` |
| 布隆过滤器 | `common/common-redis/.../bloomFilter/BloomFilterUtil.java` |
| Excel 工具 | `common/common-excel/.../utils/ExcelUtil.java` |
| XSS 过滤 | `common/common-web/.../filter/XssFilter.java` |
| MyBatis-Plus 增强 | `common/common-mybatisPlus/.../mapper/BaseMapperPlus.java` |
| 虚拟线程工具 | `common/common-thread/.../utils/VirtualThreadUtils.java` |
| 消息推送工具 | `common/common-push/.../helper/PushHelper.java` |
| JSON 序列化 | `common/common-json/.../config/JacksonConfig.java` |
| 主启动类 | `auth/.../SaTokenApplication.java` |
| 主配置文件 | `auth/src/main/resources/application.yml` |

---

## 许可证

本项目基于 [MIT License](./LICENSE) 开源。