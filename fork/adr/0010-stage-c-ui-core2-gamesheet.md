# ADR 0010: 阶段 C 批 3b——core 第 2 部分：`GameSheet` 剩余文案补完

## 状态
active（2026-12-26）

## 批次与模块
P1-C（批 3b，core 第 2 部分）/ 模块 A（界面文案）

## 上游基线
v0.2.3-1（cd676cc6d68df43675f784ad2942ad8f6ce42a57）

## 背景与动机
- ADR 0007（批 3）只完成了 `GameSheet` 的 130 条独立句/标签，文件内仍留有大量英文显示文案（状态卡、停止/队列/发现更新、重新构建、游戏文件三卡、更新/DLC 选择、套件与伴侣、位置/空间/时间、更多方式、主按钮说明、正在构建说明、重新导入、构建确认、文件选择提示等）。
- 本批在不改动任何逻辑的前提下，对照橙子版 `GameSheet.java`（jadx）逐段补齐剩余显示文案，使 `GameSheet` 现有功能的界面文案全部中文化；橙子版在该文件中新增的功能（分享地址/复制/网盘分享/待验证/新版区服校验等）仍留给对应功能模块批次，不在本批虚构。

## 改动
- `app/src/main/java/dev/peanuts/ui/GameSheet.java`（103 insertions / 115 deletions，新增 163 条中文字符串 token）：
  - 状态区：`rows()` 文件不在游戏文件夹的提示；`updateLive` 的 `第 N 步 / 共 M 步`；`stopAsk`（停止构建？…）；`queuedCard`（排在…/移出队列/正在构建中）；`stopCard`（双屏伴侣未能安装/上次构建已停止与「选择」）；`foundCard`（带上更新构建…/暂不）。
  - 重建与文件卡：`rebuild()` 长说明（直读、合集 .nup、选定更新/DLC、明文 NSP、沿用 .nup 各分支）与解释行；`files()` 分区标题、版本标记（推荐/支持，但首次构建较慢/未测试）、本体/更新/DLC 的值与说明（`已先导入`、`缺失`、`本体 v…`、缺失/移动提示、重新导入会排除/加入、正在读取、无更新\n本体游戏，…、游戏的 .nup 当前包含…、首次构建较慢…、仍然构建尝试…、找到:/加入：/未加入：、共 N 个 / M / 共 N 个 / 已排除全部 N 个、你添加的：…、移除…）。
  - 选择与设置：`stateWord`（，未测试/，推荐/，已支持）；`chooseUpdate`/`chooseDlc` 的标签与「取消」；`kitAndCompanion` 的套件与双屏伴侣说明；`whereAndHow` 的默认位置/目标位置/时间说明；`companionLine`（这个游戏目前还没有 / 版本…构建后安装 / 已安装，是最新版 / 新版本…可用）；`space()` 的正在检查空间…/大约需要…可用/粗略估计/构建仍会继续，但中途可能空间耗尽/空间说明；`quiet()` 的更多方式与「仍然构建」说明。
  - 说明与导入：`explainPrimary` 的直读/明文 NSP/先做 .nup 说明与「双屏伴侣」行；`explainLive` 的构建中说明；`start()` 的 `构建：…`；`importAgain`/`startImport` 的「确定/关闭」；`supportedShortText` 的（推荐）；`pickBuildFolder` 的默认：/构建目标位置/添加文件夹…/取消；`startBuild` 的「仍然构建？」确认全文；`doStartBuild` 的两个 toast；`picked` 的 DLC 文件提示与「确定」。
- **保留英文的技术串**（不翻译）：`stateNow()` 的状态 token（`building`/`queued `/`stopped `）、`start()` 的 `build:` key、全部 `start(key, icon, …)` 的 key/icon、`".nup"`/`DLC`/`NSP`/`XCI`、`Locale` 格式串（`%.1f MB`/`%.0f KB`）、`" left"` 替换操作（`BuildTime.leftWords` 仍为英文，属 BuildTime 批次）。
- **与橙子版的已知差异（故意保留现状）**：
  - 橙子版 `startBuild`/`stateWord` 新增 `LibraryScanner.mainSupported` 的区服程序校验分支、`quiet` 的 `byNameOnly()` 前缀、`companion explain`/`whereAndHow` 的新伴侣行结构属于功能改动（模块 B/C 相关），yukio版尚未移植；本批只翻现有逻辑的文案，不新增分支。
  - 橙子版在 `GameSheet` 里改用 `DeviceScreens.COMPANION`/`NextendoText.CANCEL`/`NextendoText.NOT_NOW`/`LocalText.CLOSE` 等常量；这些常量类本批未改，故 `GameSheet` 内先用同值字面量「双屏伴侣」「取消」「暂不」「关闭」，等常量类批次翻译后可按需切回常量（显示不变）。
