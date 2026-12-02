# demo — Spring Boot 2.7 + DDD 多模块工程

基于 Spring Boot 2.7.18 的 DDD 分层多模块示例工程，包含两套公共依赖包（common、domain）与 user 服务（user + user-sdk），实现统一返回格式、全局异常处理、JWT 登录校验（HandlerInterceptor 模式）、MyBatis-Plus 基础能力与 BCrypt 密码加密。

## 1. 技术栈

| 组件 | 版本 |
| --- | --- |
| JDK | 1.8 |
| Spring Boot | 2.7.18（Spring Boot 2.x 最后版本） |
| Spring Cloud | 2021.0.9（OpenFeign 3.1.9） |
| MyBatis-Plus | 3.5.5 |
| MySQL Connector/J | 8.0.33（com.mysql:mysql-connector-j） |
| JJWT | 0.9.1 |
| spring-security-crypto | 5.7.11（仅 BCrypt） |
| H2 | 2.1.214（local/test 档） |
| Lombok | 1.18.30 |

## 2. 模块与职责

~~~ 
demo
├─ common
│  ├─ common-core        统一 Result/PageResult、异常体系、PasswordEncoder、BizAssert
│  ├─ common-web         全局异常处理、统一返回兜底（ResultResponseAdvice）、Jackson 配置
│  ├─ common-auth        JWT 签发/解析、登录拦截器、UserContext、BCrypt 实现
│  └─ common-mybatis     MyBatis-Plus 分页插件与 createTime/updateTime 自动填充
├─ domain
│  ├─ domain-common      BaseEntity、BaseEnum、BaseRepository
│  └─ domain-base        biz_user 领域模型、UserRepository、UserDomainService、用户枚举
└─ user-service
   ├─ user-sdk           Feign 客户端接口 + 请求/响应 DTO（供其他服务依赖）
   └─ user              接口层、应用层、基础设施层与启动类
~~~

common 三个 Web/ORM 相关模块通过 META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports 自动装配，业务服务只需引入依赖即可获得能力。

user 服务内部采用 DDD 分层：

- interfaces：UserController，只做参数接收与 Result 包装；
- application：UserApplicationService 编排用例，UserAssembler 完成领域对象到 DTO 的转换；
- domain（domain-base）：User 聚合、UserRepository 接口、UserDomainService 业务规则；
- infrastructure：UserMapper、UserRepositoryImpl、DomainConfig、AdminUserInitializer。

## 3. 数据库

表名统一 biz_ 前缀，用户表为 biz_user：

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | BIGINT | 主键，自增 |
| name | VARCHAR(64) | 登录名称，唯一 |
| real_name | VARCHAR(64) | 真实名称 |
| password | VARCHAR(100) | BCrypt 密文 |
| phone | VARCHAR(20) | 手机号，唯一 |
| user_type | TINYINT | 1 管理员，2 普通用户 |
| email | VARCHAR(128) | 邮箱 |
| third_party_id | VARCHAR(64) | 第三方平台标识（预留） |
| org_id | BIGINT | 组织 ID |
| avatar | VARCHAR(255) | 头像地址 |
| status | TINYINT | 1 正常，0 禁用 |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |
| deleted | TINYINT | 逻辑删除，0 未删除，1 已删除 |

MySQL 建库建表脚本：db/schema-mysql.sql（数据库名 biz_demo，可自行调整）。

### 连接虚拟机中的 MySQL

application.yml 中已生成配置模板，只需填写两处 TODO：

~~~yaml
spring:
  datasource:
    url: jdbc:mysql://127.0.0.1:3306/biz_demo?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
    username: root
    password: root
~~~

- 将 127.0.0.1 改为虚拟机 IP（确保虚拟机 3306 端口可访问、账号具备 biz_demo 权限）；
- 修改 username/password；
- 或在启动时用 --spring.datasource.url/--spring.datasource.username/--spring.datasource.password 覆盖。

启动前请先在 MySQL 中执行 db/schema-mysql.sql。

## 4. 快速开始

### 4.1 本地 H2 启动（无需 MySQL）

~~~powershell
mvn -DskipTests package
java -jar user-service/user/target/user-1.0.0-SNAPSHOT.jar --spring.profiles.active=local
~~~

local 档使用 H2 内存库，并自动初始化表结构与 admin/123456 账号。

### 4.2 MySQL 启动

填写 application.yml 的 TODO 后：

~~~powershell
mvn -DskipTests package
java -jar user-service/user/target/user-1.0.0-SNAPSHOT.jar
~~~

### 4.3 构建提示

若本机 Maven 仓库（如 D:\work\maven\Repository）不可写，可使用工程内仓库：

~~~powershell
mvn -B -DskipTests '-Dmaven.repo.local=E:\code\workspace\demo\.m2repo' package
~~~

Windows PowerShell 下 -D 参数建议用单引号包裹，避免被拆分。.m2repo 已在 .gitignore 中排除。

## 5. 接口清单（前缀 /v1）

