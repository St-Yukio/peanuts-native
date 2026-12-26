# fork/PLAN.md — 复刻计划、术语表与进度总表

本文件是**仓库内的单一事实来源**：术语（P0–P7、P1-A/B/C、批 N、模块 A–J）、当前进度、每批对应哪个 ADR/分支/提交，都看这里。
更细的原始分析（65 个新类职责表、文件级清单、资产明细、原生库改动）也已入库到 `fork/analysis/INVENTORY.md`（另有 `fork/analysis/inventory-files.tsv`、`fork/analysis/inventory-new-classes.tsv`、`fork/analysis/443-changelog.txt`）；Agent Skill 只是引用本文件、ADR 与 `fork/analysis/`。

## 1. 基本事实

| 项 | 值 |
|---|---|
| 上游仓库 | `igawa6/peanuts-native`（远端 `upstream`，只读） |
| 复刻基线 | tag `v0.2.3-1`，commit `cd676cc6d68df43675f784ad2942ad8f6ce42a57`（见 `fork/baseline.txt`） |
| 对照改版 | 花生汉化版 0.2.3c443（`443.apk`，共存版 `dev.nxnative.android.peanuts.co`；更新日志副本见 `fork/analysis/443-changelog.txt`） |
| 本 fork | `St-Yukio/peanuts-native`（远端 `origin`） |
| 包名/显示名 | 共存包名 `dev.yukio.peanuts`；应用名 `Peanuts Native`；图标背景红 `#FFD32F2F`；签名自建 key |
| 主线分支 | `main` **只做上游镜像**（只快进到 `upstream/main`，不直接提交；已同步到 `075173975` / v0.2.3-2）；`mod/c443` 复刻起点（= v0.2.3-1）；**`mod/p1-zh` 当前集成/发布主线**；大改动用 `mod/c2-*` topic 分支或长期分支（如 `mod/c2-ui-sweep`）从 `mod/p1-zh` 切出，验收后合入并清理；上游 push URL 已设为 `DISABLED` |

## 2. 术语表

### 2.1 模块 A–J（按改版功能划分，详见工作区 INVENTORY.md §1）

| 代号 | 功能 | 改版新增核心类（数量） | 当前状态 |
|---|---|---|---|
| A | 汉化与中文名（含界面文案、游戏名/设置项/更新说明/Mod 名） | `ZhNames`、`GameNames`、`GameNamesAsset`、`NotesZh`、`ModNames`（5） | 基础设施+设置标签+部分 UI 文案已完成，**进行中** |
| B | 金手指 / Mod（在线获取、中文名、pchtxt 转换、守护） | `CheatFetch`、`CheatNames`、`CheatGuard`、`ModFetch`、`Pchtxt`（5） | 未开始（数据表已入） |
| C | WebDAV 云备份 + 双机同步 | `WebDavClient`、`SaveCloud`、`DavAccount`、`CloudConfig`、`CloudSection`、`CheatSync`、`CheatMerge`、`BackupName`、`SyncHub`、`SyncPage`、`SyncApply`、`SyncBusy`、`SyncNote`、`SaveVault`、`CloudCmd`（15） | 未开始 |
| D | 新版界面设计系统 | `DesignWidgets`、`HomeLayout`、`DesignChrome`、`DesignTokens`、`RingCarouselStripView`、`SwitchRowStripView` 等（12） | 未开始 |
| E | HD 震动 / 手柄输入 | `HidRumble`、`PadChannel`、`PadHaptics`、`PadNodes`、`PadRumbleStatus`、`RumbleRule`、`StickKeyDriver`、`StickNav`（8） | 未开始（含 `libnxlaunch.so` JNI） |
| F | 构建 / 库合并 / 区域版 | `Originals`、`RegionalResolver`、`Aliases`、`GameListMerge`、`SyncKeys`、`SyncMerge`、`ThreeWay`、`BuildPort`、`ReadinessGate`、`KeyWrap`（10） | 未开始 |
| G | 内置资产 | `BuiltinAssets`、`NupCache`（2） | 未开始（keys/固件/Lossless.dll 不入库） |
| H | 纯净版 / 无媒体防护 | `PureMode`、`NoMedia`、`NoMediaGuard`（3） | 未开始 |
| I | 网盘分享链接 | `ShareLinks`、`ShareRemote`、`ShareTable`（3） | 未开始（`quark.json` 数据未入） |
| J | 卸载 / 伴随版本 | `GameUninstall`、`CompanionVersions`（2） | 未开始 |

