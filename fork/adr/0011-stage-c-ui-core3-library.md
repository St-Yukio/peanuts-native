# ADR 0011: 阶段 C 批 3c——core 第 3 部分：`Library` 剩余文案补完

## 状态
active（2026-12-26）

## 批次与模块
P1-C（批 3c，core 第 3 部分）/ 模块 A（界面文案）

## 上游基线
v0.2.3-1（cd676cc6d68df43675f784ad2942ad8f6ce42a57）

## 背景与动机
- ADR 0007（批 3）只完成了 `Library` 的 59 条独立句/标签与工具条/chips，文件内仍有大量英文界面文案：构建卡与队列提示、全部构建确认、Continue 胶囊/卡片、封面可访问性描述/主次按钮、扫描/空库/隐藏项提示、kit 修复与 .pnk 更新对话框、未签名套件提示、底部屏卡片、found 文本、构建拒绝/队列 toast、失败卡建议句等。
- 本批对照橙子版 `Library.java`（jadx）逐段补齐 `Library.java` 剩余显示文案，保持逻辑不变；橙子版新增的界面功能（设计系统气泡、扫描重扫按钮、区域版询问、部分新卡片结构等）不预填。
- **修正上一批误配**：ADR 0007（commit `b38f9748a`）把 `buildCard` 的 `Resume` 按钮文案误换成整句操作提示「 点按“继续”可从中断处接着进行。」；本批按橙子版改回按钮「继续」，操作提示只留在 `buildBody` 的追加句里。
- 保留橙子版技术 token 与比较逻辑：`import`/`prepare`/`companion`/`done` 步骤名、各类 view key/icon 名、`peanuts` 文件夹、feed 项 `fixes`、日志/反射串、`A `/`Y ` 手柄键提示。

## 改动
- `app/src/main/java/dev/peanuts/ui/Library.java`（115 insertions / 116 deletions；新增 134 条中文字符串 token）：
  - 常量/构建提示：`GOES_ON` 译「 离开应用后构建仍会继续。」（拼接处改为「。」）；`Build.detail` 默认「正在启动」；完成 toast「已可游玩。」；拒绝/队列 toast（正在构建中/有另一个游戏正在构建，因此…将在其后构建…）。
  - 查找/视图/工具：`查找游戏`、`构建所有需要的游戏`、无障碍描述（查找：…、视图：…按一下切换视图，长按可选择）。
  - 全部构建：检查中（正在检查已构建游戏：i / n，名称）、跳过说明、空结果与确认标题/正文、逐个构建说明、队列 toast、`names()` 用「 和 」、`移出构建队列？` 确认、取消/确定。
  - 首页渲染：隐藏项按钮（N 个已隐藏 / 收起 / 显示）、正在查看 N 个文件夹…、空库提示（未在…找到游戏…然后重新扫描）、打开构建及其说明、Continue 胶囊/卡片（继续 / 已游玩）、`placed` 的「/ 共 N」、标签页无障碍描述。
  - 封面与底部屏：`Cover.description`（，新游戏/，已安装双屏伴侣）、`primaryLabel`（打开构建/打开/详情）、`secondLabel`（停止/从队列中移除）、稍后再说、底部屏卡片（队列提示/打开构建/从队列中移除/打开/稍后再说）、扫描无命中时的支持游戏数/「看看是哪款」。
  - 对话框与播放：主界面布局/取消、套件文件下载说明与「这台设备上没有浏览器。」、kit 修复两分支（重新构建…？/立即重建/现在游玩；构建套件…更新了…；针对…已就绪/更新内容）、新套件对话框（「…」的新套件/版本…将取代…/更新/跳过此版本/现在游玩/详情）、未签名套件提示与重建、停止构建确认、`Manage ` 管理、Try anyway 改为「仍然尝试/仍要尝试？」全文、释放空间 toast、DLC 与构建失败按钮（添加 DLC 文件夹/带 DLC 重新导入/继续/打开构建/停止/仍然继续/关闭屏幕/分享日志/关闭）、构建信息（。构建将在熄屏状态下继续。）、`found()`（找到…和…/本应用支持…）、`refusal()` 与队列等待 toast。
  - 失败卡建议句：`updateBuildCard` 的 `action` 追加句全部译中文；**对错误首行的判断串仍保留英文**（`first.contains("Build anyway")`、`"Free up"`/`"Free some"`、`"Resume"`、`"Tap "`/`" tap "`），因为产出方 `Prepare`/`Compressed`/`BuildService`/`PrepareText` 尚未汉化；等消息批次翻译产出方时再同步切换到中文判断串。
  - detail 结尾判断兼容「.」与「。」；`GOES_ON` 前改为「。」，与橙子版拼接一致。
