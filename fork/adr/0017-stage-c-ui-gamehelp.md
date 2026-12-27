# ADR 0017: 阶段 C 批 3i——`GameHelp` 行帮助文案中文化

## 状态
active（2026-12-26）

## 批次与模块
P1-C（批 3i，游戏页行帮助：GameHelp）/ 模块 A（界面文案）

## 上游基线
v0.2.3-1（cd676cc6d68df43675f784ad2942ad8f6ce42a57）

## 背景与动机
- `GameHelp` 为游戏页每一行提供 Second screen 的解释（`GameAreas` 的行标题为键）。批 3h 完成构建与准备界面后，游戏页行的帮助仍是英文。
- 官方 `GameAreas` 的行标题尚未汉化，因此本批**只翻译 `GameHelp` 的说明值**，键与 `ACTIONS` 集合保持官方英文标题，避免与 `GameAreas`/`GameHelpJvmTest` 的行标题契约断裂；待 `GameAreas` 批次再整体切换键。

## 改动
- **`ui/GameHelp.java`**：
  - `ALL` 中官方已有的 61 个英文键，其说明全部替换为改版（0.2.3c443）中文文案（GPU 驱动/分辨率/窗口/3D 场景/主机模式/分辨率缩放/超分辨率/动态清晰度/锐度/时域锐度/FSR 锐度/显示/画面比例/帧率上限/保持 60 帧/全速运行/动态分辨率/帧生成/Switch 2 版/完整植被/关闭隐藏图层/联机游玩/游戏语言/震动/按键映射/屏幕控制器/控制器布局/体感灵敏度/amiibo/Companion/显示伴侣/备份存档/恢复存档/导入存档/复制给其他用户/删除存档数据/重新准备/准备中/导出游戏包…/导入游戏包…/文件夹/添加到主屏幕/游玩时长/重试/分享日志…/分享日志/分享构建日志/反馈运行情况…/GPU 计时/实例化绘制/经典渲染通道/后台管线/省内存模式/使用大核/返回时暂停/高级开关/额外环境）。
  - 改版中官方尚不存在的行（金手指、金手指文件、从文件安装、备份并命名…、游戏文件缓存等）不预填；`ACTIONS` 集合保持英文键不变。
- **`ui/GameHelpJvmTest.java`**：句子结束标点检查放宽为 `endsWith("。") || endsWith(".")`（中文句号），其余长度（≤170）、分隔符/破折号/感叹号检查保留。
- `fork/plans/2026-12-26-replication-and-p5/2026-12-26-PLAN.md`、`fork/adr/README.md`、`fork/upstream-map.tsv`、Skill `references/inventory.md` 同步更新。

## 冲突风险与同步预案
- 冲突风险：**med**。上游近 30 天 6 次提交（见 `upstream-map.tsv`），多为新增行与说明；合并时保留上游新行并补对应中文说明。
- 同步预案：
  - 上游新增/改名的行标题必须同时更新 `ALL`/`ACTIONS`（英文键）与改版对照中文值；`GameAreas` 批次汉化行标题时，必须同批把 `ALL`/`ACTIONS` 与服务端键判断（`GameHelpJvmTest`）一起切中文，并翻译 `prepare` 等调用方传入的标题。
  - `GameHelpJvmTest` 的句号/长度/符号约束：新译文仍须 ≤170 字符、不含 `·`/`—`/`–`/`!`，句末用 `。`。

## 验证
- `python fork/tools/scan_literals.py --working`：0 error / 0 warning。
- `tests.test_game_page`：15 tests 全部通过（含 `GameHelpJvmTest`）。
- 工作区根 `run_gradle_compile.sh`：**BUILD SUCCESSFUL in 52s，EXIT=0**（2026-12-26）。
- 覆盖率（当前脚本口径）：`GameHelp` 0→70/121（未命中 51 条为改版新增行/新功能文案，官方无对应行）；整体约 2,457→**2,527/9,496（26.6%）**。
- 未跑：上游全量测试（`discover`）、真机 UI 验证。

## 回滚
- `git revert` 本批提交（2 个文件 + ADR/PLAN/upstream-map/Skill）。

## 相关提交
- 本批提交（`launcher: Chinese UI strings: GameHelp row help (batch 9)`）
