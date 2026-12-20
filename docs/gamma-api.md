# Gamma v0.4 接口契约增量说明（docs/gamma-api.md，Issue #43 ~ #47）

> 在 Alpha (`docs/api.md`) 与 Beta (`docs/beta-api.md`) 契约基础上，冻结 Gamma 第 13 周新增与增强接口。

## 一、站内会话级已读与状态回填（#43）
- **`Message` 实体新增非表字段**：
  - `bookStatus`：`1` 在售 / `0` 已下架 / `-1` 已删除（前端据此禁用下架或删书会话的回复输入）。
- **新增 `PUT /api/messages/conversations/read`（需登录）**：
  - Query 参数：`bookId`（必填）、`peerId`（必填，会话对端用户 ID）。
  - 返回：`{ "updated": 2 }`，同时通过 WebSocket 向当前用户推送最新 `UNREAD_COUNT`。
  - 缺参返回业务码 `400`。

## 二、个人资料修改与健康探活增强（#45）
- **新增 `PUT /api/user/me`（需登录）**：
  - 请求体（`ProfileUpdateDTO`）：`{ "nickname": "1-20字", "dept": "选填,≤30字" }`。
  - 返回脱敏后的 `User` 对象（不含 `password`）；`dept` 留空归一化为 `"未填写"`。
- **增强 `GET /api/health`（免登录）**：
  - 在原有字段基础上新增 `version`（`"0.4.0"`）、`javaVersion`、`uptimeSeconds`。
- **统一错误码补充**：
  - `MaxUploadSizeExceededException` → `code=400`（`"图片不能超过 2MB"`）
  - `MissingServletRequestParameterException` → `code=400`
  - `MethodArgumentTypeMismatchException` → `code=400`
  - `HttpMessageNotReadableException` → `code=400`
  - 上传文件头魔数与扩展名不匹配 → `code=400`

## 三、书籍热度、价格边界与求购编辑（#46）
- **`Book` 实体新增非表字段**：
  - `favoriteCount`：批量统计的收藏人次（详情与首页列表返回）。
- **`GET /api/books` 参数边界**：
  - 当 `minPrice > maxPrice` 时返回 `code=400`（`"最低价不能高于最高价"`）。
- **新增 `GET /api/wants/depts`（免登录）**：
  - 返回当前 `status=1` 求购记录涉及的去重排序院系列表。
- **新增 `PUT /api/wants/{id}`（需登录，仅本人）**：
  - 请求体同 `POST /api/wants`（`WantBookDTO`）；非本人返回 `403`，不存在返回 `404`。
