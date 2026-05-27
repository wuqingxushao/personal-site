ALTER TABLE site_settings ADD COLUMN nav_modules_json JSON NOT NULL DEFAULT JSON_ARRAY();
ALTER TABLE site_settings ADD COLUMN theme_json JSON NOT NULL DEFAULT JSON_OBJECT();

UPDATE site_settings
SET
    nav_modules_json = JSON_ARRAY(
        JSON_OBJECT('id', 'home', 'label', '首页', 'path', '/', 'routeName', 'home', 'enabled', true, 'order', 0),
        JSON_OBJECT('id', 'writing', 'label', '日志', 'path', '/writing', 'routeName', 'writing', 'enabled', true, 'order', 1),
        JSON_OBJECT('id', 'work', 'label', '作品', 'path', '/work', 'routeName', 'work', 'enabled', true, 'order', 2),
        JSON_OBJECT('id', 'lab', 'label', '实验室', 'path', '/lab', 'routeName', 'lab', 'enabled', true, 'order', 3),
        JSON_OBJECT('id', 'contact', 'label', '联系', 'path', '/contact', 'routeName', 'contact', 'enabled', true, 'order', 4)
    ),
    theme_json = JSON_OBJECT(
        'admin', JSON_OBJECT('textColor', '#e8eaed', 'mutedColor', '#c4c8d0', 'fontSizeBase', '16px'),
        'public', JSON_OBJECT('textColor', '#e8eaed', 'mutedColor', '#c4c8d0', 'fontSizeBase', '16px')
    )
WHERE id = 1;
