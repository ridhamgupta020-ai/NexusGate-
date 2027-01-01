CREATE TABLE roles (
  id BIGSERIAL PRIMARY KEY,
  name VARCHAR(32) NOT NULL UNIQUE,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
INSERT INTO roles(name) VALUES ('ADMIN'), ('DEVELOPER'), ('VIEWER');

CREATE TABLE users (
  id BIGSERIAL PRIMARY KEY,
  subject VARCHAR(200) NOT NULL UNIQUE,
  email VARCHAR(254) NOT NULL UNIQUE,
  display_name VARCHAR(120) NOT NULL,
  active BOOLEAN NOT NULL DEFAULT true,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE TABLE user_roles (
  user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  role_id BIGINT NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
  PRIMARY KEY (user_id, role_id)
);

CREATE TABLE upstream_services (
  id BIGSERIAL PRIMARY KEY,
  name VARCHAR(100) NOT NULL UNIQUE,
  enabled BOOLEAN NOT NULL DEFAULT true,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE TABLE upstream_instances (
  id BIGSERIAL PRIMARY KEY,
  upstream_service_id BIGINT NOT NULL REFERENCES upstream_services(id) ON DELETE CASCADE,
  target_uri VARCHAR(500) NOT NULL,
  weight INTEGER NOT NULL DEFAULT 1 CHECK (weight > 0),
  enabled BOOLEAN NOT NULL DEFAULT true,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  UNIQUE (upstream_service_id, target_uri)
);
CREATE INDEX idx_upstream_instances_service_enabled ON upstream_instances(upstream_service_id, enabled);

CREATE TABLE rate_limit_policies (
  id BIGSERIAL PRIMARY KEY,
  name VARCHAR(100) NOT NULL UNIQUE,
  capacity INTEGER NOT NULL CHECK (capacity > 0),
  refill_tokens INTEGER NOT NULL CHECK (refill_tokens > 0),
  refill_period_ms BIGINT NOT NULL CHECK (refill_period_ms > 0),
  enabled BOOLEAN NOT NULL DEFAULT true,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE routes (
  id BIGSERIAL PRIMARY KEY,
  route_key VARCHAR(100) NOT NULL UNIQUE,
  path_pattern VARCHAR(300) NOT NULL UNIQUE,
  upstream_service_id BIGINT NOT NULL REFERENCES upstream_services(id),
  methods VARCHAR(100) NOT NULL DEFAULT 'GET,POST,PUT,PATCH,DELETE',
  authorization_policy VARCHAR(32) NOT NULL DEFAULT 'PUBLIC',
  rate_limit_policy_id BIGINT REFERENCES rate_limit_policies(id),
  cache_ttl_seconds INTEGER NOT NULL DEFAULT 0 CHECK (cache_ttl_seconds BETWEEN 0 AND 86400),
  enabled BOOLEAN NOT NULL DEFAULT true,
  version BIGINT NOT NULL DEFAULT 1,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_routes_enabled ON routes(enabled);
CREATE TABLE route_versions (
  id BIGSERIAL PRIMARY KEY,
  route_id BIGINT NOT NULL REFERENCES routes(id) ON DELETE CASCADE,
  version BIGINT NOT NULL,
  snapshot JSONB NOT NULL,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  UNIQUE(route_id, version)
);

CREATE TABLE api_keys (
  id BIGSERIAL PRIMARY KEY,
  owner_user_id BIGINT NOT NULL REFERENCES users(id),
  key_prefix VARCHAR(16) NOT NULL,
  key_hash CHAR(64) NOT NULL UNIQUE,
  name VARCHAR(100) NOT NULL,
  expires_at TIMESTAMPTZ,
  revoked_at TIMESTAMPTZ,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  last_used_at TIMESTAMPTZ
);
CREATE INDEX idx_api_keys_owner ON api_keys(owner_user_id);
CREATE INDEX idx_api_keys_active ON api_keys(key_hash) WHERE revoked_at IS NULL;

CREATE TABLE audit_logs (
  id BIGSERIAL PRIMARY KEY,
  actor_subject VARCHAR(200) NOT NULL,
  action VARCHAR(100) NOT NULL,
  resource_type VARCHAR(100) NOT NULL,
  resource_id VARCHAR(100),
  correlation_id VARCHAR(64),
  created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_audit_logs_created ON audit_logs(created_at DESC);
CREATE INDEX idx_audit_logs_actor ON audit_logs(actor_subject, created_at DESC);

CREATE TABLE configuration_publications (
  id BIGSERIAL PRIMARY KEY,
  version BIGINT NOT NULL UNIQUE,
  published_by VARCHAR(200) NOT NULL,
  route_count INTEGER NOT NULL,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
