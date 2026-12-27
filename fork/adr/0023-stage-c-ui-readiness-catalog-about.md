# ADR 0023: 阶段 C 批 3o——`ReadinessActivity` / `GameCatalogPage` / `AboutPage` 界面中文化

## 状态
active（2026-12-26）

## 批次与模块
P1-C（批 3o，就绪检查 / 游戏目录详情 / 关于页：3 文件）/ 模块 A（界面文案）

## 上游基线
v0.2.3-1（cd676cc6d68df43675f784ad2942ad8f6ce42a57）

## 背景与动机
- 用户点名清单完成后继续按每批 3 文件推进剩余高可见页面：就绪检查、设置 › 关于 › 游戏 目录详情、关于页。

## 改动
- **`app/ReadinessActivity.java`**：标题/裁决/摘要（未就绪/就绪但有限制/已就绪/款游戏缺少所需条件/项设备问题/降级运行）、分享/再次运行/复制报告、GPU 与驱动/所选 GPU 驱动/本机/游戏自带 GPU 驱动说明、修复按钮、报告头与设置变更块/上次启动/详细参数、手机/内存/所有文件访问/剩余存储/电池/上次游戏退出/内存不足终止/诊断开关各项说明与退出原因（因信号终止/资源占用过多/后台被冻结/权限变化/依赖进程结束/启动失败）、游戏文件（.nup/文件夹）检查与错误句、无浏览器? 无（该页无）——全部中文化；格式串占位符未变并加 `fork-i18n-ok`。
- **`ui/GameCatalogPage.java`**：标题 ID/已复制标题 ID、不在你的游戏库里/已在你的游戏库里（状态）、版本不符提示、贡献者、需要什么（游戏本体/更新/DLC/你的文件）、只有本体/本体加一个更新档、运行情况（构建套件/仍在 Android 上打磨中/就绪检查提示）、支持的功能（双屏伴侣/一起游玩/Mod 套件/自带金手指/联机游玩/最高 N 帧/画面填充/独有游戏选项）、已知问题/暂无记录/在 GitHub 上反馈、更新日志/显示更早的版本/显示其余 N 个版本、Second screen 文案与按键（复制标题 ID/返回）；section 标签比较用中文并加 `fork-i18n-ok`。
- **`ui/AboutPage.java`**：标签（概览/游戏/致谢/许可证）、应用介绍/检查更新/官网/GitHub/Forgejo/常见问答、敲碎的花生与无障碍计数、搜索框（提示/搜索游戏/清除搜索）、筛选（全部/本版新增/含双屏伴侣）、无匹配与相近结果、卡片标签（本版新增/双屏/已在库）、搜索原因（本体/更新/简称/别名/标题 ID/更新档/DLC）、Second screen 全部行与按键（打开/搜索/按字母/返回/键盘）、致谢（开发者/贡献者/在 GitHub 上查看全部/感谢）、许可证（构建基础/内置组件/已签名构建套件及说明）、外链无障碍与无浏览器提示。
- 测试适配：`tests/test_peanuts_cracked`（AboutPage 标签中文）、`tests/test_game_search`（`已知问题` section 比较）、`packer/tests/test_android_recommend`（此前批 3l 的 GameSettings 推荐卡中文旧断言）。
- `fork/plans/2026-12-26-replication-and-p5/2026-12-26-PLAN.md`、`fork/adr/README.md`、`fork/upstream-map.tsv`、Skill `references/inventory.md` 同步更新。

## 冲突风险与同步预案
- 冲突风险：**low–med**。上游 30 天：`ReadinessActivity` 1 次、`GameCatalogPage` 2 次、`AboutPage` 2 次；`tests/test_peanuts_cracked.py` 7 次。
- 同步预案：
  - `ReadinessActivity` 的检查项标题/句法被 `GameActivity` 启动检查复用为同一套文案风格；新增检查项时保持「项标题 + 说明句」结构，报告块（`-- … --`）保持可解析。
  - `GameCatalogPage` 的状态串与 `Library` 状态词（就绪/需要构建/版本不符）耦合，Library 状态词批次需同步这里的 `equals`。
  - `AboutPage` 的搜索/why 文案依赖 `GameSearch`/`GameCatalog` 的数据词（版本号、简称、别名），其批次需回看拼接。
  - 既有遗留测试失败仍待单独处理（`test_amiibo`、`test_smooth_experience`、`test_cheat_loader`、`test_controllers_page`、`test_peanuts_tab`、`test_issue_forms`、`test_companion_beside` 等）。

## 验证
- `python fork/tools/scan_literals.py --working`：0 error / 0 warning。
- 工作区根 `run_gradle_compile.sh`：**BUILD SUCCESSFUL in 54s，EXIT=0**（2026-12-26）。
- 相关测试：`test_peanuts_cracked`、`test_game_search`、`test_settings_sections`、`test_game_page`、`test_game_page_online` 共 51 tests，仅 `test_peanuts_cracked` 一处旧断言（已修），重跑 17 tests OK；`packer.tests.test_android_recommend` 8 tests OK（修旧断言后）。
- 覆盖率（当前脚本口径）：`ReadinessActivity` 0→88/91、`GameCatalogPage` 0→60/80、`AboutPage` 0→65/75；整体 4,032→**4,245/9,496（44.7%）**，文件分布 38/32/315 → **39/34/312**。
- 未跑：上游全量测试（`discover`）、真机 UI 验证。

## 回滚
- `git revert` 本批提交（3 个源码 + 3 个测试文件 + ADR/PLAN/upstream-map/Skill）。

## 相关提交
- 本批提交（`launcher: Chinese UI strings: ReadinessActivity, GameCatalogPage and AboutPage (batch 15)`）
