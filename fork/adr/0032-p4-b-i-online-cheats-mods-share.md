# ADR 0032: P4 模块 B/I——金手指名修复、在线金手指/Mod 与网盘卡片（进行中）

## 状态
active（2026-12-26，进行中）

## 批次与模块
P4-1 金手指名修复 / 模块 B（金手指 / Mod 汉化与在线获取）；后续 P4-2 在线金手指、P4-3 在线 Mod、P4-4 网盘卡片（模块 B、I）

## 上游基线
v0.2.3-1（cd676cc6d68df43675f784ad2942ad8f6ce42a57）

## 背景与动机
- 橙子版 c450 对金手指名显示做了整套处理（`mods/CheatNames`：乱码修复、任天堂私用区按键/摇杆图标转文字、`zh-names.tsv`/`zh-words.tsv` 词表翻译与整理），并把金手指/Mod 改为在线获取（`CheatFetch`/`ModFetch`/`Pchtxt`/`CheatGuard`）、游戏页增加网盘分享卡片（`ShareLinks`/`ShareRemote`/`ShareTable` + `assets/quark.json`）。
- yukio版 已随 ADR 0002 入库 `assets/cheats/zh-*.tsv`（与 c450 包内文件逐字节一致），但原版 0.2.3 没有 `CheatNames` 类，金手指名在 `CheatsPage`/`ModsTab`/游戏内面板仍显示原始英文/乱码/方块；模块 B/I 的其余类与数据表也尚未移植。
- 2026-12-26 用户确认：从 `mod/p1-zh` 切 `mod/p4-b-i`，按 金手指名修复 → 在线金手指/Mod → 网盘卡片 顺序移植；网盘更新源保持 c450 原样（GitHub/jsDelivr 拉取 `links.json`，读不到用内置 `quark.json`）。

## 改动
### P4-1 金手指名修复（2026-12-26）
- 新增 `app/src/main/java/dev/peanuts/mods/CheatNames.java`：按 c450 行为实现（以 jadx 1.5.7 单类反编译为准，补全自动反编译失败的方法）：
  - `zh(Context, name)`：带 16k LRU 缓存；`clean`（去不可见字符、`#`/`★`/箭头符号整理、编号统一为 `N. `、折叠空白）→ `fixMojibake`（windows-1252/ISO-8859-1 + UTF-8 往返，最多 3 层）→ 整名表 `zh-names.tsv` 精确/trim 匹配 → 词级引擎 `engine`（角色前缀 `C1-:`、尾缀 `on/off`、`does not ...` 句式、`Handheld/Docked RRS/分辨率`、`FPS`、`Contrast/Saturation` 百分比、`foldAccents` 重音折叠、`zh-words.tsv` 最长优先匹配、`KEEP` 白名单保留 FPS/RRS/ZL 等 token、中英文间补空格与括号整理）
  - 图标映射 `icons`/`icon`：`U+E0A0–E0A9`、`U+E0E0–E0E9` → A/B/X/Y/L/R/ZL/ZR/SL/SR；摇杆与十字键、方向箭头、`＋`/`－`、`L3`/`R3` 全部转中文/字母
  - 表读取 `dict`/`wordList` 保持与 c450 相同的日志（英文）与失败回退（`EMPTY`/`NO_WORDS`）
- 接入显示点（仅显示层，逻辑键/文件键不动）：
  - `mods/CheatsPage.java`：主列表名称、开关 contentDescription、详情标题、底部屏说明页标题、始终开启列表
  - `mods/ModsTab.java`：分组标题、行名称、开关 contentDescription、搜索同时匹配原名与中文名、数值框 contentDescription、输入/详情对话框标题
  - `app/SidePanel.java`：游戏内面板金手指开关行名称
