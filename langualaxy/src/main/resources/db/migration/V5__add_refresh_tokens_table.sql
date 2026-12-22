CREATE TABLE refresh_tokens (
    id bigint(20) NOT NULL AUTO_INCREMENT PRIMARY KEY,
    token varchar(255) UNIQUE NOT NULL,
    user_id bigint(20) NOT NULL,
    expires_at DATETIME NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
) DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;