另有原生层两处小改动：`libnxhost.so`（amiibo 无限使用，归 E/P2）与 `libnxlaunch.so`（HD 震动 JNI，归 E）。

### 2.2 阶段 P0–P7 与汉化子阶段

| 代号 | 含义 | 备注 |
|---|---|---|
| **P0** | 基线环境：固定 tag、包名覆盖、编译链路、图标/应用名等框架性改动 | ADR 0001（包名）；图标红底在 0002 的 resources 提交 |
| **P1** | 数据与汉化（= 原 INVENTORY 的「P1 纯数据」+「P3 汉化层」合并推进） | 当前主战场；子阶段见下 |
| **P1-A** | 汉化**基础设施与数据**：资源文件、`assets/cheats/zh-*.tsv`、`notes-zh`、5 个汉化类、核心接入 | ADR 0002（最初在对话里叫「阶段 A」） |
| **P1-B** | **设置页标签**：SettingsSections/SettingsHelp/SettingsPage/AdvancedTable 等标签中文化（值文本除外） | ADR 0003（对话里叫「阶段 B」） |
| **P1-C** | **全量 UI 文案**：按批移植改版界面文案 | ADR 0005 起（对话里叫「阶段 C」）；批次见 §3 |
| **P2** | 独立小功能：amiibo 无限使用、HD 震动、金手指名修复、构建进度条修复等 | 未开始 |
| P4 | 金手指/Mod 在线获取 + 网盘卡片（模块 B、I） | 未开始 |
| P5 | 构建/卸载/纯净版/内置资产（模块 F、G、H、J） | 未开始 |
| P6 | WebDAV 云备份 + 双机同步、新版设计系统（模块 C、D） | 未开始 |
| P7 | 收尾：更新源/版本号/文档/打包发布 | 未开始 |

> 约定：对话与旧 ADR 里的「阶段 A/B/C」分别等同于 **P1-A / P1-B / P1-C**；今后新 ADR 的「批次与模块」统一写 `P?-? 批N / 模块 X` 格式，不再单独写字母阶段。原 INVENTORY 的「P3 汉化层」已并入 P1-C。

### 2.3 P1-C 的「批」

