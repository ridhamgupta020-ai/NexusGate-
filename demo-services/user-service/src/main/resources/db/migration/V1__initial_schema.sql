CREATE TABLE user_profiles (
 id BIGSERIAL PRIMARY KEY, email VARCHAR(254) NOT NULL UNIQUE, display_name VARCHAR(120) NOT NULL,
 created_at TIMESTAMPTZ NOT NULL DEFAULT now(), updated_at TIMESTAMPTZ NOT NULL DEFAULT now());
CREATE INDEX idx_user_profiles_display_name ON user_profiles (lower(display_name));
INSERT INTO user_profiles (email, display_name) VALUES ('alex@example.test','Alex Morgan'),('sam@example.test','Sam Rivera');
