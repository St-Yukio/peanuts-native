# P5 更新计划：构建 / 卸载 / 纯净版 / 内置资产（模块 F、G、H、J）

> 本文是 P5 批次的**详细执行计划**，术语与总体进度以 [`2026-12-26-PLAN.md`](2026-12-26-PLAN.md) 为准，橙子版功能依据见 [`../../analysis/c450-changelog.txt`](../../analysis/c450-changelog.txt)、[`2026-12-26-INVENTORY.md`](2026-12-26-INVENTORY.md) 与 [`../../analysis/c450-delta.md`](../../analysis/c450-delta.md)。
> 当前状态：**进行中**：P5-1 已完成（`mod/p5-uninstall`，ADR 0033）；P5-2 已完成（`mod/p5-regional`，ADR 0034）；P5-2 后续内置封面包已完成（`mod/p5-covers`，ADR 0035）；P5-3 已完成（`mod/p5-build`，ADR 0037）；P5-4 进行中（只做 `NoMediaGuard`，`mod/p5-nomedia`，ADR 0039；`PureMode`/纯净版已移入暂缓）；P5-5 待做。P4 模块 B/I 已完成于 `mod/p4-b-i`（ADR 0032），其中 `CheatGuard`/`Pchtxt` 已移入暂缓。
> 说明：**只把涉及双屏伴侣/伴侣套件的分支拆出暂缓（可能不做）**，见 [`2026-12-26-DEFERRED-companion-kits.md`](2026-12-26-DEFERRED-companion-kits.md)；共享文件（`KitAsk`/`KitShelf`/`KitVersions`/`GameSheet`/`NoMediaGuard` 等）的非伴侣部分仍在活跃的 P5-1~P5-5 照常移植，不整文件跳过。

## 1. 范围与总目标

把橙子版 c443–c450 中的四组“构建与系统级”功能移植到yukio版：

| 模块 | 名称 | 新增类（行数） | 关联文件 | churn | 难度 | 主要风险 |
|---|---|---|---:|---:|---|---|
| **F** | 构建 / 游戏库合并 / 区域版 | `Originals`(546)、`RegionalResolver`(514)、`Aliases`(296)、`GameListMerge`(106)、`SyncMerge`(277)、`ThreeWay`(45)、`SyncKeys`(27)、`BuildPort`(121)、`ReadinessGate`(53)、`KeyWrap`(77) | 40 | 22,953 | 中高 | 核心构建/游戏识别路径，上游冲突高 |
| **G** | 内置资产 | `BuiltinAssets`(1009)、`NupCache`(141) | 8 | 5,322 | 低中 | keys/固件/Lossless.dll 不得入库；解包完整性与许可 |
| **H** | 纯净版 / 无媒体防护 | `PureMode`(11)、`NoMedia`(141)、`NoMediaGuard`(211) | 26 | 21,110 | 中 | 分散的业务 gate；与 E 的 `PadChannel`/`PadHaptics` 耦合 |
| **J** | 卸载（伴侣版本暂缓） | `GameUninstall`(1205)（`CompanionVersions`(787) 已拆到暂缓计划） | 6 | 11,483 | 中 | 误删源文件/存档的风险；伴侣相关暂缓，见 DEFERRED 文档 |

**总体验收**：
- 每个子批次按 ADR 规则提交（`Fork-ADR:` trailer），更新 `fork/plans/2026-12-26-replication/2026-12-26-PLAN.md`、`fork/upstream-map.tsv`、Skill `references/inventory.md`、`.workbuddy/memory/`。
- `python fork/tools/scan_literals.py --working` 0 error / 0 warning；`run_gradle_compile.sh` 通过；相关 Python/JVM 测试通过。
- 需要真实构建/卸载/资产解包的批次必须用 **native 包**（`-PnxPackEngine=native -PnxPackStage=.../packer-stage`）实机验证，不能只靠 `fake` 引擎。
- 不提交 `assets/builtin/`（`prod.keys`、`title.keys`、任天堂固件 zip、`Lossless.dll`），不提交从 APK 直接拷贝的反编译产物。

