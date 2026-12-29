# 云漾焕纱 · 第三阶段本机补充验证报告（v1.0.1）

> 归档说明（2026-12-29）：为避免重复，原目录中的 `03_APK_v1.0.1/` 与 `05_Source_v1.0.1/` 副本未随本仓库重复上传；v1.0.1 APK 见 `release/v1.0.1/`，v1.0.2 源码见 `source/YunYangHuanshaAndroid/`。以下正文为 2026-12-19 当日的原始报告，路径与状态按当时情况保留。

> 群交付包内位置提示：本报告保留自原工作区的归档原文；文中提到的「工作副本」可通过解压本群交付包的 `01_源码/云漾焕纱-AndroidStudio工程-v1.0.1.zip` 得到，v1.0.1 的 APK 在本包 `02_安装包/`（本目录 03/05 下也保留了同文件副本）。Windows 临时环境 `.gradle-home` 等已在归档后清理，不属于交付内容。

> 日期：2026-12-19（Asia/Shanghai）
> 范围：在**本机 Android 模拟器**上继续执行交接包里的可自动化部分。
> 重要边界：**这不是第三方真机云平台测试结果，也不是用户试用/反馈证据。**

## 一句话结论

交接包里的 v1.0.0 工程可以完整重现构建、26 项本地 JVM 测试全部通过；但首次在本机模拟器上执行它自带的设备端冒烟测试时**真的失败**。定位到两个可修复问题并完成 v1.0.1 修复后：

| 验证项 | 修复前 v1.0.0 | 修复后 v1.0.1 |
|---|---|---|
| 本地 JVM 测试 | 26/26 通过 | 26/26 通过（clean 重建后复跑） |
| 设备端 `CoreFlowInstrumentedTest` | 1 项失败（Snackbar 遮挡「确认加入」） | 1/1 通过（Gradle `connectedDebugAndroidTest`，API 36 模拟器） |
| 同一设备重复运行该测试 | 会因旧订单残留再失败 | 已通过 `ClearLocalDemoStateRule` 隔离，可重复运行 |
| 构建产物 | 2 个 APK 均可编译 | v1.0.1：versionCode 11 / versionName 1.0.1，两个 APK 均重新构建 |

原始交付包保持不动；修复后的源码/APK 和全部新增证据都放在本目录。

## 一、查出来的两个问题与修复

### 问题 1（产品缺陷）：Snackbar 覆盖底部操作控件，快速点击「确认加入」无效

- 触发：登录成功 → 立刻进入「商品」→ 选择规格 →「确认加入」。
- v1.0.0 症状（`connectedDebugAndroidTest` 第 36 行）：
  ```
  java.lang.AssertionError: Failed to inject touch input.
  Reason: Expected exactly '1' node but could not find any node that satisfies: (Text + EditableText contains '结算（1）')
  ```
- 根因（由 Compose 语义树实测，不是猜测）：
  - SkuSheet 的「确认加入 · ¥ 899」按钮 bounds：`(63, 1864) – (1017, 2001)`，中心约 `(540, 1932)`；
  - 登录成功提示 Snackbar「本地登录成功，欢迎 …」bounds：`(0, 1874) – (1080, 2064)`，绘制在按钮之上并吃掉点击；
  - 点击后语义树仍显示 `'确认加入 · ¥ 899'=1`、`'已加入购物袋'=0`；进入购物袋看到 `'购物袋还是空的'=1`，所以「结算（1）」不存在。
  - 同类遮挡还会出现在加购成功提示与「结算（1）」、「保存地址」提示与下一页底部按钮等快速操作场景。
- 修复（`app/src/main/java/com/silkreverie/app/ui/SilkApp.kt`）：
  - 不再把 `SnackbarHost` 放进 Scaffold 的覆盖式 `snackbarHost` 插槽；
  - 改为 `bottomBar = { Column { SnackbarHost(snackbar, Modifier.fillMaxWidth()); if (Route.Root) NavigationBar(...) } }`，让提示参与布局、出现在底部栏上方，提示显示时内容自动上移，不再压住可点击控件。
- 结论性质：这是**工程自测自审修复**，不是用户反馈驱动的改进；工作簿的「问题与改进」不应把它记成用户反馈。

### 问题 2（测试隔离缺陷）：同一设备重复运行会因本地订单残留失败

- 复现：应用修复后，直接干净安装跑一次通过；再用 `connectedDebugAndroidTest` 覆盖安装复跑时，最后一步失败：
  ```
  Expected exactly '1' node but found '2' nodes that satisfy: (Text + EditableText contains '演示订单 · 未支付')
  ```
