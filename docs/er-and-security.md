# 数据库 ER 结构与接口安全架构总结（张佳鹏，Gamma #47 勘误更新）

## 一、核心数据表（6 张表）关系说明
1. `user`（用户表）：`phone` 唯一索引，密码经 `BCryptPasswordEncoder` 哈希存储，对外返回统一脱敏。
2. `book`（书籍表）：`seller_id` 关联 `user.id`；启用 `@TableLogic` 逻辑删除（`deleted`）；建立最左前缀联合索引 `idx_del_status_cat_created` 与 `idx_isbn`。
3. `message`（站内留言表）：`book_id` 关联书籍，冗余 `receiver_id` 提速会话聚合与未读数（`is_read`）统计。
4. `favorite`（收藏表）：`uk_user_book (user_id, book_id)` 唯一约束防并发重复收藏；详情/列表批量 `GROUP BY` 统计收藏热度 `favoriteCount`。
5. `login_attempt`（登录尝试表）：统计最近一次成功登录后（或 10 分钟窗口内）的连续失败次数，满 5 次返回 `429` 锁定。
6. `book_want`（校园求购表，Beta 新增）：`buyer_id` 关联 `user.id`；支持 `deleted` 逻辑删除、`idx_want_status_created` 与智能匹配推荐。

## 二、接口安全与上传加固（Gamma v0.4）
- **归属权校验**：写操作统一调用 `BookService#mustOwn()` / `WantBookService#mustOwn()` 校验归属权，防越权修改与删除。
- **2C2G 轻量级 Token 黑名单**：`TokenBlacklistService` 采用 `ConcurrentHashMap` 存储已注销 Token 的过期时间戳，配合 `@Scheduled` 每小时清理，零外部容器开销。
- **上传魔数与超限拦截**：`ImageMagicValidator` 校验 JPEG/PNG/WEBP 文件头魔数防伪造扩展名绕过；`GlobalExceptionHandler` 显式拦截 `MaxUploadSizeExceededException` 返回业务码 `400`。
- **网关层加固**：Nginx 开启 `server_tokens off`、`X-Content-Type-Options: nosniff`、`X-Frame-Options: SAMEORIGIN` 与 `Referrer-Policy` 安全响应头。
