# micro_platform

An enterprise microservices platform built on **Spring Boot 3** and **Spring Cloud**, providing unified authentication, user & permission management, an API gateway, service monitoring, and a suite of shared components for building admin systems and microservice applications.

[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](LICENSE)

> Chinese documentation: [README.md](README.md)

---

## Tech Stack

| Category | Technologies |
|----------|--------------|
| Core Framework | Java 17, Spring Boot 3.5.5, Spring Cloud 2025.0.0 |
| Microservices | Spring Cloud Alibaba 2023.0.3.3, Nacos (service discovery / config center) |
| Gateway | Spring Cloud Gateway (WebFlux), Redis Reactive, Caffeine load-balancer cache |
| Auth | Spring Authorization Server, Spring Security OAuth2 |
| Persistence | MyBatis-Plus 3.5.12, MySQL 9.x, Dynamic DataSource |
| Cache | Redis |
| Service Communication | OpenFeign, Sentinel (circuit breaking & rate limiting) |
| Job Scheduling | Quartz |
| Object Storage | AWS S3–compatible OSS (`common_oss`) |
| Distributed Transactions | Seata 1.7.0 (`common_seata`, optional) |
| API Documentation | SpringDoc OpenAPI 3, Knife4j |
| Monitoring | Spring Boot Actuator, Spring Boot Admin 3.5.2 |
| Utilities | Hutool, Fastjson, EasyExcel, Jasypt (config encryption) |

---

## Architecture

```
micro_platform
├── gateway              # API Gateway (8850)
├── auth                 # Authentication & Authorization (8852)
├── admin
│   ├── admin_api        # Entities, Feign clients, VO definitions
│   ├── admin_biz        # User & permission management service (8851)
│   └── admin_monitor    # Spring Boot Admin server (8853)
└── common               # Shared modules
    ├── common_core          # Core utilities, constants, unified response R<T>
    ├── common_security      # OAuth2 resource server, token management
    ├── common_feign         # Feign wrappers, Sentinel integration
    ├── common_mybatis       # MyBatis-Plus auto-fill, type handlers
    ├── common_datasource    # Dynamic data sources
    ├── common_log           # Operation log events
    ├── common_swagger       # OpenAPI auto-configuration
    ├── common_excel         # Excel import/export
    ├── common_oss           # File / OSS storage
    ├── common_xss           # XSS protection
    ├── common_websocket     # WebSocket message distribution
    └── common_seata         # Seata distributed transactions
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

- All runnable services register with **Nacos**; business configuration is managed centrally via Nacos Config.
- **auth** fetches OAuth client details and user data from **admin_biz** through Feign.
- **gateway** acts as the single entry point, handling routing, request-header sanitization, path prefix stripping, and aggregated API documentation.

---

## Runnable Services

| Service | Application Name | Default Port | Main Class |
|---------|------------------|--------------|------------|
| API Gateway | `micro-platform-gateway` | 8850 | `com.micro_platform.gateway.MicroGatewayApplication` |
| User & Permission Management | `micro-platform-admin-biz` | 8851 | `com.micro_platform.admin.biz.MicroAdminApplication` |
| Auth Server | `micro-platform-auth` | 8852 | `com.micro_platform.auth.MicroAuthApplication` |
| Monitoring | `micro-platform-admin-monitor` | 8853 | `com.micro_platform.admin.monitor.MicroMonitorApplication` |

---

## Core Features

### Authentication & Authorization (`auth`)

An OAuth 2.1 authorization server powered by **Spring Authorization Server**, supporting the following grant types:

| Mode | grant_type | Description |
|------|------------|-------------|
| Password | `password` | Username/password login with optional AES-encrypted password from the frontend |
| Authorization Code | `authorization_code` | Freemarker login page + authorization consent page |
| Refresh Token | `refresh_token` | Refresh access tokens |
| Client Credentials | `client_credentials` | Service-to-service calls |
| SMS Login | `mobile` | Phone number + verification code |

Additional capabilities:

- Image captcha (`/code/image`)
- Token validation (`/token/check_token`), paginated online token listing, and forced logout
- Remote OAuth client loading (from `admin_biz`, cached in Redis)
- SSO logout (`/oauth2/logout`)

### User & Permission Management (`admin_biz`)

Full admin capabilities based on RBAC:

- **System Management**: users, roles, menus, departments, posts, dictionaries, public parameters, OAuth clients
- **Audit Logs**: operation log queries
- **File Management**: OSS-based upload and management
- **Scheduled Jobs**: Quartz scheduling with execution logs
- **Code Generator**: multi-datasource code generation based on Velocity templates
- **System Info**: server runtime status
- **Token Management**: online user token administration

### API Gateway (`gateway`)

- Global filter: strips internal `from` header, records request start time, StripPrefix path rewriting
- IP-based rate-limiting `KeyResolver` (used with Redis)
- Aggregates OpenAPI docs from all microservices (Knife4j / SpringDoc), auto-refreshes on Nacos instance changes

### Monitoring Center (`admin_monitor`)

- Aggregates Actuator endpoints from all services via **Spring Boot Admin Server**
- Protected dashboard with dedicated Spring Security configuration

---

## Requirements

| Dependency | Recommended Version | Notes |
|------------|---------------------|-------|
| JDK | 17+ | Project targets Java 17 |
| Maven | 3.8+ | Build tool |
| MySQL | 8.x / 9.x | Business database |
| Redis | 6.x+ | Token storage, caching, gateway rate limiting |
| Nacos | 2.x | Service registry & config center |

---

## Nacos Configuration

A **dev** environment Nacos config export is included at the project root:

```
nacos_config_export_20260610163921.zip
```

### Import Steps

1. Start Nacos and open the console (default `http://<nacos-host>:8848/nacos`).
2. Go to **Configuration Management → Configuration List** (use the `public` namespace).
3. Click **Import Configuration** and select `nacos_config_export_20260610163921.zip` from the project root.
4. Confirm the Group is `DEFAULT_GROUP`, then complete the import.
5. Update Redis, MySQL, and other connection settings to match your local environment (the export contains development sample values).

