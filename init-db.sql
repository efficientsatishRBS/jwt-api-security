-- ====================================
-- CLEANUP (only for local/dev setup)
-- ====================================
DROP TABLE IF EXISTS refresh_tokens CASCADE;
DROP TABLE IF EXISTS user_roles CASCADE;
DROP TABLE IF EXISTS users CASCADE;
DROP TABLE IF EXISTS roles CASCADE;

-- ====================================
-- CREATE TABLES
-- ====================================

-- ---- Roles Table ----
CREATE TABLE roles (
    id BIGSERIAL PRIMARY KEY,
    role_name VARCHAR(100) UNIQUE NOT NULL
);

-- ---- Users Table ----
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- ---- User Roles Join Table ----
CREATE TABLE user_roles (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE
);

-- ---- Refresh Tokens Table ----
CREATE TABLE refresh_tokens (
    id BIGSERIAL PRIMARY KEY,
    token VARCHAR(500) UNIQUE NOT NULL,
    user_id BIGINT NOT NULL,
    expiry_date TIMESTAMP NOT NULL,
    revoked BOOLEAN NOT NULL DEFAULT FALSE,
    replaced_by VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- ====================================
-- SEED DATA
-- ====================================

-- ---- Insert Roles ----
INSERT INTO roles (role_name) VALUES ('ROLE_USER');
INSERT INTO roles (role_name) VALUES ('ROLE_ADMIN');

-- ---- Insert Users ----
-- password = 'password' encoded with BCrypt
INSERT INTO users (username, password, enabled)
VALUES 
('john', '$2a$10$D9UvFpeT.D4/EC5EJb5EBORmKn1jKfHu9NckMDQvRZ7qC5oJZz0Z2', TRUE),
('admin', '$2a$10$D9UvFpeT.D4/EC5EJb5EBORmKn1jKfHu9NckMDQvRZ7qC5oJZz0Z2', TRUE);

-- ---- Assign Roles ----
INSERT INTO user_roles (user_id, role_id) VALUES (1, 1); -- john -> ROLE_USER
INSERT INTO user_roles (user_id, role_id) VALUES (2, 2); -- admin -> ROLE_ADMIN

-- ---- Insert Sample Refresh Token ----
INSERT INTO refresh_tokens (token, user_id, expiry_date, revoked)
VALUES ('sample-token-123', 1, NOW() + INTERVAL '7 days', FALSE);
