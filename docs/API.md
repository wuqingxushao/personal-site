# API Reference

Base URL: `http://localhost:8080`

All responses use the envelope:

```json
{
  "success": true,
  "data": {},
  "error": null,
  "meta": null
}
```

List endpoints may include `meta: { "page", "size", "total" }` when `page` and `size` query params are provided.

## Public (`/api/v1/public`)

| Method | Path | Description |
|--------|------|-------------|
| GET | `/site` | Site metadata (name, tagline, email, social) |
| GET | `/about` | About page (bio, timeline, skills) |
| GET | `/projects?type=work` | Published projects |
| GET | `/projects/{slug}?type=work` | Project detail |
| GET | `/lab` | Published lab projects (`type=lab`) |
| GET | `/posts` | Published posts |
| GET | `/posts/{slug}` | Post detail |
| POST | `/projects/{slug}/view?type=work` | Increment project view count |
| POST | `/posts/{slug}/view` | Increment post view count |
| POST | `/contact` | Submit contact form |
| GET | `/weather?lat=&lon=` | Location label + live weather at coordinates |
| GET | `/weather/current` | Approximate location + weather from client IP |
| GET | `/weather/places?q=` | City search (Open-Meteo geocoding, min 2 chars) |

### Weather (`data`)

四档天气类型 `weatherType`：`rain` | `snow` | `clear` | `fog`（与前端背景一致）。

```json
{
  "lat": 31.23,
  "lon": 121.47,
  "label": "上海 · CN",
  "weatherType": "rain",
  "weatherCode": 61,
  "temperatureC": 18.0
}
```

本地开发时 IP 常为 `127.0.0.1`，`/weather/current` 会返回 `LOCATION_UNAVAILABLE`，请改用经纬度或 `/weather/places` 搜索。

### Contact body

```json
{
  "name": "string",
  "email": "user@example.com",
  "subject": "string",
  "body": "string"
}
```

## Auth (`/api/v1/auth`)

管理端使用。访客浏览 **不需要** 登录。

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| POST | `/login` | 否 | 登录，返回 JWT |
| POST | `/register` | 否 | 注册管理员（需 `app.auth.registration-enabled=true`） |
| GET | `/me` | Bearer | 当前用户信息 |
| POST | `/change-password` | Bearer | 修改密码 |

### Login / Register body

```json
{ "username": "admin", "password": "admin123" }
```

注册用户名规则：`^[a-zA-Z0-9_.-]+$`，长度 3–64；密码至少 8 位且含字母与数字。

### Login response (`data`)

```json
{
  "token": "eyJ...",
  "tokenType": "Bearer",
  "expiresInMinutes": 480,
  "username": "admin",
  "role": "ADMIN"
}
```

### Change password body

```json
{
  "currentPassword": "admin123",
  "newPassword": "NewPass123"
}
```

Use header on admin routes: `Authorization: Bearer <token>`

## Admin (`/api/v1/admin`, requires JWT)

| Method | Path | Description |
|--------|------|-------------|
| GET/POST | `/projects` | List / create projects |
| GET/PUT/DELETE | `/projects/{id}` | CRUD |
| GET/POST | `/posts` | List / create posts |
| GET/PUT/DELETE | `/posts/{id}` | CRUD |
| GET/PUT | `/about` | About profile |
| GET | `/contact-messages` | Inbox |
| PATCH | `/contact-messages/{id}/status` | `{ "status": "read" }` |
| GET | `/media` | Media library list (`page`, `size`, `mimeType` optional) |
| GET | `/media/{id}` | Media item detail |
| POST | `/media/upload` | Multipart `file` |
| PATCH | `/media/{id}` | Update `altText` |
| DELETE | `/media/{id}` | Delete file (409 if referenced) |
| GET | `/weather/current` | Current location + weather (IP; optional `lat`/`lon`) |

### Admin weather

`GET /weather/current` — 需 JWT。无 `lat`/`lon` 时按请求 IP 定位；传入 `lat`+`lon` 时直接查该坐标天气（适合本地后台调试）。

响应格式同公开接口 `LocationWeatherDto`。

### Media item (`data`)

```json
{
  "id": 1,
  "url": "/uploads/uuid.png",
  "altText": "cover.png",
  "mimeType": "image/png",
  "fileSize": 12345,
  "createdAt": "2026-05-26T10:00:00",
  "inUse": false
}
```

Files are served at `GET /uploads/{filename}` (no JWT).
