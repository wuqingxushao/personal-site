# Personal Site API

Spring Boot 3 REST API for the personal site frontend.

## Prerequisites

- JDK 17+
- Docker (for MySQL)

## Quick start

### 本地开发（MySQL）

使用 **本地 MySQL**（默认 `localhost:3306/personal_site`，用户 `site` / `site`）。先启动数据库：

```powershell
# 仓库根目录
docker compose up -d
```

再启动后端：

```powershell
cd backend
$env:JAVA_HOME = "C:\Program Files\Java\jdk-17"
$env:SPRING_PROFILES_ACTIVE = "dev"
.\mvnw.cmd spring-boot:run
```

若你本机已有 MySQL，请确保已创建库 `personal_site`，且账号密码与 `application.yml` 中一致（或自行覆盖环境变量 / 配置）。

### MySQL（与 docker-compose 一致）

```powershell
# From repo root (Docker Desktop must be running)
docker-compose up -d

cd backend
$env:JAVA_HOME = "C:\Program Files\Java\jdk-17"
.\mvnw.cmd spring-boot:run
```


API base URL: `http://localhost:8080`

Default admin (created on first startup if no users exist):

- Username: `admin`
- Password: `admin123`

Uploaded files are stored under `uploads/` and exposed at `/uploads/**`. Admin media library: `GET/POST/PATCH/DELETE /api/v1/admin/media` (see [../docs/API.md](../docs/API.md)).

## Build without local Maven

```bash
docker run --rm -v "%cd%/backend:/app" -w /app -e JAVA_HOME=/opt/java/openjdk maven:3.9-eclipse-temurin-17 mvn -DskipTests package
```

## Public endpoints

See [../docs/API.md](../docs/API.md).

## Configuration

`src/main/resources/application.yml`:

- Database: `jdbc:mysql://localhost:3306/personal_site`
- CORS: `http://localhost:5173`
- Uploads: `./uploads` served at `/uploads/**`
