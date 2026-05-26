# 个人站前端 · Vue 3

玻璃拟态暗色 UI + 四档天气背景（Open-Meteo 自动切换）。

## 开发

```powershell
cd C:\Users\25939\Projects\personal-site\frontend
npm install
npm run dev
```

浏览器打开 http://localhost:5173

## 构建

```powershell
npm run build
npm run preview
```

## 路由

| 路径 | 页面 |
|------|------|
| `/` | 首页（Hero + 玻璃导览 + 精选作品 + 日志 + 关于） |
| `/work` | 作品列表 |
| `/work/:slug` | 作品详情 |
| `/writing` | 日志列表 |
| `/writing/:slug` | 文章阅读 |
| `/lab` | 实验室 |
| `/contact` | 联系表单 |

## 背景图

放在 `public/assets/backgrounds/`：

| 文件 | 分辨率 | 说明 |
|------|--------|------|
| `bg-*.webp` / `bg-*.png` | **3840×1440** | 21:9 超宽屏主资源（适配 3820×1440 等） |
| `uhd/bg-*.webp` | **5120×3413** | 宽屏 ≥3000px 时加载，更高像素密度 |

- `bg-rain` — 暴雨 · `bg-snow` — 降雪 · `bg-clear` — 晴 · `bg-fog` — 雾

重新生成：`python scripts/upscale_backgrounds.py`

当前为 mock 数据（`src/data/mock.js`），后续接 Spring Boot API。