- 根因：v1.0.0 的 `CoreFlowInstrumentedTest` 使用新注册用户名，但 `silk_demo_state` 中的订单/购物袋不是按用户隔离的本地持久化数据，且测试没有清理这些数据。第一次跑留下的「演示订单 · 未支付」让 `assertExists()`（要求恰好 1 个节点）找到 2 个；旧购物袋也会让「结算（1）」数量断言失真。这解释了为什么它只适合在干净设备/云平台上单次执行，本地连续复跑会失败。
- 修复（`app/src/androidTest/java/com/silkreverie/app/CoreFlowInstrumentedTest.kt`）：
  - 新增 `ClearLocalDemoStateRule`（`RuleChain.outerRule(...).around(composeRule)`），在 Activity 启动前清空 `silk_local_account` 与 `silk_demo_state` 两个 SharedPreferences，保证每次运行从空状态开始、可重复。
- 这一项只改测试代码，不改 App 行为；因此 App 的版本仍是 v1.0.1，但 androidTest APK 已重新构建。

### 版本号

- `app/build.gradle.kts`：`versionCode 10 → 11`，`versionName "1.0.0" → "1.0.1"`。
- `README.md`：版本更新并记录本次修复。
- `gradle.properties`：追加 `android.overridePathCheck=true`（本机工程路径含中文、Windows 上 AGP 8.7 的路径检查需要；不是功能修改）。

## 二、已实际执行的验证

### 1. 本地 JVM 测试（clean 重建后复跑，v1.0.1）

命令（工作目录 `YunYangHuanshaAndroid-v1.0.0`，环境见第四节）：

```text
gradle --no-daemon --no-watch-fs --console=plain -Dorg.gradle.jvmargs="-Xmx2048m -Dfile.encoding=GBK" \
  --init-script ..\.gradle-home\init-test-home.gradle clean :app:testDebugUnitTest :app:assembleDebug :app:assembleDebugAndroidTest
```

结果：`BUILD SUCCESSFUL in 3m 10s`，70 tasks executed。测试原始 XML 统计（2026-12-19 01:22–01:23 本地时间）：

| 测试类 | tests | failures | errors | skipped |
|---|---:|---:|---:|---:|
| `com.silkreverie.app.AppLaunchTest` | 1 | 0 | 0 | 0 |
| `com.silkreverie.app.AuthViewModelTest` | 6 | 0 | 0 | 0 |
| `com.silkreverie.app.LocalPersistenceTest` | 5 | 0 | 0 | 0 |
| `com.silkreverie.app.UiScreenshotTest` | 14 | 0 | 0 | 0 |
| **合计** | **26** | **0** | **0** | **0** |

- 证据：`02_修复与复测证据_v1.0.1/本地JVM测试_v1.0.1/`（原始 XML、HTML 报告、14 张重新渲染的界面截图）。
- 与交付证据里的 14 张截图逐一比对：**13 张 SHA-256 完全相同**；只有 `orders.png` 不同，因为截图状态里订单的创建日期时间取当前时间，是预期差异。视觉与证据包一致。

### 2. 设备端 instrumentation 测试（v1.0.1 最终通过）

- 设备：本机 AVD `SilkReverie_API36`（Pixel 6 配置，x86_64，Android 16 / API 36，1080×2400 @420dpi，2 核 2GB RAM，headless 启动）。
- 运行方式：`gradle ... :app:connectedDebugAndroidTest` → `BUILD SUCCESSFUL in 1m 48s`，`Finished 1 tests on SilkReverie_API36(AVD) - 16`。
- 最终 XML：`02_修复与复测证据_v1.0.1/最终通过_connectedDebugAndroidTest_Gradle/TEST-connected-debug-androidTest-PASSED.xml`
  - `tests=1 failures=0 errors=0 skipped=0 time=27.998`
  - `testcase registerLoginAddToCartAndSubmitOrder time=25.618`。
- 另有修复后干净安装的 adb 直跑输出：`02_修复与复测证据_v1.0.1/修复后干净安装_adb直跑_instrumentation通过.log` → `OK (1 test) / Time: 22.974`。
- 测试实际完成：注册新账号 → 登录 → 进商品 → 打开 SKU 弹层 →「确认加入 · ¥ 899」→ 购物袋「结算（1）」→ 提交演示订单 →「我的订单」与「演示订单 · 未支付」断言。
- 完整日志、设备信息、成功 HTML 报告在同目录；失败过程的原始证据在 `01_原始失败证据_v1.0.0/` 和 `02_修复与复测证据_v1.0.1/00_修复后复跑暴露测试状态残留/`。

