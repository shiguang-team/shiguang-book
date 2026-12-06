# Beta v0.3 接口契约增量说明（docs/beta-api.md，Issue #35 / #42）

> 在 Alpha 版 `docs/api.md` 基础上冻结 Beta 阶段（第 10 周 + 第 11 周）全部新增及扩展接口契约。

## 一、WebSocket 实时站内信（Issue #33）
- **连接地址**：`ws(s)://<host>/api/ws/messages?token=<JWT_TOKEN>`
- **鉴权规则**：握手时校验 `token` 有效性及内存黑名单；无效或已注销立即关闭连接（`CloseStatus.POLICY_VIOLATION`）。
- **心跳机制**：客户端可发送文本 `"ping"`，服务端返回 `{"type":"PONG"}`。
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
- **新增 `GET /api/books/depts`（免登录）**：
  - 返回当前在售书籍涉及的卖家院系去重排序列表 `["信息工程学院", "计算机学院", "软件学院"]`。
- **新增 `GET /api/isbn/{isbn}`（免登录）**：
  - 校验 ISBN-10 / ISBN-13 校验位并匹配内置高校教材库，返回 `{ "isbn", "valid", "found", "title", "author", "category" }`；校验位非法返回 `400`。

## 三、校园求购专区与智能匹配（Issue #36 / #41）
| 方法 | 路径 | 需登录 | 说明 |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/wants` | 否 | 分页查询求购信息（支持 `keyword`/`category`/`dept`/`onlyOpen`） |
| `GET` | `/api/wants/mine` | 是 | 查询当前用户发布的求购 |
| `POST` | `/api/wants` | 是 | 发布求购（`title`、`category`、`maxPrice`、`dept`、`description`） |
| `PUT` | `/api/wants/{id}/status` | 是（本人） | 切换状态：`0` 已求到 / `1` 求购中 |
| `DELETE` | `/api/wants/{id}` | 是（本人） | 逻辑删除求购 |
| `GET` | `/api/wants/{id}/matches` | 否 | 根据求购书名关键词、同分类加权及最高预算过滤，返回匹配度最高的 Top 5 在售书籍（求购不存在返回 `404`） |

## 四、个人中心消息会话聚合与卖家快捷回复（Issue #38）
| 方法 | 路径 | 需登录 | 说明 |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/messages/conversations` | 是 | 查询当前用户参与的全部留言（含收到与回复），按时间正序并回填 `bookTitle`、`senderNickname`、`receiverNickname` |
| `POST` | `/api/messages/reply` | 是（书主） | 卖家针对某位买家的留言发起快捷回复 |

- **`POST /api/messages/reply` 请求体（`MessageReplyDTO`）**：
  ```json
  {
    "bookId": 1,
    "receiverId": 2,
    "content": "周六下午图书馆一楼可以面交"
  }
  ```
- **业务规则校验**：
  - 书籍不存在返回 `404`；书籍已下架返回 `409`；
  - 非书主调用快捷回复返回 `403`（普通买家留言仍走 `POST /api/messages`，保留书主不能给自己的书发普通留言的 `400` 规则）；
  - `receiverId` 为本人返回 `400`；目标用户不存在返回 `404`；
  - 回复成功后自动通过 WebSocket 向买家推送最新 `UNREAD_COUNT` 提醒。

## 五、系统健康检查与运行水位监控（Issue #40）
| 方法 | 路径 | 需登录 | 说明 |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/health` | 否 | 轻量级探活端点，执行 `SELECT 1` 检测数据库连通性并返回 JVM 内存及黑名单规模 |

- **`GET /api/health` 响应示例**：
  ```json
  {
    "code": 0,
    "message": "ok",
    "data": {
      "status": "UP",
      "database": "UP",
      "tokenBlacklistSize": 0,
      "jvmUsedMemoryMb": 142,
      "jvmMaxMemoryMb": 512
    }
  }
  ```