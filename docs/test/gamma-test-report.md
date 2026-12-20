# 校园二手书交易平台（shiguang-book）· Gamma 第 13 周加固与回归报告（Issue #47）

## 一、本周加固范围（`#43 ~ #47`，42 故事点）
- **会话与前端体验加固（`#43 / #44`）**：会话级 `bookStatus` 回填、按会话标为已读、买家个人中心追问、`BookDetail/Publish` 暗黑模式 CSS 变量全量闭环、图片灯箱与防抖锁。
- **上传与认证安全加固（`#45`）**：JPEG/PNG/WEBP 文件头魔数校验、框架层 `MaxUploadSizeExceededException` 与参数异常统一 `400` 拦截、登录失败锁定窗口按最近一次成功登录重置、`PUT /api/user/me` 与 `/api/health` 元数据增强。
- **业务边界与求购闭环（`#46`）**：书籍收藏热度批量聚合、`minPrice > maxPrice` 校验、求购编辑与动态院系接口、括号英文缩写匹配增强。
- **网关、容器与文档勘误（`#47`）**：Nginx Gzip + 安全响应头、`docker-compose.yml` 后端健康探针、前后端版本统一 `0.4.0`、`er-and-security.md` 6 表勘误。

## 二、真实缺陷发现与闭环清单（`GAMMA-01 ~ GAMMA-04`）
| 编号 | 缺陷描述（源码审计定位） | 修复方案 | 状态 |
| :--- | :--- | :--- | :--- |
| GAMMA-01 | `application.yml` 设 `max-file-size: 2MB`，超限图片进 Controller 前抛 `MaxUploadSizeExceededException` 落入 `500` 兜底 | `GlobalExceptionHandler` 显式捕获并返回 `code=400` | 已修复 |
| GAMMA-02 | `UploadController` 仅校验扩展名，可上传伪装成 `.jpg` 的非图片文件 | 新增 `ImageMagicValidator` 校验 JPEG/PNG/WEBP 魔数 | 已修复 |
| GAMMA-03 | `BookDetail.vue` 与 `Publish.vue` 残留硬编码浅色值，深色模式对比度失效 | 全量迁移至 `--sg-*` 主题变量并补 `route.params.id` 监听 | 已修复 |
| GAMMA-04 | `AuthService.checkLock` 未排除上次成功登录前的旧失败记录；`er-and-security.md` 漏写 `book_want` | 按最近成功记录时间截断失败窗口；勘误文档为 6 张表 | 已修复 |

## 三、自动化测试规模（待运行 `mvn test -B` / `npm run build` 实测确认）
- **Alpha 基线**：7 个测试类，40 条单测
- **Beta 累计**：13 个测试类，64 条单测
- **Gamma 第 13 周新增**：5 个测试类，21 条单测
  - `MessageGammaServiceTest`（4 条）
  - `ImageMagicValidatorTest`（4 条）
  - `GlobalExceptionHandlerTest`（4 条）
  - `AuthGammaServiceTest`（4 条）
  - `BookAndWantGammaTest`（5 条）
- **当前合计**：**18 个 JUnit 5 测试类，85 条单元测试**；接口回归用例 **78 条**（`TC-01 ~ TC-78`）。

## 四、性能与资源基线说明
- 5,000 条模拟数据检索平均耗时 `4 ms`、2C2G 容器稳态内存占用约 `62%` 沿用 **Beta v0.3 实测基线**；待第 14 周在目标容器重新 `docker compose up -d --build` 并核验 `backend` 健康探针后完成 Gamma 终版复测。
