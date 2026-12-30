# ADR 0044: c487 第 2 批同步（中文状态五分类、分享表内置+中文优先、详情页重选/移除、失败重试跳转、yukio版来源标识）

## 状态
active（2026-12-30）

## 批次与模块
c487 增量同步第 2 批（UI/状态/规则）：中文状态五分类（About/Games 筛选与标签、详情页说明）、网盘分享表只读内置 + 中文优先规则、游戏详情页「重新选择文件」「从游戏列表移除」、构建失败重试回到游戏页、来源标识（yukio版）；OpenGL 提示（F）与 c451 顶栏修复（G）按用户决定不做。

## 上游基线
v0.2.3-1（cd676cc6d…）；上游 `dev` 已合入 `sync/up-dev`（至 `3086b5186`）；本分支 `mod/c487-data`（含 ADR 0043 第 1 批）

## 背景与动机
- c487（对照橙子版）除第 1 批数据/资源外，还把 c449–c452、c487 的一批界面状态与规则带进来：官方中文五分类与目录筛选/卡片/详情说明、分享表随包内置且优先挂可玩中文版、详情页可重选主文件或从列表移除、构建失败重试回到游戏准备页、应用内标注修改版来源。
- 用户决定：A（中文状态）/C（详情页重选与移除）/D（重试跳转）保持一致；B 分享表完全对齐 c487（内置只读）；E 来源标识不照搬「花生汉化工程」，写「yukio版」；F（OpenGL 提示）、G（c451 顶栏修复）不做。

## 改动
- **A 中文状态五分类**
  - 新增 `app/src/main/assets/zh-status.tsv`（c487 原表，71 条：`fan 5 / none 19 / other 20 / swap 12 / zh 15`；格式 `<TitleID>\t<状态>\t一句话[\t中文区服ID;…]`）与 `ui/ZhStatus.java`（`of/note/releases/noChinese`，`sameProgram` 用 `RegionalResolver.verifiedSource`；解析校验句末「。」、长度≥6、第 4 列仅 swap/other、重复报错）。
  - `build/RegionalResolver.java`：新增 `switch2Edition(String[])`、`chineseReleases(Map/Context)`（读取 `cheats/zh-game-ids.tsv` 有中文名且非 Switch 2 Edition 的区域 ID）。
  - `ui/AboutPage.java`：游戏列表筛选由 3 个扩为 9 个（`全部 / 本版新增 <ver> / 含双屏伴侣 / 有网盘 / 自带中文 / 换区中文 / 别区有中文 / 民间汉化 / 无中文`，按合并卡片 `Shown.all` 计算 `zhState`：swap 优先，否则 zh/fan/other/none 取优；计数为 0 的筛选隐藏）；卡片加入 `有网盘`、`待验证`、中文徽章与读屏说明；读卡第二屏加入「网盘资源 待验证」与「中文：…」/「中文：自带」说明（含 releases 列表）。
  - `ui/GameCatalogPage.java`：新增 `zhNote(column)`（在标题区之后、区域版本之前）：tinted 说明卡（自带/换区/别区/民间汉化/无中文 + note），swap/other 时列出「有官方中文的区服（本应用已支持/还没有适配）」的 Title ID、名称与说明。
- **B 分享表内置 + 中文优先**
  - `ui/ShareLinks.java`：去掉联网刷新（`share-links.json` 缓存、ETag、`HttpsURLConnection`、后台线程、监听回调），只读内置 `quark.json`（raw 或 assets）；`refresh` 仅构建缓存；`shown` 改为 `standIns(kinIndex, RegionalResolver.chineseReleases, ZhStatus.noChinese)`；新增 `chineseStandIn`。
  - `ui/ShareRemote.java`：`urls()` 返回 `Collections.emptyList()`，移除远端地址常量；保留 `wellFormed/acceptable/parse/same` 供测试。
  - `ui/ShareTable.java`：新增 `instead` 集合与 `standIns(kin, chineseReleases, noChinese)`：某区服自己的分享没有中文、同款游戏有可玩中文版分享时，改挂中文版那一行并记入 `instead`；`shown()` 改为 `stood` 优先于 `rows`；`pending` 在 `instead` 下取 `stoodPending`；新增 `chineseStandIn/chineseStandIns`。
  - `app/src/jvmtest/java/dev/peanuts/ui/ShareTableJvmTest.java`：纯逻辑测试（中文覆盖、无中文版时保留原行、无自有行时的区域回退、单参数重载）。
  - `tests/test_p4_online.py`：分享来源断言改为内置只读（无远端 URL/无 share-links.json/无 HttpsURLConnection，含 `ZhStatus.noChinese`）。
