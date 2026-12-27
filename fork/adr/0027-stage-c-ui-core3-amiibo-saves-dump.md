# ADR 0027: 阶段 C 批 3s（核心 3）——`AmiiboPage` / `Problem` / `Folders` / `UserSaves` / `DefaultSaves` / `DumpLayout` 界面中文化

## 状态
active（2026-12-26）

## 批次与模块
P1-C（核心批 3：amiibo 页、更新问题、文件夹、用户存档、默认存档迁移、转储布局：7 文件）/ 模块 A（界面文案）

## 上游基线
v0.2.3-1（cd676cc6d68df43675f784ad2942ad8f6ce42a57）

## 背景与动机
- 用户确定的收尾结构：核心大页面 3 批 / 次级页面与组件 2 批 / 小文件清扫 1 批；本批为核心最后一批，覆盖 amiibo、更新失败文案、文件夹与存档迁移/多用户存档、转储识别错误文案。

## 改动
- **`amiibo/AmiiboPage.java`**：tile 摘要、导入按钮、你的/适合分区、空态与不匹配提示、来源说明、开关行、搜索结果、卡片描述、用途/游戏数据/备份信息/也被这些游戏使用、重置与移除对话框、导入面板与读取提示；`amiibo/AmiiboSwitch` 的 ON/OFF 常量同步中文化。
- **`update/Problem.java`**：Why 全部 28 组标题与说明、空间不足动态句、GitHub 限流等待句（分钟/小时）中文化；`Next` 枚举与日志 detail 保持英文。
- **`app/Folders.java`**：存档文件夹不可用/丢失对话框、默认存档路径状态句（早期版本/库设置/应用内/共享存储备份提示）、文件夹选择对话框与各行/按钮、构建文件夹确认、存档重叠提示、复制存档确认与错误、包文件夹选择与错误、`cannot create` 异常。
- **`app/UserSaves.java`**：已移除用户名称、`saveOf`/`whose`/`noSave`/`forWhom`/`yours`/`deleteNote`/`nameOf`/`label`/`restoreNote` 中文化并兼容旧英文动词词表；`ready` 接受中文动作词（恢复存档/导入/复制存档）；用户卡片与复制给其他用户全部对话框、标签、错误与 toast；`GamePagePort` 改用 `UserSaves.whose`。
- **`app/DefaultSaves.java`**：NOT_STARTED/NOT_CHANGED 常量、复制进度框、确认/提示/失败与汇总句、时间格式与未知时间、权限/运行中/比较失败/复制失败句、异常文案、标题（未更改/已设置/已关闭）；
- **`app/DumpLayout.java`**：nup/直读/文件夹三路布局条目（本体/更新/DLC/问题/无 DLC）、版本与附加内容描述、`name()`/`describe()`、转储识别全部错误句与异常（大小写扩展名/不可读/缺 exefs/缺 RomFS/混入两游戏/未测试版本等）。
- 测试适配：`tests/test_amiibo.py`、`tests/test_save_folder.py`、`tests/test_user_saves.py`、`app/src/jvmtest/java/dev/peanuts/update/UpdateJvmTest.java`。
- `fork/plans/2026-12-26-replication-and-p5/2026-12-26-PLAN.md`、`fork/adr/README.md`、`fork/upstream-map.tsv`、Skill `references/inventory.md` 同步更新。

## 冲突风险与同步预案
- 冲突风险：**med**。上游 30 天：`AmiiboPage` 6 次、`Problem` 8 次、`Folders` 5 次、`UserSaves` 6 次、`DefaultSaves` 4 次、`DumpLayout` 5 次。
- 同步预案：
  - `Problem.Why` 的枚举名与 `Next` 保持英文（程序分流），仅 title/text 显示中文；UpdateJvmTest 的标题/句长断言已按中文调整。
  - `UserSaves.saveOf` 兼容 `"save"`/`"save data"` 与中文 `存档`/`存档数据`；`GamePagePort` 与 `SaveUi` 若调整动词词表需回看 `wordOf` 与 `ready`。
  - `DumpLayout` 条目文字被 `GameListJvmTest` 等引用；JVM 用例仍为旧英文期望（既有 Windows 环境失败），如后续修 JVM 测试需同步中文条目。
  - 既有遗留测试失败仍待单独处理（`test_save_folder.SavesFolderJvm` 路径环境、`packer.tests.test_android_gamelist/packfind/packzip` 的 JVM 环境/旧英文断言、`test_user_saves` 中 MainActivity 旧文案等）。

## 验证
- `python fork/tools/scan_literals.py --working`：0 error / 0 warning。
- 工作区根 `run_gradle_compile.sh`：**BUILD SUCCESSFUL in 51s，EXIT=0**（首次编译因 DefaultSaves 多余括号失败，已修）。
- 相关测试：15 模块 146 tests，首次 22 failures/1 error；本批相关 `test_amiibo`、`test_app_update`、`test_save_folder`、`test_user_saves` 的 10 处旧英文断言已在源码/测试区适配，重跑 65 tests 仅剩 `SavesFolderJvm` 既有 Windows 路径失败（+1 skip）；其余 packer 失败为既有环境/旧断言。
- 覆盖率（同文件口径）：`AmiiboPage` 56/63、`AmiiboSwitch` 2/2、`Problem` 66/67、`Folders` 54/64、`UserSaves` 49/62、`DefaultSaves` 34/48、`DumpLayout` 49/55；整体 5,126→**5,436/9,496（57.2%）**，文件分布 49/38/298 → **51/43/291**。
- 未跑：上游全量测试（`discover`）、真机 UI 验证。

## 回滚
- `git revert` 本批提交（8 个源码 + 3 个测试 + UpdateJvmTest + ADR/PLAN/upstream-map/Skill）。

## 相关提交
- 本批提交（`launcher: Chinese UI strings: AmiiboPage, Problem, Folders, UserSaves, DefaultSaves and DumpLayout (core batch 3)`）
