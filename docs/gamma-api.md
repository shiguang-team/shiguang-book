# Gamma v0.4 接口契约增量说明（docs/gamma-api.md，Issue #43 ~ #52）

> 在 Alpha (`docs/api.md`) 与 Beta (`docs/beta-api.md`) 契约基础上，冻结 Gamma 第 13 ~ 14 周全部新增与增强接口。

## 一、站内会话级已读、清理与状态回填（#43 / #48）
- **`Message` 实体新增非表字段**：
  - `bookStatus`：`1` 在售 / `0` 已下架 / `-1` 已删除（前端据此禁用下架或删书会话的回复输入）。
- **新增 `PUT /api/messages/conversations/read`（需登录）**：
  - Query 参数：`bookId`（必填）、`peerId`（必填，会话对端用户 ID）。
  - 返回：`{ "updated": 2 }`，同时通过 WebSocket 向当前用户推送最新 `UNREAD_COUNT`。
- **新增 `DELETE /api/messages/conversations`（需登录，#48）**：
  - Query 参数：`bookId`（必填）、`peerId`（必填）。
  - 软删除双方在该书下的历史会话记录，返回 `{ "deleted": 4 }` 并实时刷新未读角标。
- **面交意向确认卡消息协议（#48）**：
  - 复用 `POST /api/messages` 与 `POST /api/messages/reply`，发送以 `【面交意向卡】地点：...｜时间：...｜备注：...` 格式化文本，前端自动识别并渲染可交互确认卡片。

## 二、个人资料修改、安全限流与健康探活增强（#45 / #50）
- **新增 `PUT /api/user/me`（需登录）**：
  - 请求体（`ProfileUpdateDTO`）：`{ "nickname": "1-20字", "dept": "选填,≤30字" }`。
  - 返回脱敏后的 `User` 对象（不含 `password`）；`dept` 留空归一化为 `"未填写"`。
- **增强 `GET /api/health`（免登录）**：
  - 新增 `version`（`"0.4.0"`）、`javaVersion`、`uptimeSeconds`、`rateLimitBucketSize`。
- **安全与限流防线（#50）**：
  - `JwtUtil` 启动校验 `JWT_SECRET` 长度与弱密钥特征（默认日志告警，`JWT_STRICT_SECRET=true` 时拒绝启动）。
  - `RateLimitInterceptor` 对 `POST /api/auth/login`（20 次/分）、`POST /api/auth/register`（10 次/分）、`POST /api/upload`（30 次/分）按 IP 滑动限流，超限返回 HTTP `429`。
- **统一错误码补充**：
  - `MaxUploadSizeExceededException` / 文件头魔数不匹配 / 缺参 / 类型错误 / JSON 异常 → 统一返回 `code=400`。

## 三、书籍热度、求购编辑与校园统计聚合（#46 / #51）
- **`Book` 实体新增非表字段**：`favoriteCount`（收藏人次批量统计）；`GET /api/books` 校验 `minPrice <= maxPrice`。
- **新增 `GET /api/wants/depts`（免登录）**：返回当前 `status=1` 求购记录涉及的去重排序院系列表。
- **新增 `PUT /api/wants/{id}`（需登录，仅本人）**：编辑求购信息（非本人 `403`，不存在 `404`）。
- **新增 `GET /api/wants/my-matches`（需登录，#51）**：聚合当前用户求购中记录命中的在售教材推荐，返回 `{ totalMatchedWants, totalMatchedBooks, items }`；同步在 `BookService#create` 上架新书时通过 WebSocket `WANT_MATCH` 实时推送提醒。
- **新增 `GET /api/stats/overview`（免登录，#51）**：返回 `onSaleBookCount`、`totalBookCount`、`openWantCount`、`fulfilledWantCount`、`totalMessageCount` 与 Top 6 `deptStats` 院系活跃榜。
