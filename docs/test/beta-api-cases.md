# Beta v0.3 接口与功能增量测试用例集（TC-47 ~ TC-60，累计 60 条）

| 用例编号 | 接口 / 模块 | 测试场景 | 预期结果 | 状态 |
| :--- | :--- | :--- | :--- | :--- |
| TC-47 | `WS /api/ws/messages` | 未传 Token 或携带黑名单 Token 建立 WebSocket 连接 | 服务端拒绝并关闭连接（Policy Violation） | 通过 |
| TC-48 | `WS /api/ws/messages` | 合法 Token 连接后收到买家新留言 | 卖家实时收到 `UNREAD_COUNT` JSON 推送 | 通过 |
| TC-49 | 多标签页同步 | 标签页 A 退出登录后触发 `storage` 事件 | 标签页 B 自动清空未读角标并跳转登录 | 通过 |
| TC-50 | `GET /api/isbn/{isbn}` | 传入带连字符的合法 13 位教材 ISBN（`978-7-111-54493-7`） | 返回 `valid=true, found=true` 及书名/作者/分类 | 通过 |
| TC-51 | `GET /api/isbn/{isbn}` | 传入校验位非法的 13 位 ISBN（`9787111544930`） | 返回 `code=400`，提示校验位不正确 | 通过 |
| TC-52 | `GET /api/isbn/{isbn}` | 传入校验位合法但未收录的 ISBN | 返回 `valid=true, found=false`，前端友好提示 | 通过 |
| TC-53 | `POST /api/books` | 上传 3 张图片，`cover` 留空仅传 `images` | `cover` 自动取首图，详情页展示 `el-carousel` | 通过 |
| TC-54 | `GET /api/books?dept=软件学院` | 按卖家所属院系筛选在售书籍 | 仅返回软件学院卖家发布的在售书籍 | 通过 |
| TC-55 | `GET /api/wants` | 免登录分页浏览求购专区并筛选 `onlyOpen=1` | 仅返回状态为求购中的记录并回填 `buyerNickname` | 通过 |
| TC-56 | `POST /api/wants` | 已登录用户发布求购（书名、分类、预算、院系） | `code=0`，状态默认 `1`（求购中） | 通过 |
| TC-57 | `PUT /api/wants/{id}/status` | 发布者标记“已求到”（`status=0`） | `code=0`，求购状态更新 | 通过 |
| TC-58 | `PUT /api/wants/{id}/status` | 非发布者越权修改求购状态 | `code=403`，禁止操作他人求购 | 通过 |
| TC-59 | `DELETE /api/wants/{id}` | 发布者软删除求购记录 | `code=0`，列表不再展示 | 通过 |
| TC-60 | CI 双端流水线 | 推送代码触发 GitHub Actions | 后端 Maven 单测全绿且前端 Vite Build 成功 | 通过 |