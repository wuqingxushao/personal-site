INSERT INTO about_profile (id, bio, resume_url)
VALUES (1, '设计与代码的交叉点上做产品、写工具、记思考。偏好克制界面与可维护的系统。', '#');

INSERT INTO timeline_events (title, kind, start_label, end_label, sort_order) VALUES
('全栈开发', 'work', '2022', '至今', 1),
('计算机科学', 'edu', '2018', '2022', 2);

INSERT INTO skill_groups (category, sort_order) VALUES
('前端', 1),
('后端', 2),
('工具', 3);

INSERT INTO skill_items (group_id, name, sort_order) VALUES
(1, 'Vue', 1), (1, 'TypeScript', 2), (1, 'CSS', 3),
(2, 'Spring Boot', 1), (2, 'MySQL', 2),
(3, 'Git', 1), (3, 'Docker', 2);

INSERT INTO projects (slug, type, title, summary, year, role, status, featured, sort_order, view_count, published_at) VALUES
('quantum-notes', 'work', '量子笔记', '跨端笔记与知识图谱实验', 2025, '独立开发', 'published', 1, 1, 1240, '2025-06-01 10:00:00'),
('starport-editor', 'work', '星港编辑器', '面向创作者的轻量写作环境', 2024, '设计与实现', 'published', 1, 2, 890, '2024-11-01 10:00:00'),
('neural-dashboard', 'work', '神经仪表盘', '可观测性与创意数据叙事', 2024, '全栈', 'published', 1, 3, 652, '2024-08-01 10:00:00'),
('scrcpy-gui', 'lab', 'ScrcpyGui', 'Windows 桌面 Android 投屏 GUI', 2026, '工具', 'published', 0, 1, 2100, '2026-01-15 10:00:00'),
('desktop-pet', 'lab', 'Desktop Pet', '透明置顶 3D 桌面宠物实验', 2025, '实验', 'published', 0, 2, 980, '2025-09-01 10:00:00');

UPDATE projects SET links_json = JSON_OBJECT('demo', '#', 'github', '#') WHERE type = 'lab';

UPDATE projects SET body_json = JSON_OBJECT(
  'problem', '需要一套可扩展、可维护的解决方案。',
  'process', '从需求拆解、原型验证到迭代交付，保持设计与实现同步。',
  'outcome', '形成可复用的模块与文档，支持后续持续演进。'
) WHERE type = 'work';

INSERT INTO posts (slug, title, excerpt, content_md, reading_minutes, featured, status, view_count, published_at) VALUES
('weather-ui-not-forecast', '在界面里做天气，而不是做预报', '用氛围背景响应真实天气，同时保留手动预览。',
'## 引言\n\n天气层是氛围，不是预报仪表盘。\n\n## 实践\n\nOpen-Meteo + 手动预览并存。', 8, 1, 'published', 432, '2026-05-20 09:00:00'),
('palette-discipline', '简约未来的配色纪律', '暗色玻璃拟态里如何控制 accent 与可读性。',
'## 配色\n\n控制 accent 密度与对比度。', 6, 0, 'published', 318, '2026-05-12 09:00:00'),
('static-to-vue', '从静态稿到 Vue 组件', '把设计 tokens 与天气层拆成可复用结构。',
'## 迁移\n\n静态稿 → Vue 组件化。', 10, 0, 'published', 501, '2026-04-28 09:00:00');

INSERT INTO tags (name, type) VALUES
('Vue', 'project'), ('Spring Boot', 'project'), ('TypeScript', 'project'), ('Canvas', 'project'),
('MySQL', 'project'), ('ECharts', 'project'), ('WPF', 'project'), ('开源', 'project'),
('Tauri', 'project'), ('Three.js', 'project'),
('设计', 'post'), ('前端', 'post'), ('Vue', 'post');

INSERT INTO project_tags (project_id, tag_id)
SELECT p.id, t.id FROM projects p JOIN tags t ON t.type = 'project' AND t.name = 'Vue' WHERE p.slug = 'quantum-notes';
INSERT INTO project_tags (project_id, tag_id)
SELECT p.id, t.id FROM projects p JOIN tags t ON t.type = 'project' AND t.name = 'Spring Boot' WHERE p.slug = 'quantum-notes';
INSERT INTO project_tags (project_id, tag_id)
SELECT p.id, t.id FROM projects p JOIN tags t ON t.type = 'project' AND t.name = 'TypeScript' WHERE p.slug = 'starport-editor';
INSERT INTO project_tags (project_id, tag_id)
SELECT p.id, t.id FROM projects p JOIN tags t ON t.type = 'project' AND t.name = 'Canvas' WHERE p.slug = 'starport-editor';
INSERT INTO project_tags (project_id, tag_id)
SELECT p.id, t.id FROM projects p JOIN tags t ON t.type = 'project' AND t.name = 'MySQL' WHERE p.slug = 'neural-dashboard';
INSERT INTO project_tags (project_id, tag_id)
SELECT p.id, t.id FROM projects p JOIN tags t ON t.type = 'project' AND t.name = 'ECharts' WHERE p.slug = 'neural-dashboard';
INSERT INTO project_tags (project_id, tag_id)
SELECT p.id, t.id FROM projects p JOIN tags t ON t.type = 'project' AND t.name = 'WPF' WHERE p.slug = 'scrcpy-gui';
INSERT INTO project_tags (project_id, tag_id)
SELECT p.id, t.id FROM projects p JOIN tags t ON t.type = 'project' AND t.name = '开源' WHERE p.slug = 'scrcpy-gui';
INSERT INTO project_tags (project_id, tag_id)
SELECT p.id, t.id FROM projects p JOIN tags t ON t.type = 'project' AND t.name = 'Tauri' WHERE p.slug = 'desktop-pet';
INSERT INTO project_tags (project_id, tag_id)
SELECT p.id, t.id FROM projects p JOIN tags t ON t.type = 'project' AND t.name = 'Three.js' WHERE p.slug = 'desktop-pet';

INSERT INTO post_tags (post_id, tag_id)
SELECT p.id, t.id FROM posts p JOIN tags t ON t.type = 'post' AND t.name = '设计' WHERE p.slug = 'weather-ui-not-forecast';
INSERT INTO post_tags (post_id, tag_id)
SELECT p.id, t.id FROM posts p JOIN tags t ON t.type = 'post' AND t.name = '前端' WHERE p.slug = 'weather-ui-not-forecast';
INSERT INTO post_tags (post_id, tag_id)
SELECT p.id, t.id FROM posts p JOIN tags t ON t.type = 'post' AND t.name = '设计' WHERE p.slug = 'palette-discipline';
INSERT INTO post_tags (post_id, tag_id)
SELECT p.id, t.id FROM posts p JOIN tags t ON t.type = 'post' AND t.name = 'Vue' WHERE p.slug = 'static-to-vue';