| 方法 | 路径 | 鉴权 | 说明 |
| --- | --- | --- | --- |
| POST | /v1/users/register | 匿名 | 注册 |
| POST | /v1/users/login | 匿名 | 登录，返回 JWT |
| GET | /v1/users/me | 需登录 | 当前登录用户 |
| GET | /v1/users | 需登录 | 分页查询（current、size、keyword） |
| GET | /v1/users/{id} | 需登录 | 按 ID 查询 |

### 5.1 注册

~~~powershell
$body = '{"name":"tom","realName":"汤姆","password":"123456","phone":"13800000001","email":"tom@example.com","orgId":1001,"avatar":"https://example.com/a.png"}'
Invoke-RestMethod -Method Post -Uri http://127.0.0.1:8081/v1/users/register -ContentType 'application/json; charset=utf-8' -Body ([Text.Encoding]::UTF8.GetBytes($body))
~~~

### 5.2 登录

~~~powershell
$login = '{"name":"tom","password":"123456"}'
$result = Invoke-RestMethod -Method Post -Uri http://127.0.0.1:8081/v1/users/login -ContentType 'application/json; charset=utf-8' -Body ([Text.Encoding]::UTF8.GetBytes($login))
$token = $result.data.token
~~~

### 5.3 当前用户

~~~powershell
Invoke-RestMethod -Method Get -Uri http://127.0.0.1:8081/v1/users/me -Headers @{ Authorization = "Bearer $token" }
~~~

### 5.4 分页

~~~powershell
Invoke-RestMethod -Method Get -Uri 'http://127.0.0.1:8081/v1/users?current=1&size=10&keyword=tom' -Headers @{ Authorization = "Bearer $token" }
~~~

## 6. 统一返回与错误码

成功：

~~~json
{ "code": 200, "message": "success", "data": { }, "timestamp": 1700000000000 }
~~~

失败示例（未登录）：

~~~json
{ "code": 401, "message": "未登录或登录已过期", "data": null, "timestamp": 1700000000000 }
~~~

| code | HTTP | 说明 |
| --- | --- | --- |
| 200 | 200 | 成功 |
| 400 | 400 | 参数错误/校验失败 |
| 401 | 401 | 未登录或登录过期 |
| 403 | 403 | 无权限/账号禁用 |
| 404 | 404 | 资源不存在 |
| 405 | 405 | 请求方法不支持 |
| 500 | 500 | 系统异常（不返回内部细节） |
| 1001 | 409 | 用户名已存在 |
| 1002 | 409 | 手机号已注册 |
| 1003 | 401 | 用户名或密码错误 |
| 1004 | 403 | 账号已被禁用 |
| 1005 | 404 | 用户不存在 |

异常统一由 common-web 的 GlobalExceptionHandler 处理；未显式返回 Result 的 JSON 接口由 ResultResponseAdvice 兜底包装，可用 @RawResult 关闭；文件/字符串等特殊返回不会误包装。

## 7. 登录认证

- 登录成功后服务端签发 HS256 JWT，subject 为用户 ID，claim 包含 name、realName，默认有效期 7200 秒；
- 客户端请求头携带 Authorization: Bearer <token>；
- common-auth 的 AuthInterceptor 在 preHandle 中解析 token 并写入 UserContext，afterCompletion 清理 ThreadLocal；
- 免登录路径由 auth.exclude-paths 配置（默认登录/注册/error），也可在类或方法上使用 @Anonymous；
- 生产环境务必覆盖 auth.jwt.secret（长度不少于 32 字节），默认值仅用于演示。

## 8. user-sdk（Feign）

其他服务接入：

~~~xml
<dependency>
    <groupId>com.demo</groupId>
    <artifactId>user-sdk</artifactId>
    <version>1.0.0-SNAPSHOT</version>
</dependency>
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-openfeign</artifactId>
</dependency>
~~~

~~~java
@EnableFeignClients(basePackages = "com.demo.user.sdk")
@SpringBootApplication
public class ConsumerApplication { }
~~~

注入 com.demo.user.sdk.api.UserFeignClient 即可调用 register/login/currentUser/getById/page，返回统一 Result；currentUser 需要在 Feign RequestInterceptor 中透传 Authorization 头。

SDK 只把 spring-cloud-openfeign-core 声明为 optional，不强制引入 Ribbon 等运行时。

## 9. 测试

~~~powershell
mvn test
~~~

包含：

- UserDomainServiceTest：领域规则（用户名/手机号唯一、密码校验、禁用账号、BCrypt 加密）；
- UserApiIntegrationTest：注册/重复注册/登录/错误密码/未登录 401/当前用户/参数校验/分页上限/404/统一返回包装（H2 内存库）。

测试使用 H2，不需要 MySQL。

## 10. 说明

- 领域实体直接复用 MyBatis-Plus 注解（实体即持久化模型），以减少 PO/Converter 双层映射；如需严格隔离可在基础设施层扩展。
- JWT 为无状态方案，未引入 Redis；仅演示单服务，未引入注册中心/网关。
- 未包含 Swagger、Actuator、RBAC、第三方登录完整流程。
