# ADR 0016: 阶段 C 批 3h——`BuildQueue`/`BuildTime`/`BuildSteps`/`BuildsPage`/`Ondevice` 构建与准备界面中文化

## 状态
active（2026-12-26）

## 批次与模块
P1-C（批 3h，构建与准备界面：BuildQueue/BuildTime/BuildSteps/BuildsPage/Ondevice）/ 模块 A（界面文案）

## 上游基线
v0.2.3-1（cd676cc6d68df43675f784ad2942ad8f6ce42a57）

## 背景与动机
- 批 3f/3g 完成构建失败/进度产出方（`Prepare`/`Compressed`/`PrepareText`/`BuildService`）后，构建界面的展示层仍是英文：
  - `BuildQueue` 的等待说明（`waitText`/`nightHours`）、批次结束摘要（`summary`）与进程反复退出提示（`recover`）；
  - `BuildTime` 的时间估算文案（`about`/`leftWords`/`Estimate.sentence`，被 `BuildSteps`/`BuildsPage`/通知等复用）；
  - `BuildSteps` 的步骤名（`NAMES`）、步骤用时（`took`）、失败原因（`cause`/`shortCause`）；
  - `BuildsPage` 整个 Builds 页面（当前/历史、队列、暂停/等待/继续、Up next 菜单、历史记录、操作按钮、Second screen 说明）；
  - `Ondevice` 准备卡片、进度提示、准备/着色器/未测试版本对话框、忘记/删除任务、删除确认等。
- 本批把这 5 个文件的玩家可见文案与改版（0.2.3c443）对齐。

## 改动
- **`build/BuildQueue.java`**：`waitText` 7 个原因（过热/电量偏低/游戏运行/Mod 构建/导入游戏包/仅充电/夜间构建）全部按改版中文化（夜间句 `NIGHT_FROM` 仍为常量拼接）；`nightHours()` 改 `23:00 至 7:00`；`summary()` 改（`该游戏已可游玩。`/`全部 N 款游戏均已可游玩。`/`该游戏尚未就绪。`/`全部 N 款游戏均未就绪。`/`N / 共 M 款游戏已可游玩。`，停止句 ` 已被停止。`/` 已停止。`/` 已停止：…`）；`recover` 退出提示改中文。内部异常串（`cannot create `、`an escape cut off`）保持英文。
- **`build/BuildTime.java`**：`about`（约 1 分钟 / 约 N 分钟 / 约 1 小时 / 约 N 小时 / 约 H 小时 M 分钟）、`leftWords`（不到一分钟 / 还剩约 …）、`Estimate.sentence`（`…（首次估算）` / `…（按本机 N 次构建估算）`）中文化；两处占位符改写加 `fork-i18n-ok`。
- **`ui/BuildSteps.java`**：`NAMES`（正在导入游戏/正在转换游戏代码/正在查找着色器/正在为本机生成着色器/收尾中/正在安装双屏伴侣）、`took`（不足 1 分钟 / N 分钟）、`cause`（你手动停止的…/空间不足…/它的着色器需要尚未导入的 DLC。/有游戏文件已不在原先找到它的位置。/此游戏版本未经测试。/构建已停止。；`已暂停` 前缀判断加 `fork-i18n-ok`）、`shortCause` 全部中文化。
- **`ui/BuildsPage.java`**：页面标题、页眉按钮（关闭屏幕/设置·构建文件夹、仅在充电时、夜间构建）、标签页（当前/历史）与无障碍描述；空状态与「全部构建…」；运行卡（`（含 Mod）`、构建中、随后安装双屏伴侣、暂停/停止/仍然继续、暂停 toast、过热等待、停止构建确认）；暂停队列卡与说明；等待卡（等待中：手机太热/电量偏低/有游戏在运行/等接充电器/等夜间时段、下一个构建：、设置）；接下来（`预计全部完成于 `、等待中/`已经多少分钟`、无障碍描述、条目说明、菜单项 下一个构建/上移/下移/从队列中移除/游戏页面/关闭、移出确认、全部停止确认）；历史（还没有构建记录、已就绪/已停止、今天/昨天、`（含 Mod）`、就绪用时/就绪（未装伴侣）、说明与按钮）；`stopActions` 全部按钮（继续/释放空间/重试/添加 DLC 文件夹/带 DLC 重新导入/打开游戏页/仍然尝试与确认/分享构建日志/游戏页面/忽略，含 `"打开游戏页".contentEquals` 契约同步）；`explainPage`/`explainRunning`/`start` 的 Second screen 文案（`构建`/`构建：当前`/`构建：历史`/正在启动/本步骤 N %/…）。`showSettings(..., "Folders"/"Builds")` 等内部参数保持原样。
- **`ondevice/app/Ondevice.java`**：`shadersText`；卡片 ⋯「管理」、游玩、仍然继续、仍然尝试…、检查更新；标题状态（已构建/尚未构建/构建已停止/已暂停/构建中/`，以「仍然尝试」方式构建`/`，模拟构建`）与进度 `%`；按钮（暂停/重新准备/重试/开始/继续，`goOrPause` 的 `"暂停"` 比较同步并标 `fork-i18n-ok`）；tryAnyway 对话框与保存失败提示；文件夹错误、准备 toast（正在检查游戏文件…）、无法构建此游戏、继续构建确认、构建尚未完成、正在构建中提示、更新构建/制作着色器对话框、准备说明与路径详情、构建无法开始、准备提问（已有别处做好的游戏包…/使用现有游戏包…/导入游戏包…/准备…）、已可游玩、应用无法使用此构建、未测试的游戏版本（仍然尝试/使用游戏包…）、模拟引擎提示、管理面板（转储/工作文件/游戏包/日志、分享日志、请先暂停…、忘记此任务…、删除工作文件…、同时删除已准备的游戏包…、正在准备 …/完成）、忘记确认、未删除提示、删除确认全文、正在删除…、已删除提示。日志/内部键与异常串保持英文。
- 测试适配：
  - `BuildHistoryJvmTest`：`Estimate.sentence` 与 `about`/`leftWords` 期望改中文；
  - `BuildQueueJvmTest`：`nightHours`/`waitText`/`summary`/`recover` 文案期望改中文；
  - `tests/test_builds_page.py`：就绪（未装伴侣）、BuildsPage 按钮词表、预计全部完成于、暂停 toast、等待文案断言；
  - `tests/test_build_queue.py`：`Up next` → `接下来`；
  - `packer/tests/test_android_preparetext.py`：BuildsPage 的打开游戏页与 BuildSteps 的 `已停止：需要其他游戏版本` 正则。
