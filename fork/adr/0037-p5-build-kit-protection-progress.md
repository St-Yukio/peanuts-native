# ADR 0037: P5-3 构建套件保护（c448）、手机生成着色器步骤（c450）、构建进度与就绪门/按键换行/BuildPort（c443）

## 状态
active（2026-12-27）

## 批次与模块
P5-3 / 模块 F（构建管线 / 套件保护 / 第二遍进度）

## 上游基线
v0.2.3-1（cd676cc6d68df43675f784ad2942ad8f6ce42a57）

## 背景与动机
- c443–c450 对构建系统做了一组修正：c443 让构建进度按本机同游戏的历史用时估算、扫描类步骤按文件计数实际速度推算（不再在「正在查找着色器」阶段卡 99%）、暂停/继续计数重置不回退、步骤百分比有计数时按计数显示、「代码」步骤不再把等待合并的时间算进去；c448 修正「构建套件」对汉化版自带配置的处理（自带配置不再显示「还不在本设备上」/多余的「获取套件」，改过内置配置的巫师3 欧版/异度神剑2 日版换用官方套件前先确认、「全部更新」跳过、已装官方套件时游戏页提示可移除，同步蝙蝠侠阿卡姆疯人院套件 1.0.2）；c450 为需要在本机生成着色器（两遍构建）的游戏新增「正在完成图形设置」步骤与构建记录字段，第二遍「正在查找着色器/正在为本机生成着色器/收尾中」如实显示，旧构建记录兼容。
- 同时模块 F 的其余新类（`ReadinessGate` 首帧就绪门、`KeyWrap` 游戏内按键提示换行布局、`BuildPort` 构建管线端口/桩）入库。

## 改动
- **套件保护（c448）**
  - 新增 `app/src/main/assets/kits/own-versions.tsv`（c450 原文件，206 行，与 `release/release-titles.txt` 一一对应）；`build/Kits.java` 新增 `OWN_VERSIONS`/`OWN_CHANGES`（巫师3 欧版 `01003D100E9C6000` 4.05 支持、异度神剑2 日版 `0100F3400332C000` 2.1.0 支持）、`readOwnVersions(Context)`（读 own-versions.tsv，失败退回 APK 自带 history）、`parseOwnVersions(String)`、`ownChange(String)`；`ownVersions(Context)` 改用它。
  - `ui/KitAsk.java`：新增 `OWN_CHANGE_CARD` 与 `keepOwn(Activity, titleId, name, version, go, gone)`（「不建议给这个游戏换用官方套件」确认框：暂不使用 / 仍然使用）；`get` 对非伴侣套件先 `keepOwn` 再走原有试用阶段提示（`asked`）。
  - `ui/KitVersions.java`：已装套件时切换/回到某版本走 `KitAsk.keepOwn(..., go, null)`；未装时走 `KitAsk.get`。
  - `ui/KitsPage.java`：`updateAll` 跳过 `Kits.ownChange(titleId) != null` 的游戏，并弹出「有 N 个游戏没有自动更新」说明（可在列表逐个点「更新」）；无更新时保留拒绝反馈。
  - `ui/GamePage.java`：`applyPnkChip` 增加 `Kits.ownChange` + `PnkStore.installedMeta` 判定，显示「官方套件已覆盖汉化版的修改」并可点按进入构建套件页。
  - 数据：`games/0100E870163CA000/game.tsv` 同步 c450（新增 `baseline 3` 兼容性门限）；`kits/games/0100E870163CA000.tsv` 加 `1.0.2` 版本与说明，摘要由 `scripts/kits.py` 同规则算出。
- **第二遍构建「正在完成图形设置」（c450）**
  - `build/BuildHistory.java`：步骤新增 `CAPTURE = 4`（`FINISH = 5`、`COMPANION = 6`、`STEPS = 7`、`FIELDS = 21`），读取旧的 20 字段记录时把旧步骤号与用时映射到新索引（`oldStep`）。
  - `build/BuildPipeline.java`：`part()` 增加 `CAPTURE` 映射；新增 `captureStage()`（进入手机生成着色器步骤）与 `rewind(int)`（捕获结束回到第二遍 `FIND`，不计为回退）；`stageTimes`/`record`/`ran` 随 `STEPS` 自适应。
  - `build/BuildService.java`：`stepRuntimeShaders` 在捕获前 `BuildPipeline.captureStage()`，第二遍开始前 `BuildPipeline.rewind(BuildHistory.FIND)`；`BuildPercent` 构建用 `BuildTime.measured(list, titleId)`。
  - `ui/BuildSteps.java`：`NAMES` 在索引 4 插入「正在完成图形设置」；`runs()` 仅当构建处于 `CAPTURE` 步骤时显示该步骤；`estimate` 设置 `Plan.titleId`。
  - `build/BuildTime.java`：`Plan.titleId`；同一游戏在本机的构建优先（`own()`），无则退回全设备历史；新增 `CAPTURE` 步骤估算（只取本游戏记录、无首次猜测）；`measured(history, titleId)` 输出 `BuildPercent.CAPTURE` 用时。
- **构建进度与历史修正（c443）**
  - `build/BuildPercent.java`：新增 `counted[]`（job.json 有计数时按自身速度）与 `wait[]`（计数已完成但仍在等待并行步骤的时间）；`left()` 对带计数的扫描步骤按实际速度外推；`job()` 标记计数步骤并在暂停态保留计数重置；`run()` 对计数步骤在计数回退（重扫）时重置起点；`stepPercent()` 有计数时直接按计数；`seconds()` 扣除等待时间；`end()` 置 `f=1`。
