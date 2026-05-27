CREATE TABLE site_settings (
    id BIGINT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    tagline VARCHAR(512) NOT NULL DEFAULT '',
    email VARCHAR(255) NOT NULL DEFAULT '',
    available TINYINT NOT NULL DEFAULT 1,
    social_json JSON NOT NULL,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE weather_preferences (
    id BIGINT PRIMARY KEY,
    mode VARCHAR(16) NOT NULL DEFAULT 'live',
    custom_weather VARCHAR(16) NULL,
    location_lat DOUBLE NULL,
    location_lon DOUBLE NULL,
    location_label VARCHAR(255) NULL,
    background_ids_json JSON NOT NULL,
    fallback_enabled TINYINT NOT NULL DEFAULT 0,
    fallback_lat DOUBLE NULL,
    fallback_lon DOUBLE NULL,
    fallback_label VARCHAR(255) NULL,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE weather_custom_backgrounds (
    weather_type VARCHAR(16) NOT NULL PRIMARY KEY,
    media_id BIGINT NOT NULL,
    CONSTRAINT fk_weather_custom_media FOREIGN KEY (media_id) REFERENCES media (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO site_settings (id, name, tagline, email, available, social_json) VALUES (
    1,
    '你的名字',
    '构建工具 · 记录思考 · 发布作品',
    'hello@example.com',
    1,
    JSON_ARRAY(
        JSON_OBJECT('label', 'GitHub', 'href', 'https://github.com'),
        JSON_OBJECT('label', 'X', 'href', 'https://x.com')
    )
);

INSERT INTO weather_preferences (
    id, mode, background_ids_json, fallback_enabled, fallback_lat, fallback_lon, fallback_label
) VALUES (
    1,
    'live',
    JSON_OBJECT('rain', 'uhd-full', 'snow', 'uhd-full', 'clear', 'uhd-full', 'fog', 'uhd-full'),
    1,
    35.40745,
    116.435644,
    '本地默认'
);
