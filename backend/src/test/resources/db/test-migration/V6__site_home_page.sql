ALTER TABLE site_settings ADD COLUMN home_json JSON NOT NULL DEFAULT JSON_OBJECT();

UPDATE site_settings
SET home_json = JSON_OBJECT(
    'heroEyebrow', '你好，我是',
    'heroQuote', '在持续下雨的互联网里，我记录还没被遗忘的东西。',
    'heroMotto', '代码是我在这个世界留下的痕迹。',
    'primaryCta', JSON_OBJECT('label', '查看作品', 'path', '/work'),
    'secondaryCta', JSON_OBJECT('label', '阅读日志', 'path', '/writing'),
    'recentLogs', JSON_OBJECT('title', '最近日志', 'linkLabel', '查看全部', 'limit', 3),
    'featuredWorks', JSON_OBJECT('title', '精选作品', 'linkLabel', '查看全部', 'limit', 2),
    'availableLabel', '可合作'
)
WHERE id = 1;
