# 【Knife4j 4.5.0 + Spring Boot 3.5.3】全网唯一最新解决 Swagger 配置与版本兼容问题！！！

------

> ## 一、截至为止兼容版本

### Knife4j 4.5.0

- 底层依赖 Swagger 兼容版本：

  ```
  springdoc-openapi-starter-webmvc-ui 2.3.0
  ```

### Spring Boot 3.x.x + 开始

- 只支持 OpenAPI3 规范 （截至至今）

> ## 二、报错内容与截图

### 1. Knife4j 异常

[Knife4j 接口文档：http://localhost:8080/doc.html#/home](http://localhost:8080/doc.html#/home)

![img](https://i-blog.csdnimg.cn/direct/9b13e9e851e948acab38f3756b0bf429.png)

解析不到内容

------

### 2. Swagger UI 异常 

[Swagger UI：http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)

![img](https://i-blog.csdnimg.cn/direct/37a381a5c72841d5a9333decb318bd8a.png)

**报错提示内容**：

```java
Unable to render this definition

The provided definition does not specify a valid version field.

Please indicate a valid Swagger or OpenAPI version field. Supported version fields are swagger: "2.0" and those that match openapi: 3.x.y (for example, openapi: 3.1.0).
```

------

### 3. JSON 外部工具 api-docs 异常 

[JSON 外部工具API： localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)

**注意**：这里做了返回通用统一返回DTO格式！

![img](https://i-blog.csdnimg.cn/direct/ad3439e81621496bb3ba2d344a6520ee.png)

**异常**：

```java
{
    "code": 500,
    "msg": "Handler dispatch failed: java.lang.NoSuchMethodError: 'java.util.List org.springdoc.core.properties.SpringDocConfigProperties.getGroupConfigs()'",
    "data": null
}
```

------

### 4. 后端控制台异常内容

```java
jakarta.servlet.ServletException: Handler dispatch failed: java.lang.NoSuchMethodError: 'java.util.List org.springdoc.core.properties.SpringDocConfigProperties.getGroupConfigs()'
	at org.springframework.web.servlet.DispatcherServlet.doDispatch(DispatcherServlet.java:1104) ~[spring-webmvc-6.2.8.jar:6.2.8]
	at org.springframework.web.servlet.DispatcherServlet.doService(DispatcherServlet.java:979) ~[spring-webmvc-6.2.8.jar:6.2.8]
	at org.springframework.web.servlet.FrameworkServlet.processRequest(FrameworkServlet.java:1014) ~[spring-webmvc-6.2.8.jar:6.2.8]
	at org.springframework.web.servlet.FrameworkServlet.doGet(FrameworkServlet.java:903) ~[spring-webmvc-6.2.8.jar:6.2.8]
	at jakarta.servlet.http.HttpServlet.service(HttpServlet.java:564) ~[tomcat-embed-core-10.1.42.jar:6.0]
	at org.springframework.web.servlet.FrameworkServlet.service(FrameworkServlet.java:885) ~[spring-webmvc-6.2.8.jar:6.2.8]
	at jakarta.servlet.http.HttpServlet.service(HttpServlet.java:658) ~[tomcat-embed-core-10.1.42.jar:6.0]
	at org.apache.catalina.core.ApplicationFilterChain.internalDoFilter(ApplicationFilterChain.java:195) ~[tomcat-embed-core-10.1.42.jar:10.1.42]
	at org.apache.catalina.core.ApplicationFilterChain.doFilter(ApplicationFilterChain.java:140) ~[tomcat-embed-core-10.1.42.jar:10.1.42]
	at org.apache.tomcat.websocket.server.WsFilter.doFilter(WsFilter.java:51) ~[tomcat-embed-websocket-10.1.42.jar:10.1.42]
	at org.apache.catalina.core.ApplicationFilterChain.internalDoFilter(ApplicationFilterChain.java:164) ~[tomcat-embed-core-10.1.42.jar:10.1.42]
	at org.apache.catalina.core.ApplicationFilterChain.doFilter(ApplicationFilterChain.java:140) ~[tomcat-embed-core-10.1.42.jar:10.1.42]
	at org.springframework.web.filter.RequestContextFilter.doFilterInternal(RequestContextFilter.java:100) ~[spring-web-6.2.8.jar:6.2.8]
	at org.springframework.web.filter.OncePerRequestFilter.doFilter(OncePerRequestFilter.java:116) ~[spring-web-6.2.8.jar:6.2.8]
	at org.apache.catalina.core.ApplicationFilterChain.internalDoFilter(ApplicationFilterChain.java:164) ~[tomcat-embed-core-10.1.42.jar:10.1.42]
	at org.apache.catalina.core.ApplicationFilterChain.doFilter(ApplicationFilterChain.java:140) ~[tomcat-embed-core-10.1.42.jar:10.1.42]
	at org.springframework.web.filter.FormContentFilter.doFilterInternal(FormContentFilter.java:93) ~[spring-web-6.2.8.jar:6.2.8]
	at org.springframework.web.filter.OncePerRequestFilter.doFilter(OncePerRequestFilter.java:116) ~[spring-web-6.2.8.jar:6.2.8]
	at org.apache.catalina.core.ApplicationFilterChain.internalDoFilter(ApplicationFilterChain.java:164) ~[tomcat-embed-core-10.1.42.jar:10.1.42]
	at org.apache.catalina.core.ApplicationFilterChain.doFilter(ApplicationFilterChain.java:140) ~[tomcat-embed-core-10.1.42.jar:10.1.42]
	at org.springframework.web.filter.CharacterEncodingFilter.doFilterInternal(CharacterEncodingFilter.java:201) ~[spring-web-6.2.8.jar:6.2.8]
	at org.springframework.web.filter.OncePerRequestFilter.doFilter(OncePerRequestFilter.java:116) ~[spring-web-6.2.8.jar:6.2.8]
	at org.apache.catalina.core.ApplicationFilterChain.internalDoFilter(ApplicationFilterChain.java:164) ~[tomcat-embed-core-10.1.42.jar:10.1.42]
	at org.apache.catalina.core.ApplicationFilterChain.doFilter(ApplicationFilterChain.java:140) ~[tomcat-embed-core-10.1.42.jar:10.1.42]
	at org.apache.catalina.core.StandardWrapperValve.invoke(StandardWrapperValve.java:167) ~[tomcat-embed-core-10.1.42.jar:10.1.42]
	at org.apache.catalina.core.StandardContextValve.invoke(StandardContextValve.java:90) ~[tomcat-embed-core-10.1.42.jar:10.1.42]
	at org.apache.catalina.authenticator.AuthenticatorBase.invoke(AuthenticatorBase.java:483) ~[tomcat-embed-core-10.1.42.jar:10.1.42]
	at org.apache.catalina.core.StandardHostValve.invoke(StandardHostValve.java:116) ~[tomcat-embed-core-10.1.42.jar:10.1.42]
	at org.apache.catalina.valves.ErrorReportValve.invoke(ErrorReportValve.java:93) ~[tomcat-embed-core-10.1.42.jar:10.1.42]
	at org.apache.catalina.core.StandardEngineValve.invoke(StandardEngineValve.java:74) ~[tomcat-embed-core-10.1.42.jar:10.1.42]
	at org.apache.catalina.connector.CoyoteAdapter.service(CoyoteAdapter.java:344) ~[tomcat-embed-core-10.1.42.jar:10.1.42]
	... 37 common frames omitted
运行
```

> ## 三、解决兼容问题

### 调试发现问题： 

#### 1. 依赖兼容问题

最终调试测试发现，Knife4j 4.5.0 使用的依赖 springdoc-openapi-starter-webmvc-ui 2.3.0 和 Spring Boot 3.x.x 版本不匹配，最终测试只有 springdoc-openapi-starter-webmvc-ui 2.8.9 + 截至目前2025/7/9 最新版的是适配的。

#### 2. Knife4j 配置问题

不管是官方配置，还是网络上配置，还是AI自动大数据生成，都在配置文件中加了：

```java
knife4j:
  enable: true
```

居然一个不起眼的配置就会完全错误，其实 Knife4j 已经被开启了，截至 2025/7/9 我们不要加这个 ***\*enable: true\**** 配置选项，或直接设置为 ***\*enable: false\****。

------

### Maven 依赖覆盖

**注意**：本人的架构项目是多模块项目，需要版本管理覆盖，单模块自行决策。

#### 1. 父 pom.xml

**注意**： 参考复制到指定为止即可。

```XML
	<properties>
		<!-- knife4j swagger 文档版本 -->
		<knife4j.version>4.5.0</knife4j.version>
		<!-- swagger ui 文档版本 -->
		<springdoc-openapi.version>2.8.9</springdoc-openapi.version>
	</properties>

    <dependencyManagement>
        <dependencies>
            <!-- knife4j swagger -->
            <dependency>
                <groupId>com.github.xiaoymin</groupId>
                <artifactId>knife4j-openapi3-jakarta-spring-boot-starter</artifactId>
                <version>${knife4j.version}</version>
            </dependency>
            <!-- springdoc (覆盖 knife4j 版本) -->
            <dependency>
                <groupId>org.springdoc</groupId>
                <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
                <version>${springdoc-openapi.version}</version>
            </dependency>
        </dependencies>
    </dependencyManagement>
```

#### 2. yml 配置文件 knife4j enable

 enable 先显示设置 false，未来如果版本变化需要显示时就设置 true 即可

```java
knife4j:
  enable: false
  setting:
    language: zh_cn
```

#### 3. 刷新 Maven 依赖**查看**版本验证覆盖

![img](https://i-blog.csdnimg.cn/direct/952b460f18554002964915b12ff98b03.png)

```java
com.github.xiaoymin:knife4j-openapi3-jakarta-spring-boot-starter:4.5.0
----> org.springdoc:springdoc-openapi-starter-webmvc-ui:2.8.9
----> ----> org.springdoc:springdoc-openapi-starter-webmvc-api:2.8.9
```

------

####  4. 启动项目验证成功

Knife4j：

![img](https://i-blog.csdnimg.cn/direct/7ecde2961f37458ab031dc8138d8bd1f.png)

Swagger UI ：

![img](https://i-blog.csdnimg.cn/direct/3f77ec73d4af48ffb342377d42bc5c93.png)

 api-docs ：

![img](https://i-blog.csdnimg.cn/direct/04be128186b64756bbde76cd07543b87.png)



 