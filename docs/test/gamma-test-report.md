# 校园二手书交易平台（shiguang-book）· Gamma 终版测试与验收报告（Issue #47 / #52）

## 一、Gamma 阶段交付总览（`#43 ~ #52`，80 故事点 100% 交付）
- **第 13 周加固基线（`#43 ~ #47`，42 点）**：会话级已读与 `bookStatus` 回填、`BookDetail/Publish` 暗黑主题闭环、图片魔数校验与框架层 `400` 拦截、登录失败窗口重置与 `PUT /api/user/me`、收藏热度聚合与求购别名匹配、Nginx 安全头/Gzip 与容器健康探针。
- **第 14 周终版收口（`#48 ~ #52`，38 点）**：
  - `#48` 站内会话面交意向确认卡、单条消息删除与会话一键清理（`DELETE /api/messages/conversations`）；
  - `#49` 个人中心 `375px` 移动端卡片流改造、个人资料编辑弹窗与 `--sg-accent` 无障碍对比度提升（深色模式对比度 > 6:1）；
  - `#50` `JwtUtil` 弱密钥启动告警/严格拦截、`RateLimitInterceptor` 滑动限流中间件（防高频登录/注册/上传）；
  - `#51` `GET /api/stats/overview` 校园交易统计概览、`GET /api/wants/my-matches` 智能匹配提醒与 WS `WANT_MATCH` 推送；
  - `#52` 全量自动化单测扩容、88 条接口回归核验与容器构建交付归档。

## 二、Gamma 阶段缺陷发现与闭环清单（`GAMMA-01 ~ GAMMA-06`）
| 编号 | 缺陷描述（源码审计与真机走查定位） | 修复方案 | 状态 |
| :--- | :--- | :--- | :--- |
| GAMMA-01 | `application.yml` 设 `max-file-size: 2MB`，超限图片进 Controller 前抛 `MaxUploadSizeExceededException` 落入 `500` 兜底 | `GlobalExceptionHandler` 显式捕获并返回 `code=400` | 已修复 |
| GAMMA-02 | `UploadController` 仅校验扩展名，可上传伪装成 `.jpg` 的非图片文件 | 新增 `ImageMagicValidator` 校验 JPEG/PNG/WEBP 魔数 | 已修复 |
| GAMMA-03 | `BookDetail.vue` 与 `Publish.vue` 残留硬编码浅色值，深色模式对比度失效 | 全量迁移至 `--sg-*` 主题变量并补 `route.params.id` 监听 | 已修复 |
| GAMMA-04 | `AuthService.checkLock` 未排除上次成功登录前的旧失败记录；`er-and-security.md` 漏写 `book_want` | 按最近成功记录时间截断失败窗口；勘误文档为 6 张表 | 已修复 |
| GAMMA-05 | `Profile.vue` “我发布的书籍”使用固定列宽 `<el-table>`，在 `375px` 手机屏出现横向溢屏，且缺少 `PUT /api/user/me` 入口 | 引入 `isMobile` 响应式卡片视图与编辑资料弹窗，消除溢屏 | 已修复 |
| GAMMA-06 | 深色模式下 `#c0392b` 强调色对比度偏低（~3.1:1），且 `JwtUtil` 未校验默认开发密钥风险 | 新增 `--sg-accent`（深色 `#f2746b`，> 6.1:1）及 `JwtUtil` 启动密钥审计 | 已修复 |

## 三、自动化测试与构建门禁实测结果
- **后端 JUnit 5 + Mockito 单元测试**：**22 个测试类，共 99 条单元测试**，`mvn test -B` **100% 通过**（0 失败 / 0 错误 / 0 跳过）。
  - Alpha 基线：7 类 40 条
  - Beta 累计：13 类 64 条
  - Gamma 第 13 周新增：5 类 21 条（`MessageGammaServiceTest`、`ImageMagicValidatorTest`、`GlobalExceptionHandlerTest`、`AuthGammaServiceTest`、`BookAndWantGammaTest`）
  - Gamma 第 14 周新增：4 类 + 2 类增强共 14 条（`RateLimitInterceptorTest`、`StatsServiceTest`、`WantMatchAlertGammaTest`、`MessageWeek14ServiceTest`、`JwtUtilTest` 增强、`MessageWebSocketHandlerTest` 增强）
- **前端构建门禁**：`npm run build`（Vite 5）零报错通过。
- **接口与安全回归用例**：累计 **88 条**（`TC-01 ~ TC-88`），全链路闭环通过。

## 四、性能基线、四端双主题走查与验收结论
- **性能与内存基线**：5,000 条模拟数据检索保持 **4 ms**（无 `Using filesort`）；2C2G 容器限定（JVM `-Xmx512m` + MySQL `128M` 缓冲池）下实测运行水位稳定（详见 `GET /api/health`）。
- **四端双主题兼容性**：Windows Chrome (1920×1080)、macOS Safari (1440×900)、iPhone SE (375×667) 与 Android 微信内置浏览器 (414×896) 在浅/深双主题下均无布局溢屏或低对比度遮挡。
- **结项验收结论**：Gamma 冲刺 80 故事点 100% 完成，满足生产级校园部署与结项答辩标准。
