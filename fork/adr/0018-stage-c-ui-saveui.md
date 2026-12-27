# ADR 0018: 阶段 C 批 3j——`SaveUi` 存档备份/恢复/导入/删除界面中文化

## 状态
active（2026-12-26）

## 批次与模块
P1-C（批 3j，存档界面：SaveUi）/ 模块 A（界面文案）

## 上游基线
v0.2.3-1（cd676cc6d68df43675f784ad2942ad8f6ce42a57）

## 背景与动机
- `SaveUi` 承载游戏「备份存档 / 恢复存档… / 导入存档… / 删除存档数据」的全部对话框、错误与提示文案；批 3h/3i 后它仍是完整英文。
- 本批按改版（0.2.3c443）翻译 `SaveUi` 的玩家可见文案；`UserSaves`/`SaveStore`/`SaveZip`/`Folders`/`EmulatorSave` 等依赖类尚未汉化，保持其返回值原样拼接，后续批次再统一。

## 改动
- **`app/SaveUi.java`**（全部显示字面量中文化）：
  - 状态行与前置校验：`backupLine`（导出成 .zip，存到你选的位置 / 存到 …）；`ready()` 的「存档备份或恢复 … 还没结束。」「… 正在运行（存档被它占着）：先在它的游戏内面板 ›「停止游戏」里停掉，再…。游戏可能正在写存档。」；`ready` 的动词参数改为中文（`备份存档`/`删除存档`/`恢复存档`/`导入`），与改版一致且句意通顺。
  - 备份：无存档「：没有可备份的内容。」；选择位置（.zip 文件）；等待句「正在备份 ……」；失败「备份未完成 / 无法备份存档。过程中只读取了存档，未做任何改动。/ 存档：…」；成功「存档已备份 / N 个文件，…，已逐文件校验。 本应用不会删除任何备份。」。
  - 删除：无存档「：没有可删除的内容。」；确认框标题「删除 …?」、正文（游戏下次启动时将从头开始…。会先备份存档（并校验），因此「恢复存档」可以将其找回。不会删除任何备份。/ 所有用户共享的游戏设备存档将保持不变。/ 存档 / 其备份）、按钮「删除」；等待句「正在备份并删除 ……」；失败「存档未删除」两种分支；成功「存档数据已删除 / … 将从头开始…。旧存档（N 个文件，…）已保存在「恢复存档」中。」；`wipe` 的 IOException「无法删除 …」。
  - 导出 zip：等待句、`所选位置无法提供写入内容`、`无法读回 zip 内容`、`zip 与备份不一致（…）`；失败「备份未导出 / zip 未能写入或校验未通过。…/ Zip：…」；成功「存档已备份 / …，位于你选择的 zip 中，已逐文件校验。「导入存档…」可将其找回。应用内会保留一份副本（「恢复存档」中会列出）。/ Zip：… / 应用内位置：…」。
  - 恢复列表：每项 `来自 …`、`N 个文件，…（含设备存档）`、`不是这个游戏的存档：较早的应用版本找的是游戏并不使用的文件夹`；末项「导入存档…（.zip 或文件夹）」；标题「这里还没有 … 的备份」/「恢复 …」；空备份提示；取消按钮「取消」。
  - 导入：标题「导入 …」；选项「一个 .zip（「备份存档」导出的，或打包好的存档文件夹）」「一个存档文件夹」；提示「选择存档文件夹（里面就是存档文件的那一个）」；等待句「正在读取存档…」；zip 打开失败；未导入提示（该文件夹 / 该 zip 文件）；所选文件夹 / 所选 zip；`无法列出/无法创建/无法打开/无法删除`、`位于 … 的某个文件，其名称应用无法使用：…`、`该文件夹包含的文件超过 N 个文件：这不是存档`、`该文件夹大小超过 N GiB：这不是存档`。
  - 模拟器存档选择：`未导入 / 这不是 … 的存档。未做任何改动。`、`在 … 中找到了 … 的存档`、`N 个用户都有 … 的存档。导入哪一个？`。
  - 恢复确认与结果：`未恢复：…`；确认「恢复 …?」正文（… 将被替换为 …。会先备份存档（并校验），因此「恢复存档」可以撤销此操作。不会删除任何备份。/ 存档 / 其备份）、按钮「恢复」；等待句「正在恢复 ……」；失败「未恢复 / 存档保持原样…。」；成功 toast「已恢复 N 个文件 (…，含主机共用存档)；旧存档位于 …」。
  - 保留英文：`UserSaves.saveOf` 的名词参数 `"save"`/`"save data"`（`UserSaves` 尚未汉化，待其批次与 `UserSaves` 文案一起切换）、日志与内部键（`save-import`、`device` 等）。
- 测试适配：
  - `tests/test_emulator_save.py`：`emulator(... "所选文件夹" : "所选 zip" ...)`；
  - `packer/tests/test_android_savepick.py`：`"恢复", () -> {`、`"删除", () -> {`、`a.error("这个备份是空的...`。
- `fork/plans/2026-12-26-replication-and-p5/2026-12-26-PLAN.md`、`fork/adr/README.md`、`fork/upstream-map.tsv`、Skill `references/inventory.md` 同步更新。

## 冲突风险与同步预案
- 冲突风险：**med**。上游近 30 天 `SaveUi.java` 3 次提交、`tests/test_emulator_save.py` 4 次、`packer/tests/test_android_savepick.py` 2 次。
- 同步预案：
  - `SaveUi` 与 `UserSaves`/`SaveStore`/`EmulatorSave`/`Folders` 的文案拼接：`UserSaves` 批次汉化 `saveOf`/`noSave`/`yours`/`forWhom`/`deleteNote`/`restoreNote`/`label` 等后，需把 SaveUi 传入的 `"save"`/`"save data"` 切换为 `"存档"`/`"存档数据"`（改版做法），并同步测试。
  - `tests/test_user_saves.py`、`test_emulator_save.py`、`packer/tests/test_android_savepick.py` 对 SaveUi 的源断言（`"恢复"`/`"删除"`、所选文件夹/zip、空备份句）随文案同步。
  - 改版新增的命名备份（`backupNamed`/`BackupName`）属于新功能，不在本批移植范围。

## 验证
- `python fork/tools/scan_literals.py --working`：0 error / 0 warning。
- 8 个相关模块（`test_user_saves`、`test_emulator_save`、`test_android_savepick`、`test_android_game_settings`、`test_ingame_menus`、`test_first_import`、`test_mod_play_gate`、`test_issue_forms`）共 **115 tests**：112 通过、2 skipped、1 failure；唯一失败为既有遗留：`tests.test_issue_forms.IssueForms.test_the_app_words_are_the_apps` 的 `APP_WORDS` 仍写批 3d 已汉化的 `'Swap screens'`（DeviceScreens 已改「互换屏幕」），与本批无关，留待单独处理。
- 工作区根 `run_gradle_compile.sh`：**BUILD SUCCESSFUL in 1m 1s，EXIT=0**（2026-12-26）。
- 覆盖率（当前脚本口径）：`SaveUi` 0→88/98（未命中 10 条为改版新增命名备份/新功能文案）；整体约 2,527→**2,615/9,496（27.5%）**，文件分布 31/26/328 → **31/27/327**。
- 未跑：上游全量测试（`discover`）、真机 UI 验证。

## 回滚
- `git revert` 本批提交（3 个文件 + ADR/PLAN/upstream-map/Skill）。

## 相关提交
- 本批提交（`launcher: Chinese UI strings: SaveUi save dialogs (batch 10)`）
