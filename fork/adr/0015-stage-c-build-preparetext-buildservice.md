# ADR 0015: 阶段 C 批 3g——`PrepareText` 与 `BuildService` 构建消息中文化，`Library` 失败卡判断串全部切中文

## 状态
active（2026-12-26）

## 批次与模块
P1-C（批 3g，构建消息：PrepareText 与 BuildService）/ 模块 A（界面文案）

## 上游基线
v0.2.3-1（cd676cc6d68df43675f784ad2942ad8f6ce42a57）

## 背景与动机
- ADR 0014 翻译 `Prepare`/`Compressed` 后，`Library.updateBuildCard` 仍保留两类英文首行判断串：
  - `OUT_OF_SPACE` 的 `first.contains("Free up") || first.contains("Free some")`——产出方是 `BuildService` 与 `PrepareText`（当时仍是英文错误句）。
  - `TOOL_STOPPED`/Retry 的 `"Tap "` / `" tap "` 英文兜底——`PrepareText.failedText` 等仍产出英文 `"Tap Retry"`。
- 本批翻译剩余两个构建消息产出方：`PrepareText`（构建失败原因/进度/计数句子，供 `BuildService`、`Prepare` 的详情与卡片复用）与 `BuildService`（通知、导入/直读报错、空间不足、套件/双屏伴侣/运行时着色器、队列暂停/完成通知、watchdog 与崩溃消息），并删除 `Library` 的英文兜底。

## 改动
- **`app/PrepareText.java`**（381 行，全部显示字面量中文化）：
  - 常量与摘要：`XLATE_MISMATCH_TEXT`、`RETRY_SHARE`、`STORAGE_FULL`、`ANYWAY_WARNING`（「将在跳过拦下它的检查后继续。…」）。
  - `toolStopped`：详情 `step + " 以退出码 " + code + "." + "\n最后错误：…" + "\n日志：…"`，首行 `step + " 已停止。"`，各分支按改版翻译：XLATE 不匹配、存储已满、内存不足、部分着色器无法生成、着色器不在游戏文件中、Android 关闭了它、配置缺字段（`当前应用版本的该游戏配置缺少 '…' 字段`）、工具内部错误、文件读写失败、意外错误。
  - `blocksEmpty`（压缩分块没有数据 / 已损坏）、`crashed`、`killed`（`Android 已中断构建 N 次（当时正在 …）。请关闭其他应用，然后点按重试。`）、`shadersDiffer`/`shadersDifferUnread`/`noShadersRead`、`addonNotImported`（DLC 未包含在导入/转储中的完整整句，`.nup` 与转储文件夹两种分支）、`failedText`、`failureSummary`。
  - 进度/计数：`progressLine`（`%，还剩/已完成/待生成 … 个着色器`、`，着色器已是最新`、`，其中 … 个沿用此前结果`）、`quietText`（`，仍在运行（已 N 分钟）` / `（已 %d 小时 %02d 分钟）`）、`keepText`、`countText`/`stepCountText`（`%，d / 共 %,d 个文件`、`（大文件进度）` 等）、`needsPreparing`、`missingShadersText`。
  - 4 处 `String.format` 格式串的占位符未变（仅为单位/标点改写），因扫描器对 `%，` 误报，加 `// fork-i18n-ok: placeholders unchanged` 注释。
  - 技术匹配串（`CAUSE_*`、`GUEST_VULKAN_ONLY`、`DAMAGED` 等与 packer 工具输出对应的英文片段）保持英文。
- **`app/build/BuildService.java`**（1452 行，全部玩家可见文案中文化；日志 `log(...)`/`Log.*` 保持英文）：
  - 通知渠道名「正在构建游戏」；默认 `lastDetail`/进度通知「正在启动」；`minutes()` 输出 `N 小时后 / N 分钟后 / N 秒后`；通知动作「取消」「全部取消」「仍然继续」；通知标题「正在构建 …」「等待构建 …」；暂停队列通知（没有待处理的游戏/…在等待/以及另外 N 个游戏在等待/请打开应用并点按「继续」/构建队列已暂停）；单游戏结束通知（`… 已可游玩` / `… 构建已停止`）；`queueDone`（你的游戏都已就绪 / 构建队列已停止 / 构建队列已完成）。
  - `run()` 与 `stepImport`/`runDirectExtract`/`importNup`：构建目录/空间不足/双屏伴侣/`已可游玩。`/内部错误句；全部 `IOException`/`BuildListener.Failure`/progress 文案（游戏本体/更新档/NSP/XCI 文件不见了、明文 NSP 使用自己的游戏版本、`游戏文件已就绪`/`（直读）`/`此前已导入`、`正在加载密钥`、`正在提取游戏代码（…）`、`NSP/XCI 直读准备失败：`、`可用空间不足以构建 …`、`重新导入 … 的空间不足：…`、`导入 … 的空间不足：…`、`导入 … 时存储已满，因此导入被停止。`、`将先为合集内全部游戏生成一个 .nup（约 …）。 `、`该文件包含合集内多个游戏，需要生成 .nup 才能包含全部子程序。`、` 它从一个 .nup 运行`、`导入已停止。` 等）。
  - 运行时着色器/套件/双屏伴侣消息：图形设置中断缺 N 个着色器、下载 N 个构建套件、获取构建套件、查找/下载/检查/安装双屏伴侣等。
  - 崩溃与 watchdog：`导入 “…” 的游戏文件时应用崩溃了，队列已跳过它继续。导入过程中写入的内容已删除。`；`导入 … 已 N 没有进展，因此被停止，队列继续处理下一个。`（配合 `分钟/小时` 的时间词）。
  - 保留英文：全部 `log(...)`/`Log.i/w` 日志行、崩溃分享日志 `BuildLogShare.line(...)` 文本、英文匹配串（`base file is missing`/`No space left`/`ENOSPC`、importer 错误文本匹配）、`Send report` 通知动作（与改版一致仍为英文）。
