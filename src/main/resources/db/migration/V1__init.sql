CREATE TABLE IF NOT EXISTS links (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  code VARCHAR(32) NOT NULL,
  original_url VARCHAR(2048) NOT NULL,
  created_at TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  expires_at TIMESTAMP(3) NULL,
  enabled BOOLEAN NOT NULL DEFAULT TRUE,
  created_by VARCHAR(128) NULL,
  CONSTRAINT uq_links_code UNIQUE (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE INDEX idx_links_enabled_expires ON links (enabled, expires_at);

CREATE TABLE IF NOT EXISTS click_events (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  link_id BIGINT NOT NULL,
  clicked_at TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  ip_hash BINARY(32) NULL,
  user_agent VARCHAR(512) NULL,
  referer VARCHAR(512) NULL,
  country VARCHAR(2) NULL,
  CONSTRAINT fk_click_events_link FOREIGN KEY (link_id) REFERENCES links(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE INDEX idx_click_events_link_time ON click_events (link_id, clicked_at);

CREATE TABLE IF NOT EXISTS link_daily_stats (
  link_id BIGINT NOT NULL,
  day DATE NOT NULL,
  clicks BIGINT NOT NULL DEFAULT 0,
  PRIMARY KEY (link_id, day),
  CONSTRAINT fk_link_daily_stats_link FOREIGN KEY (link_id) REFERENCES links(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