- 新增测试 `tests/test_cheat_names.py`：临时 Android stub 编译并运行 JVM 验证（clean/fixMojibake/icons/engine/词表/整名表），以及三处接入与数据表存在性断言。
- 数据表核对：`zh-names.tsv`、`zh-words.tsv`、`zh-mods.tsv`、`zh-game-ids.tsv`、`zh-game-names.tsv` 与 c450 包内文件逐字节一致，无需改动。

### P4-2 在线金手指（2026-12-26）
- 新增 `mods/CheatFetch.java`（按 c450 行为移植；用 jadx 1.5.7 单类反编译后用清晰的循环重写了反编译损坏的 `fetchOnlineFor`/`fetchOnlineByBid`/`extractOriginalWords` 片段）：随包索引 `cheat-index.tsv` + `cheat-revs.tsv` + `db-rev.txt`（来自 c450 包，逐字节一致），按版本/别名/同游戏跨区候选标题 ID 依次查 sthetix 库与内置索引，走 4 个 jsDelivr 镜像，支持 90 秒总超时、跨区校验 `CheatReport`/`CodeModule` 指令比对、失败分类与中文提示；成功后经 `CheatSources.addFetched` 存为来源并提示「已获取 N 个金手指」。
- `CheatSources` 增加 `addFetched(...)`（同 `add`，在线来源标记）；`CheatsPage` 空态加入「在线获取金手指」行（`CheatFetch.download(a, g)`），`CheatImportUi.add` 对话框顶部加入同入口；`CheatsPage.fromWords` 识别在线来源显示「来自在线金手指 / 来自sthetix 金手指库」。
- 资产：`assets/cheats/{cheat-index.tsv,cheat-revs.tsv,db-rev.txt}`（约 511 KB + 0.4 KB）。

### P4-3 在线 Mod（2026-12-26）
- 新增 `mods/ModFetch.java`（按 c450 行为移植；重写清晰的下载 `fetch` 与 `list`）：从 `assets/cheats/mod-index.tsv`（+ `mod-revs.tsv`）按标题 ID 列出公开 Mod（名字/仓库/大小/路径），4 个 jsDelivr 镜像按固定 commit 或默认分支下载，清单大小/zip 头校验、进度回调、失败中文原因；`Pchtxt` 为 c450 中未被引用的独立类，本次未移植。
- `ModImportUi.pick` 新增 `onOnline` 分支与「在线获取 Mod」行；`ModsSection` 新增 `installOnline`/`installOnlineEntry`：`ModFetch.choose` 选择条目 → 后台下载到缓存 → `ModImportUi.importZipFile(..., true, ...)` 走现有导入/构建流程，失败弹窗提示网络/本机导入。
- 资产：`assets/cheats/{mod-index.tsv,mod-revs.tsv}`（约 39 KB）。

### P4-4 网盘卡片（2026-12-26）
- 新增 `ui/ShareRemote.java`、`ui/ShareTable.java`、`ui/ShareLinks.java`（c450 版本：含 c446 跨区回退 `standIns` 与 c449 同一游戏统一中文版链接后的表结构）：`links.json` 来自 `notEatOranges/peanuts-native@share-links`（raw + 4 个 jsDelivr 镜像），本地缓存 `files/share-links.json` + `share_links_etag`，按 Quark/115 URL 正则与 80% 条目数门槛校验，拉取失败/无网回退内置 `assets/quark.json`（c450 快照）；`kinIndex` 用本仓库 `GameNames.siblings` 与 `zh-game-ids.tsv` 生成同游戏区域替代，保持跨区回退显示。
- `GameSheet` 末尾新增「网盘分享」区：每个可用网盘一张卡片（夸克/115、链接、「待验证」标记与提示、复制/打开按钮）；`GameCatalogPage` 新增「网盘分享」区列出来源链接与待验证说明；`NxApp.onCreate` 与 `MainActivity.onResume` 调用 `ShareLinks.refresh`。
- 资产：`assets/quark.json`（27.9 KB，c450 快照）。