### 3. 未执行的验证（不能写成已完成）

- **第三方真机云平台测试：未执行。** 本机没有可用的第三方移动真机云平台账号/凭证，也没有向任何外部平台上传 APK；上面全部是**本机 Android 模拟器**结果，不能替代课程要求的第三方云测试。
- 只用了 1 台本机模拟器，没有第二台不同厂商/Android 版本设备。
- 设备端仅跑了交接包自带的单个冒烟测试，没有覆盖试衣流程、重启进程持久化等在真机上的端到端验证（这些只有 JVM/Robolectric 测试）。
- 同学试用仍为 0 人、反馈驱动改进/复测、团队分工与贡献、真实演示视频、个人中文报告均未做；不能虚构。工作簿保持空模板未改动。

## 三、产物（新增，不改原交付包）

### v1.0.1 APK

| 文件 | 大小 | SHA-256 |
|---|---:|---|
| `03_APK_v1.0.1/云漾焕纱-v1.0.1-debug.apk` | 18,182,280 B | `159c3b691be94a6305b43823e46f0846a1c86816999a9d0bb0fb04d3b7cb58b7` |
| `03_APK_v1.0.1/云漾焕纱-v1.0.1-androidTest.apk` | 1,036,717 B | `aa4d2c4b23d6c56f203221966d2cf7fcfc0c548426996b83ac36827ac48c0f7a` |

APK 元数据经 aapt 核对：`package name='com.silkreverie.app' versionCode='11' versionName='1.0.1'`，minSdk 26，targetSdk/compileSdk 35。原交付 v1.0.0 APK 的 sha256 为 `ccd8e9…89cbe`（debug）与 `e2b1b6…63776`（androidTest），仍原样保留在 `云漾焕纱-第三阶段组内交接/02_APK/`。

### 源码与补丁

- `05_Source_v1.0.1/云漾焕纱-AndroidStudio工程-v1.0.1.zip`：v1.0.1 完整可编辑源码（40 个源文件，不含 build/、.gradle/、local.properties；SHA-256 `f63ed757d79b9ecb00bd7942ff1f7fc103971b929fdd4a28ebe8c753d04ba71d`）。
- `04_补丁与文档/v1.0.1-from-v1.0.0.patch`：相对原始 `01_Source` zip 的完整 unified diff（README、版本号、`SilkApp.kt`、`CoreFlowInstrumentedTest.kt`、`gradle.properties`）。
- 工作副本：当时工作区的 `YunYangHuanshaAndroid-v1.0.1/`（修复后的源码工程；群交付包内对应 `01_源码/云漾焕纱-AndroidStudio工程-v1.0.1.zip` 解压后的 `YunYangHuanshaAndroid/`；根目录旧的 `YunYangHuanshaAndroid/` 是原第二阶段源码，未动；`_backup_phase2_source/` 是开始操作前复制的第二阶段备份）。

### 兼容 / 复现说明

- 本机原 `C:\Android\Sdk` 只有 Platform 36 / Build-Tools 36，且不可写；本次在工程工作区的临时 `.android-sdk` 中安装了 `platforms;android-35` 与 `build-tools;34.0.0`（与原工程 compileSdk 35 匹配）。
- 原机器 `C:\Android\Gradle\gradle.properties` 配了一个未运行的 127.0.0.1:7890 代理，且 Gradle 8.9 的 wrapper 缓存是未完成的 `.part`；本次用本机已安装的 Gradle 8.13（C:\Android\Tools\gradle-8.13）+ Temurin JDK 21.0.3，并把 `GRADLE_USER_HOME` 指向工作区 `.gradle-home`，依赖从阿里云/Google/Maven 正常下载。
- 因为工程路径含中文：① 工程 `gradle.properties` 加了 `android.overridePathCheck=true`；② Gradle JVM 的 `file.encoding` 用 `GBK` 以匹配 Windows 原生编码，否则测试 worker 的 @argfile 读不到 GradleWorkerMain；③ 本机 Robolectric 通过 `.gradle-home/init-test-home.gradle` 把测试 JVM 的 `user.home`、`java.io.tmpdir` 指到工作区，并设置 `robolectric.offline=true` + `robolectric.dependency.dir` 指向工作区下载的 `android-all-instrumented-15-robolectric-12650502-i7.jar`（sha1 已校验匹配 Maven Central）。这些临时缓存/初始化脚本仅服务本机复现；交付源码 zip 只包含 ①，②③ 不写入工程。
- 若在纯 ASCII 路径、全局 JDK/SDK 正常的机器上，用原 README 的 Android Studio/标准 Gradle 即可，不需要以上临时绕过。