| 批次 | 内容 | ADR | 状态 |
|---|---|---|---|
| 批 1（ui 样板） | `ThemePage`、`KitImportUi`、`QuickButton`、`BottomPanel`、`ModKitUi`、`StatsConfig`、`CustomTheme`、`KitReport`、`LayoutChoice`、`MaliDriver`、`PUi`（11 文件，约 241 处） | 0005 | 完成 |
| 批 2（套件组） | `KitFile`、`KitAsk`、`KitVersions`、`KitShelf`、`KitRow`、`KitTests`、`KitWork`、`KitsUi`（8 文件，约 530 处） | 0006 | 完成 |
| 批 3（core 第 1 部分） | 状态词统一（见 `fork/data/state-words-zh.tsv`）+ `BottomScreen` + `GameSheet` 130 条 + `Library` 59 条（两文件的剩余部分由批 3b/3c 补齐） | 0007 | 初版完成（经 0010/0011 补齐） |
| 批 3b（core 第 2 部分） | `GameSheet` 剩余文案补完（现有功能界面文案全覆盖；保留技术 token / 未移植新功能文案不预填） | 0010 | 完成 |
| 批 3c（core 第 3 部分） | `Library` 剩余文案补完（现有功能界面文案全覆盖；修正 `Resume` 误配；跨文件依赖 Kits.fixStep/PnkStore.KIT_CHANGED/UpdateFound/HomeViews/LibrarySort 留各自批次） | 0011 | 完成 |
| 批 3d（依赖常量与小组件） | `UpdateFound`、`LibrarySort`、`HomeViews`、`DeviceScreens`、`Kits.fixStep`、`PnkStore.KIT_CHANGED`、`SettingsSections` 屏幕分组对齐 | 0012 | 完成 |
| 批 3e（常量文案类） | `NextendoText`（84 字段）与 `LocalText`（66 字段）按字段名批量映射 + 方法/枚举/数组手工对齐 | 0013 | 完成 |
| 批 3f（构建消息：Prepare/Compressed） | `Prepare` 进度/暂停/失败文案、`Compressed` 导入进度与文件错误文案中文化；切换 `Library.updateBuildCard` 的 `仍然构建/继续/点按` 判断串（`Free*` 暂留，待 BuildService/PrepareText）；同步 `LogChoice`/`Job`/`PackPolicy` 步骤与热暂停文案 | 0014 | 完成 |
| 批 3g（构建消息：PrepareText/BuildService） | `PrepareText` 全部失败/进度/计数文案、`BuildService` 通知/导入/空间/套件/伴侣/watchdog 文案中文化（日志保持英文）；`Library.updateBuildCard` 的 `腾出/释放` 判断替换 `Free up/Free some` 并删除 `Tap` 英文兜底 | 0015 | 完成 |
| 批 3h（构建与准备界面） | `BuildQueue` 等待/摘要/退出提示、`BuildTime` 时间文案、`BuildSteps` 步骤/原因、`BuildsPage` 全部页面文案、`Ondevice` 准备卡与全部对话框中文化 | 0016 | 完成 |
| 批 3i（游戏页行帮助） | `GameHelp` 全部说明值中文化（键保持官方英文，待 `GameAreas` 批次统一切键）；`GameHelpJvmTest` 句号约束放宽 | 0017 | 完成 |
| 批 3j（存档界面） | `SaveUi` 备份/恢复/导入/删除全部对话框、错误与提示文案中文化（`UserSaves` 名词参数暂留 `save`/`save data`） | 0018 | 完成 |
| 批 3k（首次引导 / 屏幕控制器 / 游戏内面板） | `SetupPage`、`TouchPage`、`SidePanel` 三个完整页面中文化（每批 3 文件节奏起点） | 0019 | 完成 |
| 批 3l（游戏设置 / 手柄设置 / Mod 与金手指） | `GameSettings`、`ControllersActivity`、`CheatsPage` 三页面中文化 | 0020 | 完成 |
| 批 3m（Mods 区 / 游戏运行时 / 屏幕控制器视图） | `ModsSection`、`GameActivity`、`TouchControls` 界面文案中文化 | 0021 | 完成 |
| 批 3n（主页与设置 / 游戏页区域表 / 行帮助） | `MainActivity` 全部界面文案中文化；`GameAreas` 与 `GameHelp` 行标题/键统一切换中文 | 0022 | 完成 |
| 批 3o（就绪检查 / 游戏目录详情 / 关于页） | `ReadinessActivity`、`GameCatalogPage`、`AboutPage` 界面文案中文化 | 0023 | 完成 |
| 批 3p（游戏库设置 / Mod 与金手指导入 / 构建套件页） | `LibrarySettings`、`CheatImportUi`、`KitsPage` 界面文案中文化（SetupPage 固件前缀、Settings 行标题与 BY_VALUE 同步） | 0024 | 完成 |
| 批 3q（核心 1：游戏内面板 / Mii） | `ModsTab`、`PeanutsTab`、`InGamePanel`、`MiiEditor`、`MiiActivity`、`MiiStore` 界面文案中文化 | 0025 | 完成 |
| 批 3r（核心 2：控制 / 统计 / 驱动 / 游戏页 / 更新页） | `Ctl`、`GameLive`、`StatsView`、`DriverActivity`、`GamePage`、`UpdatePage` 界面文案中文化 | 0026 | 完成 |
| 批 3s（核心 3：amiibo / 更新问题 / 文件夹 / 存档 / 转储布局） | `AmiiboPage`、`AmiiboSwitch`、`Problem`、`Folders`、`UserSaves`、`DefaultSaves`、`DumpLayout` 界面文案中文化 | 0027 | 完成 |
| 批 3t（次级 1：文件夹设置 / 帮助 / 控制器设置 / 金手指与 Mod 组件） | `FolderKinds`、`SettingsHelp`、`SetupSteps`、`PlayerWords`、`ControlsDoc`、`CheatFile`、`ModImportUi` 界面文案中文化 | 0028 | 完成 |
| 批 3u（次级 2：日志分享 / 按键映射 / 高级开关 / amiibo 面板） | `LogChoice`、`BuildLogUi`、`PadMapUi`、`AdvancedPage`、`AmiiboTab` 界面文案中文化 | 0029 | 完成 |
| 批 3v（小文件清扫） | 长期分支 `mod/c2-ui-sweep` 按块清扫剩余 1–10 条文件（块 1 完成 13 文件，块 2 完成 11 文件，块 3 完成 13 文件，块 4 完成 39 文件，块 5 完成 50 文件，块 6 完成 92 文件收尾 1–10 条小文件） | 0030 | 进行中 |
| 小文件清扫（剩余 1–10 条文件） | 长期分支 `mod/c2-ui-sweep` 持续清扫（块 1–6 完成 218 文件；余 211 个有小剩余的文件（1–10 条小文件已无可改 UI 文案），`CheatsPage`/`LibrarySettings`/`ModCatalogUi`/`PlayersList`/`UsersPage` 等大剩余项逐项复核改版新增跳过） | 0030 | 进行中 |