## 冲突风险与同步预案
- 冲突风险：**medium**。`CheatNames.java` 为新增文件（低）；`CheatsPage`（上游 2 次/30d）、`ModsTab`（12 次/30d）、`SidePanel`（11 次/30d）为高风险文件，本次只改名称显示处。
- 同步预案：
  - 上游合并后检查三个文件里金手指名展示处（`cheat.name`/`ch.name`/`c.name`）是否仍包在 `CheatNames.zh(...)` 中；`CheatFile.java` 里以 `c.name` 作 map key/文件名安全截断的地方（第 246–250 行）绝不能替换。
  - 橙子版更新数据表时直接同步 `assets/cheats/zh-*.tsv` 并重跑 `tests.test_cheat_names`；`CheatNames` 类若上游同步后 c450 有变化，用 jadx 1.5.7 `--single-class` 重新反编译对照。
  - 在线金手指/Mod 与网盘卡片的上游变动集中在 `CheatFetch`/`ModFetch`/`ShareLinks`/`ShareTable`/`ShareRemote`；上游合并后重跑 `tests.test_p4_online` 并用 jadx 1.5.7 单类对照新版本。`CheatFetch`/`ModFetch` 的网络镜像列表与 `ShareRemote` 的 `links.json` 地址保持与本仓库文档一致。

## 验证
- `python fork/tools/scan_literals.py --working`：0 error / 0 warning。
- `run_gradle_compile.sh`：BUILD SUCCESSFUL in 52s，EXIT=0。
- `python -m unittest tests.test_cheat_names`：2 tests OK。
- JVM 行为核对（真实数据表）：`# money/miles x100→# 金钱/里程 x100`、`Infinite Health bar ON→无限生命槽（开启）`、`î‚¦→ZL`、`Handheld RRS 75% (720p)→掌机分辨率缩放 75%（720p）`、`60 FPS default→60 帧（默认）`、`Contrast 20%→对比度 20%`。
- 既有相关测试：`test_cheat_loader`、`test_cheat_status` 通过；`test_mod_cheats` 中 2 个旧英文断言失败为既有遗留（ModsPanel 标签已汉化），与本次无关。
- P4-2/3/4：`python -m unittest tests.test_p4_online` 6 tests OK；`tests.test_cheat_names` 2 tests OK；`run_gradle_compile.sh` BUILD SUCCESSFUL；`scan_literals --working` 0 error / 0 warning。
- 实机：native APK（`-PnxPackEngine=native -PnxPackStage=.../packer-stage`）`BUILD SUCCESSFUL in 1m 6s`，136 MB；无线调试 `adb install -r` Success，`MainActivity` 启动正常（pid 4285，lastUpdateTime 23:09:18）。
- 暂未移植：`CheatGuard`（c450 中 `launching`/`firstFrame`/`tick` 无调用点，仅 `succeeded`/`failedLast`/`clear` 被引用，守护提示未完整接线）；`Pchtxt`（c450 中无引用，仓库已有 `ModImporter`/`ModBuild` 识别 + `packer/ips.py` 转换）。

## 回滚
- `git revert` 本批提交（新增 `CheatNames.java`、三个显示点、测试、ADR/PLAN/map）。

## 相关提交
- P4-1：`da222efd0 mods: port c450 cheat name repair (CheatNames) and wire display points`
- P4-2/3/4：`1dc9a4ee4 mods/ui: port online cheat fetch, online mod fetch and cloud share cards`

## 后续调整
- 2026-12-27：`CheatGuard` 与 `Pchtxt` 正式移入暂缓计划，见 [`2026-12-26-DEFERRED-companion-kits.md`](../plans/2026-12-26-replication/2026-12-26-DEFERRED-companion-kits.md) §6（原因同本 ADR「暂未移植」：c450 中未完整接线/无引用，仓库已有 `ModImporter`/`ModBuild`/`packer/ips.py` 路径）；模块 B 的已完成项保持 `CheatNames`/`CheatFetch`/`ModFetch`。
