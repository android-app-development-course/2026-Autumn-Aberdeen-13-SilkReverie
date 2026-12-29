# 云漾焕纱 Android

移动智能应用开发课程第三阶段实现版本：在原有高保真 UI 与交互框架上，补全本地业务持久化、自动化测试及真机云测试入口。

当前版本：**v1.0.2（versionCode 12）**。

> v1.0.1 修复（2026-12-19，本机模拟器自测）：修复登录成功、加购等 Snackbar 提示显示在底部时，
> 会覆盖 SKU 弹层的「确认加入」及结算等底部按钮、导致快速点击无效的问题。Snackbar 已纳入
> Scaffold bottomBar 布局流，提示显示期间内容自动上移，不再遮挡可点击控件。
> 该修复来自设备端冒烟测试失败的工程排查，不是用户反馈驱动的改进。

> v1.0.2 反馈对应修改（2026-12-20）：根据 12 人实测报告，补充注册密码规则（U01）、商品列表加购路径提示（U08）、试衣等待时间提示（U05）、订单“无需支付”措辞与提交成功提示（U03／U11），并放大规格文字与选择区域（U12）。这些修改已通过 26 项本地 JVM 自动化回归，本轮验证记录以构建结果和回归报告为准。

## 打开与运行

1. 使用 Android Studio（建议 Ladybug 或更新版本）打开本目录。
2. 等待 Gradle Sync 完成；工程使用 JDK 17、Gradle 8.9、Android Gradle Plugin 8.7.3、Kotlin 2.0.21。
3. 安装 Android SDK 35，选择 Android 8.0（API 26）及以上模拟器或真机。
4. 运行 `app` 配置，也可在项目根目录执行：

```bash
./gradlew :app:assembleDebug
```

Gradle 默认使用腾讯云镜像加速发行包下载；依赖仓库优先使用阿里云镜像，并保留 Google Maven 与 Maven Central 作为后备。

## 已实现功能

- 五个主标签：首页、商品、AI 试衣、购物袋、我的。
- 启动登录、账户注册、注册后用户名回填、三次失败锁定与重新注册重置。
- 本地账户使用随机 16 字节盐与 SHA-256 摘要校验，不保存明文密码。
- “我的”展示当前登录账号并支持退出；登录会话不跨进程保留。
- 商品搜索、分类筛选、详情查看、颜色／尺码／数量选择与 SKU 弹层。
- 购物袋勾选、数量编辑、批量删除、合计联动。
- 地址编辑、确认订单、提交演示订单与订单列表回看。
- 调用 Android 系统照片选择器，也可使用演示人物。
- 试衣选衣、授权确认、等待反馈、结果展示与历史记录流程。
- 页面淡入与位移动效、弹层滑入滑出、按钮按压反馈和生成等待状态。

## 第三阶段新增

### 本地持久化

`LocalStore` 使用应用私有 `SharedPreferences` 和 JSON 保存：

- 购物袋商品 SPU、颜色、尺码、数量及勾选状态；
- 演示订单、状态、日期与金额；
- 试衣任务编号、商品 SPU、照片 URI 与状态；
- 收件人、电话、地址及当前试衣选品。

重新创建 `AppViewModel` 或重启应用后，上述业务数据会恢复。损坏的 JSON 会安全回退为空列表，而不是导致启动崩溃。账户认证信息由 `UserStore` 独立保存，登录会话仍按设计不持久化。

### 自动化测试

2026-12-20 在 v1.0.2 上实际执行的本地 JVM 回归共 **26 项通过，0 失败，0 错误**：

| 测试套件 | 数量 | 覆盖内容 |
|---|---:|---|
| `UiScreenshotTest` | 14 | 登录、注册、首页、商品、详情、SKU、购物袋、结算、订单及试衣关键界面 |
| `AuthViewModelTest` | 6 | 注册、错误密码、三次锁定、注册重置、登录／退出及密码摘要 |
| `AppLaunchTest` | 1 | 真实 `MainActivity` 默认启动路径 |
| `LocalPersistenceTest` | 5 | 购物袋、地址、订单、试衣记录恢复及损坏数据回退 |

