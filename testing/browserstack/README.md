# 云漾焕纱 · 第三阶段第三方云测试证据（BrowserStack）

> 归档说明（2026-12-29）：原 `inputs/` 下的两个 APK 已统一归档到本仓库的 `release/v1.0.1/`，避免重复上传；下文「测试对象与校验」中的文件名与 SHA-256 不变。其余证据文件保持原样。

- 测试日期：2026-12-19（UTC 11:10–11:18；Asia/Shanghai 19:10–19:18）
- 平台：BrowserStack App Automate
- 测试框架：Espresso（Android Instrumentation，AndroidJUnitRunner）
- 被测版本：v1.0.1（versionCode 11）
- 应用包名：`com.silkreverie.app`
- 测试包名：`com.silkreverie.app.test`
- 测试类：`com.silkreverie.app.CoreFlowInstrumentedTest`
- 测试方法：`registerLoginAddToCartAndSubmitOrder`
- 运行器：`androidx.test.runner.AndroidJUnitRunner`

## 结论

**最终通过轮（Build 2，`997149ade3e91b65af675c7fbe8c5e6bf4f2ab0a`）**：

| 设备 | Android 版本 | 结果 | 用例数 | 测试耗时（instrumentation） |
|---|---|---|---|---|
| Google Pixel 6 | 12.0 | 通过 | 1/1 | 3.488s |
| OnePlus 11R | 13.0 | 通过 | 1/1 | 3.183s |

两台设备来自不同厂商、Android 版本不同，可用于课程“第三方真机云测试”的通过证据。

**首轮（Build 1，`be012eb7e3441596ed0ce4c146cd33a60f0e5120`）**：

| 设备 | Android 版本 | 结果 | 用例数 |
|---|---|---|---|
| Google Pixel 6 | 12.0 | 通过 | 1/1 |
| Samsung Galaxy S21 | 11.0 | 失败 | 0/1 |

失败点是测试点击登录后找不到 `商品` 节点（`CoreFlowInstrumentedTest.kt:52`），instrumentation 日志未记录 App 崩溃/ANR。

**S21 Android 11 的单设备重跑（Build 3，`b322cc0908c25ce1861ff576afd67ac713462edd`）同样失败**，断言相同（2.154s），所以这不是一次偶发失败。失败已复现两次并保留证据。没有修改 App/测试代码，也没有对该失败做定因或修复；不能把它写成“修复后通过”。最终通过证据使用 Build 2。

## 复现轮（Build 3）

- Build ID：`b322cc0908c25ce1861ff576afd67ac713462edd`
- 开始：2026-12-19 11:16:50 UTC
- 设备：Samsung Galaxy S21 / Android 11.0
- 结果：失败（1/1 失败，2.154s）；同一个 `商品` 节点断言
- 目录：`build3_samsung11_retry_failed/`
  - `build3_status.json`
  - `build3_samsung_s21_11_session.json`
  - `build3_samsung_s21_11_appautomate_session.json`
  - `build3_samsung_s21_11_registerLoginAddToCartAndSubmitOrder_instrumentation.log`
  - `build3_samsung_s21_11_video.mp4`

## 测试对象与校验

- 应用 APK：`release/v1.0.1/云漾焕纱-v1.0.1-debug.apk`（上传平台时名为 `silkreverie-v1.0.1-debug.apk`）
  - 大小：18,182,280 字节
  - SHA-256：`159c3b691be94a6305b43823e46f0846a1c86816999a9d0bb0fb04d3b7cb58b7`
- 测试 APK：`release/v1.0.1/云漾焕纱-v1.0.1-androidTest.apk`（上传平台时名为 `silkreverie-v1.0.1-androidTest.apk`）
  - 大小：1,036,717 字节
  - SHA-256：`aa4d2c4b23d6c56f203221966d2cf7fcfc0c548426996b83ac36827ac48c0f7a`

两个 APK 与群交付包 `02_安装包` 中的 v1.0.1 文件一致，上传到 BrowserStack 后由平台识别为 `com.silkreverie.app` v1.0.1 与 `com.silkreverie.app.test`。

## 最终通过轮的文件

目录：`build2_pixel6_oneplus11r_passed/`

- `build2_status.json`：整轮结果（2 台设备均通过，build 总时长 77s）
- `build2_pixel6_session.json`、`build2_pixel6_appautomate_session.json`：Pixel 6 的设备/会话结果
- `build2_pixel6_registerLoginAddToCartAndSubmitOrder_instrumentation.log`：Pixel 6 原始 instrumentation 日志（`OK (1 test)`）
- `build2_pixel6_video.mp4`：Pixel 6 测试录屏
- `build2_oneplus11r_session.json`、`build2_oneplus11r_appautomate_session.json`：OnePlus 11R 的设备/会话结果
- `build2_oneplus11r_registerLoginAddToCartAndSubmitOrder_instrumentation.log`：OnePlus 11R 原始 instrumentation 日志（`OK (1 test)`）
- `build2_oneplus11r_video.mp4`：OnePlus 11R 测试录屏

## 首轮失败证据的文件

目录：`build1_samsung11_failed/`

- `build1_status.json`：整轮结果（S21 失败、Pixel 6 通过）
- `samsung_s21_11_session.json`：S21 会话结果、失败用例和原始日志链接信息
- `samsung_s21_11_appautomate_session.json`：S21 App Automate 会话信息（已移除含令牌的公开链接字段）
- `samsung_s21_11_instrumentation.log`：失败断言原始日志
- `samsung_s21_11_network.log`：该次测试的网络日志
- `samsung_s21_11_video.mp4`：S21 测试录屏

## 其他文件

- `api_responses/`：应用 APK/测试 APK 上传响应、两轮 build 创建响应
- `reference/devices_android.json`：BrowserStack 当时可用的 Android 设备清单
- `summary.json`：机器可读结果摘要

## 证据处理说明

- 会话 JSON 中的公开访问链接、视频令牌、S3 预签名链接已移除；需要时用 BrowserStack 账号和 API 重新获取。
- 账号用户名/Access Key 只保存在本机用户环境变量 `BROWSERSTACK_USERNAME`、`BROWSERSTACK_ACCESS_KEY`，没有写入工作区证据文件。
- BrowserStack 控制台中的通过轮入口：<https://app-automate.browserstack.com/builds/997149ade3e91b65af675c7fbe8c5e6bf4f2ab0a>（需要账号登录）。
