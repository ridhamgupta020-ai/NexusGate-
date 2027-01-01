CREATE TABLE request_metrics (
  id BIGSERIAL PRIMARY KEY,
  occurred_at TIMESTAMPTZ NOT NULL,
  route_id VARCHAR(100) NOT NULL,
  method VARCHAR(12) NOT NULL,
  status INTEGER NOT NULL CHECK (status BETWEEN 100 AND 599),
  duration_ms BIGINT NOT NULL CHECK (duration_ms >= 0),
  correlation_id VARCHAR(64)
);
CREATE INDEX idx_request_metrics_time ON request_metrics(occurred_at DESC);
CREATE INDEX idx_request_metrics_route_time ON request_metrics(route_id, occurred_at DESC);
CREATE INDEX idx_request_metrics_status_time ON request_metrics(status, occurred_at DESC);
