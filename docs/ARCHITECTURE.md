# 架构：用户端 vs 管理端

个人站采用 **前后端分离 + 双端 API**，共用一套后端，按路径与鉴权划分职责。

## 端划分

| 端 | 前端（建议） | API 前缀 | 鉴权 |
|----|--------------|----------|------|
| **用户端（访客）** | `frontend/` · 如 `localhost:5173` | `/api/v1/public/**` | 无需登录 |
| **管理端（站长）** | 管理后台（可同仓库另一入口或 `5174`） | `/api/v1/admin/**` | JWT · `ROLE_ADMIN` |
| **认证** | 管理端登录页 | `/api/v1/auth/**` | 登录/注册公开；`/me`、`/change-password` 需 Token |

静态资源：`GET /uploads/**` 公开（封面、媒体库文件）。

## 数据流示意

```mermaid
flowchart LR
  subgraph visitor [用户端]
    V[Vue 访客站]
  end
  subgraph admin [管理端]
    A[Vue 管理后台]
  end
  subgraph api [Spring Boot API]
    P["/public/*"]
    M["/admin/*"]
    U["/auth/*"]
  end
  DB[(MySQL)]
  V --> P
  A --> U
  A --> M
  P --> DB
  M --> DB
  U --> DB
```

## 账号模型（V1）

- **访客**：不注册、不登录，只读公开内容与提交联系表单。
- **管理员**：`users` 表 · 角色 `ADMIN`；用于内容管理、媒体库、收件箱。
- **注册**：默认 **关闭**（`app.auth.registration-enabled: false`）。生产环境仅通过种子账号或运维创建管理员；开发可临时开启注册。

详见 [SECURITY.md](./SECURITY.md)、[API.md](./API.md)。
