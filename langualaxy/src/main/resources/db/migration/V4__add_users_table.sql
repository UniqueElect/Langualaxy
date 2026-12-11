CREATE TABLE users (
    id bigint(20) NOT NULL AUTO_INCREMENT PRIMARY KEY,
    username  varchar(255) UNIQUE NOT NULL,
    email  varchar(255) UNIQUE NOT NULL,
    password varchar(255) NOT NULL,
    role varchar(20) NOT NULL DEFAULT 'USER'
) DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;