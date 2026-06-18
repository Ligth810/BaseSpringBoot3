---

# SaTokenModules 项目脚手架介绍

## 📖 项目概述

**SaTokenModules** 是一个基于 **Spring Boot 3.3.0 + JDK 22** 的多模块权限管理脚手架，采用前后端分离架构，集成了 Sa-Token 权限认证、MyBatis-Plus ORM、DeepSeek AI 大模型、阿里云短信/OSS、邮箱服务、加解密工具等常用开发组件，开箱即用，适合快速搭建企业级后端服务。

## 🏗️ 技术栈

| 分类 | 技术 | 版本 |
|------|------|------|
| 基础框架 | Spring Boot | 3.3.0 |
| JDK | Java | 22 |
| 权限认证 | Sa-Token | 1.44.0 |
| ORM | MyBatis-Plus | 3.5.5 |
| 缓存 | Redis (Lettuce) | — |
| JWT | java-jwt | 4.4.0 |
| 数据库 | MySQL | — |
| 接口文档 | Knife4j + SpringDoc | 4.4.0 / 2.2.0 |
| 工具类 | Hutool | 5.8.38 |
| AI 模型 | DeepSeek Spring Boot Starter | 1.4.3 |
| 云服务 | 阿里云 OSS / 短信 | 3.17.4 / 2.0.0 |
| 邮件 | javax.mail | 1.6.2 |
| 加密 | BCrypt / SM4 / AES / RSA / MD5 | — |
| Excel | EasyExcel | 3.3.4 |
| 模板引擎 | Velocity / FreeMarker / Thymeleaf | — |
| 验证码 | Kaptcha | 2.3.2 |

## 📁 模块结构

```
SaTokenModules/                         # 父工程（聚合 POM）
├── common/                             # 公共工具模块（核心工具类）
├── system/                             # 系统配置模块（全局异常/配置）
├── api/                                # 基础 API 模块（验证码/短信/邮件/上传等通用接口）
├── modules/                            # 业务模块聚合
│   ├── auth/                           # 认证登录模块（启动模块）
│   └── user/                           # 用户业务模块
├── doc/                                # 文档说明
└── pom.xml                             # 父 POM（统一依赖管理）
```

### 模块依赖关系

