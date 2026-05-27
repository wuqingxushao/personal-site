# 功能规格（personal-site V1）

本文档描述个人站 **V1** 的产品边界，与 `backend` / `frontend` 实现对齐。前端由独立任务维护；后端提供 REST API 与 MySQL 持久化。

## 目标用户

- **访客**：浏览作品、实验（Lab）、日志、关于信息；提交联系表单；阅读量 +1。
- **站长（Admin）**：JWT 登录后管理内容、查看留言、上传媒体。

## MVP（V1 已覆盖）

| 能力 | 访客 | 管理端 | 后端 |
|------|------|--------|------|
| 站点元信息（名称、标语、邮箱、社交链接） | 读 | — | `GET /api/v1/public/site`（部分来自 `application.yml`） |
| 关于（简介、时间线、技能） | 读 | 改简介/简历链接 | `GET/PUT .../about` |
| 作品（`type=work`）列表/详情/浏览量 | 读 + view | CRUD | `projects` + `POST .../view` |
| 实验（Lab，`type=lab`） | 读 + view | 同 projects | `GET /lab` 或 `projects?type=lab` |
| 日志（Posts）列表/详情/浏览量 | 读 + view | CRUD | `posts` |
| 联系表单 | 提交 | 收件箱、标记已读 | `POST /contact`，`PATCH .../status` |
| 媒体库 | 通过 URL 访问静态文件 | 列表/上传/改说明/删除 | `GET/POST/PATCH/DELETE /admin/media` → `/uploads/**` |
| 认证 | — | 登录 / 改密 / 可选注册 | `POST /auth/login`、`/change-password`；注册默认关闭 |

### 架构说明

用户端与管理端 API 分离，详见 [ARCHITECTURE.md](./ARCHITECTURE.md)；安全策略见 [SECURITY.md](./SECURITY.md)。

### 明确不在 V1

- 访客注册登录（仅管理员账号）
- Hermes / 站内 AI 对话
- 独立 `/about` 前端路由（关于区块在首页）
- 多用户/角色（仅单管理员）
- 联系表单邮件通知、验证码、限流（可二期加）
- 管理端时间线/技能的可视化编辑 API（种子数据 + DB 直改；管理端仅 `bio` / `resumeUrl`）

## 用户故事（摘要）

1. **作为访客**，我想按分类浏览已发布作品与 Lab 实验，以便了解项目背景与链接。
2. **作为访客**，我想阅读已发布日志并看到阅读次数，以便判断热度。
3. **作为访客**，我想在首页看到简介、经历时间线与技能分组，以便快速了解站长。
4. **作为访客**，我想提交联系留言，以便发起合作或提问。
5. **作为站长**，我想用账号登录后台，增删改作品/日志与关于文案。
6. **作为站长**，我想在媒体库中上传、浏览、筛选和管理文件，供作品/文章封面引用。
7. **作为站长**，我想查看并标记联系留言状态。

## 数据模型

见 [SCHEMA.sql](./SCHEMA.sql) 与 Flyway `backend/src/main/resources/db/migration/`。

## API

见 [API.md](./API.md)。

## 本地运行（后端）

1. 启动 Docker Desktop，在仓库根目录：`docker-compose up -d`
2. `cd backend`，JDK 17，`.\mvnw.cmd spring-boot:run`（或见 `backend/README.md`）
3. 健康检查：`GET http://localhost:8080/actuator/health`
4. 默认管理员（库内无用户时自动创建）：`admin` / `admin123`（生产务必修改 `application.yml` 与 JWT secret）

## 与前端对接约定

- 基础路径：`/api/v1`
- 响应信封：`{ success, data, error, meta }`
- CORS：开发环境 `http://localhost:5173`
- 浏览量：客户端在详情页加载后调用 `POST .../view`（幂等性非保证，仅计数）
