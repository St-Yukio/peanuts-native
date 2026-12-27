# ADR 0001: 包名属性覆盖（-PnxApplicationId）与共存包构建

## 状态
active（2026-12-26）

## 批次与模块
P0 基线环境 / 构建配置（app/build.gradle）

## 上游基线
v0.2.3-1（cd676cc6d68df43675f784ad2942ad8f6ce42a57）

## 背景与动机
- 橙子版是「共存版」`dev.nxnative.android.peanuts.co`，与原版 `dev.nxnative.android.peanuts` 并存；用户决定复刻版的共存包名为 **`dev.yukio.peanuts`**，显示名保持 `Peanuts Native`，签名使用自建 key。
- 上游 Gradle 只有 `nxAppId`（替换整段后缀，得到 `dev.nxnative.android.<id>`），无法表达「独立包名」。

## 改动
- `app/build.gradle`：
  - 新增 `nxApplicationId` 属性（`-PnxApplicationId=<package>`），校验为小写点分包名；未传时保持上游原逻辑；
  - `applicationId` 改为 `nxApplicationId ?: (nxApp ? "dev.nxnative.android.$nxAppId" : 'dev.nxnative.android')`。
- 构建调用（本地脚本 `run_gradle_compile.sh`）：
  `-PnxApp=peanuts -PnxAppId=yukio -PnxApplicationId=dev.yukio.peanuts -PnxLabel="Peanuts Native"`

## 冲突风险与同步预案
- 冲突风险：**high**（近 30 天 `app/build.gradle` 有 12 次上游提交，`applicationId` 一带很可能被改）。
- 同步预案：合并上游后若该行发生变化，以**上游表达式为主体**，在 `applicationId` 外层套 `nxApplicationId ?: (...)`，保留上游所有新校验/新参数；属性声明与校验块作为独立 hunk 重新插入到 `nxAppId` 校验之后。锚点：`def nxAppId =`、`applicationId nxApp ?`。

## 验证
- `gradle :app:compileDebugJavaWithJavac`（参数见上 + `-PnxPackEngine=fake`）：BUILD SUCCESSFUL。
- 未单独生成 APK 校验 `aapt dump badging`（待真机打包阶段补）。

## 回滚
- `git revert` 该提交（仅 `app/build.gradle` 两处 hunk）。

## 相关提交
- c2576a000（`applicationId` 覆盖）；`c2576a000` 之前的 84709910a 含图标背景色改动不属本 ADR。
