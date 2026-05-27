-- 补齐应入库但未关联的数据，并清理已被取代的天气替换媒体记录

-- 1) 媒体显示名与磁盘文件名一致
UPDATE media
SET alt_text = SUBSTRING_INDEX(SUBSTRING_INDEX(url, '?', 1), '/', -1)
WHERE deleted = 0
  AND url IS NOT NULL
  AND url <> '';

-- 2) 删除已被新替换图取代、且不再被任何表引用的媒体
DELETE FROM media
WHERE id IN (11, 12, 13)
  AND deleted = 0
  AND id NOT IN (SELECT media_id FROM weather_custom_backgrounds)
  AND id NOT IN (SELECT media_id FROM weather_preset_backgrounds);

-- 3) 作品封面（使用媒体库上传与天气上传中仍保留的文件）
UPDATE projects
SET cover_media_id = 14
WHERE slug = 'quantum-notes'
  AND cover_media_id IS NULL
  AND EXISTS (SELECT 1 FROM media WHERE id = 14 AND deleted = 0);

UPDATE projects
SET cover_media_id = 10
WHERE slug = 'starport-editor'
  AND cover_media_id IS NULL
  AND EXISTS (SELECT 1 FROM media WHERE id = 10 AND deleted = 0);

UPDATE projects
SET cover_media_id = 9
WHERE slug = 'neural-dashboard'
  AND cover_media_id IS NULL
  AND EXISTS (SELECT 1 FROM media WHERE id = 9 AND deleted = 0);

UPDATE projects
SET cover_media_id = 8
WHERE slug = 'scrcpy-gui'
  AND cover_media_id IS NULL
  AND EXISTS (SELECT 1 FROM media WHERE id = 8 AND deleted = 0);

UPDATE projects
SET cover_media_id = 9
WHERE slug = 'desktop-pet'
  AND cover_media_id IS NULL
  AND EXISTS (SELECT 1 FROM media WHERE id = 9 AND deleted = 0);

-- 4) 文章封面
UPDATE posts
SET cover_media_id = 8
WHERE slug = 'weather-ui-not-forecast'
  AND cover_media_id IS NULL
  AND EXISTS (SELECT 1 FROM media WHERE id = 8 AND deleted = 0);

UPDATE posts
SET cover_media_id = 9
WHERE slug = 'palette-discipline'
  AND cover_media_id IS NULL
  AND EXISTS (SELECT 1 FROM media WHERE id = 9 AND deleted = 0);

UPDATE posts
SET cover_media_id = 10
WHERE slug = 'static-to-vue'
  AND cover_media_id IS NULL
  AND EXISTS (SELECT 1 FROM media WHERE id = 10 AND deleted = 0);

-- 5) 关于页头像
UPDATE about_profile
SET avatar_media_id = 8
WHERE id = 1
  AND avatar_media_id IS NULL
  AND EXISTS (SELECT 1 FROM media WHERE id = 8 AND deleted = 0);

-- 6) 全站天气：将回退坐标写入正式位置字段（便于管理端展示与 API 一致）
UPDATE weather_preferences
SET location_lat = fallback_lat,
    location_lon = fallback_lon,
    location_label = fallback_label
WHERE id = 1
  AND fallback_enabled = 1
  AND location_lat IS NULL
  AND location_lon IS NULL
  AND fallback_lat IS NOT NULL
  AND fallback_lon IS NOT NULL;