## 2. 子批次拆解

### P5-1 卸载安全 + 原始文件识别（J `GameUninstall` + F `Originals`）
**目标**：卸载时清楚区分“应用自己的构建产物 / 原始游戏文件 / 存档 / 共用文件 / 在线金手指来源”，避免误删用户源文件、其他游戏存档与合集共用文件。

- **新增类**：`ui/GameUninstall`（1205）、`build/Originals`（546）。
- **主要改动文件**：`GameSheet`（卸载入口/确认框，c443 起游戏页新增卸载入口）、`Library`、`Folders`、`BuildService`/`Prepare`（构建进行中的卸载保护）、`CheatsBridge`/`CheatSources`（清理在线来源）、`MainActivity`。
- **功能点（来自橙子版 c359–c450 日志）**：
  - 卸载确认框单独列出**原始游戏文件**（本体、升级包、DLC 源文件）的名字、大小、位置；独立勾选、**默认不勾**；不勾只删游戏记录与构建产物，源文件保留；完成后提示保留了哪些文件与占用空间。
  - 合集游戏只删非共用文件，保留与其他游戏共用的部分；文件夹形式游戏可真正卸载。
  - 勾选“同时清理游戏存档”时：只删该游戏自己的存档；公共存档文件夹不误删其他游戏存档；存档目录名存在前缀关系时不误删；恢复/换档遗留临时文件一并清理；完成提示写清清理的是“当前存档位置”。
  - 设置过“构建文件夹”时，Mod 与游戏写入的 SD 卡数据保留，只删构建产物并提示。
  - 两个游戏共用同一游戏包目录时识别并保留共用目录。
  - 卸载时默认清理“在线下载/一键载入”的金手指来源（弹窗可取消勾选），手动导入的保留；某个来源清理失败不影响其余来源。
  - 修复：构建服务后台进程残留导致永远提示“准备正在进行”；“不再询问”设置真正生效（默认保留/删除存档的不同处理）。
  - `Originals` 提供原件识别与可删判定（本体/升级档/DLC/`.nup`/转储目录），供卸载、清理空间、重新导入复用。
- **依赖**：与 `Book`/`Game`/`GameList`（原版现有）及 `Library` 扫描结果对接；不依赖 E/F 其它子批。
- **验收**：构造多游戏/合集/共用 pack/前缀存档名的测试数据（或单元测试 + 实机），逐一验证不误删；相关 Python/JVM 测试；`scan_literals` 0/0。

### P5-2 区域版解析与游戏列表合并（F `RegionalResolver` / `Aliases` / `GameListMerge` / `SyncKeys` / `SyncMerge` / `ThreeWay`）
**状态**：完成（2026-12-27，分支 `mod/p5-regional`，ADR 0034）。

**目标**：同一款游戏的多区服 Title ID 归并、跨区回落与列表合并，支撑金手指/Mod/网盘分享/构建套件按同游戏统一。

- **新增类**：`build/RegionalResolver`（514）、`build/Aliases`（296）、`build/GameListMerge`（106）、`build/SyncKeys`（27）、`build/SyncMerge`（277）、`build/ThreeWay`（45）。
- **主要改动文件**：`GameNames`、`Library`、`LibraryScanner`、`GameSheet`、`GameCatalogPage`、`AboutPage`、`GameList`/`Game`、`Kits`、`CheatSources`、`ShareLinks`（P4 中暂用 `GameNames.siblings` 的 `kinIndex` 可替换为 `RegionalResolver`）。
- **功能点**：
  - `familyIndex`/`matchByName`/`hasBuild`：按名称、构建 ID、别名表把区域版归到同一游戏家族。
  - c443 的 4 个亚洲版内置游戏表（空之轨迹 FC 亚版、空之轨迹 the 2nd 亚版、圣兽之王 亚版、P5R 亚版）与 `assets/profiles/` 差异 profile（`01001E9023920000`、`0100317013770000`、`01004B10157F2000`、`010054B01AD92000`、`01008D7016438000`、`0100CD4012DCA000`、`0100E8B028B54000`、`0100F3400332C000`、`0100FC60185AE000`）随本批入库/对齐。
  - c446 火影忍者 疾风传 终极风暴 羁绊：美版 `0100D2D0190A4000` 并入欧版卡片、亚版 `0100D010190A8000` 按“同构建已验证”按欧版处理；c450 移除美版 `covers/profiles/seed` 资产。
  - `GameListMerge` 记录合并/移除关系；`SyncKeys`/`SyncMerge`/`ThreeWay` 支撑同步（与模块 C 共用的数据层，本批先落纯 Java 部分，供后续 C 调用）。