- `fork/plans/2026-12-26-replication-and-p5/2026-12-26-PLAN.md`、`fork/adr/README.md`、`fork/upstream-map.tsv`、Skill `references/inventory.md` 同步更新。

## 冲突风险与同步预案
- 冲突风险：**med**。上游近 30 天提交：`Ondevice.java` 5 次、`BuildSteps.java` 3 次、`BuildsPage.java` 2 次、`BuildQueue.java`/`BuildTime.java` 各 1 次（见 `upstream-map.tsv`）；`tests/test_builds_page.py` 仍相对活跃（4 次）。
- 同步预案：
  - `BuildTime` 文案被 `PrepareText`/`BuildService`/`BuildsPage`/`Ondevice`/`Library` 复用：上游改时间格式须同步 `BuildHistoryJvmTest` 与 `BuildsPage.aboutShort`。
  - `BuildSteps.NAMES` 必须与 `Prepare.STEP_TEXT`（3f）及 `LogChoice`/`Job.STEP_TEXT` 保持步骤词一致；`cause` 的 `"已暂停"` 判断依赖 `Prepare` 暂停句前缀。
  - `BuildsPage` 的 `"打开游戏页".contentEquals` 契约、`stopActions` 的按钮文案若改，须同步 `Library`/`PrepareText` 卡片按钮词与测试（`test_builds_page`、`test_android_preparetext`、`test_build_queue`）。
  - `BuildQueue.summary`/`recover` 文案变化须同步 `BuildQueueJvmTest` 与通知 `BuildService.queueDone`。
  - `Ondevice` 的 `"暂停"` 按钮文本比较与 `goOrPause` 联动；改按钮文案需同步该比较与相关测试。
  - 上游新增功能分支（如改版的 `regional_ask` 区服提示）不在官方代码中，不预填。

## 验证
- `python fork/tools/scan_literals.py --working`：0 error / 0 warning（6 处豁免注释：`BuildTime` 占位符改写、`BuildSteps` 暂停前缀比较、`Ondevice` 格式串/按钮比较）。
- 工作区根 `run_gradle_compile.sh`：**BUILD SUCCESSFUL in 1m 4s，EXIT=0**（2026-12-26）。
- 回归 17 个相关测试模块（JDK17 在 PATH，`JAVA_TOOL_OPTIONS=-Dfile.encoding=UTF-8`），共 **177 tests**：171 通过、3 skipped、3 failures；3 个失败均为既有 Windows 环境问题（`test_compressed.Logic.test_no_ticket_in_a_players_words` 的 `™` 编码、`test_reimport.Logic.test_missing_dumps_are_named_with_where_it_looked` 路径分隔符、`test_shader_upgrade.Jvm.test_jvm` 的 `/f` 路径）；文案相关的 JVM 用例（`BuildHistoryJvmTest`/`BuildQueueJvmTest`）通过。
- 覆盖率（当前脚本口径，逐文件子串命中）：`BuildTime` 0→11/11、`BuildQueue` 0→18/21、`BuildSteps` 0→25/27、`BuildsPage` 0→95/101、`Ondevice` 0→96/101；整体 HEAD 复算 2,212/9,496（23.3%）→ **2,457/9,496（25.9%）**，文件分布 30/21/334 → **31/25/329**。
- 未跑：上游全量测试（`discover`）、真机 UI 验证。

## 回滚
- `git revert` 本批提交（5 个源码文件 + 5 个测试/JVM 文件 + ADR/PLAN/upstream-map/Skill）。

## 相关提交
- 本批提交（`launcher: Chinese UI strings: Builds page, build queue/time/steps and Ondevice (batch 8)`）
