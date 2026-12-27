# Gamma v0.4 接口与安全增量测试用例集（TC-67 ~ TC-88，累计 88 条）

> 在 Alpha（`TC-01 ~ TC-46`）与 Beta（`TC-47 ~ TC-66`）基础上，覆盖 Gamma 第 13 ~ 14 周 **22 条**增量与安全加固回归用例，累计 **88 条**。

| 用例编号 | 接口 / 模块 | 测试场景 | 预期结果 | 验证方式 |
| :--- | :--- | :--- | :--- | :--- |
| TC-67 | `GET /api/messages/conversations` | 会话关联书籍为在售 / 已下架 / 已软删 | `bookStatus` 准确返回 `1 / 0 / -1`，无空指针 | 单测 + 联调 |
| TC-68 | `PUT /api/messages/conversations/read` | 针对指定 `bookId` 与 `peerId` 标为已读 | 仅清理该会话未读并触发 WS `UNREAD_COUNT` 推送 | 单测 + 联调 |
| TC-69 | `PUT /api/messages/conversations/read` | 缺失 `bookId` 或 `peerId` 参数 | `GlobalExceptionHandler` 返回 `code=400` | 单测覆盖 |
| TC-70 | `POST /api/upload` | 上传伪装成 `.jpg` 的 `.exe`/HTML 文本文件 | `ImageMagicValidator` 拦截并返回 `code=400` | 单测覆盖 |
| TC-71 | `POST /api/upload` | 上传超过 Spring `2MB` 上限的文件 | 返回友好业务码 `code=400` | 单测覆盖 |
| TC-72 | `POST /api/auth/login` | 失败 4 次后成功登录 1 次，紧接再输错 1 次 | 失败窗口自上次成功起重置，不误触发 `429` 锁定 | 单测覆盖 |
| TC-73 | `PUT /api/user/me` | 更新昵称与院系（含空白院系归一化） | `code=0`，返回脱敏用户，空白院系置为`"未填写"` | 单测 + UI |
| TC-74 | `GET /api/health` | 免登录访问健康监控端点 | 返回 `version="0.4.0"`、`javaVersion`、`uptimeSeconds`、`rateLimitBucketSize` | 联调实测 |
| TC-75 | `GET /api/books` | 传入反向价格区间 `minPrice=50&maxPrice=10` | 返回 `code=400`，不触发无效查库 | 单测覆盖 |
| TC-76 | `GET /api/books/{id}` | 查询被多人收藏的书籍详情 | 返回准确 `favoriteCount` 聚合值 | 单测覆盖 |
| TC-77 | `PUT /api/wants/{id}` & `GET /api/wants/depts` | 发布者编辑求购 / 非本人越权编辑 / 动态拉取院系 | 本人 `code=0`；非本人 `403`；院系去重排序 | 单测覆盖 |
| TC-78 | `GET /api/wants/{id}/matches` | 求购标题`"深入理解计算机系统（CSAPP）"`匹配`"CSAPP 原书第3版"` | 英文缩写别名命中并返回 Top 5 在售候选 | 单测覆盖 |
| TC-79 | `DELETE /api/messages/conversations` | 清理本人与指定对端在某本书下的会话记录 | 软删除目标会话双向留言并返回 `deleted`，刷新未读角标 | 单测覆盖 |
| TC-80 | `DELETE /api/messages/conversations` | 缺参或调用单条撤回 `DELETE /api/messages/{id}` | 缺参返回 `code=400`；单条删除校验发件人归属权 | 单测 + UI |
| TC-81 | 站内面交意向卡 | 买卖双方在会话内发送并确认 `【面交意向卡】` | 双方气泡正确解析结构化卡片，卖家可一键成交下架 | 前端联调 |
| TC-82 | 个人中心 375px 适配 | iPhone SE (`375×667`) 打开个人中心“我发布的书籍” | 自动切换移动端卡片视图，无 `<el-table>` 横向溢出 | 实机走查 |
| TC-83 | `JwtUtil` 强密钥启动校验 | `strict-secret=true` 下配置默认密钥或短密钥 | `validateSecretOnStartup` 抛出 `IllegalStateException` | 单测覆盖 |
| TC-84 | `RateLimitInterceptor` | 同 IP 1 分钟内连续 `POST /api/auth/register` 第 11 次 | 返回 HTTP `429` JSON，不影响不同 IP 请求 | 单测覆盖 |
| TC-85 | `GET /api/stats/overview` | 免登录访问校园交易与院系活跃度统计 | 准确汇总在售书量、求购量与 Top 6 院系活跃榜 | 单测 + 联调 |
| TC-86 | `GET /api/wants/my-matches` | 已登录买家拉取求购匹配汇总 | 过滤本人发布与超预算书籍，按匹配度排序返回 | 单测覆盖 |
| TC-87 | `WS /api/ws/messages` (`WANT_MATCH`) | 新书上架命中某位买家的求购单 | 服务端实时向在线买家推送 `WANT_MATCH` 提醒 | 单测覆盖 |
| TC-88 | 暗黑无障碍对比度巡检 | 浅色 / 深色模式下核查核心按钮、价格强调色与焦点框 | 使用 `--sg-accent`（深色 `#f2746b` 对比度 > 6:1），支持 `:focus-visible` | 4 端走查 |
