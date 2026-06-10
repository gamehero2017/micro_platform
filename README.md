# micro_platform

基于 **Spring Boot 3** 与 **Spring Cloud** 的企业级微服务平台，提供统一认证授权、用户权限管理、API 网关、服务监控及一系列公共能力组件，适用于快速搭建后台管理系统与微服务业务。

[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](LICENSE)

> 英文说明见 [README.en.md](README.en.md)

---

## 技术栈

| 类别 | 技术 |
|------|------|
| 基础框架 | Java 17、Spring Boot 3.5.5、Spring Cloud 2025.0.0 |
| 微服务组件 | Spring Cloud Alibaba 2023.0.3.3、Nacos（注册 / 配置中心） |
| 网关 | Spring Cloud Gateway（WebFlux）、Redis Reactive、Caffeine 负载均衡缓存 |
| 认证授权 | Spring Authorization Server、Spring Security OAuth2 |
| 持久层 | MyBatis-Plus 3.5.12、MySQL 9.x、Dynamic DataSource |
| 缓存 | Redis |
| 服务调用 | OpenFeign、Sentinel 熔断限流 |
| 任务调度 | Quartz |
| 对象存储 | AWS S3 兼容 OSS（common_oss） |
| 分布式事务 | Seata 1.7.0（common_seata，可选） |
| 接口文档 | SpringDoc OpenAPI 3、Knife4j |
| 监控 | Spring Boot Actuator、Spring Boot Admin 3.5.2 |
| 工具库 | Hutool、Fastjson、EasyExcel、Jasypt（配置加解密） |

---

## 软件架构

```
micro_platform
├── gateway              # API 网关（8850）
├── auth                 # 认证授权中心（8852）
├── admin
│   ├── admin_api        # 实体、Feign 接口、VO 定义
│   ├── admin_biz        # 用户权限管理业务服务（8851）
│   └── admin_monitor    # Spring Boot Admin 监控服务端（8853）
└── common               # 公共模块
    ├── common_core          # 核心工具、常量、统一响应 R<T>
    ├── common_security      # OAuth2 资源服务器、Token 管理
    ├── common_feign         # Feign 封装、Sentinel 集成
    ├── common_mybatis       # MyBatis-Plus 自动填充、类型处理器
    ├── common_datasource    # 动态数据源
    ├── common_log           # 操作日志事件
    ├── common_swagger       # OpenAPI 文档自动配置
    ├── common_excel         # Excel 导入导出
    ├── common_oss           # 文件 / OSS 存储
    ├── common_xss           # XSS 防护
    ├── common_websocket     # WebSocket 消息分发
    └── common_seata         # Seata 分布式事务
```

### 服务调用关系

```mermaid
flowchart LR
    Client[客户端 / 前端] --> Gateway[gateway :8850]
    Gateway --> Auth[auth :8852]
    Gateway --> Admin[admin_biz :8851]
    Auth -->|Feign| Admin
    Admin -->|Feign| Auth
    Auth --> Nacos[(Nacos)]
    Admin --> Nacos
    Gateway --> Nacos
    Monitor[admin_monitor :8853] --> Nacos
    Auth --> Redis[(Redis)]
    Admin --> MySQL[(MySQL)]
    Admin --> Redis
```

- 所有可运行服务均注册至 **Nacos**，业务配置通过 Nacos Config 集中管理。
- **auth** 通过 Feign 从 **admin_biz** 拉取 OAuth 客户端信息与用户数据。
- **gateway** 作为统一入口，负责路由转发、请求头清洗、路径前缀剥离及接口文档聚合。

---

## 可运行服务

| 服务 | 应用名 | 默认端口 | 启动类 |
|------|--------|----------|--------|
| API 网关 | `micro-platform-gateway` | 8850 | `com.micro_platform.gateway.MicroGatewayApplication` |
| 用户权限管理 | `micro-platform-admin-biz` | 8851 | `com.micro_platform.admin.biz.MicroAdminApplication` |
| 认证授权中心 | `micro-platform-auth` | 8852 | `com.micro_platform.auth.MicroAuthApplication` |
| 监控中心 | `micro-platform-admin-monitor` | 8853 | `com.micro_platform.admin.monitor.MicroMonitorApplication` |

---

## 核心功能

### 认证授权（auth）

基于 **Spring Authorization Server** 实现 OAuth 2.1 认证服务器，支持以下授权模式：

| 模式 | grant_type | 说明 |
|------|------------|------|
| 密码模式 | `password` | 用户名密码登录，支持前端密码 AES 解密 |
| 授权码模式 | `authorization_code` | Freemarker 登录页 + 授权确认页 |
| 刷新令牌 | `refresh_token` | 刷新 Access Token |
| 客户端模式 | `client_credentials` | 服务间调用 |
| 短信登录 | `mobile` | 手机号 + 验证码 |

其他能力：

- 图形验证码（`/code/image`）
- Token 校验（`/token/check_token`）、在线 Token 分页查询与强制下线
- OAuth 客户端信息远程加载（来自 admin_biz，Redis 缓存）
- SSO 单点登出（`/oauth2/logout`）

### 用户权限管理（admin_biz）

提供完整的后台管理能力（RBAC）：

- **系统管理**：用户、角色、菜单、部门、岗位、字典、公共参数、OAuth 客户端
- **日志审计**：操作日志查询
- **文件管理**：基于 OSS 的文件上传与管理
- **定时任务**：Quartz 任务调度及执行日志
- **代码生成**：基于 Velocity 模板的多数据源代码生成器
- **系统信息**：服务器运行状态查询
- **Token 管理**：在线用户 Token 管理

### API 网关（gateway）

