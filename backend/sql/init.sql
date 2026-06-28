-- AI Voice Assistant Database Init Script
CREATE DATABASE IF NOT EXISTS voice_assistant DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE voice_assistant;

-- User table
CREATE TABLE IF NOT EXISTS `sys_user` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `username` VARCHAR(50) NOT NULL UNIQUE,
  `password` VARCHAR(255) NOT NULL,
  `nickname` VARCHAR(100) DEFAULT '',
  `avatar` VARCHAR(500) DEFAULT '',
  `status` TINYINT DEFAULT 1,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Folder table
CREATE TABLE IF NOT EXISTS `folder` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL,
  `name` VARCHAR(100) NOT NULL,
  `color` VARCHAR(20) DEFAULT '#409EFF',
  `sort_order` INT DEFAULT 0,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Recording table
CREATE TABLE IF NOT EXISTS `recording` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL,
  `folder_id` BIGINT DEFAULT NULL,
  `title` VARCHAR(200) NOT NULL,
  `file_path` VARCHAR(500) NOT NULL,
  `file_size` BIGINT DEFAULT 0,
  `duration` INT DEFAULT 0,
  `content_summary` TEXT,
  `full_summary` TEXT,
  `speech_summary` TEXT,
  `qa_review` TEXT,
  `mind_map` TEXT,
  `transcription` LONGTEXT,
  `status` TINYINT DEFAULT 0,
  `is_important` TINYINT DEFAULT 0,
  `is_deleted` TINYINT DEFAULT 0,
  `deleted_time` DATETIME DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX `idx_user_id` (`user_id`),
  INDEX `idx_folder_id` (`folder_id`),
  INDEX `idx_is_deleted` (`is_deleted`),
  INDEX `idx_is_important` (`is_important`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Model config table
CREATE TABLE IF NOT EXISTS `model_config` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL,
  `model_name` VARCHAR(100) NOT NULL,
  `model_type` VARCHAR(30) NOT NULL,
  `provider` VARCHAR(50) NOT NULL,
  `api_url` VARCHAR(500) DEFAULT '',
  `api_key` VARCHAR(500) DEFAULT '',
  `model_id` VARCHAR(100) DEFAULT '',
  `extra_config` TEXT,
  `is_default` TINYINT DEFAULT 0,
  `status` TINYINT DEFAULT 1,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX `idx_user_id` (`user_id`),
  INDEX `idx_model_type` (`model_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
