# ADR 0032: P4 模块 B/I——金手指名修复、在线金手指/Mod 与网盘卡片（进行中）

## 状态
active（2026-12-26，进行中）

## 批次与模块
P4-1 金手指名修复 / 模块 B（金手指 / Mod 汉化与在线获取）；后续 P4-2 在线金手指、P4-3 在线 Mod、P4-4 网盘卡片（模块 B、I）

## 上游基线
v0.2.3-1（cd676cc6d68df43675f784ad2942ad8f6ce42a57）

## 背景与动机
- 改版 c450 对金手指名显示做了整套处理（`mods/CheatNames`：乱码修复、任天堂私用区按键/摇杆图标转文字、`zh-names.tsv`/`zh-words.tsv` 词表翻译与整理），并把金手指/Mod 改为在线获取（`CheatFetch`/`ModFetch`/`Pchtxt`/`CheatGuard`）、游戏页增加网盘分享卡片（`ShareLinks`/`ShareRemote`/`ShareTable` + `assets/quark.json`）。
- 本 fork 已随 ADR 0002 入库 `assets/cheats/zh-*.tsv`（与 c450 包内文件逐字节一致），但官方 0.2.3 没有 `CheatNames` 类，金手指名在 `CheatsPage`/`ModsTab`/游戏内面板仍显示原始英文/乱码/方块；模块 B/I 的其余类与数据表也尚未移植。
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

## 冲突风险与同步预案
- 冲突风险：**medium**。`CheatNames.java` 为新增文件（低）；`CheatsPage`（上游 2 次/30d）、`ModsTab`（12 次/30d）、`SidePanel`（11 次/30d）为高风险文件，本次只改名称显示处。
- 同步预案：
  - 上游合并后检查三个文件里金手指名展示处（`cheat.name`/`ch.name`/`c.name`）是否仍包在 `CheatNames.zh(...)` 中；`CheatFile.java` 里以 `c.name` 作 map key/文件名安全截断的地方（第 246–250 行）绝不能替换。
  - 改版更新数据表时直接同步 `assets/cheats/zh-*.tsv` 并重跑 `tests.test_cheat_names`；`CheatNames` 类若上游同步后 c450 有变化，用 jadx 1.5.7 `--single-class` 重新反编译对照。
  - 后续 P4-2/3/4 会在同一 ADR 追加在线金手指、在线 Mod、网盘卡片的改动与验证。

## 验证
- `python fork/tools/scan_literals.py --working`：0 error / 0 warning。
- `run_gradle_compile.sh`：BUILD SUCCESSFUL in 52s，EXIT=0。
- `python -m unittest tests.test_cheat_names`：2 tests OK。
- JVM 行为核对（真实数据表）：`# money/miles x100→# 金钱/里程 x100`、`Infinite Health bar ON→无限生命槽（开启）`、`î‚¦→ZL`、`Handheld RRS 75% (720p)→掌机分辨率缩放 75%（720p）`、`60 FPS default→60 帧（默认）`、`Contrast 20%→对比度 20%`。
- 既有相关测试：`test_cheat_loader`、`test_cheat_status` 通过；`test_mod_cheats` 中 2 个旧英文断言失败为既有遗留（ModsPanel 标签已汉化），与本次无关。

## 回滚
- `git revert` 本批提交（新增 `CheatNames.java`、三个显示点、测试、ADR/PLAN/map）。

## 相关提交
- P4-1：`mods: port c450 cheat name repair (CheatNames) and wire display points`