## 3. 进度总表（截至 2026-12-26）

| 阶段/批次 | 状态 | 分支 | 提交 | ADR |
|---|---|---|---|---|
| P0 包名覆盖（`-PnxApplicationId`） | 完成 | `mod/p1-zh` | `c2576a000` | 0001 |
| P1-A 汉化基础设施与数据（res/assets/5 类/核心接入） | 完成 | `mod/p1-zh` | `84709910a` | 0002 |
| P1-B 设置页标签中文化 + 测试适配 | 完成 | `mod/p1-zh` | `108c1266b` | 0003 |
| 流程层：`fork/` 记录、ADR hooks、Skill、冲突预测/扫描工具 | 完成 | `mod/p1-zh` | `c029e56a2` | 0004 |
| P1-C 批 1（ui 样板 11 文件） | 完成 | `mod/c2-ui-sample`（已并入 `mod/p1-zh`） | `c95439a1d` | 0005 |
| P1-C 批 2（套件组 8 文件） | 完成 | `mod/c2-ui-kits`（已并入） | `0df643c54` | 0006 |
| P1-C 批 3（core 第 1 部分：状态词、BottomScreen、GameSheet/Library 切片） | 部分完成 | `mod/c2-ui-core`（已并入） | `b38f9748a` | 0007 |
| P1-C 批 3b（core 第 2 部分：GameSheet 剩余文案） | 完成 | `mod/c2-ui-core2`（已并入 `mod/p1-zh`） | 见 `git log` | 0010 |
| P1-C 批 3c（core 第 3 部分：Library 剩余文案） | 完成 | `mod/c2-ui-core3`（已并入 `mod/p1-zh`） | 见 `git log` | 0011 |
| P1-C 批 3d（依赖常量与小组件） | 完成 | `mod/c2-ui-const`（已并入 `mod/p1-zh`） | 见 `git log` | 0012 |
| P1-C 批 3e（NextendoText/LocalText 常量文案类） | 完成 | `mod/c2-ui-text`（已并入 `mod/p1-zh`） | 见 `git log` | 0013 |
| P1-C 批 3f（Prepare/Compressed 构建消息） | 完成 | `mod/c2-msg-prep`（已并入 `mod/p1-zh`） | 见 `git log` | 0014 |
| P1-C 批 3g（PrepareText/BuildService 构建消息） | 完成 | `mod/c2-msg-build2`（已并入 `mod/p1-zh`） | 见 `git log` | 0015 |
| P1-C 批 3h（构建与准备界面：BuildQueue/BuildTime/BuildSteps/BuildsPage/Ondevice） | 完成 | `mod/c2-ui-pages`（已并入 `mod/p1-zh`） | 见 `git log` | 0016 |
| P1-C 批 3i（GameHelp 行帮助） | 完成 | `mod/c2-ui-help`（已并入 `mod/p1-zh`） | 见 `git log` | 0017 |
| P1-C 批 3j（SaveUi 存档界面） | 完成 | `mod/c2-ui-save`（已并入 `mod/p1-zh`） | 见 `git log` | 0018 |
| P1-C 批 3k（SetupPage/TouchPage/SidePanel） | 完成 | `mod/c2-ui-batch3k`（已并入 `mod/p1-zh`） | 见 `git log` | 0019 |
| P1-C 批 3l（GameSettings/ControllersActivity/CheatsPage） | 完成 | `mod/c2-ui-batch3l`（已并入 `mod/p1-zh`） | 见 `git log` | 0020 |
| P1-C 批 3m（ModsSection/GameActivity/TouchControls） | 完成 | `mod/c2-ui-batch3m`（已并入 `mod/p1-zh`） | 见 `git log` | 0021 |
| P1-C 批 3n（MainActivity/GameAreas/GameHelp） | 完成 | `mod/c2-ui-main`（已并入 `mod/p1-zh`） | 见 `git log` | 0022 |
| P1-C 批 3o（ReadinessActivity/GameCatalogPage/AboutPage） | 完成 | `mod/c2-ui-batch3o`（已并入 `mod/p1-zh`） | 见 `git log` | 0023 |
| P1-C 批 3p（LibrarySettings/CheatImportUi/KitsPage） | 完成 | `mod/c2-ui-batch3p`（已并入 `mod/p1-zh`） | 见 `git log` | 0024 |
| P1-C 批 3q（核心 1：ModsTab/PeanutsTab/InGamePanel/Mii 系列） | 完成 | `mod/c2-ui-core1`（已并入 `mod/p1-zh`） | 见 `git log` | 0025 |
| P1-C 批 3r（核心 2：Ctl/GameLive/StatsView/DriverActivity/GamePage/UpdatePage） | 完成 | `mod/c2-ui-core-b2`（已并入 `mod/p1-zh`） | 见 `git log` | 0026 |
| P1-C 批 3s（核心 3：AmiiboPage/AmiiboSwitch/Problem/Folders/UserSaves/DefaultSaves/DumpLayout） | 完成 | `mod/c2-ui-core-b3`（已并入 `mod/p1-zh`） | 见 `git log` | 0027 |
| P1-C 批 3t（次级 1：FolderKinds/SettingsHelp/SetupSteps/PlayerWords/ControlsDoc/CheatFile/ModImportUi） | 完成 | `mod/c2-ui-sec1`（已并入 `mod/p1-zh`） | 见 `git log` | 0028 |
| P1-C 批 3u（次级 2：LogChoice/BuildLogUi/PadMapUi/AdvancedPage/AmiiboTab） | 完成 | `mod/c2-ui-sec2`（已并入 `mod/p1-zh`） | 见 `git log` | 0029 |
| P1-C 批 3v（小文件清扫） | 进行中 | `mod/c2-ui-sweep`（长期分支，待清扫完合并） | 见 `git log` | 0030 |
| 文档：计划/术语/进度入库（本文件） | 完成 | `fork/plan-docs`（并入） | 见 `git log` | 0008 |
| P1-C 批 4+（其余 UI 文案） | 待做 | — | — | — |
| P2 / P4 / P5 / P6 / P7 | 待做 | — | — | — |

