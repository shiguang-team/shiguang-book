-- Alpha v0.2 -> Beta v0.3 平滑升级脚本（保留历史数据）
USE `shiguang`;

ALTER TABLE `book`
    ADD COLUMN `images` VARCHAR(1200) DEFAULT NULL COMMENT '多图地址(逗号分隔)' AFTER `cover`,
    ADD COLUMN `isbn` VARCHAR(20) DEFAULT NULL COMMENT 'ISBN编号' AFTER `images`,
    ADD COLUMN `author` VARCHAR(60) DEFAULT NULL COMMENT '作者' AFTER `isbn`,
    ADD KEY `idx_isbn` (`isbn`);

CREATE TABLE IF NOT EXISTS `book_want` (
    `id`          BIGINT         NOT NULL AUTO_INCREMENT,
    `title`       VARCHAR(80)    NOT NULL COMMENT '求购书名',
    `category`    VARCHAR(20)    NOT NULL COMMENT '分类',
    `max_price`   DECIMAL(10, 2) NOT NULL COMMENT '心理最高价',
    `dept`        VARCHAR(40)             DEFAULT NULL COMMENT '院系',
    `description` VARCHAR(300)            DEFAULT NULL COMMENT '补充说明',
    `buyer_id`    BIGINT         NOT NULL COMMENT '发布者 id',
    `status`      TINYINT        NOT NULL DEFAULT 1 COMMENT '1 求购中 0 已求到',
    `deleted`     TINYINT        NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `created_at`  DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`  DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_want_status_created` (`deleted`, `status`, `created_at` DESC),
    KEY `idx_want_buyer` (`buyer_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='校园求购表（Beta v0.3）';