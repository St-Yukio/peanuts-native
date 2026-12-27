# ADR 0025: 阶段 C 批 3q（核心 1）——`ModsTab` / `PeanutsTab` / `InGamePanel` / Mii 三文件界面中文化

## 状态
active（2026-12-26）

## 批次与模块
P1-C（核心批 1：游戏内面板与 Mii 相关 6 文件）/ 模块 A（界面文案）

## 上游基线
v0.2.3-1（cd676cc6d68df43675f784ad2942ad8f6ce42a57）

## 背景与动机
- 用户要求把剩余文案按「核心大页面 3 批 / 次级页面与组件 2 批 / 小文件清扫 1 批」收尾；本批为核心第 1 批：游戏内 Mods 页、Peanuts 页、游戏内面板菜单与 Mii 列表/编辑器/字段表。

## 改动
- **`mods/ModsTab.java`**：搜索提示（搜索 N 条金手指）、全部关闭（header 动作与 X 键）、空态与开关说明、Mod 分组头、数值条（左右键调整……、加一/减一、编号/文件原值、详情来自/分组、输入范围 0 至 N、设置/取消/重置）、Mod 行 chip（未读取/需要构建/下次启动）、重启条与确认（重启游戏/继续游戏）、底部按键提示（切换/详情/全部关闭/切页/关闭）；`unsupported`/`other:` 等状态/原因码保持英文（供 `CheatStatus` 解析），日志保持英文。
- **`ingame/PeanutsTab.java`**：分区（上次玩到这里/本次会话/现在/存档/电量目标/下次启动更流畅/下屏/本次会话报告）、各行与说明、存档时间线、目标/游玩时长/着色器学习/下屏显示、备注编辑、实时四格与报告六格、事实行（上次/驱动/设置/着色器）、会话卡片/导出/分享/发送、额度与峰值、guard/learn 状态句、分享 Subject 值中文化。
- **`app/InGamePanel.java`**：游戏菜单项（返回游戏/暂停游戏/双屏伴侣/排列屏幕/快捷菜单/备份存档/手柄/分享日志/停止游戏）、原因值（不在联机房间里）、把手无障碍描述、存档备份状态与说明、日志分享提示与 Subject、菜单布局选项（两个菜单/右侧单个菜单/下屏 及说明、打开方式/菜单打开方式）；`Native.note`/日志保持英文，`Companion.notHere` 英文返回值比较保持原样。
- **`mii/MiiStore.java`**：46 个字段标签与 10 个分组名中文化（个人/脸型/发型/眼睛/眉毛/鼻子/嘴巴/面部毛发/眼镜/痣），字段 key 保持英文；IOException 文案中文化。
- **`mii/MiiActivity.java`**：颜色数组、页头计数、说明/缺件提示、新建 Mii/导入 Mii 卡片、文件选择器提示、导入结果对话框（未找到 Mii/没有新增/导入 N 个 Mii？/取消/导入）、空态、第二屏操作（编辑/复制/删除）、删除确认、保存失败提示。
- **`mii/MiiEditor.java`**：TABS（发型/眼睛/嘴巴/眉毛/鼻子/脸型/附加/身体）、分组标签与步进文案、STYLE/COLOUR/PLACE 视图名、页头（编辑/新建 Mii、随机、撤销、另存副本或删除、完成）、缺件提示与拖拽提示、计数「/ 共 N」、分边换到另一侧、另存副本/删除/退出确认、更多颜色、大小与位置步进标签（上下位置/左右位置/间距/上移/下移/左移/右移/更近/更宽）、重置、拖动提示、身体页（最喜欢的颜色/名称/男/女/身高/体格）、改名对话框；视图名/页签名比较加 `fork-i18n-ok`。
- 测试适配：`tests/test_ingame_menus.py`、`tests/test_controllers_join.py`、`tests/test_cheat_loader.py`、`tests/test_companion_beside.py`。
- `fork/plans/2026-12-26-replication-and-p5/2026-12-26-PLAN.md`、`fork/adr/README.md`、`fork/upstream-map.tsv`、Skill `references/inventory.md` 同步更新。

## 冲突风险与同步预案
- 冲突风险：**med–high**。上游 30 天：`ModsTab` 12+ 次、`PeanutsTab` 8 次、`InGamePanel` 14 次、`MiiEditor` 6 次、`MiiActivity` 3 次、`MiiStore` 2 次；`tests/test_ingame_menus.py` 14 次。
- 同步预案：
  - `ModsTab` 的状态码（`off`/`unsupported`/`other:`/`on`）和 `reason` 前缀由 `CheatStatus` 消费，必须保持英文；新增原因文案走 `CheatStatus` 显示层。
  - `InGamePanel` 的菜单标题被 `GameRows` 复用并按标题比较（快捷菜单/返回游戏/暂停游戏），新增页时同步比较串与 `fork-i18n-ok`。
  - `PeanutsTab` 报告值与 `SessionCard`/`Doctor`/`Session` 交叉；改版新增的 Doctor 文案归后续批次。
  - `MiiEditor` 的 `TABS[].name`、`STYLE/COLOUR/PLACE` 参与比较，改文案需同时改比较处并保留 `fork-i18n-ok`。
  - 改版中 `ModsTab` 新增的收藏/删除/来源管理 UI 属于后续功能，本批未预填其文案。

## 验证
- `python fork/tools/scan_literals.py --working`：0 error / 0 warning。
- 工作区根 `run_gradle_compile.sh`：**BUILD SUCCESSFUL in 49s，EXIT=0**（2026-12-26）。
- 相关测试：27 模块 300 tests，通过 290 / skip 1 / 既有环境失败 9（`test_local_ready` 导入路径、`test_smoother_next_start_has_its_switch` 旧 MainActivity 英文断言、`test_controllers_page` 旧 MainActivity 断言等）；本批断言适配 4 个测试文件后 61 tests OK。
- 覆盖率（同文件口径）：`ModsTab` 0→30/86、`PeanutsTab` 0→72/79、`InGamePanel` 0→34/44、`MiiEditor` 0→70/72、`MiiActivity` 0→43/49、`MiiStore` 0→46/46；整体 4,486→**4,781/9,496（50.3%）**，文件分布 41/34/310 → **44/37/304**（ModsTab 的剩余多为改版新增的收藏/删除/来源管理界面）。
- 未跑：上游全量测试（`discover`）、真机 UI 验证。

## 回滚
- `git revert` 本批提交（6 个源码 + 4 个测试 + ADR/PLAN/upstream-map/Skill）。

## 相关提交
- 本批提交（`launcher: Chinese UI strings: ModsTab, PeanutsTab, InGamePanel and Miis (core batch 1)`）
