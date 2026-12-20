# Gamma v0.4 接口与安全增量测试用例集（TC-67 ~ TC-78，累计 78 条）

> 在 Alpha（`TC-01 ~ TC-46`）与 Beta（`TC-47 ~ TC-66`）基础上，新增 Gamma 第 13 周 **12 条**加固回归用例，累计 **78 条**。

| 用例编号 | 接口 / 模块 | 测试场景 | 预期结果 | 验证方式 |
| :--- | :--- | :--- | :--- | :--- |
| TC-67 | `GET /api/messages/conversations` | 会话关联书籍为在售 / 已下架 / 已软删 | `bookStatus` 准确返回 `1 / 0 / -1`，无空指针 | 单测 + 联调待验 |
| TC-68 | `PUT /api/messages/conversations/read` | 针对指定 `bookId` 与 `peerId` 标为已读 | 仅清理该会话未读并触发 WS `UNREAD_COUNT` 推送 | 单测 + 联调待验 |
| TC-69 | `PUT /api/messages/conversations/read` | 缺失 `bookId` 或 `peerId` 参数 | `GlobalExceptionHandler` 返回 `code=400` | 单测覆盖 |
| TC-70 | `POST /api/upload` | 上传伪装成 `.jpg` 的 `.exe`/HTML 文本文件 | `ImageMagicValidator` 拦截并返回 `code=400` | 单测覆盖 |
| TC-71 | `POST /api/upload` | 上传超过 Spring `2MB` 上限的文件 | 返回友好业务码 `code=400`（不再跌落为 `500`） | 单测覆盖 |
| TC-72 | `POST /api/auth/login` | 失败 4 次后成功登录 1 次，紧接再输错 1 次 | 失败窗口自上次成功起重置，不误触发 `429` 锁定 | 单测覆盖 |
| TC-73 | `PUT /api/user/me` | 更新昵称与院系（含空白院系归一化） | `code=0`，返回脱敏用户，空白院系置为`"未填写"` | 单测覆盖 |
| TC-74 | `GET /api/health` | 免登录访问健康监控端点 | 返回 `version="0.4.0"`、`javaVersion`、`uptimeSeconds` | 联调待验 |
| TC-75 | `GET /api/books` | 传入反向价格区间 `minPrice=50&maxPrice=10` | 返回 `code=400`，不触发无效查库 | 单测覆盖 |
| TC-76 | `GET /api/books/{id}` | 查询被多人收藏的书籍详情 | 返回准确 `favoriteCount` 聚合值 | 单测覆盖 |
| TC-77 | `PUT /api/wants/{id}` & `GET /api/wants/depts` | 发布者编辑求购 / 非本人越权编辑 / 动态拉取院系 | 本人 `code=0`；非本人 `403`；院系去重排序 | 单测覆盖 |
| TC-78 | `GET /api/wants/{id}/matches` | 求购标题为`"深入理解计算机系统（CSAPP）"`匹配`"CSAPP 原书第3版"` | 英文缩写别名命中并返回 Top 5 在售候选 | 单测覆盖 |