### P1-C 覆盖率（按「改版的新中文字符串是否已出现在本仓库源码」估算，偏保守）

| 指标 | 数值 |
|---|---|
| 官方 0.2.3 既有文件的汉化需求 | 385 文件 / 9,496 条不同中文字符串 |
| 当前仓库已命中 | **8,466 条（89.2%）**（大文件批 13 后；整体按同文件口径） |
| 基本完成（≥90%）/ 部分（2–90%）/ 几乎未动（≤2%） | 57 / 46 / 282 文件（清扫块 1 将 11 个文件从 0→1 条；10 条以下文件未计入此三档变化说明；块 5 后剩余 266 个文件仍有未命中片段） |

> 该统计把多行拼接长句按 dex 合并后的整串比对，命中会略偏低；每次批次后由 `fork/tools/` 与工作区脚本重算并更新本表。

## 4. 已完成改动速查（ADR 一览）

| ADR | 内容 |
|---|---|
| 0001 | `-PnxApplicationId` 属性覆盖，支持 `dev.yukio.peanuts` 共存包 |
| 0002 | 汉化资源（strings/arrays/图标红底）、`assets/cheats/zh-*.tsv`、`notes-zh`、`GameNames`/`ZhNames`/`NotesZh`/`ModNames` 及核心显示接入 |
| 0003 | 设置页与高级设置标签中文化（`SettingsSections`/`SettingsHelp`/`SettingsPage`/`AdvancedTable` 等，标签层，值文本未翻） |
| 0004 | `fork/` 记录层、ADR 强约束与 hooks、`sync_report.py`/`scan_literals.py`、项目 Skill `peanuts-fork` |
| 0005 | P1-C 批 1：ui 样板 11 文件 |
| 0006 | P1-C 批 2：套件组 8 文件（KitsUi 拼接句按改版整句改写） |
| 0007 | P1-C 批 3：状态词统一（`fork/data/state-words-zh.tsv`）、`BottomScreen`、`GameSheet`/`Library` 切片；记录并回退 3 处自动映射误配 |
| 0008 | 本计划/术语/进度文档化（`fork/PLAN.md` 入库） |
| 0009 | 复刻分析产物完整入库（`fork/analysis/`） |
| 0010 | P1-C 批 3b：`GameSheet` 剩余文案补完（现有功能文案全覆盖，技术 token 保留；测试断言适配） |
| 0011 | P1-C 批 3c：`Library` 剩余文案补完（现有功能文案全覆盖，修正 Resume 误配；跨文件依赖留各自批次；测试断言适配） |
| 0012 | P1-C 批 3d：依赖常量与小组件汉化（UpdateFound/LibrarySort/HomeViews/DeviceScreens/Kits.fixStep/PnkStore.KIT_CHANGED，SettingsSections 屏幕分组对齐） |
| 0013 | P1-C 批 3e：NextendoText 与 LocalText 常量文案类汉化（按字段名批量映射 + 方法/枚举/数组，JVM 与文档标签测试适配） |
| 0014 | P1-C 批 3f：Prepare 与 Compressed 构建消息中文化；Library.updateBuildCard 的 Build anyway/Resume/Tap 判断串切中文；LogChoice/Job/PackPolicy 同步 |
| 0015 | P1-C 批 3g：PrepareText 与 BuildService 构建消息中文化；Library.updateBuildCard 的 Free up/Free some 判断切中文并删除 Tap 英文兜底 |
| 0016 | P1-C 批 3h：BuildQueue/BuildTime/BuildSteps/BuildsPage/Ondevice 构建与准备界面中文化 |
| 0017 | P1-C 批 3i：GameHelp 游戏页行帮助文案中文化（键保持英文，待 GameAreas 批次） |
| 0018 | P1-C 批 3j：SaveUi 存档备份/恢复/导入/删除界面中文化 |
| 0019 | P1-C 批 3k：SetupPage / TouchPage / SidePanel 三页面中文化 |
| 0020 | P1-C 批 3l：GameSettings / ControllersActivity / CheatsPage 三页面中文化 |
| 0021 | P1-C 批 3m：ModsSection / GameActivity / TouchControls 界面中文化 |
| 0022 | P1-C 批 3n：MainActivity 中文化；GameAreas / GameHelp 行标题统一切换中文 |
| 0023 | P1-C 批 3o：ReadinessActivity / GameCatalogPage / AboutPage 界面中文化 |
| 0024 | P1-C 批 3p：LibrarySettings / CheatImportUi / KitsPage 界面中文化 |
| 0025 | P1-C 批 3q（核心 1）：ModsTab / PeanutsTab / InGamePanel / Mii 系列界面中文化 |
| 0026 | P1-C 批 3r（核心 2）：Ctl / GameLive / StatsView / DriverActivity / GamePage / UpdatePage 界面中文化 |
| 0027 | P1-C 批 3s（核心 3）：AmiiboPage / Problem / Folders / UserSaves / DefaultSaves / DumpLayout 界面中文化 |
| 0028 | P1-C 批 3t（次级 1）：FolderKinds / SettingsHelp / SetupSteps / PlayerWords / ControlsDoc / CheatFile / ModImportUi 界面中文化 |
| 0029 | P1-C 批 3u（次级 2）：LogChoice / BuildLogUi / PadMapUi / AdvancedPage / AmiiboTab 界面中文化 |
| 0030 | P1-C 批 3v（小文件清扫）：长期分支 `mod/c2-ui-sweep` 按块收尾剩余小文件（进行中） |

