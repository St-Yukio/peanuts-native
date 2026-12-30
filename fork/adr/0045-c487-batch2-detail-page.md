# ADR 0045: c487 第 2 批补漏（GameNames 手工表与列表去重/原名标签、检查更新汉化、游戏详情页布局与信息对齐）

## 状态
active（2026-12-30）

## 批次与模块
c487 增量同步第 2 批补漏（用户复核真机后发现）：`GameNames` 手工中文名/区域表补齐、关于页游戏列表原名列与检查更新汉化、游戏详情页 `GameCatalogPage` 布局/信息/分区按 c487 重做（去掉游戏介绍）。

## 上游基线
v0.2.3-1（cd676cc6d…）；上游 `dev` 已合入 `sync/up-dev`（3086b5186）；本分支 `mod/c487-data`（含 ADR 0043/0044）

## 背景与动机
用户安装 ADR 0044 的包后对比 c487 发现三处未同步/不一致：
1. c487 的「关于 › 游戏」列表有去重（同一款游戏不同区域合并为一张卡），yukio 缺了 c487 `GameNames` 手工表里的 58 个 Title ID、3 个英文名映射和 3 个区域名，导致《十三机兵防卫圈》日版等条目缺中文名/区域，列表卡片多出 4 张且卡片标题不显示原英文名（c487 的 `Shown.label()` 为「中文名（原名）」）。
2. 列表页「检查更新」来源说明/按钮/状态/失败提示仍是上游英文（From the build kits / Check now / Checking / The list could not be checked…），c487 已汉化。
3. c487 游戏详情页没有「游戏介绍」（`writeUp` / `covers/info.json` 数据仍在但不展示），且布局/信息为：固定顶栏（返回、游戏名、标题 ID 与版本、打开游戏页/添加游戏文件按钮）、头部卡片（封面、中文名、版本 chip、库内状态、点按复制 Title ID）、中文状态说明、本应用支持的版本（main build ID）、三标签「概览 / 更新日志 / 更多」（概览：支持版本与Title ID 可点按复制、每个网盘一张卡片带打开分享页/复制地址、需要什么、运行情况、支持的功能；更新日志：构建套件版本；更多：区域版本、已知问题、贡献者）；yukio 原为上游 dev 扁平单页并带游戏介绍/玩法特色。

## 改动
- **`GameNames.java`**：从 c487 同步 58 个手工 `id()` 中文名（含 `010045C014650000` 十三机兵防卫圈、`01000B202041A000` 小镇惊魂、`010056B015FE8000` 尼尔：机械纪元、`010043B013C5C000` 新·美妙世界 等）、3 个 `name()`（`DRAGON QUEST VII Reimagined (Asian release)`、`AI: The Somnium Files`、`DreadOut`）、3 个 `region()`（`010045C014650000` 日版、`0100B8E016F76000` 亚版、`0100A9D01C446000` 欧美日版）。列表分组（`groupKey`）随之合并出与 c487 相同的卡片数（真机「关于 › 游戏」九筛选计数随之对齐）。
- **`AboutPage.java`**：
  - `Shown` 加 `orig` 与 `label()`（中文名与原英文名不同时显示「中文名（原名）」），卡片标题/读屏/读卡第二屏标题改用 `label()`（c487 行为）。
  - `source()` 检查更新全部改为 c487 中文文案：`列表来自构建套件，检查于 …。` / `当前是本版本自带的列表。点「检查更新」可从构建套件获取完整列表。`、按钮 `检查更新`、检查中 `检查中`、失败 `列表没能获取。请联网后再试一次。`；补 `OutOfMemoryError | RuntimeException` 捕获与 `KitsUi.kitChanged()`（与 c487 一致）。
- **`GameCatalogPage.java`（按 c487 重做）**：
  - 去掉 `writeUpOf/writeUp` 与 `WRITE_UPS`（不再显示「游戏介绍/玩法特色」；`assets/covers/info.json` 保留但不使用）。
  - 布局改为 c487：固定顶栏（`PUi.header`：返回、中文名、Title ID 与版本、主按钮）、滚动内容最大宽 880dp、insets 适配（含 attach 后再 requestApplyInsets）。
  - 头部卡片：封面 96×128（`GamePictures.builtin`）、中文名、版本 chip、库内状态徽章（已就绪/状态 + 已在你的游戏库里）、可点按的「点按复制Title ID」；复制 Toast 改为 c487 的「已复制Title ID …。」。
  - 头部下方依次：`zhNote`（中文状态说明 + 官方中文区服列表）、`buildsNote`（本应用支持的版本 + main build ID，反射 `Profile.buildMap`）、版本不符/错误版本两种黄色提示（c487 文案）。
  - 三个标签 `概览 / 更新日志 / 更多`（`PUi.Segmented`）：
    - 概览：`versions`（支持版本与Title ID，区域/版本/更新，每行点按复制 Title ID）、`share`（每个网盘一张卡片：打开分享页/复制地址/待验证说明）、需要什么、运行情况（c487 行序：构建套件最新版 + game 备注 + stage + bring-up + 内存）、支持的功能。
    - 更新日志：`changelog`；无记录时「暂无更新记录 / 构建套件更新后会写在这里。」。
    - 更多：区域版本、已知问题、贡献者。
  - `explain` 使用 `needSection` 与 c487 文本（「Title ID」写法、复制Title ID 键提示）。
- **测试**：`tests/test_c487_batch2.py` 增加 `test_c487_game_names_and_list_dedup`、`test_c487_list_page_check_now_chinese`、`test_c487_detail_page_layout`；`tests/test_p5_covers.py` 的 UI 断言改为游戏页不再有游戏介绍（info.json 仍存在）。

## 冲突风险与同步预案
- 冲突风险：**med–high**。`GameCatalogPage.java` 几乎整体替换（上游若继续改该页需以 c487 布局为准手工重放）；`GameNames.java` 手工表为追加，合并时保留 c487 条目；`AboutPage.java` 列表/标签逻辑与上游合并点同上。
- 锚点：`String[] TABS = {"概览", "更新日志", "更多"}`、`本应用支持的版本`、`支持版本与Title ID`、`Shown.label()`、`列表来自构建套件，检查于 `、`id("010045C014650000", "十三机兵防卫圈")`、`region("0100A9D01C446000", "欧美日版")`。

## 验证
- `scan_literals --working`：0 error / 0 warning。
- Gradle 编译（`run_gradle_compile.sh`）：BUILD SUCCESSFUL（EXIT=0）。
- Python 测试：`tests.test_c487_batch2`、`tests.test_zh_status`、`tests.test_c487_batch1`、`tests.test_game_search`、`tests.test_p5_regional`、`tests.test_p4_online`、`tests.test_builds_page`、`tests.test_game_page`、`tests.test_game_page_online`、`tests.test_home_zh_names`、`tests.test_rumble_strength` 共 87 项通过。
- 备注：`tests.test_p5_covers` 的封面数量/缺封面集合断言仍为 P5-2 时的旧值（200 张/5 个缺口；第 1 批已换 438 张，实际仅缺 `010054B01AD92000`），属既有未同步测试，与本批无关。

## 回滚
- `git revert` 本批提交（GameNames 手工表、AboutPage 标签/检查更新、GameCatalogPage 布局重做、测试/ADR）。

## 相关提交
- ui: sync c487 batch 2 follow-up (GameNames, check-now zh, game page layout)