```
auth (启动模块) ──┐
                   ├─> api ──> common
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
| `captcha/` | Kaptcha 加减法验证码配置 |
| `deepseek/` | DeepSeek AI 配置 + WebClient 配置 |
| `domain/` | 统一响应体 `R` / `Result`、业务异常 `ServiceException` |
| `email/` | 邮件配置、属性类、邮件发送工具、业务类型枚举 |
| `encrypt/` | 加解密工具：AES / MD5 / RSA / SM4 |
| `enums/` | 通用枚举：状态码 `CodeEnum`、消息 `MsgEnum` |
| `file/` | 文件工具、MIME 类型、Servlet 工具 |
| `jwt/` | JWT 工具类（与 Sa-Token 配合使用） |
| `knife4j/` | Knife4j 接口文档配置 |
| `mybatisPlus/` | MP 配置、增强 BaseMapper、分页参数 |
| `saToken/` | Sa-Token 配置 + 登录用户 `LoginUserDo` 领域对象 |
| `sms/` | 阿里云短信配置、AccessKey 属性、短信发送助手 |
| `upload/` | 阿里云 OSS 文件上传工具 |
| `utils/` | 通用工具：Bean 拷贝、JSON、Spring 上下文、SQL、字符串、线程本地、UUID 等 |

### 2. system — 系统配置模块

**位置**: `system/src/main/java/com/example/system/`

| 子包 | 说明 |
|------|------|
| `config/SaTokenConfig.java` | Sa-Token 权限拦截路由配置 |
| `exception/SaTokenExceptionHandler.java` | Sa-Token 异常统一处理 |
| `exception/ServiceExceptionHandler.java` | 业务异常全局处理 |

### 3. api — 基础接口模块

**位置**: `api/src/main/java/com/example/api/`

| 子包 | Controller | 功能 |
|------|-----------|------|
| `captcha/` | `CalculateCaptchaController` | 加减法验证码生成 |
| | `CircleCaptchaController` | 圆圈干扰验证码 |
| | `LineCaptchaController` | 线段干扰验证码 |
| | `ShearCaptchaController` | 扭曲干扰验证码 |
| `sms/` | `SmsController` | 短信验证码发送 |
| `email/` | `EmailController` | 邮箱验证码发送 |
| `upload/` | `FileUploadController` | 文件上传（阿里云 OSS） |

### 4. modules/auth — 认证登录模块

**位置**: `modules/auth/src/main/java/com/example/auth/`

- **启动类**: `SaTokenApplication.java`
- **Controller**:
    - `PasswordLoginController` — 账号密码登录
    - `SmsLoginController` — 短信验证码登录
- **Dto**: `PasswordLoginDto`, `PhoneLoginDto`
- **Service**: 密码登录服务、短信登录服务

### 5. modules/user — 用户业务模块

**位置**: `modules/user/src/main/java/com/example/user/`

| 组件 | 说明 |
|------|------|
| `UserController` | 用户 CRUD 接口 |
| `CalculateController` | 调用 Python FastAPI 服务（示例跨语言调用） |
| `ChatController` | DeepSeek AI 对话接口 |
| `UserMapper` | 用户数据访问层 |
| `UserDo` | 用户领域对象 |
| `AIService` | DeepSeek 聊天服务接口 |
| `PythonService` | FastAPI 调用服务 |
| `PasswordLoginUtil / PhoneLoginUtil` | 登录业务工具类 |

## 🔐 权限认证（Sa-Token）

脚手架已预置 Sa-Token + JWT + Redis 方案：

```yaml
sa-token:
  token-name: satoken
  timeout: 2592000        # 30 天有效期
  is-concurrent: true     # 允许同账号多地登录
  is-share: false         # 每次登录生成新 token
  token-style: uuid
  jwt-secret-key-enabled: true   # 启用 JWT 签名
```

- **登录用户模型**: `LoginUserDo` 封装用户信息
- **Redis 存储**: token 存储于 Redis，支持分布式会话
- **权限控制**: 可通过 `SaTokenConfig` 配置路由拦截白名单

## 🗄️ 数据库与 ORM

- **MyBatis-Plus** 作为 ORM 框架
- **逻辑删除** 字段 `deleted`（0=未删除，1=已删除）
- **主键自增** 策略 `id-type: auto`
- **下划线转驼峰** 自动映射
- 提供增强版 `BaseMapperPlus` 统一通用 Mapper
- 提供 `PageParam` 分页参数基类

## 🔒 加密算法

内置多种加解密工具，满足不同安全场景：

| 算法 | 工具类 | 用途 |
|------|--------|------|
| **AES** | `AESUtils` / `AESEncrypt` | 对称加密，支持配置密钥/IV |
| **MD5** | `Md5Util` | 不可逆散列 |
| **RSA** | `RsaUtil` / `RsaUtils` | 非对称加密、签名验签 |
| **SM4** | `Sm4Utils` | 国密对称加密（BouncyCastle） |
| **BCrypt** | jBCrypt | 密码哈希存储 |

## ✉️ 三方服务

### 短信（阿里云）
```
aliyun:
  accessKeyId: your-key
  accessKeySecret: your-secret
```

### 邮件（QQ 邮箱 SMTP）
```
spring.mail.host: smtp.qq.com
spring.mail.port: 465 (SSL)
```

### 对象存储（阿里云 OSS）
通过 `AliOssUtil` 实现文件上传

### DeepSeek AI 对话
```
deepseek:
  api-key: your-key
  base-url: https://api.deepseek.com/v1
  model: deepseek-chat
