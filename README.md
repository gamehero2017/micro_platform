# micro_platform

基于 **Spring Boot 3** 与 **Spring Cloud** 的企业级微服务平台，提供统一认证授权、用户权限管理、API 网关、服务监控及一系列公共能力组件，适用于快速搭建后台管理系统与微服务业务。

[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](LICENSE)

> English documentation: [README.en.md](README.en.md)

---

## 目录

- [技术栈](#技术栈)
- [软件架构](#软件架构)
- [可运行服务](#可运行服务)
- [核心功能](#核心功能)
- [安全设计](#安全设计)
- [环境要求](#环境要求)
- [快速开始](#快速开始)
- [Nacos 配置](#nacos-配置)
- [数据库初始化](#数据库初始化)
- [接口文档与登录](#接口文档与登录)
- [前端密码加密对接](#前端密码加密对接)
- [开发指南](#开发指南)
- [项目结构](#项目结构)
- [参与贡献](#参与贡献)
- [开源协议](#开源协议)

---

## 技术栈

| 类别 | 技术 |
|------|------|
| 基础框架 | Java 17、Spring Boot 3.5.5、Spring Cloud 2025.0.0 |
| 微服务组件 | Spring Cloud Alibaba 2023.0.3.3、Nacos（注册 / 配置中心） |
| 网关 | Spring Cloud Gateway（WebFlux）、Redis Reactive、Caffeine |
| 认证授权 | Spring Authorization Server、Spring Security OAuth2 |
| 持久层 | MyBatis-Plus 3.5.12、MySQL 9.x、Dynamic DataSource |
| 缓存 | Redis |
| 服务调用 | OpenFeign、Sentinel 熔断限流 |
| 任务调度 | Quartz |
| 对象存储 | AWS S3 兼容 OSS（`common_oss`） |
| 分布式事务 | Seata 1.7.0（`common_seata`，可选） |
| 接口文档 | SpringDoc OpenAPI 3、Knife4j |
| 监控 | Spring Boot Actuator、Spring Boot Admin 3.5.2 |
| 工具库 | Hutool、EasyExcel、Jasypt（配置加解密） |

---

## 软件架构

```
micro_platform
├── gateway              # API 网关（8850）
├── auth                 # 认证授权中心（8852）
├── admin
│   ├── admin_api        # 实体、Feign 接口、VO
│   ├── admin_biz        # 用户权限管理业务（8851）
│   └── admin_monitor    # Spring Boot Admin 监控（8853）
└── common               # 公共 Starter 模块
    ├── common_core          # 核心工具、统一响应 R<T>
    ├── common_security      # OAuth2 资源服务器、安全组件
    ├── common_feign         # Feign + Sentinel
    ├── common_mybatis       # MyBatis-Plus 扩展
    ├── common_datasource    # 动态数据源
    ├── common_log           # 操作日志
    ├── common_swagger       # OpenAPI 自动配置
    ├── common_excel         # Excel 导入导出
    ├── common_oss           # 文件 / OSS 存储
    ├── common_xss           # XSS 防护
    ├── common_websocket     # WebSocket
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

- 所有服务注册至 **Nacos**，业务配置由 Nacos Config 集中管理。
- **auth** 通过 Feign 从 **admin_biz** 获取 OAuth 客户端与用户数据。
- **gateway** 作为统一入口，负责路由、请求头清洗、路径重写及文档聚合。

---

## 可运行服务

| 服务 | 应用名 | 端口 | 启动类 |
|------|--------|------|--------|
| API 网关 | `micro-platform-gateway` | 8850 | `com.micro_platform.gateway.MicroGatewayApplication` |
| 用户权限管理 | `micro-platform-admin-biz` | 8851 | `com.micro_platform.admin.biz.MicroAdminApplication` |
| 认证授权中心 | `micro-platform-auth` | 8852 | `com.micro_platform.auth.MicroAuthApplication` |
| 监控中心 | `micro-platform-admin-monitor` | 8853 | `com.micro_platform.admin.monitor.MicroMonitorApplication` |

---

## 核心功能

### 认证授权（auth）

基于 **Spring Authorization Server** 的 OAuth 2.1 认证服务器：

| 模式 | grant_type | 说明 |
|------|------------|------|
| 密码模式 | `password` | 用户名密码登录，前端 AES 加密传输 |
| 授权码模式 | `authorization_code` | Freemarker 登录页 + 授权确认页 |
| 刷新令牌 | `refresh_token` | 刷新 Access Token |
| 客户端模式 | `client_credentials` | 服务间调用 |
| 短信登录 | `mobile` | 手机号 + 验证码 |

- 图形验证码（`/code/image`）
- Token 校验、在线 Token 管理、强制下线
- OAuth 客户端远程加载（Redis 缓存）
- SSO 单点登出（`/oauth2/logout`）

### 用户权限管理（admin_biz）

- **RBAC**：用户、角色、菜单、部门、岗位
- **系统配置**：字典、公共参数、OAuth 客户端
- **运维能力**：操作日志、文件管理、Quartz 定时任务、代码生成、系统信息、Token 管理

### API 网关（gateway）

- 全局过滤器：清洗内部请求头、StripPrefix 路径重写
- 基于 IP 的 Redis 限流
- Knife4j / SpringDoc 文档聚合

### 监控中心（admin_monitor）

- Spring Boot Admin 聚合 Actuator
- 独立 Security 保护监控面板

---

## 安全设计

| 机制 | 说明 |
|------|------|
| 密码传输加密 | 前端 AES-CFB 加密，`encode-key` / `encode-iv` 分离配置 |
| OAuth Client Secret | BCrypt 哈希存储，管理端 API 返回脱敏 |
| 内部接口 `@Inner` | 需 `from: Y` + `X-Micro-Inner-Token` 双请求头 |
| 网关隔离 | 剥离 `from` 与 `X-Micro-Inner-Token`，防止外部伪造 |
| 配置加密 | Jasypt（`PBEWITHHMACSHA512ANDAES_256`） |

> 生产环境请勿将业务服务端口（8851/8852 等）直接暴露到公网，统一经网关（8850）访问。

---

## 环境要求

| 依赖 | 版本 | 说明 |
|------|------|------|
| JDK | 17+ | 编译目标 Java 17 |
| Maven | 3.8+ | 构建工具 |
| MySQL | 8.x / 9.x | 业务数据库 |
| Redis | 6.x+ | Token、缓存、限流 |
| Nacos | 2.x | 注册与配置中心 |

---

## 快速开始

### 1. 克隆项目

```bash
git clone https://github.com/gamehero2017/micro_platform.git
cd micro_platform
```

### 2. 准备基础设施

1. 启动 **Nacos**、**MySQL**、**Redis**
2. [创建数据库并执行表结构脚本](#数据库初始化)
3. [导入 Nacos 配置包](#nacos-配置)，按本地环境修改 Redis / MySQL 地址

### 3. 配置 Nacos 地址

根 `pom.xml` 的 `dev` Profile 中（可按需修改）：

```xml
<nacos.server>192.168.6.15:8848</nacos.server>
<nacos.username>nacos</nacos.username>
<nacos.password>nacos</nacos.password>
```

### 4. 编译

```bash
mvn clean install -DskipTests
```

### 5. 启动服务

按顺序启动：

| 顺序 | 服务 | 说明 |
|------|------|------|
| 1 | admin_biz (8851) | 提供用户与 OAuth 客户端数据 |
| 2 | auth (8852) | 依赖 admin_biz |
| 3 | gateway (8850) | 统一入口 |
| 4 | admin_monitor (8853) | 可选 |

IDE 运行各模块 `*Application` 主类，或：

```bash
cd auth && mvn spring-boot:run
```

---

## Nacos 配置

根目录提供 **dev** 环境配置导出包：

```
nacos_config_export_20260610163921.zip
```

### 导入步骤

1. 登录 Nacos 控制台（`http://<host>:8848/nacos`）
2. **配置管理 → 配置列表**（命名空间 `public`）
3. **导入配置**，选择上述 zip，Group 为 `DEFAULT_GROUP`
4. 修改 Redis、MySQL 等连接信息

### 配置文件

| Data ID | 说明 |
|---------|------|
| `application-dev.yml` | 全局：Jasypt、Redis、Sentinel、Feign、MyBatis-Plus、Swagger、`security.inner.token` |
| `micro-platform-gateway-dev.yml` | 网关路由与限流 |
| `micro-platform-auth-dev.yml` | 认证：Freemarker、`encode-key` / `encode-iv`、验证码白名单 |
| `micro-platform-admin-biz-dev.yml` | 数据源、文件存储 |
| `micro-platform-admin-monitor-dev.yml` | 监控登录账号 |
| `micro-platform-quartz-dev.yml` | Quartz 数据源 |
| `micro-platform-demo-dev.yml` | Demo 扩展（可选） |

---

## 数据库初始化

```
initialDataBase.sql
```

```sql
CREATE DATABASE `micro_platform` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
```

选中数据库后执行脚本（DBeaver：**SQL 编辑器 → 执行**）。

| 分类 | 表 | 说明 |
|------|-----|------|
| 系统管理 | `sys_user`、`sys_role`、`sys_menu`、`sys_dept` 等 | RBAC |
| 认证 | `sys_oauth_client_details` | OAuth 客户端 |
| 定时任务 | `sys_job`、`qrtz_*` | Quartz |
| 代码生成 | `gen_*` | 代码生成器 |

> 脚本仅含 **DDL**，初始用户与 OAuth 客户端需自行插入或通过管理端配置。

---

## 接口文档与登录

| 资源 | 地址 |
|------|------|
| 聚合文档 | `http://127.0.0.1:8850/doc.html` |
| Token 端点 | `POST http://127.0.0.1:8850/auth/oauth2/token` |

```bash
curl -X POST 'http://127.0.0.1:8850/auth/oauth2/token' \
  -H 'Authorization: Basic <client_id:client_secret Base64>' \
  -H 'Content-Type: application/x-www-form-urlencoded' \
  -d 'grant_type=password&username=admin&password=<AES加密后的密码>&scope=server'
```

---

## 前端密码加密对接

登录时 `password` 字段须为 **AES 加密后的 Base64 字符串**，算法须与后端 `PasswordDecoderFilter` 一致。

### 加密参数（Nacos `micro-platform-auth-dev.yml`）

| 参数 | 默认值 | 说明 |
|------|--------|------|
| Key | `Hi!MicroPlatform` | AES 密钥（16 字节 UTF-8） |
| IV | `MicroPlatform!Hi` | 初始向量，**须与 Key 不同** |
| 算法 | AES / CFB / NoPadding | |
| 输出 | Base64 | |

### crypto-js 示例

```javascript
import CryptoJS from 'crypto-js'

const ENCODE_KEY = 'Hi!MicroPlatform'
const ENCODE_IV = 'MicroPlatform!Hi'

export function encryptPassword(password) {
  const key = CryptoJS.enc.Utf8.parse(ENCODE_KEY)
  const iv = CryptoJS.enc.Utf8.parse(ENCODE_IV)
  const encrypted = CryptoJS.AES.encrypt(password, key, {
    iv,
    mode: CryptoJS.mode.CFB,
    padding: CryptoJS.pad.NoPadding,
  })
  return encrypted.ciphertext.toString(CryptoJS.enc.Base64)
}
```

生产环境建议通过环境变量注入 Key/IV，与 Nacos 配置保持一致。

---

## 开发指南

### Maven Profile

| Profile | 说明 | 默认 |
|---------|------|------|
| `dev` | 开发环境 | 是 |

### 代码格式化

```bash
mvn spring-javaformat:apply
```

### 常用注解

| 注解 / 组件 | 用途 |
|-------------|------|
| `@EnableMicroDoc` | OpenAPI 文档 |
| `@EnableMicroFeignClients` | Feign 扫描 |
| `@EnableMicroResourceServer` | OAuth2 资源服务器 |
| `@Inner` | 内部接口（需内部令牌） |
| `R<T>` | 统一响应包装 |

### 扩展新微服务

1. 根 `pom.xml` 添加 module
2. 引入所需 `common_*` 依赖
3. 配置 Nacos 与应用名
4. 网关路由 + Nacos metadata `spring-doc` 接入文档聚合

---

## 项目结构

```
micro_platform/
├── LICENSE
├── README.md / README.en.md
├── initialDataBase.sql
├── nacos_config_export_20260610163921.zip
├── pom.xml
├── gateway/
├── auth/
├── admin/
│   ├── admin_api/
│   ├── admin_biz/
│   └── admin_monitor/
└── common/
```

---

## 参与贡献

1. Fork 本仓库
2. 新建分支（如 `feat/xxx`）
3. 提交代码并遵循格式规范
4. 发起 Pull Request

---

## 开源协议

本项目基于 [Apache License 2.0](LICENSE) 发布。

---

## 注意事项

- 本地 `application.yml` 仅含引导配置，业务配置在 **Nacos** 管理
- 配置包含开发示例密码，**勿用于生产**；生产请修改密钥并启用 Jasypt
- OAuth 客户端明文 secret 需在管理端重新保存以迁移为 BCrypt
- `@Inner` 接口需配置 `security.inner.token`，Feign 自动携带内部令牌
- 仓库未含 Docker Compose，基础设施需自行部署