## 四、交接包实物勘误（只记录，不改原件）

1. 交接说明提到的 `云漾焕纱-第三阶段组内交接包.zip` 实际文件名是根目录的 **`云漾焕纱-第三阶段组内交接.zip`**（24,936,605 B）；转交时按实际名字发送即可。该 zip 含 `__MACOSX` 与 `._*` 资源叉垃圾条目（共 92 条），解压时可忽略。
2. 交接说明/指南提到的 `云漾焕纱-第三阶段汇报-完整工程.zip` 实际**不存在**：包内是未压缩目录 `03_Presentation/云漾焕纱-第三阶段汇报/`（含 `presentation.pptd` + `pages/12` + `media/14`）。分开发送前需先压缩该目录或整体发文件夹，不能只发 `presentation.pptd`。
3. 指南 2.1 的上传文件名写成「云漾焕纱-第三阶段.apk」「云漾焕纱-云测试用例.apk」，实际交付的是 `云漾焕纱-v1.0.0-debug.apk`（应用）与 `云漾焕纱-v1.0.0-androidTest.apk`（测试）；测试类 `com.silkreverie.app.CoreFlowInstrumentedTest` 与 Runner `androidx.test.runner.AndroidJUnitRunner` 与实物一致。现在若用本报告的 v1.0.1，请改成 02/03 节对应的 `云漾焕纱-v1.0.1-debug.apk` 与 `云漾焕纱-v1.0.1-androidTest.apk`，两者必须成对使用。
4. 包内所有 Word/指南/PPT/工作簿/SDD 仍是 v1.0.0 的「外部证据待补」状态，原文不冲突但不能直接配上 v1.0.1 APK 使用：转交 v1.0.1 时必须同时发本报告，并把文档里的版本、APK 文件名、状态相应更新。其余用户样本 0、云测试待执行等声明仍然成立。
5. 根目录另外那个 `云漾焕纱-Android调试版.apk`（18,133,132 B）与交接包里的 `云漾焕纱-v1.0.0-debug.apk`（18,182,280 B）不是同一文件，来源/版本未在交接说明中标注，建议不要混用。
6. 原工作目录 `YunYangHuanshaAndroid/` 是第二阶段旧源码（README 写“第二阶段”，缺 LocalStore/UserStore/AuthScreens/androidTest）；第三阶段正式源码以 `01_Source` zip 为准，本次已解压为工作副本并修成 v1.0.1。

## 五、还需真人/外部账号才能完成的真实待办

- [ ] 注册/使用支持 Android Instrumentation 的第三方真机云平台账号，上传 v1.0.1 的两个 APK（或团队最终版）并按指南保存平台名、设备、Android 版本、完整日志、截图、崩溃/ANR。
- [ ] 找至少 11 名真实同学用 v1.0.1（或团队统一最终版）完成五项任务，填写真实日期、完成值、评分、问题原文与建议；工作簿当前仍是空模板。
- [ ] 按真实反馈做改进并同任务复测，留存修改前后证据（本次 Snackbar 修复不属于此列）。
- [ ] 团队真实分工/贡献、汇报 PPT 更新、真实操作演示视频、GitHub 归档、个人中文报告。
- 截止：12 月 20 日 23:59 团队 PPT/视频；12 月 31 日 GitHub 归档；12 月 31 日 23:59 Liru 个人报告（以原交接说明为准）。

## 六、本目录文件清单

- `01_原始失败证据_v1.0.0/`：v1.0.0 首次设备端冒烟失败的 XML、test-results、logcat、HTML 报告、定位用语义树（非交付源码）。
- `02_修复与复测证据_v1.0.1/`
  - `本地JVM测试_v1.0.1/`：最终 XML/HTML/14 张截图。
  - `修复后干净安装_adb直跑_instrumentation通过.log`：修复 App 后单次直跑 `OK (1 test)`。
  - `00_修复后复跑暴露测试状态残留/`：第二次失败（2 个订单节点）的 XML/logcat。
  - `最终通过_connectedDebugAndroidTest_Gradle/`：最终 v1.0.1 Gradle connected 通过报告、XML、logcat、设备信息。
- `03_APK_v1.0.1/`：v1.0.1 应用 APK 与测试 APK。
- `04_补丁与文档/`：unified diff、`local-env-workarounds/init-test-home.gradle`、SHA-256 清单。
- `05_Source_v1.0.1/`：v1.0.1 源码 zip。