- **依赖**：P5-1 的 `Originals` 可并行；与模块 C（同步）共用 `SyncMerge/ThreeWay/SyncKeys`，需保持接口通用。
- **风险**：区域判定规则橙子版仍迭代（c443→c450 多次修正），需完整带入 c450 版本逻辑与数据；与上游 `GameNames`/`GameList` 冲突高。
- **验收**：区域版识别/归并/回落测试；游戏列表合并/移除；`GameCatalogPage` 区域版本展示；`ShareLinks.kinIndex` 可切到新 Resolver；`scan_literals`。

### P5-3 构建管线 / 套件保护 / 第二遍进度（F 构建部分）
**状态**：完成（2026-12-27，分支 `mod/p5-build`，ADR 0037）。

**目标**：补齐橙子版对构建系统的局部修正与 c444–c450 新增构建体验。

- **新增/改动类**：`build/BuildPort`（121）、`launch/ReadinessGate`（53）；改动 `build/BuildHistory`、`BuildPipeline`、`BuildService`、`BuildTime`、`BuildSteps`、`BuildsPage`、`Prepare`、`PackService`、`Kits`/`KitsAhead`/`KitRun`/`KitAsk`/`KitFile`/`KitShelf`/`KitRows`/`KitRow`/`KitsPage`、`PnkFeedClient`、`BuildCheck`、`SetupSteps`、`SetupPage`、`GamePage`、`GameSheet`，以及 `ingame/KeyWrap`（游戏内菜单按键提示自动换行）。
  - **混合文件注意**：`KitAsk`/`KitShelf`/`KitVersions`/`KitRows`/`GameSheet` 同时含“双屏伴侣”分支（内置汉化版、保留/切换原版版、跨区说明、从文件安装等），这些伴侣分支按 [`2026-12-26-DEFERRED-companion-kits.md`](2026-12-26-DEFERRED-companion-kits.md) §1.4 **只跳过伴侣部分**；构建套件保护、构建进度、卸载、网盘等非伴侣改动照常移植。
- **功能点**：
  - **构建进度修复**（c443）：按本机同游戏历史构建时间/文件扫描实际速度估算剩余时间，避免“正在查找着色器”卡 99%；暂停/继续时从重新扫描的计数开始、进度不回退；步骤百分比有文件计数时按计数显示；“代码”步骤用时不再计入等待时间。
  - **构建套件保护**（c448）：应用自带配置不再显示“还不在本设备上”/多余“获取套件”；改过内置配置的游戏（巫师3 欧版、异度神剑2 日版）更新/切换原版套件前确认“保留汉化版/切换到官方版”，“全部更新”跳过；原版套件覆盖后游戏页提示可移除；《蝙蝠侠 阿卡姆疯人院》内置配置同步原版 1.0.2；新增 `assets/kits/own-versions.tsv`。
  - **第二遍构建“正在完成图形设置”**（c450）：着色器需本机生成的游戏构建分两遍，第二遍“正在查找着色器/正在为本机生成着色器/收尾中”如实显示并新增“正在完成图形设置”步骤，进度/剩余时间同步更新；构建记录新增该步骤用时并计入估算，兼容旧记录。
  - `ReadinessGate` 首帧门与就绪检查；`BuildPort` 构建管线端口/桩（为后续重构提供接口）。