- **就绪门、按键换行、构建端口**
  - 新增 `launch/ReadinessGate.java`（`AFTER_SURFACE_MS=120`、`FALLBACK_MS=350`、`arm/onSurfaceReady/tryFire/cancel`）。
  - `app/GameActivity.java`：`readinessHold` 在首帧/350ms 回退后只启动一次 GPU 探测，`surfaceCreated` 调 `onSurfaceReady`，`onDestroy` 取消并恢复封面动画；`readinessDecide` 恢复封面动画。
  - `ui/StartCover.java`：新增 `holdMotion(boolean)` 与 `probeHold`（等待检查期间停掉封面动画与背景运动，检查结束恢复）。
  - 新增 `ingame/KeyWrap.java`（等宽/高度列表按最大宽度换行并垂直居中的纯 Java 布局）。2026-12-27 后续：`KeyWrap` 已在 ADR 0040（`Rail.keys`/`KeysFlowLayout`）正式接线。
  - 新增 `ui/BuildPort.java`（`PIPELINE_CLASS`、`Listener`、`get()`、反射 `Pipeline`、`Stub` 文案「此应用版本无法在手机上构建游戏。」）。
- **测试**
  - 更新 `BuildPercentJvmTest`（热暂停断言基线、新增 `counted()` 覆盖计数扫描不提前 99%、计数归零不回退、步骤百分比按计数、等待不计入「代码」用时）。
  - 更新 `BuildHistoryJvmTest`（`measured` 新签名；新增同游戏优先/`CAPTURE` 无首次猜测、旧 20 字段记录迁移用例）。
  - 更新 `tests/test_build_percent.py`、`tests/test_builds_page.py` 的源码断言。
  - 新增 `tests/test_p5_build.py`（套件保护源码/资产/数据检查与 `kits.py next --check`；构建步骤与进度接线；就绪门/KeyWrap/BuildPort；JVM 运行 `KeyWrapJvmTest`、`ReadinessGateJvmTest`）及两个 JVM 测试类。

## 适配说明（与 c450 的差异）
- c450 `Kits` 的 `embedded(context)`/`available()` 是内置套件机制，但 c450 包 `assets/kits/` 下只有 `mods/` 与 `own-versions.tsv`，无 `embedded.tsv`/`embedded/`，该路径恒为空；本批未引入空转的 embedded 机制。
- c450 的 `Rail.keys(String[][])`/`KeysFlowLayout` 依赖 c442 的「游戏内菜单底栏并成一条」改造，仓库基线 `Rail` 无该按键条（仅有 `Pop.hints` 的 选择/返回）；因此只入库纯布局类 `KeyWrap`，未改 `Rail`/`InGamePanel`/`ModsPanel`（该项不属 c443–c450 增量，留待菜单底栏改造时接线）。
- `KitsPage.updateAll` 中 `item.companion` 分支、`KitsAhead` 的伴侣文件夹去重、`KitShelf`/`KitVersions` 伴侣分支按 DEFERRED 文档暂缓；`PnkFeedClient` 仅版本串差异（`THIS_APP`），`SetupPage`/`BuildCheck` 的 c443→c450 差异仅为编译器 switch-map 产物，均无需改动。

## 冲突风险与同步预案
- 冲突风险：**high**。`BuildPercent`/`BuildTime`/`BuildHistory`/`BuildPipeline`/`BuildService`/`BuildSteps`/`Kits`/`KitAsk`/`KitsPage`/`GamePage`/`GameActivity`/`StartCover` 均为上游活跃文件，JVM 测试（`test_build_percent`、`test_builds_page`）与 `test_p5_build` 保护。
- 同步预案：上游合并后保留 `BuildHistory.CAPTURE` 步骤与旧记录迁移、`BuildTime.own()` 同游戏优先、`BuildPercent` 的 `counted`/`wait` 语义；`BuildSteps.NAMES` 的「正在完成图形设置」保持在索引 4；套件保护的 `OWN_CHANGES`/`keepOwn`/`updateAll` 跳过逻辑与 `own-versions.tsv` 资产保留；`ReadinessGate` 与 `StartCover.holdMotion` 保持首帧门语义。

## 验证
- `python fork/tools/scan_literals.py --working`：0 error / 0 warning。
- `bash run_gradle_compile.sh`：BUILD SUCCESSFUL（48.6s）。
- `tests.test_p5_build`（11 项）、`tests.test_build_percent.PercentJvm`、`tests.test_builds_page.HistoryJvm` 通过；`tests.test_builds_page.Wiring` 中 `test_the_percent_takes_this_devices_times` 通过。
- 既有且与本批无关的失败：`test_kits_tools.ReleaseProfiles` 的 9 个 P5-2 新增游戏缺 `kits/games` 记录/2 个缺大表（P5-2 遗留）；`test_builds_page.Wiring` 的 `GamePagePort.showSettings(a, "Builds"/"Folders")`、`test_build_queue.Wiring` 的 `checkingText`、`QueueJvm`/`BuildReuse.Jvm` 的中文化断言（P1 汉化遗留）；`test_pnk_feed_client` 的 JVM 超大长度用例（环境/基线既有）。
- 真机验证由用户手动执行（native 包路径见交付说明）：普通游戏构建、两遍构建游戏（如《以撒的结合》）、套件保护确认/跳过/覆盖提示。

## 回滚
- `git revert` 本批提交（own-versions.tsv、蝙蝠侠 1.0.2、Kits/KitAsk/KitVersions/KitsPage/GamePage 套件保护、BuildHistory/BuildTime/BuildPercent/BuildPipeline/BuildService/BuildSteps 进度与第二遍步骤、ReadinessGate/StartCover/GameActivity、KeyWrap、BuildPort、测试/ADR）。

## 相关提交
- P5-3：套件保护、第二遍构建进度与模块 F 新类