- 测试适配（`tests/`）：`test_builds_page.py`（`quietWay("仍然构建"`）、`test_build_queue.py`（Home 工具条「全部构建」与 GameSheet「加入队列」「从队列中移除」）、`test_file_choice.py`、`test_first_import.py`、`test_reimport.py`、`test_compressed.py`、`test_nsp_direct_programs.py`、`test_pnk_importer.py`（GameSheet 的「需要构建/已构建/导入 .pnk 套件」及 Library 的「需要构建/就绪/需要构建，构建套件已更换」）。其中若干断言是批 3（ADR 0007）遗留的过期英文期望，在本批跑宽回归时暴露并一并改为当前中文文案，断言结构保持不变。
- `fork/plans/2026-12-26-replication/2026-12-26-PLAN.md`、`fork/adr/README.md`、`fork/upstream-map.tsv` 同步更新；测试文件按既有格式补登到 `upstream-map.tsv`。

## 冲突风险与同步预案
- 冲突风险：**high**。`GameSheet.java` 上游近 30 天 8 次提交，橙子版也重排过该文件大量拼接段。
- 同步预案：
  - 合并上游后先保留上游逻辑，再按橙子版逐段重放中文；重点锚点：`GameSheet.rows(`、`stopAsk(`、`queuedCard(`、`rebuild(`、`files(`、`chooseUpdate(`、`chooseDlc(`、`kitAndCompanion(`、`whereAndHow(`、`companionLine(`、`space(`、`quiet(`、`explainPrimary(`、`explainLive(`、`startBuild(`、`picked(`。
  - 上游若改 `GameSheet` 文案或新增字符串：先对照橙子版是否有对应译文；橙子版新增功能尚未移植的文案不要预填。
  - 后续 `BuildTime` 批次把 `leftWords` 改为中文（橙子版为「还剩…」/「不到一分钟」）时，同步把 `explainLive` 的 `left.replace(" left", "")` 改为 `left.replace("还剩", "")`。
  - 后续 `DeviceScreens`/`NextendoText`/`LocalText` 常量批次完成后，可将本文件内的同值字面量替换为常量（只做等价替换，保持显示不变）。
  - 上游测试新增对旧英文文案的断言时，按 yukio版的中文文案更新，保留结构校验。

## 验证
- `python fork/tools/scan_literals.py --working`：0 error / 0 warning。
- 工作区根 `run_gradle_compile.sh`（`compileDebugJavaWithJavac`，`-PnxApp=peanuts -PnxAppId=yukio -PnxApplicationId=dev.yukio.peanuts -PnxLabel="Peanuts Native" -PnxPackEngine=fake`）：**BUILD SUCCESSFUL in 59s，EXIT=0**（2026-12-26）。
- 回归测试：37 个相关 Python 模块（含 JVM 用例，JDK17 在 PATH），共 **383 tests**：380 通过、1 skip、2 失败。2 个失败均为 Windows 平台环境问题、与本批改动无关：
  - `tests.test_reimport.Logic.test_missing_dumps_are_named_with_where_it_looked`：Windows 下 Java 输出的路径分隔符转义差异；
  - `tests.test_compressed.Logic.test_no_ticket_in_a_players_words`：Windows 控制台编码把 `™` 输出成 `?`。
  - 直接引用 `GameSheet` 的 19 个测试模块（238 tests）同样只余这 2 个环境失败。
- 覆盖率（按橙子版 jadx 源码中的中文字符串是否已出现在本仓库源码估算）：`GameSheet` 136/262 → **246/262（93.9%）**，剩余 16 条均为橙子版新增功能/未移植分支的文案；整体由 1,269/9,496（13.4%）增至约 **1,379/9,496（14.5%）**，文件分布 23/13/349 → **24/12/349**。
- 未跑：上游全量测试（`discover`）、真机 UI 验证。

## 回滚
- `git revert` 本批提交（`GameSheet.java` + 8 个测试文件 + ADR/PLAN/upstream-map/Skill 更新）。

## 相关提交
- 本批提交（`launcher: Chinese UI strings: GameSheet remaining strings (core batch part 2)`）
