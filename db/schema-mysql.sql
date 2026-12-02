-- biz_user 用户表（MySQL 5.7/8.0）
CREATE DATABASE IF NOT EXISTS biz_demo DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE biz_demo;

CREATE TABLE IF NOT EXISTS biz_user (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    name VARCHAR(64) NOT NULL COMMENT '登录名称',
    real_name VARCHAR(64) NOT NULL COMMENT '真实名称',
    password VARCHAR(100) NOT NULL COMMENT 'BCrypt 加密后的密码',
    phone VARCHAR(20) NOT NULL COMMENT '手机号',
    user_type TINYINT NOT NULL DEFAULT 2 COMMENT '用户类型：1-管理员，2-普通用户',
    email VARCHAR(128) DEFAULT NULL COMMENT '邮箱',
    third_party_id VARCHAR(64) DEFAULT NULL COMMENT '第三方平台标识',
    org_id BIGINT DEFAULT NULL COMMENT '组织 ID',
    avatar VARCHAR(255) DEFAULT NULL COMMENT '头像地址',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1-正常，0-禁用',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_biz_user_name (name),
    UNIQUE KEY uk_biz_user_phone (phone),
    KEY idx_biz_user_user_type (user_type),
    KEY idx_biz_user_email (email),
    KEY idx_biz_user_third_party_id (third_party_id),
    KEY idx_biz_user_org_id (org_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';
