CREATE TABLE weather_preset_backgrounds (
    id VARCHAR(48) NOT NULL PRIMARY KEY,
    weather_type VARCHAR(16) NOT NULL,
    preset_id VARCHAR(32) NOT NULL,
    media_id BIGINT NOT NULL,
    UNIQUE KEY uk_weather_preset (weather_type, preset_id),
    CONSTRAINT fk_weather_preset_media FOREIGN KEY (media_id) REFERENCES media (id)
);

ALTER TABLE api_request_log CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