- **依赖**：`assets/kits/own-versions.tsv` 来自 c450 包；构建必须用 native 包 + 真机验证；与 P4-1 已接入的 `CheatsBridge`/`GameSheet` 文案无冲突（注意 `正在完成图形设置` 原版已有同名字符串用于 ShaderCapture，需区分新步骤逻辑）。
- **验收**：native 包真机实测：普通游戏构建、两遍构建游戏（如《以撒的结合》类需要本机生成着色器）、套件保护确认流程；相关 JVM/Python 构建测试（`test_builds_page`、`test_kits`、`test_first_import` 等）。

### P5-4 无媒体防护（H `NoMedia` / `NoMediaGuard`）
**状态**：进行中（2026-12-27，分支 `mod/p5-nomedia`，ADR 0039）。`PureMode`/纯净版已移入暂缓，见 [`2026-12-26-DEFERRED-companion-kits.md`](2026-12-26-DEFERRED-companion-kits.md) §5。

**目标**：防止 Android 媒体扫描器把应用存档/工作目录/构建产物/截图等收进相册与媒体库。

- **新增/改动类**：`NoMediaGuard`（211，c450 版）；`NoMedia` 工具已在 P5-1 提前移植；`companion/Games` 按 c450 将 `Games`/`Entry`/`load`/`companionRoot` 改为 `public` 供读取游戏列表。
- **主要改动文件**：`NxApp`（每进程 `protectApp`）、`SaveGuard`/`SaveUi`（共享存档容器 `hideSaveContainer`）、`BuildService`（直接导入与 Prepare 后的目录 `hide`）。经核对 c450 没有在 `Library`/`MainActivity`/`GameActivity`/`Folders`/`SettingsPage` 等直接调用 `NoMediaGuard`。
- **功能点**：
  - `NoMediaGuard.hide` / `hideSaveContainer`：在目录放 `.nomedia` 并通知 `MediaScannerConnection` 重扫（`NoMedia.hide` 已有）；
  - `NoMediaGuard.protectApp`：后台线程保护应用外部 files/cache 目录；主进程额外 `sweepKnown`：构建文件夹下游戏目录、各游戏 home 的 `mods`/`save-backups`/`<ID>-work`/`peanuts`、`PeanutsPrefs.gameDirs` 下的 `save-backups`/`mods`/`direct`/`-work`、launcher prefs 的 `folder_save_*`（公共存档容器）与 `folder_pack_*`（`peanuts` 目录）、游戏列表各游戏的 save-backups/mods/-work；
  - **暂缓的伴侣分支**：不隐藏 `Games.Entry.companionRoot()` 的伴侣目录，`companion/Installer` 安装伴侣包时的 `hide` 不接；
  - `PureMode`、三种纯净版变体/签名、`PadChannel`/`PadHaptics` 的 `PureMode.on()` 分支、`peanuts_pad_rumble` 打包决策全部移入暂缓（DEFERRED §5）。
- **依赖**：无；`NoMedia` 工具 P5-1 已具备。
- **验收**：`NoMediaGuard` 实机检查媒体库不出现应用目录文件；纯净版构建关闭在线/同步/HD 震动入口；`scan_literals`、相关测试。

### P5-5 内置资产（G `BuiltinAssets` / `NupCache`）
**目标**：开箱即用的内置资源（可选，取决于资产策略）与 `.nup` 缓存。