### Configuration Files

| Data ID | Description |
|---------|-------------|
| `application-dev.yml` | Shared global config: Jasypt encryption, Redis, Sentinel, OpenFeign, MyBatis-Plus, Swagger, service route prefix mapping |
| `micro-platform-gateway-dev.yml` | Gateway routes: auth, admin, monitor, demo, and OpenAPI doc aggregation |
| `micro-platform-auth-dev.yml` | Auth service: Freemarker templates, password AES key, OAuth client whitelist |
| `micro-platform-admin-biz-dev.yml` | Admin business service: dynamic data source (MySQL), local/MinIO file storage |
| `micro-platform-admin-monitor-dev.yml` | Monitoring center: Spring Boot Admin login credentials |
| `micro-platform-quartz-dev.yml` | Standalone data source for Quartz scheduled jobs |
| `micro-platform-demo-dev.yml` | Demo sample service config (optional extension module) |

> Each service's `application.yml` references these configs via `spring.config.import`, following the naming convention `{spring.application.name}-dev.yml` plus the shared `application-dev.yml`.

---

## Database Initialization

The project root includes the MySQL **table structure** script required by the framework:

```
initialDataBase.sql
```

### Usage

1. Create the database in MySQL (matching the Nacos config, default name `micro_platform`):

```sql
CREATE DATABASE `micro_platform` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
```

2. Select the database and execute `initialDataBase.sql` (in DBeaver: **SQL Editor → Open Script → Execute**).

### Tables Included

| Category | Tables | Description |
|----------|--------|-------------|
| System | `sys_user`, `sys_role`, `sys_menu`, `sys_dept`, `sys_post`, etc. | Users, roles, menus, departments, posts, and relation tables |
| System | `sys_dict`, `sys_dict_item`, `sys_public_param` | Dictionaries and public parameters |
| System | `sys_log`, `sys_file` | Operation logs and file records |
| Auth | `sys_oauth_client_details` | OAuth2 client configuration |
| Jobs | `sys_job`, `sys_job_log` | Quartz jobs and execution logs |
| Jobs | `qrtz_*` | Quartz scheduler built-in tables |
| Code Gen | `gen_*` | Code generator tables |

> The script contains **DDL only** (CREATE TABLE). Initial data such as OAuth clients and admin accounts must be inserted manually or configured through the admin UI after tables are created.

---

## Quick Start

### 1. Clone the Repository

```bash
git clone <repository-url>
cd micro_platform
```

### 2. Prepare Infrastructure