```

## 📄 接口文档

- **Knife4j + SpringDoc OpenAPI 3**
- 访问地址: `http://localhost:8084/doc.html`
- 按模块分组: `api` / `Auth` / `user`
- Swagger UI: `http://localhost:8084/swagger-ui.html`

## 📝 配置文件说明

**核心配置文件**: `modules/auth/src/main/resources/application.yml`

| 配置项 | 说明 |
|--------|------|
| `server.port: 8084` | 服务端口 |
| `spring.datasource.*` | MySQL 连接 |
| `spring.data.redis.*` | Redis 连接（Sa-Token 存储） |
| `spring.servlet.multipart.*` | 文件上传大小限制 |
| `spring.mail.*` | 邮件服务 |
| `springdoc.*` / `knife4j.*` | 接口文档 |
| `sa-token.*` | 权限认证 |
| `aes.encryption.*` | AES 密钥配置 |
| `aliyun.*` | 阿里云 AccessKey |
| `deepseek.*` | AI 模型配置 |
| `logging.*` | 日志输出路径 |

## 🚀 快速开始

### 环境要求
- **JDK 22** 或更高
- **Maven 3.6+**
- **MySQL 8.0+**
- **Redis 6.0+**

### 启动步骤
1. **修改配置** — 编辑 `modules/auth/src/main/resources/application.yml` 中的数据库/Redis/阿里云密钥
2. **初始化数据库** — 创建数据库 `bishe`（或修改配置中的数据库名），导入用户表结构
3. **编译项目**
   ```bash
   mvn clean install
   ```
4. **启动应用**
   ```bash
   cd modules/auth
   mvn spring-boot:run
   ```
   或直接运行 `SaTokenApplication.java` 主类
5. **访问接口文档** — 浏览器打开 `http://localhost:8084/doc.html`

## 🎯 脚手架特色总结

| 能力 | 说明 |
|------|------|
| 🔐 **开箱即用的权限认证** | Sa-Token + JWT + Redis，零编码实现登录态管理 |
| 📦 **多模块解耦设计** | common/api/system/modules 分层清晰，职责明确 |
| 🤖 **AI 大模型集成** | 内置 DeepSeek 对话能力，快速搭建 AI 应用 |
| ✉️ **丰富的消息渠道** | 短信 / 邮箱 / 验证码 一站式支持 |
| 🔒 **多套加密方案** | AES/RSA/SM4/MD5/BCrypt 覆盖主流场景 |
| ☁️ **云服务对接** | 阿里云 OSS 文件存储 + 短信服务 |
| 📄 **完善的文档工具** | Knife4j 分组展示各模块接口 |
| ⚙️ **响应式能力** | 集成 WebFlux，支持异步调用 |
| 📊 **Excel 支持** | EasyExcel 实现导入导出 |
| 🐍 **跨语言调用示例** | 内置 Python FastAPI 调用示例 |

## 📌 目录导航速查

| 想找什么 | 文件位置 |
|---------|---------|
| 统一返回体 | `common/domain/R.java` |
| 全局异常处理 | `system/exception/ServiceExceptionHandler.java` |
| 登录入口 | `auth/controller/PasswordLoginController.java` |
| Sa-Token 配置 | `common/saToken/config/SaTokenConfiguration.java` |
| 路由权限配置 | `system/config/SaTokenConfig.java` |
| 用户 CRUD | `user/controller/UserController.java` |
| DeepSeek 聊天 | `user/controller/ChatController.java` |
| AI 服务实现 | `user/service/impl/AIServiceImpl.java` |
| 启动类 | `auth/SaTokenApplication.java` |
| 主配置文件 | `auth/src/main/resources/application.yml` |

---

> **说明**: 这是一个面向后端开发的模块化脚手架，适合作为毕业设计项目或中小型项目的基础框架。您可以根据实际业务需求，在 `modules/` 下继续添加新的业务模块（如 `order`、`product` 等），复用 `common` 中的公共能力即可快速开发。
        