- **新增类**：`app/BuiltinAssets`（1009）、`app/NupCache`（141）。
- **改动文件**：`NxApp`、`SetupPage`/`SetupSteps`、`GameSheet`/`GameActivity`（Lossless.dll/驱动/固件来源显示与“恢复内置”）、`GameSettings`/`DriverActivity`/`Lsfg`、`Library`。
- **功能点（c450 包内 `assets/builtin/` 8 个文件 47.1 MB）**：
  - `prod.keys`、`title.keys`、固件 zip（头像/字体/Mii 模型）、两套 Turnip Vulkan 驱动（Gen8 V39 / Mr.Purple T30）、`Lossless.dll`。
  - `BuiltinAssets` 解包到应用目录（`copyAssetIfMissing`、CRC 校验、`bundledDllCrc`）；首次启动/升级中断后自动补齐。
  - 首次引导已内置密钥/固件步骤自动跳过；手动放入的固件/Lossless.dll/驱动与内置版分开归属记录，不被旧版覆盖，可“恢复内置”。
  - `NupCache`：`.nup` 文件缓存索引，避免重复解包/校验。
  - c450 的 GPL/OFL 内置伴侣资产（`assets/companions/*.zip` + `catalog.json`，8.1 MB，含思源黑体 OFL）与伴侣版本管理已拆到暂缓计划 [`2026-12-26-DEFERRED-companion-kits.md`](2026-12-26-DEFERRED-companion-kits.md)，不在本 P5 活跃范围。
- **红线**：**不得把 keys / 任天堂固件 / `Lossless.dll` 提交进仓库**。先定策略：
  - 方案 A（推荐）：不内置，只保留“用户自行提供/导入”的现有流程，`BuiltinAssets` 仅保留对用户放置资产的归属/CRC 管理；
  - 方案 B：本地打包时由用户自备文件放入构建输入目录（不提交），并在文档中说明来源合法性；
  - 方案 C：只内置开源可再分发的资源（如开源 Turnip 驱动、OFL 字体），专有资源仍由用户提供。
- **验收**：解包/中断恢复/CRC 校验/“恢复内置”JVM+实机测试；确认仓库与发布包内容合规（`scripts/check-publish.sh`）。

> **原 P5-6（双屏伴侣版本管理 / c450 内置伴侣资产）已拆出并暂缓**：见 [`2026-12-26-DEFERRED-companion-kits.md`](2026-12-26-DEFERRED-companion-kits.md)。本计划不再包含伴侣套件任务。

## 3. 数据与资产清单（P5 相关）

| 资产/数据 | 大小/数量 | 归属 | 处理方式 |
|---|---|---|---|
| `assets/profiles/` 差异 profile（9 个游戏 × bin+seed） | 18 个 / 80 KB | F（P5-2） | 可入库（无 keys/DLL），或由 profile 生成脚本产出 |
| `assets/builtin/`（keys、固件、驱动、Lossless.dll） | 8 个 / 47.1 MB | G（P5-5） | **禁止入库**，按第 2 节 P5-5 策略处理 |
| `assets/kits/own-versions.tsv` | — | F（P5-3） | 来自 c450 包，可入库 |
| `assets/companions/*.dsmod.zip` + `catalog.json` | 8.1 MB / 2 个 | 已暂缓（原 J/P5-6） | 暂不引入；见 DEFERRED 文档（GPL/OFL 许可核对后再决定） |
| `assets/pad/peanuts_pad_rumble-v3.1.zip` | 10 KB | E/H 交界 | 纯净版变体决定是否打包；非 P5 必需 |
| `res/raw/peanuts_games.json` / `assets/covers/` | 橙子版目录/封面包 | F（P5-2） | 走 `scripts/games_catalog.py`/数据脚本，不手改产物 |

## 4. 建议排期与分支

| 顺序 | 子批 | 建议分支 | 估计规模 | 前置 |
|---|---|---|---|---|
| 1 | P5-1 卸载 + `Originals` | `mod/p5-uninstall` | 中 | 无 |
| 2 | P5-2 区域版 + 列表合并 | `mod/p5-regional` | 中高 | 可与 P5-1 并行，`Originals` 无强依赖 |
| 3 | P5-3 构建/套件/第二遍进度 | `mod/p5-build` | 中 | 需要 native 包实机；依赖 P4/现有 Kits |
| 4 | P5-4 `NoMediaGuard`（`PureMode` 已移入暂缓） | `mod/p5-nomedia` | 低中 | 无（`NoMedia` 工具 P5-1 已有） |
| 5 | P5-5 内置资产（按策略） | `mod/p5-builtin` | 低中 | 先定密钥/固件/驱动来源策略 |