1. Start Nacos, MySQL, and Redis.
2. Follow [Database Initialization](#database-initialization) to create the `micro_platform` database and execute `initialDataBase.sql`.
3. Import the [Nacos config export](#nacos-configuration) `nacos_config_export_20260610163921.zip` into Nacos, then adjust Redis / MySQL connection settings for your local environment.

### 3. Configure Nacos Address (Optional)

The default Nacos address is defined in the `dev` profile of the root `pom.xml`:

```xml
<nacos.server>192.168.6.15:8848</nacos.server>
<nacos.username>nacos</nacos.username>
<nacos.password>nacos</nacos.password>
```

Update this to your local address, or override it via a Maven profile.

### 4. Build

```bash
mvn clean install -DskipTests
```

### 5. Start Services

Recommended startup order:

1. `admin_biz` (8851) — provides user and client data
2. `auth` (8852) — depends on Feign APIs from `admin_biz`
3. `gateway` (8850) — unified entry point
4. `admin_monitor` (8853) — optional

Run the corresponding `*Application` main class from your IDE, or execute from the module directory:

```bash
# Example: start the auth service
cd auth
mvn spring-boot:run
```

---

## API Documentation

Aggregated documentation via the gateway:

```
http://127.0.0.1:8850/doc.html
```

OAuth2 token endpoint (via gateway):

```
POST http://127.0.0.1:8850/auth/oauth2/token
```

Password grant example:

```bash
curl -X POST 'http://127.0.0.1:8850/auth/oauth2/token' \
  -H 'Authorization: Basic <client_base64>' \
  -H 'Content-Type: application/x-www-form-urlencoded' \
  -d 'grant_type=password&username=admin&password=<encrypted_password>&scope=server'
```

> Client ID / secret and initial users must be configured in the database beforehand.

---

## Development Guide

### Maven Profiles

| Profile | Description | Default |
|---------|-------------|---------|
| `dev` | Development environment, activates `profiles.active=dev` | Yes |

### Code Formatting

The project integrates Spring Java Format. Run from the project root:

```bash
mvn spring-javaformat:apply
```

### Shared Module Usage

| Annotation / Component | Purpose |
|------------------------|---------|
| `@EnableMicroDoc` | Enable OpenAPI documentation |
| `@EnableMicroFeignClients` | Enable Feign client scanning |
| `@EnableMicroResourceServer` | Enable OAuth2 resource server |
| `@Inner` | Mark internal endpoints, skip authentication |
| `R<T>` | Unified API response wrapper |

### Adding a New Microservice

1. Add the module to `<modules>` in the root `pom.xml`.
2. Import the required `common_*` dependencies.
3. Configure the Nacos address and application name in `application.yml`.
4. Add routing rules in the Nacos gateway configuration.
5. Set the `spring-doc` metadata field on the Nacos registered instance to join doc aggregation.

---

## Project Structure

```
micro_platform/
├── pom.xml                 # Parent POM, unified versions & dependency management
├── initialDataBase.sql     # MySQL table structure initialization script
├── nacos_config_export_20260610163921.zip   # Nacos dev environment config export
├── gateway/                # Gateway service
├── auth/                   # Auth service
│   └── src/main/resources/templates/ftl/   # OAuth login / consent pages
├── admin/
│   ├── admin_api/          # API layer (Entity, Feign, VO)
│   └── admin_biz/          # Business layer (Controller, Service, Mapper)
│       └── src/main/resources/mapper/      # MyBatis XML
└── common/                 # Shared starter modules
```

---

## Contributing

1. Fork this repository
2. Create a feature branch (e.g. `feat/xxx`)
3. Commit your changes following the project's code formatting conventions
4. Open a Pull Request

---

## License

This project is licensed under the [Apache License 2.0](LICENSE).

You are free to use, modify, and distribute this project, provided that you retain the original copyright notice and a copy of the license. See the [LICENSE](LICENSE) file for details.

---

## Notes

- The config center relies on **Nacos**; local `application.yml` files only contain bootstrap settings such as ports and application names. Business configs (Redis, MySQL, etc.) are managed in Nacos — use the root-level `nacos_config_export_20260610163921.zip` for one-click import.
- Database table structures are in `initialDataBase.sql` at the project root. Create the `micro_platform` database and run this script before deployment; initial business data (admin accounts, OAuth clients, etc.) must be configured separately.
- This repository does **not** include Docker Compose — infrastructure must be deployed manually.
- The config export contains development sample passwords (Redis, MySQL, Jasypt, etc.) — **do not use them in production**; update connection settings and enable Jasypt encryption for sensitive fields.
- The Nacos address in the `dev` profile of `pom.xml` is an example value; update it to your actual address for local development.