## 5. 文档地图

| 文件 | 作用 |
|---|---|
| `fork/PLAN.md` | **本文件**：术语表 + 进度总表（唯一事实来源） |
| `fork/README.md` | `fork/` 目录说明与提交 trailer 约定 |
| `fork/adr/README.md` + `0001..000N-*.md` | ADR 规则、模板、索引与每次改动记录 |
| `fork/baseline.txt` | 上游基线 tag + commit |
| `fork/upstream-map.tsv` | 我们改过的上游文件 → ADR/模块/风险/上游 30 天提交数（`tools/sync_report.py` 用） |
| `fork/data/settings-labels-zh.tsv` | 设置页标签英中对照（同步后重放用） |
| `fork/data/state-words-zh.tsv` | 状态词英中对照及产出/消费方 |
| `fork/tools/` | `check_adr.py`、`sync_report.py`、`scan_literals.py`、`install-hooks.sh` |
| `fork/analysis/INVENTORY.md`、`fork/analysis/inventory-files.tsv`、`fork/analysis/inventory-new-classes.tsv`、`fork/analysis/443-changelog.txt` | 复刻分析产物（完整版，已入库）：模块 A–J 细表、65 新类职责、文件级改动清单、改版更新日志；说明见 `fork/analysis/README.md` |
| Skill `.workbuddy/skills/peanuts-fork/` | Agent 工作流与 references（引用本文件与 ADR） |