每个子批单独开 ADR（编号从 0033 起），提交带 `Fork-ADR:` trailer，更新 `fork/plans/2026-12-26-replication/2026-12-26-PLAN.md` §3、`fork/upstream-map.tsv`、本文件状态列（或在本文件末尾追加「执行记录」）。

## 5. 验证命令（每个子批）

```bash
# 字面量安全扫描
python fork/tools/scan_literals.py --working
# 编译
bash ../run_gradle_compile.sh            # 或工作区根 run_gradle_compile.sh
# 相关测试（按子批挑选；示例）
python -m unittest tests.test_library_settings_busy tests.test_game_page tests.test_save_folder ...
# native APK（构建/卸载/资产实机）
gradle -p app assembleDebug -PnxApp=peanuts -PnxAppId=yukio \
  -PnxApplicationId=dev.yukio.peanuts -PnxLabel="Peanuts Native" \
  -PnxPackEngine=native -PnxPackStage=<workspace>/packer-stage
adb install -r app/build/outputs/apk/debug/nxnative-debug.apk
```

## 6. 待确认的决策

1. **内置资产策略**：P5-5 选方案 A（不内置，只管理用户自备）/ B（本地打包用用户自备文件）/ C（只内置开源资源）。
2. **纯净版是否要做**：已移入暂缓（P5-4 只做 `NoMediaGuard`）；`PureMode` 开关、纯净版变体与 `PadChannel`/`PadHaptics` 耦合见 DEFERRED 文档 §5。
3. **区域版数据范围**：是否只做 c450 提及的亚洲版/火影合并等，还是完整导入橙子版 `peanuts_games.json` 与 `assets/profiles/` 差异。
> 原「伴侣内置资产是否随包分发」决策已随伴侣套件功能移入 [`2026-12-26-DEFERRED-companion-kits.md`](2026-12-26-DEFERRED-companion-kits.md)。

## 7. 进度记录（执行时追加）

