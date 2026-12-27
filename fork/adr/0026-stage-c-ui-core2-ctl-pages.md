# ADR 0026: 阶段 C 批 3r（核心 2）——`Ctl` / `GameLive` / `StatsView` / `DriverActivity` / `GamePage` / `UpdatePage` 界面中文化

## 状态
active（2026-12-26）

## 批次与模块
P1-C（核心批 2：命令行控制、实时控制、统计浮层、GPU 驱动页、游戏页、更新页：6 文件）/ 模块 A（界面文案）

## 上游基线
v0.2.3-1（cd676cc6d68df43675f784ad2942ad8f6ce42a57）

## 背景与动机
- 用户确定的收尾结构：核心大页面 3 批 / 次级页面与组件 2 批 / 小文件清扫 1 批；本批为核心第 2 批，覆盖 ctl 控制层与游戏页/驱动/统计/更新页面。

## 改动
- **`ctl/GameLive.java`**：fps_cap/amiibo 参数校验句、游戏未就绪/其它游戏/do 非法动作、画面帧率上限答案/不受支持提示、控制台模式与第二屏结果、controls 汇总句、amiibo 台座各状态句、游戏未响应/返回无法解析；`capWord` 改识别「游戏自带」并保留「 fps」后缀解析（与 `GameActivity.capLabel` 一致），`modeName` 中文模式名。
- **`ctl/Ctl.java`**：全部命令结果/错误句中文化（needs_ui、game_running、状态查询、build log 打包、rooms、set 的 Fill/存储/筛选器/设置小节/无标签页、scan、pause/build/import/replay 队列、game stop/kill/controls、gameCtl、nav、play、prepare、job 按钮与 try_anyway、screens_off、no_job/no_record 等）；`Ready to play` 判断兼容「已可游玩」；错误码与 JSON 字段/值保持英文。
- **`ui/StatsView.java`**：GUIDE 全部标题/长句/短句、实时/数据设置/暂停/继续、当前走势、图形描述、各统计块标签（帧时间/1% 最低帧/温度/电池/游戏内存/本次运行）、CPU 上限、主机/掌机模式、凉快/偏热/降频中/GPU 满载、峰值与当前、充电中/电量/内存/显存、内存无障碍句、控制弹层（主机模式/帧率上限）、副屏统计面板（预设/曲线/屏幕/亮度/黑色背景/像素偏移/10 分钟后调暗/指南/提示）与指南页；`capText` 识别「游戏自带」。
- **`ui/DriverActivity.java`**：10 个驱动源简介、主页面与说明、默认/推荐/系统/自定义行、添加驱动建议、从文件安装、版本/作者/推荐句、移除确认、错误与状态句、发布列表与文件行（预发布版/说明/收起说明/适用于 GPU/非本机 GPU/已从此文件安装/重新安装/安装/不匹配确认）、进度与结果、网络与大小错误句、日期格式 `yyyy 年 M 月 d 日`。
- **`ui/GamePage.java`**：游玩按钮/PLAY/playLabel 与第二屏按键、Switch 2 版、未签名套件描述、套件按钮文案（已签名套件/获取套件/更新套件/更新套件（需重新构建））、着色器更新卡与弹窗、更新内容行与第二屏、游戏页 walk/storage 解析已中文化的 GameSettings/MainActivity 标签（恢复默认设置/针对本机的推荐/着色器有可用更新/双屏伴侣/Mod 与金手指/游戏文件）、tile line 的取值键（分辨率/超分辨率/帧率上限/游戏语言/按键映射/震动/高级开关）与输出、第二屏各说明（游戏/分区/着色器/游玩/行）与按键标签。
- **`ui/UpdatePage.java`**：更新页/更新日志页头、更新内容、测试版提示、补丁版、版本拥有句、事实句、全部阶段状态与按钮、失败分流与按钮、进度数字/剩余时间、第二屏说明与按键、日志错误与提示。
- 测试适配：`tests/test_ctl.py`（假 `capLabel` 改中文 + 期望句）、`tests/test_game_page.py`（PLAY 键「游玩」）。
- `fork/plans/2026-12-26-replication-and-p5/2026-12-26-PLAN.md`、`fork/adr/README.md`、`fork/upstream-map.tsv`、Skill `references/inventory.md` 同步更新。

## 冲突风险与同步预案
- 冲突风险：**high**。上游 30 天：`Ctl` 12+ 次、`GameLive` 6 次、`StatsView` 10+ 次、`DriverActivity` 7 次、`GamePage` 12+ 次、`UpdatePage` 8 次；`tests/test_ctl.py` 14 次。
- 同步预案：
  - `Ctl`/`GameLive` 的英文错误码、JSON 字段与 `effective` 值保持英文（adb/ctl 协议），只翻 message；`capWord` 的解析与 `GameActivity.capLabel` 的输出文案必须同批变更。
  - `GamePage.walk()`/`storage()` 按标题解析已翻译的 `GameSettings`/`MainActivity` 行，任何行标题改动需同步这里与 `fork-i18n-ok` 注释。
  - `StatsView` 的 `capText` 依赖 `capLabel` 的「游戏自带」/「 fps」格式；`FrameGen` 行来自 `Lsfg.rows` 属后续批次。
  - `DriverActivity` 的驱动源 key（owner/name）与 `DriverPort` 返回保持原样；日期格式改中文后如上游改字段需回看解析。
  - 既有遗留测试失败（`packer.tests.test_android_game_settings`、`test_android_stats_cap`、`test_android_known_drivers` 等）属批 3l/3m 旧英文断言，待单独处理。

## 验证
- `python fork/tools/scan_literals.py --working`：0 error / 0 warning。
- 工作区根 `run_gradle_compile.sh`：**BUILD SUCCESSFUL in 50s，EXIT=0**（2026-12-26）。
- 相关测试：15 模块 176 tests，初次 12 failures；本批 4 处已修（`test_ctl` 3 个、`test_game_page` 1 个），其余 8 个为既有 packer 旧英文断言；适配后 `test_ctl`/`test_game_page`/`test_local_ctl`/`test_driver_page` 51 tests OK。
- 覆盖率（同文件口径）：`Ctl` 0→58/70、`GameLive` 0→43/44、`StatsView` 0→66/69、`DriverActivity` 0→66/69、`GamePage` 0→56/61、`UpdatePage` 0→56/58；整体 4,781→**5,126/9,496（54.0%）**，文件分布 44/37/304 → **49/38/298**。
- 未跑：上游全量测试（`discover`）、真机 UI 验证。

## 回滚
- `git revert` 本批提交（6 个源码 + 2 个测试 + ADR/PLAN/upstream-map/Skill）。

## 相关提交
- 本批提交（`launcher: Chinese UI strings: Ctl, GameLive, StatsView, DriverActivity, GamePage and UpdatePage (core batch 2)`）
