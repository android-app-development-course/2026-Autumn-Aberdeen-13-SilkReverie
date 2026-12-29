# 云漾焕纱（SilkReverie）

面向香云纱非遗服饰的 Android 应用，以 AI 虚拟试衣为特色入口，把商品浏览、规格选择、购物袋、演示订单与试衣记录组织在同一条移动端流程中。

- 课程：移动智能应用开发 · 课程大作业（2026 秋季）
- 学院：华南师范大学 阿伯丁数据科学与人工智能学院
- 成员：姚大奔（组长）、钟海洋、丁思齐、温居岳
- 技术栈：Kotlin 2.0.21 · Jetpack Compose · Material 3 · 本地 SharedPreferences/JSON 持久化
- 最低系统：Android 8.0（API 26），compileSdk 35

## 当前归档内容

| 内容 | 位置 | 版本 / 日期 |
| --- | --- | --- |
| 英文商业计划书（第一阶段） | [SilkReverie Business Plan.pdf](<SilkReverie Business Plan.pdf>) | 2026-10 |
| 第一阶段汇报 PPT（终稿） | [云漾焕纱-第一阶段汇报-终稿.pptx](docs/phase1/云漾焕纱-第一阶段汇报-终稿.pptx) | 2026-10-21 |
| 第三阶段终稿汇报 | [云漾焕纱-第三阶段汇报.pdf](docs/phase3/云漾焕纱-第三阶段汇报.pdf) | 2026-12-29，11 页 |
| 用户实测报告 | [云漾焕纱-第三阶段用户实测报告.docx](docs/phase3/云漾焕纱-第三阶段用户实测报告.docx) | 12 人，2026-12-15—18 |
| 英文软件设计文档（SDD） | [SoftwareDesignDocument_EN-CloudTestUpdated.docx](docs/phase3/SoftwareDesignDocument_EN-CloudTestUpdated.docx) | 2026-12-19，含 v1.0.1 云测试结果 |
| 演示视频 | [云漾焕纱-第三阶段演示视频.mp4](docs/phase3/云漾焕纱-第三阶段演示视频.mp4) | 2026-12-29 |
| 个人报告（姚大奔） | [PDF](docs/phase3/personal-reports/云漾焕纱-个人报告-姚大奔.pdf) / [DOCX](docs/phase3/personal-reports/云漾焕纱-个人报告-姚大奔.docx) | 2026-12-29 |
| 应用源码 | [source/YunYangHuanshaAndroid](source/YunYangHuanshaAndroid) | v1.0.2（versionCode 12） |
| 预编译 APK | [release/v1.0.1](release/v1.0.1) | v1.0.1（versionCode 11），debug + androidTest |
| 第三方云真机证据 | [testing/browserstack](testing/browserstack) | BrowserStack，2026-12-19 |
| 本机测试证据 | [testing/local/v1.0.1](testing/local/v1.0.1) | 2026-12-19 |

## 功能与边界

- 注册 / 登录（本地单账户，随机盐 + SHA-256 摘要，三次失败锁定）、商品搜索与分类筛选、规格选择、购物袋、地址、演示订单、试衣流程与历史记录、重启后本地数据恢复。
- 所有数据只保存在当前设备（应用私有存储），不包含服务端鉴权、云数据库、多设备同步。
- 订单标记为「演示订单 · 无需支付」，没有真实支付。
- 「AI 试衣」当前只验证上传 / 授权 / 选衣 / 等待 / 结果 / 记录流程：结果页分别展示原始照片与服装参考，未接入真实生成模型，不生成真实上身合成图。

## 构建与运行

环境：Android Studio Ladybug 或更新版本、JDK 17、Android SDK 35（Gradle 8.9、AGP 8.7.3）。

```bash
cd source/YunYangHuanshaAndroid
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
./gradlew :app:connectedDebugAndroidTest   # 需要已连接的设备 / 模拟器
```

产物：`app/build/outputs/apk/debug/app-debug.apk`；测试报告：`app/build/reports/tests/testDebugUnitTest/index.html`。

## 测试与验证摘要

| 层级 | 内容 | 结果 |
| --- | --- | --- |
| 本地 JVM（v1.0.2，2026-12-20） | UiScreenshotTest 14、AuthViewModelTest 6、AppLaunchTest 1、LocalPersistenceTest 5，共 26 项 | 26 项通过，0 失败 0 错误（见终稿汇报与源码内 README） |
| 第三方云真机（v1.0.1，2026-12-19） | BrowserStack App Automate + Espresso，CoreFlowInstrumentedTest | Pixel 6（Android 12）1/1 通过；OnePlus 11R（Android 13）1/1 通过；Galaxy S21（Android 11）失败，登录后未找到「商品」节点，Build 3 复现，未定位 |
| 用户实测（2026-12-15—18） | 12 人 × 5 项任务 | 完成 55/60；平均耗时 9.8 分钟；易用性 4.25、视觉 4.33、动效 3.75、推荐意愿 4.25（满分 5） |

云真机证据（日志、截图、录屏、失败记录）见 `testing/browserstack/`；本机 v1.0.1 测试证据见 `testing/local/v1.0.1/`。

## 目录结构

```text
.
├── SilkReverie Business Plan.pdf
├── docs/
│   ├── phase1/                  # 第一阶段汇报
│   └── phase3/                  # 终稿汇报、用户实测、SDD、演示视频、个人报告
├── source/
│   └── YunYangHuanshaAndroid/   # v1.0.2 源码（Kotlin + Compose）
├── release/
│   └── v1.0.1/                  # 预编译 APK
└── testing/
    ├── browserstack/            # 第三方云真机证据
    └── local/v1.0.1/            # 本机测试证据
```

## 说明

- 商品图片与素材仅用于课程项目演示。
- 第三阶段汇报与个人报告中引用的 v1.0.2 源码已在本仓库；云真机结果对应 v1.0.1。