## 6. 维护约定

1. 每完成/推进一个批次：更新 §3 进度表与覆盖率、在 `fork/adr/README.md` 加索引行、在 `upstream-map.tsv` 登记改动文件；新 ADR 的「批次与模块」用本文件术语。
2. 出现新术语/新批次（如 P2 的 amiibo 子项）先更新本文件 §2，再在新 ADR 里引用。
3. 本文件与上游无关（只在 `fork/`），不得写入本地绝对路径、个人邮箱等隐私数据（`scripts/check-publish.sh` 会扫）。
4. **上游同步**（详见 Skill `references/upstream-sync.md`）：`git fetch upstream --tags` → `main` `git merge --ff-only upstream/main` 并 `push origin main` → 从 `mod/p1-zh` 切 `sync/up-<tag>`（或直接）`git merge --no-ff main` 合并上游；解决冲突后跑 `scan_literals`、`run_gradle_compile.sh` 与相关测试，写同步 ADR，更新 `fork/baseline.txt` 与 `upstream-map.tsv`，再 `push origin mod/p1-zh`。禁止 rebase / force-push `main` 或 `mod/p1-zh`。
5. **分支策略**：大改动或需隔离回滚的批次用 topic 分支；连续小改动允许长期分支按块提交（ADR 持续更新、保留 `Fork-ADR:` trailer、每块跑验证）；合并后用 `git branch --merged mod/p1-zh` 清理旧分支，只留 `main`、`mod/c443`、`mod/p1-zh` 与在研分支。
6. **远端**：`origin` 为 fork，`upstream` 只读（`git remote -v` 显示 `upstream DISABLED (push)`）；fork 发布使用自己的 tag（如 `zh-v0.2.3-2.1`），不覆盖上游 tag；建议开启 `git config rerere.enabled true`。
7. **当前同步待办**：`main`（v0.2.3-2 / `075173975`）尚未合入 `mod/p1-zh`（基线仍为 v0.2.3-1 / `cd676cc`）；`mod/c2-ui-sweep` 清扫完成后，优先做一次上游同步合并并跑全量相关回归。
