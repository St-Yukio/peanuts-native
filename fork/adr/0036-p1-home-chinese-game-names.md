# ADR 0036: 模块 A 补漏：首页/游戏卡片中文游戏名接入（`Title.zhName/shown` + 拼音排序/首字母）

## 状态
active（2026-12-27）

## 批次与模块
P1-C / 模块 A（汉化与中文名：`GameNames` 接入首页游戏库、游戏页与通知；补漏批次）

## 上游基线
v0.2.3-1（cd676cc6d68df43675f784ad2942ad8f6ce42a57）

## 背景与动机
- 仓库已有 `GameNames` 数据表（P1-A）与大量界面文案汉化（P1-C），详情页/关于页/游戏页也用 `GameNames.of`/`catalog` 显示中文名；但首页网格卡片的名称来自 `Library.Row.name()` → `LibraryScanner.Title.name`（NSP/XCI/NUP 探针或 profile 的英文名），没有接 `GameNames`，导致同一屏上「继续」卡片是中文、下方网格仍是英文。
- c450 的做法属于模块 A：`LibraryScanner.Title` 增加 `zhName` 与 `shown()`（`!zhName.isEmpty()?zhName:!name.isEmpty()?name:titleId`），扫描时 `zhName = GameNames.of(titleId, name)`（区域版别名解析成功后重算）；`Library.Row.name()` 返回 `title.shown()`；同步把 `LibrarySort` 改为 `Collator.getInstance(Locale.CHINA)`（PRIMARY）按拼音排序，`HomeOrder` 用 `android.icu.text.Transliterator` 把中文名归到拼音首字母，关掉首页搜索只匹配英文名的回归；其余显示游戏名的位置（游戏页套件/重新导入/快捷方式、导入包提示、释放空间、构建错误等）统一走 `shown()`。

## 改动
- **`ui/LibraryScanner.Title`**：新增 `String zhName = ""` 与 `shown()`；扫描设置 `t.zhName = GameNames.of(t.titleId, t.name)`，并在区域版别名 `registerRegional` 成功后重算。
- **`ui/Library`**：
  - `Row.name()` 返回 `title.shown()`（无 title 时 `GameNames.of(entry.titleId, entry.name)`）；新增 `Row.rawName()` 保留原始英文名；
  - 首页 Find 过滤同时匹配显示名（中文）与原始名（英文）；
  - `scannedGame`、`queuePrepare`、`buildAllAsk` 的 asks/checkingText/need/stale、`pushBuild`/`buildCard`/BottomScreen 名称改用 `shown()`。
- **`ui/LibrarySort`**：`order(...)` 的 A–Z 比较改为 `Collator.getInstance(Locale.CHINA)`（`setStrength(Collator.PRIMARY)`），中文按拼音、英文忽略大小写；其余排序模式不变。
- **`ui/HomeOrder`**：`letter()` 支持中文拼音首字母：`android.icu.text.Transliterator`（`Han-Latin; Latin-ASCII; Upper()`）反射调用，带 4096 项缓存与 `Pinyin` 测试注入；JVM/旧系统无 ICU 时中文回退 `#`。
- **其他显示点**：`ui/GameSheet`（profileMissing、套件行、重新导入确认、State.name、主屏幕快捷方式）、`ui/PackImportUi`（拒绝提示/导入包状态与名称）、`ui/LibrarySettings`（释放空间）、`ui/BuildsPage`（带上 DLC 的着色器缺失确认）统一用 `Title.shown()`。
- **测试**：
  - 新增 `tests/test_home_zh_names.py`（`Title.zhName/shown` 赋值、Row.name/rawName 与中英搜索、其他显示点、Collator/HomeOrder 接线；JVM 运行 `HomeOrderJvmTest`/`LibrarySortJvmTest`，验证注入拼音首字母与中文 Collator 排序）。
  - `HomeOrderJvmTest` 增加中文拼音首字母/跳转用例；`LibrarySortJvmTest` 增加中文名按拼音排序用例；`tests/test_home_views.py` 的 Build all 源码断言同步 `t.shown()`。

## 冲突风险与同步预案
- 冲突风险：**high**。`Library`、`LibraryScanner`、`GameSheet`、`GameSettings` 系页面上游活跃文件；`HomeOrder`/`LibrarySort` 有 JVM 测试保护。
- 同步预案：上游合并后保留 `Title.zhName/shown()` 与 `Row.name()`/`rawName()` 逻辑；若上游新增名称比较/排序，保持 `LibrarySort` 的 `Locale.CHINA` Collator 与 `HomeOrder` 的拼音首字母回退；Find 仍同时匹配中英文名；不要把 `Title.name` 写回中文（内部路径、profile 匹配、前端图片匹配需要原始名）。
- 上游若自带中文名接入，以其实现为准并保留 `rawName()` 兼容搜索。

## 验证
- `scan_literals --working`：0 error / 0 warning。
- `run_gradle_compile.sh`：BUILD SUCCESSFUL（52s）。
- `tests.test_home_zh_names`、`tests.test_home_more`、`tests.test_home_filters`、`tests.test_library_walk`、`tests.test_library_settings_busy`、`tests.test_game_page`、`tests.test_p5_covers`、`tests.test_p5_regional`、`tests.test_game_search` 通过（JDK PATH 下 JVM 用例通过）。
- `tests.test_home_views` 适配：修复两个 P1 汉化遗留的既有失败——`test_one_bar` 改断言 `设置` 与 `更新`（P1 已汉化 Settings/Update），`test_jvm` 的 `HomeViewsJvmTest` 时长断言改为「3 小时 43 分钟 / 7 分钟 / 12 分钟」（`PlayLedger.text` 已中文化）；`test_build_all_only_with_something_to_build` 已适配 `t.shown()`。全部 `test_home_views` 测试通过。
- 真机验证由用户手动执行（路径见交付说明）。

## 回滚
- `git revert` 本批提交（Title.zhName/shown、Row.name/rawName、搜索双匹配、Collator、HomeOrder pinyin、显示点、测试/ADR）。

## 相关提交
- 模块 A 补漏：`ui: show Chinese game names on Home and sort/jump by pinyin`
