# ADR 0013: 阶段 C 批 3e——常量文案类 `NextendoText` 与 `LocalText`

## 状态
active（2026-12-26）

## 批次与模块
P1-C（批 3e，常量文案类）/ 模块 A（界面文案）

## 上游基线
v0.2.3-1（cd676cc6d68df43675f784ad2942ad8f6ce42a57）

## 背景与动机
- `NextendoText`（Nextendo 在线联机）与 `LocalText`（Peanuts Local 本地联机）是全应用文案最集中的两个纯常量类：`NextendoText` 84 个 String 字段（226 条中文字符串），`LocalText` 66 个 String 字段（133 条）。两文件字段名与橙子版完全重叠（84/84、66/66），适合按字段名批量映射。
- 字段之外还有拼接方法、枚举（`Connection`/`Reach`）、常量数组（`NOTICE`/`NO_WIFI_STEPS`），一并按橙子版对齐，保证 UI 文案完整。

## 改动
- **`online/NextendoText.java`**：
  - 84 个字段中 83 个按字段名用橙子版字面量替换（唯一未变 `FRIEND_CODE_HINT = "SW-1234-5678-9012"`）；`ON/OFF` 改为「开/关」（仅用于 `setStateDescription`，无业务比较）。
  - 方法逐段按橙子版改写：`connected/expired/refused/accountOf/flagHelp/onNextendoLine/disconnectTitle/disconnectText/rowSpoken/askTitle/askText/playing/yourCode/sendTitle/acceptTitle/declineTitle/unblockTitle/favoriteTitle/removeTitle/removeText/blockTitle/blockText/profileFlagTitle/profileFlagDone/playedLine/lastPlayed/trouble/connectedNote/flagTitle/phoneFlag/failTitle/failLine/playingAs/playingLine/noAccount/version/intro/cardAccount/cardFlag`。
  - 枚举 `Connection`（WAITING/CONNECTED/PLAYING/NO_ANSWER）与 `Reach`（NO_NETWORK/NO_ANSWER）的 pill/line 中文化；`NOTICE` 6 条说明改中文；`say()` 全部分支的 tile/sentence/action 中文化。
  - 保留技术串/专名：`Nextendo`、`SW-1234…`、`tls_ok`/`tls_failed`/`connect_failed`/`session`/`tls_open` 状态键、outcome/错误码键（`NETWORK`/`no_game_token` 等）。
- **`local/LocalText.java`**：
  - 66 个字段中 64 个按字段名替换（`TILE = "Peanuts Local"` 与 `MODS = "Mods"` 橙子版未变）；原动态拼接的 `UNREACHABLE` 按橙子版改为完整中文句。
  - 方法/枚举/数组：`unreachable/room/where/nearby/address/modsOn/mode/open/hostSteps/hostNow/empty/players/otherVersion/why/notBuilt/unreached/notOpen/codeRoom/joinSteps/joinNow/mark/codeAdded` 与 `NO_WIFI_STEPS` 3 组步骤全部中文化；`joinSteps` 的默认 where 保留橙子版原样的 `"game"` 占位。
- **测试适配**：
  - `NextendoTextJvmTest`：符号规则放行 CJK/全角标点（仍拒绝装饰符号/破折号/感叹号等），期望改中文；`LocalTextJvmTest`：全部期望改中文；新增 `LocalText` 相关 JVM 已在 `test_local_play_together`/`test_users_online` 中编译运行通过。
  - `tests/test_local_docs.py`：README 中 3 个已本地化标签加中文映射；`tests/test_local_play_together.py`：C8 词表与 `TILE_LINE` 断言改中文；`tests/test_online_docs.py`：24 个 README 标签加中英映射。
- `fork/plans/2026-12-26-replication/2026-12-26-PLAN.md`、`fork/adr/README.md`、`fork/upstream-map.tsv`、Skill `references/inventory.md` 同步更新。

## 冲突风险与同步预案
- 冲突风险：**low**。`NextendoText.java`/`LocalText.java` 与相关测试上游近 30 天各 1–3 次提交，且为 yukio版侧文案表。
- 同步预案：上游若新增/改名常量，先看橙子版同名常量是否有中文；字段名仍按映射替换，方法/枚举/数组手工对齐；保持 `Outcome` 键、`tls_*` 约定与 `Connection`/`Reach` 的 `pill/line` 结构不变。
- 锚点：`NextendoText.say(`、`NextendoText.trouble(`、`NextendoText.failLine(`、`LocalText.why(`、`LocalText.joinSteps(`、`LocalText.mark(`；测试锚点 `NextendoTextJvmTest.rules(`、`LocalTextJvmTest`。

## 验证
- `python fork/tools/scan_literals.py --working`：0 error / 0 warning。
- 工作区根 `run_gradle_compile.sh`：**BUILD SUCCESSFUL in 1m 1s，EXIT=0**（2026-12-26）。
- 宽回归（含 JVM 用例，JDK17 在 PATH，`JAVA_TOOL_OPTIONS=-Dfile.encoding=UTF-8`）：共 **661 tests**：**652 通过、7 skipped、2 失败**；2 个失败仍为 Windows 环境问题（`tests.test_reimport.Logic.test_missing_dumps_are_named_with_where_it_looked` 路径分隔符、`tests.test_compressed.Logic.test_no_ticket_in_a_players_words` 控制台 `™` 编码）。
- 覆盖率（橙子版 jadx 源口径）：`NextendoText` 0→225/226；`LocalText` 0→132/133；整体由约 1,533/9,496（16.1%）增至约 **1,890/9,496（19.9%）**，文件分布 27/13/345 → **29/13/343**。
- 未跑：上游全量测试（`discover`）、真机 UI 验证。

## 回滚
- `git revert` 本批提交（2 个源码文件 + 2 个 JVM 测试 + 3 个 Python 测试 + ADR/PLAN/upstream-map/Skill）。

## 相关提交
- 本批提交（`launcher: Chinese UI strings: NextendoText and LocalText text tables (core batch part 5)`）