- 全局过滤器：清洗内部请求头 `from`、记录请求起始时间、StripPrefix 路径重写
- 基于客户端 IP 的限流 KeyResolver（配合 Redis 使用）
- 聚合各微服务 OpenAPI 文档（Knife4j / SpringDoc），监听 Nacos 实例变更自动刷新

### 监控中心（admin_monitor）

- 基于 **Spring Boot Admin Server** 聚合各服务 Actuator 端点
- 独立 Security 保护监控面板

---

## 环境要求

| 依赖 | 版本建议 | 说明 |
|------|----------|------|
| JDK | 17+ | 项目编译目标为 Java 17 |
| Maven | 3.8+ | 构建工具 |
| MySQL | 8.x / 9.x | 业务数据库 |
| Redis | 6.x+ | Token 存储、缓存、网关限流 |
| Nacos | 2.x | 服务注册与配置中心 |

---

## 快速开始

### 1. 克隆项目

```bash
git clone <repository-url>
cd micro_platform
```

### 2. 准备基础设施

1. 启动 Nacos、MySQL、Redis。
2. 在 MySQL 中创建业务数据库并导入初始化脚本（脚本需自行准备，仓库内未包含 SQL 文件）。
3. 在 Nacos 中创建以下配置文件（`dev` 环境示例）：

| Data ID | 说明 |
|---------|------|
| `application-dev.yml` | 全局公共配置（数据源、Redis、日志等） |
| `micro-platform-gateway-dev.yml` | 网关路由规则 |
| `micro-platform-auth-dev.yml` | 认证服务配置 |
| `micro-platform-admin-biz-dev.yml` | 管理业务服务配置 |
| `micro-platform-admin-monitor-dev.yml` | 监控服务配置 |

### 3. 修改 Nacos 地址（可选）

默认 Nacos 地址定义在根 `pom.xml` 的 `dev` Profile 中：

```xml
<nacos.server>192.168.6.15:8848</nacos.server>
<nacos.username>nacos</nacos.username>
<nacos.password>nacos</nacos.password>
```

本地开发时请修改为实际地址，或通过 Maven Profile 覆盖。

### 4. 编译

```bash
mvn clean install -DskipTests
```

### 5. 启动服务

建议按以下顺序启动：

1. `admin_biz`（8851）— 提供用户与客户端数据
2. `auth`（8852）— 依赖 admin_biz 的 Feign 接口
3. `gateway`（8850）— 统一入口
4. `admin_monitor`（8853）— 可选

各模块可通过 IDE 运行对应 `*Application` 主类，或在模块目录下执行：

```bash
# 示例：启动认证服务
cd auth
mvn spring-boot:run
```

---

## 接口文档

网关聚合文档默认地址：

```
http://127.0.0.1:8850/doc.html
```

OAuth2 Token 获取地址（经网关转发）：

```
POST http://127.0.0.1:8850/auth/oauth2/token
```

密码模式请求示例：

```bash
curl -X POST 'http://127.0.0.1:8850/auth/oauth2/token' \
  -H 'Authorization: Basic <client_base64>' \
  -H 'Content-Type: application/x-www-form-urlencoded' \
  -d 'grant_type=password&username=admin&password=<encrypted_password>&scope=server'
```

> 客户端 ID / Secret 及初始用户需在数据库中预先配置。

---

## 开发指南

### Maven Profile

| Profile | 说明 | 默认 |
|---------|------|------|
| `dev` | 开发环境，激活 `profiles.active=dev` | 是 |

### 代码格式化

项目集成了 Spring Java Format，可在根目录执行：

```bash
mvn spring-javaformat:apply
```

### 公共模块使用

| 注解 / 组件 | 用途 |
|-------------|------|
| `@EnableMicroDoc` | 启用 OpenAPI 文档 |
| `@EnableMicroFeignClients` | 启用 Feign 客户端扫描 |
| `@EnableMicroResourceServer` | 启用 OAuth2 资源服务器 |
| `@Inner` | 标记内部接口，跳过鉴权 |
| `R<T>` | 统一 API 响应包装 |

### 新增微服务

1. 在根 `pom.xml` 的 `<modules>` 中添加模块。
2. 引入所需 `common_*` 依赖。
3. 配置 `application.yml` 中的 Nacos 地址与应用名。
4. 在 Nacos 网关路由配置中添加转发规则。
5. 在 Nacos 注册实例的 metadata 中设置 `spring-doc` 字段以接入文档聚合。

---

## 项目结构说明

```
micro_platform/
├── pom.xml                 # 父 POM，统一版本与依赖管理
├── gateway/                # 网关服务
├── auth/                   # 认证服务
│   └── src/main/resources/templates/ftl/   # OAuth 登录 / 授权页面
├── admin/
│   ├── admin_api/          # API 层（Entity、Feign、VO）
│   └── admin_biz/          # 业务层（Controller、Service、Mapper）
│       └── src/main/resources/mapper/      # MyBatis XML
└── common/                 # 公共 Starter 模块
```

---

## 参与贡献

1. Fork 本仓库
2. 新建功能分支（如 `feat/xxx`）
3. 提交代码并遵循项目代码格式规范
4. 发起 Pull Request

---

## 开源协议

本项目基于 [Apache License 2.0](LICENSE) 开源协议发布。

您可以自由地使用、修改和分发本项目，但需保留原始版权声明与协议全文。详见 [LICENSE](LICENSE) 文件。

---

## 注意事项

- 配置中心依赖 **Nacos**，本地仅保留端口与应用名等引导配置，数据库、Redis 等敏感信息请在 Nacos 中管理。
- 仓库内**未包含**数据库初始化 SQL 与 Docker Compose，部署前需自行准备。
- `pom.xml` 中 dev Profile 的 Nacos 地址为示例值，请勿直接用于生产环境。
- 生产部署建议启用 Jasypt 对配置文件中的敏感字段进行加密。
