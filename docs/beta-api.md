# Beta v0.3 接口契约增量说明（docs/beta-api.md，Issue #35）

> 在 Alpha 版 `docs/api.md` 基础上冻结 Beta 第 10 周新增及扩展接口契约。

## 一、WebSocket 实时站内信（Issue #33）
- **连接地址**：`ws(s)://<host>/api/ws/messages?token=<JWT_TOKEN>`
- **鉴权规则**：握手时校验 `token` 有效性及内存黑名单；无效或已注销立即关闭连接（`CloseStatus.POLICY_VIOLATION`）。
- **下行推送消息格式**：
  ```json
  { "type": "UNREAD_COUNT", "unreadCount": 2, "preview": "请问可以图书馆自提吗..." }
  ```

## 二、书籍多图、ISBN 与院系筛选扩展（Issue #34 / #35 / #36）
- **`Book` / `BookDTO` 新增字段**：
  - `images`：英文逗号分隔的最多 5 张图片 URL（若 `cover` 为空则自动取首图兜底）
  - `isbn`：10 位或 13 位 ISBN（入库自动去除空格与连字符）
  - `author`：作者名称（选填，≤ 60 字）
- **`GET /api/books` 新增查询参数**：
  - `dept`：按卖家所属院系精确筛选（如 `计算机学院`）
  - `keyword`：同步支持匹配书名、描述、作者与 ISBN
- **新增 `GET /api/isbn/{isbn}`**：
  - 校验 ISBN-10 / ISBN-13 校验位并匹配内置高校教材库，返回 `{ "isbn", "valid", "found", "title", "author", "category" }`；校验位非法返回 `400`。

## 三、校园求购专区（Issue #36）
| 方法 | 路径 | 需登录 | 说明 |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/wants` | 否 | 分页查询求购信息（支持 `keyword`/`category`/`dept`/`onlyOpen`） |
| `GET` | `/api/wants/mine` | 是 | 查询当前用户发布的求购 |
| `POST` | `/api/wants` | 是 | 发布求购（`title`、`category`、`maxPrice`、`dept`、`description`） |
| `PUT` | `/api/wants/{id}/status` | 是（本人） | 切换状态：`0` 已求到 / `1` 求购中 |
| `DELETE` | `/api/wants/{id}` | 是（本人） | 逻辑删除求购 |