- **`ui/Library.java`（`updateBuildCard` 收尾）**：
  - `OUT_OF_SPACE` 判断由 `first.contains("Free up") || first.contains("Free some")` 改为 `first.contains("腾出") || first.contains("释放")`（`BuildService`/`PrepareText` 的空间不足文案已含「腾出」）；
  - `TOOL_STOPPED`/Retry 判断删除 `"Tap "`/`" tap "` 英文兜底，仅保留 `BuildListener.TOOL_STOPPED.equals(b.code) || first.contains("点按")`；
  - 2 处注释改为 `// fork-i18n-ok: checks BuildService/PrepareText translated …`，`scan_literals` 维持 0/0。
- 测试适配：
  - `app/src/jvmtest/.../PrepareTextJvmTest.java`：全部期望串改中文；`plain()` 不再禁止 `/`（路径/示例写成中文标点句），仅保留 `/storage/`、`/data/`、`/Game/`、`[RED]`、`exit code`、`log:` 等检查。
  - `tests/test_build_queue.py`：`test_service_runs_the_queue` 空间不足断言改中文；`test_watchdog` 正则改中文；`action("全部取消", …)`；`Library` 的 `腾出/释放` 判断断言。
  - `tests/test_nsp_direct_programs.py`：`.nup` 说明/未写入/合集子程序/`它从一个 .nup 运行` 断言改中文。
  - `tests/test_compressed.py`：`throw new IOException("导入已停止。")` 与 `"NSP/XCI 直读准备失败："` 两个 `svc.index(...)` 锚点改中文。
- `fork/plans/2026-12-26-replication-and-p5/2026-12-26-PLAN.md`、`fork/adr/README.md`、`fork/upstream-map.tsv`、Skill `references/inventory.md` 同步更新。

## 冲突风险与同步预案
- 冲突风险：**med–high**。`BuildService.java` 上游近 30 天 10 次提交（high）；`PrepareText.java` 5 次、`PrepareTextJvmTest.java` 5 次（med）；`Library.java` 已登记 high（7 次）。
- 同步预案：
  - `BuildService`/`PrepareText` 的上游改动多为新功能与错误分支：合并时以英文新句为准，按本 ADR 的句法（`… 已停止。`、`点按「重试」`、`没有写入任何内容。`、`腾出一些空间`）重译，不要机械逐词替换；`BuildListener` 的 `code` 常量与日志英文不动。
  - `Library.updateBuildCard` 的契约：任何新增/改写 `OUT_OF_SPACE`、`TOOL_STOPPED`/`STALLED`/`CANCELLED`、`WRONG_VERSION` 首行的批次，必须同步 `Library` 的中文判断串（`腾出`/`释放`、`点按`、`继续`、`仍然构建`）与对应测试（`test_build_queue`、`test_builds_page`、`test_compressed`）。
  - `PrepareTextJvmTest` 与 `tests/test_nsp_direct_programs.py`、`tests/test_build_queue.py`、`tests/test_compressed.py` 的字符串断言随文案同步；上游若新增断言保持英文，保留其英文并另加中文期望。
  - 后续批次仍需翻译 `BuildQueue.waitText`/`nightHours`、`BuildService` 的 `Send report`（改版仍英文，暂保留）、`BuildSteps`/`BuildsPage`/`Ondevice` 等界面文案。

## 验证
- `python fork/tools/scan_literals.py --working`：0 error / 0 warning。
- 工作区根 `run_gradle_compile.sh`：**BUILD SUCCESSFUL in 56s，EXIT=0**（2026-12-26）。
- 相关测试宽回归 30 个模块（JDK17 在 PATH，`JAVA_TOOL_OPTIONS=-Dfile.encoding=UTF-8`），共 **270 tests**：263 通过、4 skipped、2 failures、1 error；全部为 Windows 环境既知问题：
  - `tests.test_compressed.Logic.test_no_ticket_in_a_players_words`（`™` 经 argv 编码成 `?`）
  - `tests.test_reimport.Logic.test_missing_dumps_are_named_with_where_it_looked`（路径分隔符）
  - `packer.tests.test_android_packrunner.Runner.setUpClass`（`os.fork` 在 Windows 不可用）
- 针对批内新断言单独跑 `packer.tests.test_android_preparetext tests.test_build_queue tests.test_nsp_direct_programs tests.test_compressed`：39 tests，仅上述 `™` 环境失败。
- 覆盖率（改版 jadx 源口径，逐文件子串命中重算）：`PrepareText` 0→61/72、`BuildService` 0→100/118；`Library` 保持 176/197；整体 HEAD 复算 2,051/9,496（21.6%）→ **2,212/9,496（23.3%）**，文件分布 30/21/334（此前文档的 1,984/20.9%、30/14/341 为旧映射脚本口径，本次按当前脚本统一重算基线）。
- 未跑：上游全量测试（`discover`）、真机 UI 验证。

## 回滚
- `git revert` 本批提交（3 个源码文件（PrepareText/BuildService/Library）+ 4 个测试/JVM 文件 + ADR/PLAN/upstream-map/Skill）。

## 相关提交
- 本批提交（`launcher: Chinese UI strings: PrepareText and BuildService messages (batch 7)`）
