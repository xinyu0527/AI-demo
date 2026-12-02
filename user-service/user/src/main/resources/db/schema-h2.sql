CREATE TABLE IF NOT EXISTS biz_user (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(64) NOT NULL,
    real_name VARCHAR(64) NOT NULL,
    password VARCHAR(100) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    user_type TINYINT NOT NULL DEFAULT 2,
    email VARCHAR(128) DEFAULT NULL,
    third_party_id VARCHAR(64) DEFAULT NULL,
    org_id BIGINT DEFAULT NULL,
    avatar VARCHAR(255) DEFAULT NULL,
    status TINYINT NOT NULL DEFAULT 1,
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    CONSTRAINT uk_biz_user_name UNIQUE (name),
    CONSTRAINT uk_biz_user_phone UNIQUE (phone)
);

CREATE INDEX IF NOT EXISTS idx_biz_user_user_type ON biz_user (user_type);
CREATE INDEX IF NOT EXISTS idx_biz_user_email ON biz_user (email);
CREATE INDEX IF NOT EXISTS idx_biz_user_third_party_id ON biz_user (third_party_id);
CREATE INDEX IF NOT EXISTS idx_biz_user_org_id ON biz_user (org_id);
