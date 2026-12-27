# ADR 0028: 阶段 C 批 3t（次级 1）——`FolderKinds` / `SettingsHelp` / `SetupSteps` / `PlayerWords` / `ControlsDoc` / `CheatFile` / `ModImportUi` 界面中文化

## 状态
active（2026-12-26）

## 批次与模块
P1-C（次级批 1：设置帮助、文件夹种类、手柄设置步骤、顺畅体验玩家词、控制器布局解析、金手指文件描述、Mod 导入：7 文件）/ 模块 A（界面文案）

## 上游基线
v0.2.3-1（cd676cc6d68df43675f784ad2942ad8f6ce42a57）

## 背景与动机
- 核心大页面 3 批完成后，按用户确定的收尾结构进入次级页面与组件 2 批；本批处理被各页面共用的文案源与辅助组件。

## 改动
- **`folders/FolderKinds.java`**：六类文件夹（游戏/更新与 DLC/构建/存档/前端图片/前端）的标题、短名、说明、选择提示与勾子文案；存档文件夹冲突/不可达/关闭确认（仍关闭/不复制直接关闭/关闭存档文件夹？）、状态计数（暂无存档/N 款游戏的存档）、权限提示。
- **`ui/SettingsHelp.java`**：全部默认值列中文化（关/开/系统/手机语言/手机时钟/各游戏单独设置/手机 1080p/默认/固定，2x/Home 键或长按 − 和 +（半秒）/未设置/性能状态/横屏/居中/玩家/网格/经典/顶部居中/3 秒/标准/最多四条/未关联/自动等）与「双屏伴侣」说明。
- **`controllers/SetupSteps.java`**：19 步提示句、错误提示（请按键/拨动摇杆、左右摇杆搞反、按键已设置、暂用不了该键等）与分组名（面键/布局/左摇杆/右摇杆/摇杆按下/十字键/+ 和 −）。
- **`smooth/PlayerWords.java`**：面板开发者视图的玩家词映射输出与帧生成状态句（当前：正在补帧/等待稳定帧率/已暂停/已关闭/无法启动/不含该功能/需要 Lossless.dll/GPU 无法运行/无法读取/尚未运行等），兼容中英文菜单原文键。
- **`touch/ControlsDoc.java`**：布局读写全部玩家错误句（非控制器布局/版本过新/布局用不了前缀、屏幕尺寸/缺按键/颜色/透明度/尺寸/按键绑定/宏步数/控件重复与越界/连发/开关/摇杆模式/十字键形状/中心键/数量上限）；默认布局名「我的布局」。
- **`mods/CheatFile.java`**：Kind 芯片名（代码/数据/数值/不支持）、按住标签与按键名表（左/右摇杆/十字键/＋/－等）、位置计数（N 处）与底部说明句（代码修改/数值写入/数据改动/指针链/保持关闭）。
- **`mods/ModImportUi.java`**：安装 Mod 面板、选择提示、进度（检查空间/复制 zip）、空间/读取/安装/复制/解压错误句、安装结果与 Mod 套件说明、旧版转换文件夹拒绝句、取消按钮。
- 测试适配：`SettingsHelpJvmTest`、`SmoothJvmTest`（PlayerWords 部分）、`ControllerPageJvmTest`、`ControllersJvmTest`、`ControlsDocJvmTest`、`PncJvmTest`、`CheatLoaderJvmTest`、`test_controllers_page`、`test_frontend_folder`、`test_folder_list`、`test_save_folder`。
- `fork/plans/2026-12-26-replication-and-p5/2026-12-26-PLAN.md`、`fork/adr/README.md`、`fork/upstream-map.tsv`、Skill `references/inventory.md` 同步更新。

## 冲突风险与同步预案
- 冲突风险：**med**。上游 30 天：`FolderKinds` 6 次、`SettingsHelp` 8 次、`SetupSteps` 4 次、`PlayerWords` 5 次、`ControlsDoc` 6 次、`CheatFile` 6 次、`ModImportUi` 4 次。
- 同步预案：
  - `SettingsHelp` 的默认值列必须与各设置页实际显示值一致；上游改默认值文案需同步本表与 `SettingsHelpJvmTest`。
  - `PlayerWords.PANEL` 保留英中两套菜单原文键；`Lsfg`/`SidePanel` 后续翻译后须回看键是否匹配。
  - `ControlsDoc` 的错误句被 `Pnc` 及其 JVM 测试引用，Pnc 尚未翻译的旧英文错误仍存在，二者混用需在 Pnc 批次统一。
  - `CheatFile` 的 `holdLabel`/`describe`/Kind 标签被 CheatsPage/ModsTab/CheatStatus 消费；`MncfWords` 仍英文，其批次需同步 describe 句与 JVM 断言。
  - 既有遗留失败仍在：`test_smooth_experience`（SmoothItems/SettingsSections 旧英文断言）、`test_save_folder.SavesFolderJvm`（Windows 路径环境）、packer JVM 环境失败等。

## 验证
- `python fork/tools/scan_literals.py --working`：0 error / 0 warning。
- 工作区根 `run_gradle_compile.sh`：**BUILD SUCCESSFUL in 47s，EXIT=0**（2026-12-26）。
- 相关测试：16 模块 218 tests，初次 17 failures/1 error；本批 12 处断言与 6 个 JVM 测试适配后，`test_settings_explain`、`test_setup_steps`、`test_controllers_page`、`test_touch_controls`、`test_cheat_loader`、`test_mod_cheats`、`test_mod_importer`、`test_folder_list`、`test_frontend_folder`、`test_save_folder`、`test_ingame_menus`、`test_controllers_join`、`test_settings_sections`、`test_settings_search` 等仅剩既有 SavesFolderJvm 路径失败与 smooth_experience 既有失败。
- 覆盖率（同文件口径）：`FolderKinds` 11→55/56、`SettingsHelp` 183→194/214、`SetupSteps` 0→37/37、`PlayerWords` 0→18/42、`ControlsDoc` 0→32/38、`CheatFile` 0→35/37、`ModImportUi` 0→24/35；整体 5,436→**5,637/9,496（59.4%）**，文件分布 51/43/291 → **54/45/286**。
- 未跑：上游全量测试（`discover`）、真机 UI 验证。

## 回滚
- `git revert` 本批提交（7 个源码 + 6 个测试/JVM 测试 + ADR/PLAN/upstream-map/Skill）。

## 相关提交
- 本批提交（`launcher: Chinese UI strings: FolderKinds, SettingsHelp, SetupSteps, PlayerWords, ControlsDoc, CheatFile and ModImportUi (secondary batch 1)`）