运行本地测试：

```bash
./gradlew :app:testDebugUnitTest
```

测试报告位于：

```text
app/build/reports/tests/testDebugUnitTest/index.html
app/build/test-results/testDebugUnitTest/
```

汇报使用的界面图来自 Compose 页面真实渲染，不是另行绘制的效果图。本地 JVM 测试不等同于第三方云平台测试。

### 设备端与第三方云测试入口

`CoreFlowInstrumentedTest` 使用 `AndroidJUnitRunner`，覆盖：

```text
注册唯一账号 → 登录 → 商品页 → 加入购物袋 → 确认 SKU
→ 购物袋结算 → 提交演示订单 → 验证订单归档与未支付状态
```

在已连接真机或模拟器上可执行：

```bash
./gradlew :app:connectedDebugAndroidTest
```

上传第三方移动真机云平台时，需要同时提供：

1. 应用 Debug APK；
2. `app-debug-androidTest.apk` 测试 APK；
3. 测试类 `com.silkreverie.app.CoreFlowInstrumentedTest`；
4. 运行器 `androidx.test.runner.AndroidJUnitRunner`。

v1.0.1 已于 2026-12-19 在 BrowserStack App Automate 执行：Google Pixel 6／Android 12 与 OnePlus 11R／Android 13 均 1/1 通过；Samsung Galaxy S21／Android 11 的失败已复现两次，尚未定因和修复。上述云测试证据仅对应 v1.0.1。v1.0.2 的应用 APK 与测试 APK 已成功编译，26 项 JVM 自动化回归通过。

## 工程结构

```text
app/src/main/java/com/silkreverie/app/
├── MainActivity.kt                 # 应用入口
├── model/Models.kt                # 商品、订单、试衣、认证与路由模型
├── data/DemoData.kt               # 本地演示商品数据
├── data/LocalStore.kt             # 第三阶段业务数据持久化
├── data/UserStore.kt              # 单账户本地存储、随机盐与摘要校验
└── ui/
    ├── AppViewModel.kt            # 登录注册、页面栈、业务状态与持久化调度
    ├── SilkApp.kt                 # 登录门禁、根导航、底部标签与消息反馈
    ├── components/Common.kt       # 商品、按钮、SKU、数量等复用组件
    ├── screens/AuthScreens.kt     # 品牌一致的登录与注册页面
    ├── screens/                   # 各业务页面
    └── theme/Theme.kt             # 米纸、墨色、朱砂与字体层级

app/src/test/java/com/silkreverie/app/
├── UiScreenshotTest.kt
├── AuthViewModelTest.kt
├── AppLaunchTest.kt
└── LocalPersistenceTest.kt

app/src/androidTest/java/com/silkreverie/app/
└── CoreFlowInstrumentedTest.kt
```

## 功能与数据边界

- 商品数据来自本地 `DemoData`，不包含服务端商品库或云端数据库。
- 购物袋、地址、演示订单与试衣记录仅保存在当前设备，不包含多设备同步。
- 登录注册是单账户本机演示，不包含服务端鉴权、令牌、找回密码或云同步。
- 订单明确标记为“演示订单／无需支付”，没有真实支付能力。
- AI 试衣结果页分别展示原始照片与服装参考，仅验证 UI 流程，未生成真实上身合成图。
- 商品图片复用用户提供的微信小程序项目素材，其余商品采用一致的织纹占位视觉。
- 不在客户端源码中保存云平台密钥、账户凭证或其他秘密信息。

## GitHub 提交注意事项

不要提交 `local.properties`、`.gradle/`、`.idea/`、`build/`、`app/build/`、签名私钥、云平台凭证或体验者隐私数据。建议保留源码、README、最终 APK、各阶段文档及经匿名化处理的测试证据。

后续如需生产化，可将 `DemoData` 与本地仓库替换为后端接口，并接入真实账户服务、支付服务和合规的云端 AI 生图服务。
