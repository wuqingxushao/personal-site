# 天气设置 UI 设计说明

## 预览

在浏览器中打开静态设计稿（需从 `frontend` 目录起本地服务，以便加载背景图）：

```bash
cd frontend
npm run dev
# 访问 http://localhost:5173/design/weather-ui-design.html
```

或直接打开 `frontend/design/weather-ui-design.html`（背景图路径为 `/assets/...` 时建议走 dev server）。

画板切换：**全部画板** · **实时模式** · **自定义模式** · **未设位置**

---

## 设计目标

| 项 | 说明 |
|----|------|
| 风格统一 | Popover 内所有可点击控件使用与顶栏相同的 **玻璃胶囊**（`border-radius: 999px`、`--glass-border`、`rgba(12,14,20,0.55)`） |
| 无默认城市 | 不展示「上海（默认）」；未定位时显示 **未设置** + 搜索 / 当前位置 |
| 预设精简 | 每类天气仅 **5K全幅**、**柔和**；移除超宽 / 超宽·源 |
| 上传独立 | 「自定义背景」单独区块，预设区不再出现「上传」芯片 |

---

## 信息架构

```
顶栏 header-pill
├── 登录 / 管理
├── 天气徽章「{天气} · 实时|自定义」  ← 点击展开 Popover
└── 退出 / 站点 ↗

Popover
├── 模式切换 [ 实时 | 自定义 ]          ← 圆角分段，同 pill 材质
├── 位置（始终可见）
│   ├── 当前地名 / 未设置
│   ├── [ 搜索框……………… ] [ 搜索 ]
│   ├── 搜索结果列表（可选）
│   └── [ 当前位置 ] [ 刷新天气 ]       ← 刷新仅实时且有坐标
├── 状态卡
│   ├── 实时 → 雨 · 18°C / 请先设置位置
│   └── 背景 → 雨 · 实时|自定义
├── （仅自定义）天气类型 [雨][雪][晴][雾]
├── （仅自定义）背景预设 [5K全幅][柔和]
└── （仅自定义）自定义背景 [上传图片][移除] + 分辨率 meta
```

---

## 组件规格（与 `main.css` 对齐）

| Token | 值 |
|-------|-----|
| Popover 宽度 | `min(19rem, 100vw - 1.5rem)` |
| Popover 圆角 | `0.85rem` |
| Pill / Chip 高度 | `min-height: 2rem` |
| Pill 字号 | `0.72rem` |
| 区块标签 | `0.66rem`，`--muted`，字间距 `0.04em` |
| 选中态 | 边框 `rgba(255,255,255,0.32)`，背景 `rgba(255,255,255,0.12)` |
| 危险按钮 | 文字 `#fca5a5`，边框 `rgba(248,113,113,0.35)` |

---

## 三种状态画板

### A · 实时模式

- 顶栏徽章：`雨 · 实时`
- 已选位置，可刷新天气
- 底部提示文案引导切换自定义

### B · 自定义模式

- 顶栏徽章：`雨 · 自定义`
- 展开天气类型、双预设、上传区
- 搜索可展示下拉候选

### C · 未设位置

- 位置行：`未设置`
- 实时行：`请先设置位置`
- 可展示定位错误提示（红色小字）

---

## API（后端代理 Open-Meteo + IP 定位）

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/v1/public/weather?lat=&lon=` | 经纬度 → 地名 + 实时天气 |
| GET | `/api/v1/public/weather/current` | 访问者 IP 近似定位 + 天气（本地 IP 常不可用） |
| GET | `/api/v1/public/weather/places?q=` | 城市搜索 |

前端通过 `frontend/src/api/public.js` 调用，Pinia：`frontend/src/stores/weather.js`。

## 实现对照

| 设计 | 代码 |
|------|------|
| Popover 结构 | `frontend/src/components/WeatherPopover.vue` |
| 状态与定位 | `frontend/src/stores/weather.js` |
| 样式 | `frontend/src/styles/main.css`（`.weather-popover*`、`.header-pill`） |
| 背景预设数据 | `frontend/src/data/weatherBackgrounds.js` |
| 后端服务 | `backend/.../PublicWeatherController.java` |
