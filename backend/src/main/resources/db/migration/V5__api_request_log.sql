CREATE TABLE api_request_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    method VARCHAR(16) NOT NULL,
    uri VARCHAR(512) NOT NULL,
    query_string VARCHAR(1024) NULL,
    request_headers TEXT NULL,
    request_body MEDIUMTEXT NULL,
    response_status INT NOT NULL,
    response_body MEDIUMTEXT NULL,
    client_ip VARCHAR(64) NULL,
    username VARCHAR(64) NULL,
    duration_ms BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_api_request_log_created (created_at DESC),
    INDEX idx_api_request_log_uri (uri(191))
);