- **跨文件依赖（本批未改，留待各自批次）**：`Kits.fixStep`（kit 修复对话框的按钮与 step 文案）、`PnkStore.KIT_CHANGED`、`UpdateFound.what/ask`、`HomeViews.NAMES/playLine`、`LibrarySort.LABELS/HINTS`、`BuildSteps` 的 cause/shortCause、以及构建进度 detail 的产出方仍是英文；本批只翻 `Library.java` 自身的字面量，`Library` 现有功能文案的自身部分已全部中文化。
- 测试适配（10 个文件）：
  - 本批直接相关：`tests/test_build_queue.py`、`tests/test_builds_page.py`、`tests/test_reimport.py`、`tests/test_update_found.py`。
  - 同批回归暴露并修正的旧断言（属批 3/更早批次遗留，非本批引入）：`tests/test_local_home_card.py`、`packer/tests/test_android_preparetext.py`（Library 的「打开游戏页面」）、`tests/test_frontend_folder.py`、`tests/test_frontend_media.py`、`tests/test_game_search.py`。
- `fork/plans/2026-12-26-replication/2026-12-26-PLAN.md`、`fork/adr/README.md`、`fork/upstream-map.tsv`（Library 与 6 个新测试文件登记）、Skill `references/inventory.md` 同步更新。

## 冲突风险与同步预案
- 冲突风险：**high**。`Library.java` 上游近 30 天 7 次提交，橙子版对该文件改动量最大（+3172/-2014 行，且含大量新功能）。
- 同步预案：
  - 合并上游后先保留上游逻辑再按橙子版重放中文；重点锚点：`Library.Tools(`、`buildAllAsk(`、`buildAllAnswer(`、`checkingText(`、`removeAsk(`、`render(`、`continuePill(`、`continueCard(`、`Cover.description(`/`primaryLabel(`/`secondLabel(`、`noHit(`、`chooseView(`、`kitFile(`、`askKitFix(`、`askPnkUpdate(`、`askPnkInstall(`、`askFound(`、`play(`、`stopAsk(`、`buildInfo(`、`buildCard(`、`updateBuildCard(`、`refusal(`、`took(`。
  - 失败卡 `first.contains("Build anyway"/"Free up"/"Free some"/"Resume"/"Tap "/" tap ")` 是临时跨文件契约：产出方批次翻译后必须同步改这些判断串与对应追加句，并跑 `test_build_queue`、`test_reimport`、`test_builds_page`。
  - 若上游改 `Library` 的 `GOES_ON`、`buildAllAnswer`、`found`、`buildCard` 等文案，按橙子版句结构重译，多行拼接需整句重写。
  - 上游新增测试对旧英文文案的断言时，按 yukio版中文文案更新并保留结构校验。

## 验证
- `python fork/tools/scan_literals.py --working`：0 error / 0 warning。
- 工作区根 `run_gradle_compile.sh`（`compileDebugJavaWithJavac`，`-PnxApp=peanuts -PnxAppId=yukio -PnxApplicationId=dev.yukio.peanuts -PnxLabel="Peanuts Native" -PnxPackEngine=fake`）：**BUILD SUCCESSFUL in 49s，EXIT=0**（2026-12-26）。
- 回归测试：56 个相关 Python 模块（含 JVM 用例，JDK17 在 PATH，`JAVA_TOOL_OPTIONS=-Dfile.encoding=UTF-8` 以让 Windows 上 javac 读 UTF-8 源码），共 **503 tests**：497 通过、4 skipped、2 失败。2 个失败均为 Windows 平台环境问题、与本批改动无关：`tests.test_reimport.Logic.test_missing_dumps_are_named_with_where_it_looked`（路径分隔符转义差异）与 `tests.test_compressed.Logic.test_no_ticket_in_a_players_words`（控制台编码把 `™` 输出成 `?`）。
- 覆盖率（橙子版 jadx 源码口径）：`Library` 72/197 → **176/197（89.3%）**，剩余 21 条为橙子版新增功能/跨文件依赖文案；整体由约 1,379/9,496（14.5%）增至约 **1,483/9,496（15.6%）**，文件分布维持 **24/12/349**（Library 仍不足 90%，按口径仍在「部分」）。
- 未跑：上游全量测试（`discover`）、真机 UI 验证。

## 回滚
- `git revert` 本批提交（`Library.java` + 10 个测试文件 + ADR/PLAN/upstream-map/Skill 更新）。

## 相关提交
- 本批提交（`launcher: Chinese UI strings: Library remaining strings (core batch part 3)`）
