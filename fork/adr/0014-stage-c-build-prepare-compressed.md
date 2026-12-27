# ADR 0014: 阶段 C 批 3f——`Prepare` 与 `Compressed` 构建消息中文化，切换 `Library` 失败卡判断串

## 状态
active（2026-12-26）

## 批次与模块
P1-C（批 3f，构建消息：Prepare 与 Compressed）/ 模块 A（界面文案）

## 上游基线
v0.2.3-1（cd676cc6d68df43675f784ad2942ad8f6ce42a57）

## 背景与动机
- ADR 0011 完成 `Library` 后，`Library.updateBuildCard` 仍用英文首行片段（`Build anyway`、`Resume`、`Tap `、`Free up/Free some`）判断是否追加操作提示，因为产出方 `Prepare`/`Compressed`/`BuildService`/`PrepareText` 仍是英文。
- 本批先翻译 `Prepare` 与 `Compressed` 的用户可见进度、暂停、失败与文件错误文案，并同步切换 `Library.updateBuildCard` 中由这两个产出方产生的判断串；`BuildService`/`PrepareText` 留待后续批次。

## 改动
- **`build/Prepare.java`**：
  - `STEP_TEXT` 改 `正在检查游戏文件 / 正在转换游戏代码 / 正在查找着色器 / 正在为本机生成着色器 / 收尾中`；`RETRY_SHARE`、`MODS_AGAIN`、`UNTESTED`、`HOT_AGAIN` 按改版翻译。
  - 全部 `BuildListener.Failure`/`Progress.on` 显示句中文化（内部问题、未测试版本、未完成构建、已在构建、已构建、构建完成、Android 后台启动限制、丢失进度、取消、暂停原因与暂停行、watchdog 的 GONE/HANG/stalled 文案、等待另一个游戏构建、Mod 构建的失败/取消/完成）。
  - 日志（`log(...)`/`Log.w`）保持英文；`appName()` 回退串保持改版原样 `"the app"`；`stepText` 的格式串不变，仅把单位词 `" files"` 改 `" 文件"` 并标 `fork-i18n-ok`。
- **`build/Compressed.java`**：
  - `stepText` 的导入进度句改 `正在解包 / 正在检查 / 正在读取游戏文件 / 正在导入游戏文件 + 百分比`。
  - `failure`、`keys`、`notItsUpdate`、`fileIn` 的全部玩家文案按改版中文化（文件名缺省 `压缩游戏文件`/`游戏文件`，游戏名缺省 `游戏本体`，未更改说明 `未做任何更改。`）；内部匹配串仍保持英文（`DAMAGED = " is damaged: "` 与 importer 的英文错误模式）。
- **`ui/Library.java`（`updateBuildCard` 判断串切换）**：
  - `first.contains("Build anyway")` → `first.contains("仍然构建")`（`Prepare` 的 WRONG_VERSION 首行已含中文按钮名）。
  - `first.contains("Resume")` → `first.contains("继续")`（`Prepare` 的取消/暂停/重试限制文案已含「继续」）。
  - TOOL_STOPPED/Tap 判断增加中文 `first.contains("点按")`（`Compressed` 文案含「点按「重试」」），并暂时保留 `"Tap "`/`" tap "` 英文兜底，等 `PrepareText`/`BuildService` 翻译后再删。
  - `first.contains("Free up") || first.contains("Free some")` **未切换**：OUT_OF_SPACE 文案来自 `BuildService`/`PrepareText`（仍英文），连同其追加提示留待下一批。
  - 3 处中文判断已标 `fork-i18n-ok` 说明来源，`scan_literals` 回到 0 warning。
- **同步依赖**：`ui/LogChoice.STEP_TEXT` 与 `ondevice/app/Job.STEP_TEXT` 同步为中文步骤名（`test_share_log_choice` 的步骤契约）；`ondevice/app/PackPolicy.HOT_AGAIN` 同步为中文（`test_android_packpolicy` 的 Prepare/PackPolicy 一致契约）。`LogChoice.STEP_WORDS`/`OLD_STEP_TEXT` 保持英文，留待日志/LogChoice 批次。
- 测试适配：`tests/test_compressed.py`（导入步骤与各类错误期望改中文）、`tests/test_program_build_missing.py`（`已构建`/`该游戏的构建已是最新，无需操作`）、`tests/test_reimport.py`（同上）、`tests/test_version_folder.py`（Prepare 拒绝句）、`packer/tests/test_android_packpolicy.py`（HOT_AGAIN 中文）、`app/src/jvmtest/.../LogChoiceJvmTest.java`（当前步骤日志行改中文）。
- `fork/plans/2026-12-26-replication-and-p5/2026-12-26-PLAN.md`、`fork/adr/README.md`、`fork/upstream-map.tsv`、Skill `references/inventory.md` 同步更新。

## 冲突风险与同步预案
- 冲突风险：**med**。`Prepare.java`/`Compressed.java` 上游近 30 天各 4 次提交；`Library.java` 已登记 high。
- 同步预案：
  - `Prepare` 的字符串多为玩家错误句，上游改文案时按改版句结构重译，不要只逐词替换；日志保持英文。
  - `Library` 与 `Prepare`/`Compressed` 的契约：若改 `UNTESTED`/暂停/取消/文件错误句，必须同步 `Library.updateBuildCard` 的 `仍然构建`/`继续`/`点按` 判断与对应测试（`test_builds_page`、`test_build_queue`、`test_compressed`）。
  - 下一批 `PrepareText`/`BuildService` 翻译后：把 `Library.updateBuildCard` 的 `Free up`/`Free some` 切中文，并删除 `Tap `/` tap ` 英文兜底，补全 `PrepareText` 与 `BuildService` 的错误文案期望测试。
  - `Job`/`LogChoice` 的 `STEP_TEXT` 与 `PackPolicy.HOT_AGAIN` 必须始终与 Prepare 一致（`test_share_log_choice`、`test_android_packpolicy`）。

## 验证
- `python fork/tools/scan_literals.py --working`：0 error / 0 warning。
- 工作区根 `run_gradle_compile.sh`：**BUILD SUCCESSFUL in 52s，EXIT=0**（2026-12-26）。
- 关键回归 13 个测试模块（含 JVM 用例，JDK17 在 PATH，`JAVA_TOOL_OPTIONS=-Dfile.encoding=UTF-8`），共 **124 tests**：120 通过、2 skipped、2 失败；2 个失败仍为 Windows 环境问题（`tests.test_compressed.Logic.test_no_ticket_in_a_players_words` 的 `™` 经 argv 编码成 `?`；`tests.test_reimport.Logic.test_missing_dumps_are_named_with_where_it_looked` 路径分隔符）。
- 覆盖率（改版 jadx 源口径）：`Compressed` 0→40/40；`Prepare` 0→54/65；整体由约 1,890/9,496（19.9%）增至约 **1,984/9,496（20.9%）**，文件分布 29/13/343 → **30/14/341**。
- 未跑：上游全量测试（`discover`）、真机 UI 验证。

## 回滚
- `git revert` 本批提交（6 个源码/ondevice 文件（含 Library）+ 6 个测试/JVM 文件 + ADR/PLAN/upstream-map/Skill）。

## 相关提交
- 本批提交（`launcher: Chinese UI strings: Prepare and Compressed build messages (batch 6)`）