- 2026-12-26：P5 计划创建；尚未开始任何子批。
- 2026-12-26：双屏伴侣 / 伴侣套件相关（原 P5-6）拆出到 [`2026-12-26-DEFERRED-companion-kits.md`](2026-12-26-DEFERRED-companion-kits.md)，暂缓（可能不做）；本计划活跃子批调整为 P5-1~P5-5。
- 2026-12-26：**P5-1 卸载 + Originals 实现完成**（分支 `mod/p5-uninstall`，ADR 0033）：新增 `GameUninstall`/`Originals`/`NoMedia` 工具、`GamePagePort` 辅助、`PeanutsPrefs` 开关、`CheatSources` 在线来源清理；接入游戏页「卸载游戏」、构建后删原件提示、设置页开关；编译/扫描/测试通过；实机确认「卸载游戏」按钮、确认框（原件清单/默认不勾/取消无删除）和设置页四个开关；已修 `GamePage.storage()` 只挂载最后一个按钮的问题。未移植 `SyncHub`/`Aliases` 联动部分（见 ADR 0033 适配说明）。
- 2026-12-27：**P5-2 区域版解析与游戏列表合并实现完成**（分支 `mod/p5-regional`，ADR 0034）：新增 `RegionalResolver`/`Aliases`/`GameListMerge`/`SyncKeys`/`SyncMerge`/`ThreeWay`；`Profile`/`Upstream`/`GameNames`/`LibraryScanner`/`GameSheet`/`ShareLinks`/`GameCatalog`/`GameCatalogPage`/`AboutPage`/`GamePagePort`/`NxApp`/`DumpLayout`/`Kits`/`Prepare`/`PackCheck`/`RuntimeShaders`/`RuntimeShaderMap`/`PackService`/`Ondevice`/`BuildService` 接入区域版归并、别名回落与着色器/套件回落；数据对齐 c450（目录 205 条、release/nxGames 206、火影美版删除并连源目录移除、巫师3 4.05 / 异度2 2.1.0 构建行、2 个缺失游戏由 c450 profile 反推最小 `game.tsv` 且 10 个 profile 字节一致）；`tests/test_p5_regional.py` 通过；native APK 实机确认关于页合并卡（十三机兵 1.10（美版）, 1.00（亚版））与详情页「区域版本」。内置封面包/`GamePictures` 别名回落按确认暂不做。
- 2026-12-27：P5-2 补充修复：`GameSearch` 移植 c450 中文名搜索（`Why.ZH`、`Game.zh/zhCompact`、`fold` 保留 CJK/中英边界分词、`zh()` 和/与分隔、`hasHan` 中文分支），`GameCatalog.all` 传 `GameNames.catalog` 中文名，`AboutPage` 命中提示「由中文名找到」；修复搜索「三」不出现三国志14；`tests/test_game_search` 通过，native 包重打安装成功。
- 2026-12-27：**P5-2 后续：内置封面包 + 别名封面回落 + 游戏介绍完成**（分支 `mod/p5-covers`，ADR 0035）：导入 c450 `assets/covers/`（200 webp + `info.json`，约 4.5 MB）；`GamePictures.builtin`（`{titleId, Aliases.source(titleId)}`）；`LibraryScanner.icon` 无图标时回落内置封面（titleId/baseOf/alias 候选取 PNG）；`GameCatalogPage` 未安装/无图标封面与 `writeUp`「游戏介绍/玩法特色」；`GamePage` 回落；`AboutPage` 缩略图采样/缓存/重试与别名回落；`tests/test_p5_covers.py` 4 项通过；native 包构建成功，后续真机验证由用户手动执行（路径在交付说明）。5 款 c450 无封面条目保持首字母。
- 2026-12-27：**P5-3 构建套件保护 / 第二遍进度 / 构建进度修复完成**（分支 `mod/p5-build`，ADR 0037）：套件保护（`assets/kits/own-versions.tsv` 206 行、`Kits.ownVersions/readOwnVersions/parseOwnVersions/ownChange`、`KitAsk.keepOwn`、`KitVersions` 切换确认、`KitsPage.updateAll` 跳过并提示、`GamePage` 原版覆盖提示、蝙蝠侠 `game.tsv` `baseline 3` + 套件说明 `1.0.2`）；第二遍「正在完成图形设置」（`BuildHistory.CAPTURE=4` 与旧记录迁移、`BuildPipeline.captureStage/rewind`、`BuildService` 捕获步骤、`BuildSteps` 名称/显示条件）；构建进度修复（`BuildTime` 同游戏优先与 `CAPTURE` 估算、`BuildPercent` 计数速度/计数归零不回退/按计数百分比/扣除等待时间）；模块 F 新类 `ReadinessGate`（`GameActivity`/`StartCover.holdMotion`）、`KeyWrap`（纯布局类，Rail 按键条基线无此改造未接线）、`BuildPort`；`tests/test_p5_build.py` 11 项与 JVM 构建用例通过，编译/扫描 0/0。既有 P5-2/P1 遗留失败见 ADR 0037「验证」。
- 2026-12-27：**P5-4 无媒体防护（仅 `NoMediaGuard`）实现完成**（分支 `mod/p5-nomedia`，ADR 0039）：新增 `NoMediaGuard`（`hide`/`hideSaveContainer`/`protectApp` 主进程扫描构建目录/游戏 home/launcher 存档容器/游戏目录/直接读取目录）；`companion/Games` 公开；接入 `NxApp`（每进程 `protectApp`）、`SaveGuard`/`SaveUi`（共享存档容器 3 处）、`BuildService`（直接导入与 Prepare 后 4 处 `hide`）；跳过 `companionRoot()` 与 `companion/Installer` 伴侣分支；`PureMode`/纯净版（DEFERRED §5）与 `CheatGuard`/`Pchtxt`（DEFERRED §6）移入暂缓；`tests/test_nomedia_guard.py` 与 `test_uninstall` 通过，扫描 0/0、编译成功；真机待用户手动验证。
