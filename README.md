# personal-site

个人网站 monorepo：Vue 3 前端 + Spring Boot API + MySQL。

| 目录 | 说明 |
|------|------|
| [frontend/](frontend/) | **Vue 3 + Vite** 访客端（天气背景 + 玻璃 UI） |
| [backend/](backend/) | **Spring Boot 3** REST API（JWT 管理端、Flyway、MyBatis-Plus） |
| [docs/](docs/) | [API.md](docs/API.md)、[ARCHITECTURE.md](docs/ARCHITECTURE.md)、[SECURITY.md](docs/SECURITY.md) |
| [design/](design/) | 早期静态 HTML 原型 |
| [assets/](assets/) | 背景图等资源 |

## 快速开始（前端）

```powershell
cd frontend
npm install
npm run dev
```

默认开发地址：`http://localhost:5173`

## 快速开始（后端）

需 **JDK 17+** 与 **Docker Desktop**（MySQL）。

```powershell
# 仓库根目录 — 注意 Windows 上常用 docker-compose（带连字符）
docker-compose up -d

cd backend
$env:JAVA_HOME = "C:\Program Files\Java\jdk-17"
.\mvnw.cmd spring-boot:run
```

API：`http://localhost:8080` · 健康检查：`/actuator/health` · 详见 [backend/README.md](backend/README.md)

首次启动且无用户时创建管理员：`admin` / `admin123`（生产环境请修改配置）。