- **C 详情页重新选择文件 / 从游戏列表移除**
  - `ui/GameSheet.java`：`rows()` 三条路径（`title==null`、`unknown()`、正常）均调用 `removeCard()`；新增 `listedGameDir/removeCard/confirmRemoveFromList`（确认后 `GamePagePort.removeListed` + `Library.forgetScanned` + `Library.rescan` + Toast「已从游戏列表移除（文件未删除）」+ 回首页）；本体卡片在 `b == null || baseGone` 时给「重新选择文件」动作 → `relinkBase()` → `GamePagePort.relink`；base 说明文案改为指向「重新选择文件」。
  - `app/GamePagePort.java`：新增 `relink(Activity, titleId, name, gameDir, packDir)`（复用已列入的 `Game` 或新建，调用 `MainActivity.relink`）。
  - `ui/Library.java`：新增 `forgetScanned(titleId)`（从 `lastTitles` 与当前列表移除并重绘）。
- **D 构建失败/停止后的重试跳转**
  - `build/BuildHistory.java`：`Record.ownStopped() = stopped() && !mods`（`GameSheet.lastStop` 原有判断等价）。
  - `ui/BuildsPage.java`：`open(a, titleId)` 先取最近记录；若 `ownStopped()` 且 `pageHere(a, titleId)` 则 `GameSheet.open(a, titleId)` 直接回游戏准备页；否则保留原逻辑（有记录进 HISTORY）；新增 `pageHere`。
- **E 来源标识（yukio版）**
  - `app/Prefs.java`：新增 `public static final String FORK = "yukio版"`、`buildLine()`（`buildId() · yukio版`）；分支 `buildTag()` 返回 `NX_PEANUTS_ID · yukio版`（日志首行、关于页 chip、就绪检查随之带上）。
  - `app/MainActivity.java`：首页标题下版本行改用 `Prefs.buildLine()`；设置 › 关于加 `yukio版` chip 与来源说明（GPL-3.0-or-later、与上游作者无关、源码版本取 `BuildConfig.NX_COMMIT`（非 unknown 时）、索取方式）。
  - `ui/AboutPage.java`：概览加 `yukio版` chip 与同款来源说明。
  - `ui/BottomPanel.java`：logo 页版本号下加 `yukio版`。
  - 未搬运 c487 的 `AboutData`「第三方构建套件」条目（本仓库无该套件目录/体系）与具体 c487 文案/固定源码版本号。
- **明确未做**：F `OpenGlGames`（OpenGL 游戏提示）、G c451 顶栏 6 处修复（用户决定不做；F 代码在 c469/c487 已有但本仓库不引入）。
- **测试**：新增 `tests/test_zh_status.py`（表格式/分类计数/目录与分享一致性/Java 接线）、`tests/test_c487_batch2.py`（A–E 源断言 + ShareTable JVM 逻辑）；更新 `tests/test_p4_online.py`。

## 冲突风险与同步预案
- 冲突风险：**med**。`AboutPage`（上游近期改过筛选/游戏卡片/概览）、`ShareLinks/ShareTable`（本仓库 P4 移植的联网版本被内置只读替换）、`BuildsPage.open`、`GameSheet`（上游 dev 重构过 rows/files/storeCard）、`MainActivity`（首页 header 与关于节）、`BuildHistory`。合上游时按锚点重放：`ZhStatus`、`Prefs.FORK`/`buildLine`、`BuildsPage.pageHere`、`GameSheet.removeCard/relinkBase/listedGameDir`、`ShareTable.standIns(kin, chineseReleases, noChinese)`、`chineseStandIn`。
- 注意：分享表现在不联网，后续改链接需更新 `assets/quark.json` 并发版；`zh-status.tsv` 中 notes 来自 c487，引用网盘分享/套件内容若与未来本仓库资源不一致需逐条校对。

## 验证
- `scan_literals --working`：0 error / 0 warning。
- Gradle 编译（`run_gradle_compile.sh`）：BUILD SUCCESSFUL（EXIT=0）。
- Python 测试：`tests.test_zh_status`、`tests.test_c487_batch2`（含 ShareTableJvmTest）、`tests.test_p4_online`、`tests.test_c487_batch1`、`tests.test_p5_regional`、`tests.test_builds_page`、`tests.test_game_page`、`tests.test_game_search`、`tests.test_home_zh_names`、`tests.test_rumble_strength` 共 78+ 项通过。

## 回滚
- `git revert` 本批提交（中文状态表/类、分享内置与规则、详情页重选/移除、重试跳转、来源标识、测试/ADR）。

## 相关提交
- ui: sync c487 batch 2 (zh status, bundled shares, relink/remove, retry, yukio label)
