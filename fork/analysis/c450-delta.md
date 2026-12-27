# c443 → c450 增量对照（橙子版 0.2.3c443 → 0.2.3c450）

对照包：`443.apk` 与 `peanuts-native-zh-0.2.3c450-共存版.apk`（versionCode 450，共存版 `dev.nxnative.android.peanuts.co`）。
两份包均用**同一份 jadx CLI（1.5.1，`jadx.cli.JadxCLI`）** 反编译后按文件/字面量比较，避免工具版本噪声。本文件只列 c444–c450 的增量；c443 及以前见 [`../plans/2026-12-26-replication/2026-12-26-INVENTORY.md`](../plans/2026-12-26-replication/2026-12-26-INVENTORY.md) / `443-changelog.txt`，用户向说明见 `c450-changelog.txt`。

## 1. 类与文件

| 项 | 数量/内容 |
|---|---|
| 新增顶层类（功能） | `dev/peanuts/companion/Bundled.java`（内置伴侣读取）、`dev/peanuts/companion/BundledCatalog.java`（`assets/companions/catalog.json` 校验与解析）、`dev/peanuts/ui/ZhStatus.java`（`assets/zh-status.tsv` 读取与校验） |
| 新增合成类 | `BuildService$$ExternalSyntheticLambda18/20`、`KitFile$Import$$ExternalSyntheticLambda44`、`KitRows$$ExternalSyntheticLambda1`（lambda 编号变化） |
| 删除合成类 | `BuildService$$ExternalSyntheticLambda17/19` |
| 改动文件（共 62） | `GameNames`、`BuildCheck`、`BuildConfig`、`ExitWatch`、`GameActivity`、`MainActivity`、`NxApp`、`PadRumbleStatus`、`Prefs`、`SelftestActivity`、`StickKeyDriver`、`Ui`、`BuildHistory`、`BuildPipeline`、`BuildService`、`BuildTime`、`Companions`、`KitRun`、`Kits`、`KitsAhead`、`PnkFeedClient`、`RegionalResolver`、`companion/{Catalog,Companion,CompanionFile,CompanionImport,Installer}`、`controllers/PadSetup`、`ctl/{CompanionCmd,Status}`、`mods/{CheatFile,CheatStatus}`、`settings/CompanionSection`、`setup/SetupSteps`、`ui/{AboutPage,BottomScreen,BuildSteps,BuildsPage,CompanionPort,CompanionVersions,DeviceScreens,GameCatalogPage,GamePage,GameSheet,GitHubText,Haptics,KitAsk,KitFile,KitRow,KitRows,KitShelf,KitVersions,KitsPage,ModKitGet,PUi,Popups,SetupPage,ShareLinks,ShareTable,ThemeParts}`、`mncf/toml/Toml` |

## 2. 新增界面文案（中文串）

- 共 **77 条** 新增中文串，分布在 **19 个文件**；同文件口径下 **0 条** 已在当前仓库源码中（`c450-delta-cjk.tsv` 为全量清单）。
- 主要集中：`KitAsk`（14，套件保护/内置汉化伴侣确认/改过配置确认）、`BundledCatalog`（11，新类校验报错）、`KitsPage`（8，「X 个游戏没有自动更新」等）、`AboutPage`（7，「无中文/汉化」状态筛选）、`GameSheet`（7，双屏伴侣来源/版本行）、`KitShelf`（4）、`GamePage`（3，「官方套件已覆盖汉化版的修改」）、`KitVersions`（3，跨区服伴侣说明）、`ZhStatus`（3，新类）、`BuildService`（2）、`Kits`（2）、`CompanionImport`（2）、`CompanionVersions`（2）、`GameCatalogPage`（2）、`KitRows`（2，「从文件安装」）、`MainActivity`（1，源码版本）、`Prefs`（1，`汉化c450`）、`BuildSteps`（1，「正在完成图形设置」）。
- 版本号常量变化：`Prefs` 的橙子版版本标签为 `汉化c450`；`MainActivity` 源码版本文案为本版 commit `4855989829ac`。

## 3. 资产变化（APK assets）

| 变化 | 路径 |
|---|---|
| 新增 | `assets/companions/0100B8A026F14000-FinalFantasyResonance-1.0.12-zh.3.dsmod.zip`（约 8.1 MB，内置《最终幻想 共鸣》亚洲版汉化伴侣） |
| 新增 | `assets/companions/catalog.json`（内置伴侣目录，596 字节） |
| 新增 | `assets/kits/own-versions.tsv`（内置套件/自带配置版本记录，供套件保护判断） |
| 新增 | `assets/zh-status.tsv`（游戏目录中文状态表） |
| 移除 | `assets/covers/0100D2D0190A4000.webp`、`assets/profiles/0100D2D0190A4000.profile.bin`、`assets/profiles/0100D2D0190A4000.seed`（美版《火影忍者 疾风传 终极风暴 羁绊》并入欧版卡片） |

## 4. 与仓库的差距

- 上述新类（`Bundled`/`BundledCatalog`/`ZhStatus`）与资产在仓库中均不存在，属橙子版**新增功能**（模块 G / 双屏伴侣 / F / I），不是 P1-C 汉化回退。
- 现有功能界面文案（P1-C）不受影响；既有 9,496 条覆盖率口径仍以 c443 为准，c450 新增的 77 条待实现对应功能时同步中文化并计入新分母。
- 逐项同步计划见 `../plans/2026-12-26-replication/2026-12-26-PLAN.md` §2.4。
