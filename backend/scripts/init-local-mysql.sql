-- 在本机 MySQL 上初始化 personal_site 项目库与账号（MySQL 5.7+）
-- 用法（将 YOUR_ROOT_PASSWORD 换成你的 root 密码）：
--   mysql -uroot -p < backend/scripts/init-local-mysql.sql

CREATE DATABASE IF NOT EXISTS personal_site
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

GRANT ALL PRIVILEGES ON personal_site.* TO 'site'@'localhost' IDENTIFIED BY 'site';
GRANT ALL PRIVILEGES ON personal_site.* TO 'site'@'127.0.0.1' IDENTIFIED BY 'site';
FLUSH PRIVILEGES;
