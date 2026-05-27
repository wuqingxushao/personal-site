# 安全说明

## 已实现措施

| 类别 | 实现 |
|------|------|
| 密码存储 | **BCrypt**（强度 12），库中仅存 `password_hash` |
| 会话 | **无状态 JWT**（HMAC-SHA），`Authorization: Bearer` |
| 传输 | 生产环境应使用 **HTTPS**（反向代理终止 TLS） |
| 密钥 | `JWT_SECRET` 环境变量，启动时校验长度 ≥ 32 |
| 登录/注册 | **IP 维度限流**（15 分钟内最多 10 次失败） |
| 密码策略 | 最少 8 位，须同时含字母与数字 |
| 注册 | 默认关闭，防止任意人注册管理账号 |
| CORS | 白名单域名，限定方法与头 |
| 响应头 | `X-Frame-Options: DENY`、`X-Content-Type-Options`、Referrer-Policy |
| 管理 API | `/api/v1/admin/**` 需 `ROLE_ADMIN` |
| 错误信息 | 登录失败统一提示，不区分用户是否存在 |

## 生产部署清单

1. 设置强随机 `JWT_SECRET`（≥ 32 字符），勿提交到 Git。
2. `app.auth.registration-enabled: false`。
3. 修改默认管理员密码：登录后调用 `POST /api/v1/auth/change-password`，或删除 `application.yml` 中的明文 `app.admin.password` 仅保留首启种子逻辑后立刻改密。
4. MySQL 使用独立账号、最小权限；勿将 `root` 暴露公网。
5. `app.cors.allowed-origins` 仅填写真实前端域名。
6. 上传目录 `uploads/` 禁止执行脚本；通过 Nginx/网关只暴露静态读取。

## 环境变量示例

```bash
JWT_SECRET=your-long-random-secret-at-least-32-chars
SPRING_DATASOURCE_URL=jdbc:mysql://...
SPRING_DATASOURCE_USERNAME=site
SPRING_DATASOURCE_PASSWORD=...
```

## 不在 V1 范围（可二期）

- 刷新 Token / 双 Token
- 邮箱验证、2FA
- 访客账号体系
- Redis 分布式限流
- WAF / CAPTCHA
