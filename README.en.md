# micro_platform

An enterprise microservices platform built on **Spring Boot 3** and **Spring Cloud**, providing unified authentication, RBAC admin, API gateway, service monitoring, and shared components for building admin systems and microservice applications.

[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](LICENSE)

> Chinese documentation: [README.md](README.md)

---

## Table of Contents

- [Tech Stack](#tech-stack)
- [Architecture](#architecture)
- [Runnable Services](#runnable-services)
- [Core Features](#core-features)
- [Security Design](#security-design)
- [Requirements](#requirements)
- [Quick Start](#quick-start)
- [Nacos Configuration](#nacos-configuration)
- [Database Initialization](#database-initialization)
- [API Docs & Login](#api-docs--login)
- [Frontend Password Encryption](#frontend-password-encryption)
- [Development Guide](#development-guide)
- [Project Structure](#project-structure)
- [Contributing](#contributing)
- [License](#license)

---

## Tech Stack

| Category | Technologies |
|----------|--------------|
| Core | Java 17, Spring Boot 3.5.5, Spring Cloud 2025.0.0 |
| Microservices | Spring Cloud Alibaba 2023.0.3.3, Nacos |
| Gateway | Spring Cloud Gateway (WebFlux), Redis Reactive, Caffeine |
| Auth | Spring Authorization Server, Spring Security OAuth2 |
| Persistence | MyBatis-Plus 3.5.12, MySQL 9.x, Dynamic DataSource |
| Cache | Redis |
| RPC | OpenFeign, Sentinel |
| Scheduling | Quartz |
| Object Storage | AWS S3–compatible OSS (`common_oss`) |
| Distributed TX | Seata 1.7.0 (`common_seata`, optional) |
| API Docs | SpringDoc OpenAPI 3, Knife4j |
| Monitoring | Spring Boot Actuator, Spring Boot Admin 3.5.2 |
| Utilities | Hutool, EasyExcel, Jasypt |

---

## Architecture

```
micro_platform
├── gateway              # API Gateway (8850)
├── auth                 # Auth Server (8852)
├── admin
│   ├── admin_api        # Entities, Feign, VO
│   ├── admin_biz        # RBAC business service (8851)
│   └── admin_monitor    # Spring Boot Admin (8853)
└── common               # Shared starter modules
    ├── common_core          # Core utilities, R<T>
    ├── common_security      # OAuth2 resource server
    ├── common_feign         # Feign + Sentinel
    ├── common_mybatis       # MyBatis-Plus extensions
    ├── common_datasource    # Dynamic data sources
    ├── common_log           # Operation logs
    ├── common_swagger       # OpenAPI auto-config
    ├── common_excel         # Excel import/export
    ├── common_oss           # File / OSS storage
    ├── common_xss           # XSS protection
    ├── common_websocket     # WebSocket
    └── common_seata         # Seata
```

### Service Interaction

```mermaid
flowchart LR
    Client[Client / Frontend] --> Gateway[gateway :8850]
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

---

## Runnable Services

| Service | Application Name | Port | Main Class |
|---------|------------------|------|------------|
| API Gateway | `micro-platform-gateway` | 8850 | `com.micro_platform.gateway.MicroGatewayApplication` |
| Admin / RBAC | `micro-platform-admin-biz` | 8851 | `com.micro_platform.admin.biz.MicroAdminApplication` |
| Auth Server | `micro-platform-auth` | 8852 | `com.micro_platform.auth.MicroAuthApplication` |
| Monitoring | `micro-platform-admin-monitor` | 8853 | `com.micro_platform.admin.monitor.MicroMonitorApplication` |

---

## Core Features

### Authentication (`auth`)

OAuth 2.1 authorization server powered by **Spring Authorization Server**:

| Mode | grant_type | Description |
|------|------------|-------------|
| Password | `password` | Username/password with AES-encrypted transport |
| Authorization Code | `authorization_code` | Freemarker login + consent pages |
| Refresh Token | `refresh_token` | Refresh access tokens |
| Client Credentials | `client_credentials` | Service-to-service |
| SMS Login | `mobile` | Phone + verification code |

### Admin (`admin_biz`)

RBAC, dictionaries, OAuth clients, audit logs, file storage, Quartz jobs, code generator, token management.

### Gateway (`gateway`)

Routing, internal header sanitization, StripPrefix, IP-based rate limiting, aggregated API docs.

### Monitor (`admin_monitor`)

Spring Boot Admin with dedicated security.

---

## Security Design

| Mechanism | Description |
|-----------|-------------|
| Password transport | Frontend AES-CFB encryption with separate `encode-key` / `encode-iv` |
| OAuth client secret | BCrypt hashed; admin API returns masked values |
| `@Inner` endpoints | Requires `from: Y` + `X-Micro-Inner-Token` headers |
| Gateway isolation | Strips internal headers to prevent forgery |
| Config encryption | Jasypt (`PBEWITHHMACSHA512ANDAES_256`) |

> Do not expose business service ports (8851/8852) publicly in production; route through the gateway (8850).

---

## Requirements

| Dependency | Version | Notes |
|------------|---------|-------|
| JDK | 17+ | Java 17 target |
| Maven | 3.8+ | Build tool |
| MySQL | 8.x / 9.x | Business database |
| Redis | 6.x+ | Tokens, cache, rate limiting |
| Nacos | 2.x | Registry & config |

---

## Quick Start

### 1. Clone

```bash
git clone https://github.com/gamehero2017/micro_platform.git
cd micro_platform
```

### 2. Infrastructure

1. Start **Nacos**, **MySQL**, **Redis**
2. [Initialize the database](#database-initialization)
3. [Import Nacos config](#nacos-configuration) and update connection settings

### 3. Nacos Address

Defined in root `pom.xml` `dev` profile:

```xml
<nacos.server>192.168.6.15:8848</nacos.server>
<nacos.username>nacos</nacos.username>
<nacos.password>nacos</nacos.password>
```

### 4. Build

```bash
mvn clean install -DskipTests
```

### 5. Start (in order)

| # | Service | Notes |
|---|---------|-------|
| 1 | admin_biz (8851) | User & OAuth client data |
| 2 | auth (8852) | Depends on admin_biz |
| 3 | gateway (8850) | Entry point |
| 4 | admin_monitor (8853) | Optional |

---

## Nacos Configuration

```
nacos_config_export_20260610163921.zip
```

Import via Nacos console → **Configuration Management → Import**, Group `DEFAULT_GROUP`.

| Data ID | Description |
|---------|-------------|
| `application-dev.yml` | Shared: Jasypt, Redis, Sentinel, Feign, `security.inner.token` |
| `micro-platform-gateway-dev.yml` | Gateway routes & rate limiting |
| `micro-platform-auth-dev.yml` | Auth: `encode-key` / `encode-iv`, captcha whitelist |
| `micro-platform-admin-biz-dev.yml` | Data source, file storage |
| `micro-platform-admin-monitor-dev.yml` | Monitor credentials |
| `micro-platform-quartz-dev.yml` | Quartz data source |
| `micro-platform-demo-dev.yml` | Demo extension (optional) |

---

## Database Initialization

```
initialDataBase.sql
```

```sql
CREATE DATABASE `micro_platform` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
```

Execute the script against the database. DDL only — initial users and OAuth clients must be configured separately.

---

## API Docs & Login

| Resource | URL |
|----------|-----|
| Aggregated docs | `http://127.0.0.1:8850/doc.html` |
| Token endpoint | `POST http://127.0.0.1:8850/auth/oauth2/token` |

---

## Frontend Password Encryption

The `password` field must be an **AES-encrypted Base64 string** matching backend `PasswordDecoderFilter`.

| Parameter | Default | Notes |
|-----------|---------|-------|
| Key | `Hi!MicroPlatform` | 16-byte UTF-8 |
| IV | `MicroPlatform!Hi` | Must differ from Key |
| Algorithm | AES / CFB / NoPadding | |
| Output | Base64 | |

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

Use environment variables for Key/IV in production, aligned with Nacos config.

---

## Development Guide

```bash
mvn spring-javaformat:apply
```

| Annotation | Purpose |
|------------|---------|
| `@EnableMicroDoc` | OpenAPI docs |
| `@EnableMicroFeignClients` | Feign scanning |
| `@EnableMicroResourceServer` | OAuth2 resource server |
| `@Inner` | Internal endpoints (token required) |
| `R<T>` | Unified response wrapper |

---

## Project Structure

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
└── common/
```

---

## Contributing

1. Fork the repository
2. Create a feature branch (e.g. `feat/xxx`)
3. Commit with formatting conventions
4. Open a Pull Request

---

## License

Licensed under the [Apache License 2.0](LICENSE).

---

## Notes

- Business config lives in **Nacos**; local `application.yml` is bootstrap only
- Config export contains dev sample passwords — **not for production**
- Re-save OAuth clients in admin UI to migrate plain secrets to BCrypt
- Configure `security.inner.token` for `@Inner` endpoints; Feign adds the token automatically
- No Docker Compose included — deploy infrastructure manually
