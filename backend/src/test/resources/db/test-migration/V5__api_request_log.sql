CREATE TABLE api_request_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    method VARCHAR(16) NOT NULL,
    uri VARCHAR(512) NOT NULL,
    query_string VARCHAR(1024),
    request_headers CLOB,
    request_body CLOB,
    response_status INT NOT NULL,
    response_body CLOB,
    client_ip VARCHAR(64),
    username VARCHAR(64),
    duration_ms BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
