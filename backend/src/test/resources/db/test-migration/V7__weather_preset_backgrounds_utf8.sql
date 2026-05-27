CREATE TABLE weather_preset_backgrounds (
    id VARCHAR(48) NOT NULL PRIMARY KEY,
    weather_type VARCHAR(16) NOT NULL,
    preset_id VARCHAR(32) NOT NULL,
    media_id BIGINT NOT NULL,
    UNIQUE (weather_type, preset_id)
);
