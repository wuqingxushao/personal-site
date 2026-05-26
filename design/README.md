# 个人站 UI 预览 · 天气背景

## 预览方式

在浏览器中打开：

```
C:\Users\25939\Projects\personal-site\design\index.html
```

或本地起一个静态服务：

```powershell
cd C:\Users\25939\Projects\personal-site\design
python -m http.server 5173
```

然后访问 http://localhost:5173

## 四张背景与天气映射

| 背景文件 | 场景 | 触发天气（Open-Meteo） |
|----------|------|------------------------|
| `bg-rain.png` | 暴雨山峦 | 大雨、雷暴、阵雨 |
| `bg-snow.png` | 暴雪山峰 | 降雪、阵雪 |
| `bg-clear.png` | 云海日出 | 晴、少云 |
| `bg-fog.png` | 雨夜玻璃窗 | 雾、毛毛雨、阴天、小雨 |

## 交互

- 进入页面后请求定位（失败则用上海坐标），调用 [Open-Meteo](https://open-meteo.com/) 自动切换背景
- 右上角徽章显示当前档位（如「雾 · 实时」）
- 底部可手动点 雨/雪/晴/雾 预览；手动选择后不再自动覆盖
- Canvas 叠加轻微粒子动效

## 设计风格（参考最后一张稿）

- 暗色 `#0A0C10`、暖纸字 `#E5E1DA`、蓝灰按钮 `#4A5D75`
- 玻璃拟态底栏三列导览
- 衬线大标题 + 顶部居中导航

背景图路径：`../assets/images/backgrounds/`
