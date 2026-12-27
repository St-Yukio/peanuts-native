# ADR 0035: P5 后续小批：内置封面包 + 别名封面回落 + 游戏介绍

## 状态
active（2026-12-27）

## 批次与模块
P5-2 后续小批（内置封面资产）/ 模块 A（内置封面与游戏介绍数据）+ 模块 F（`Aliases.source` 封面回落）

## 上游基线
v0.2.3-1（cd676cc6d68df43675f784ad2942ad8f6ce42a57）

## 背景与动机
- 原版 0.2.3 仓库没有内置封面包：未安装游戏在「关于 › 游戏」和详情页只显示首字母方块，库里的游戏也只在 NSP/XCI/NUP 提不到图标时留空。
- 橙子版 c450 携带 `assets/covers/`（200 个 webp + `info.json`，约 4.5 MB）：未安装游戏的封面、详情页封面，以及 `info.json` 的「游戏介绍 / 玩法特色」文案；区域版没有自己封面时通过 `Aliases.source()` 回落到主 profile 的封面。
- P5-2 已落地 `RegionalResolver`/`Aliases`，本批按确认单独开 `mod/p5-covers` 完成封面包与别名回落；`info.json` 的「游戏介绍」一并通过（用户确认）。
- 封面包与 205 条目录对应：200 个 webp；缺封面的 5 款（`01001E9023920000`、`01004B10157F2000`、`010054B01AD92000`、`0100E8B028B54000`、`0100F3400332C000`）保持首字母方块（c450 原样）。

## 改动
- **资产**：从 c450 包复制 `assets/covers/` 到 `app/src/main/assets/covers/`（200 个 `.webp` + `info.json`，约 4.5 MB）；无 keys/固件/DLL。
- **`ui/GamePictures`**：新增 `public static Bitmap builtin(Context, String titleId)`：按 `{titleId, Aliases.source(titleId)}` 依次读取 `covers/<ID>.webp` 解码，找不到返回 null（别名封面回落核心）。
- **`ui/LibraryScanner.icon`**：在 `.nup`/NSP/XCI 都取不到图标（含 importer 不可用/缺 keys、direct 提取失败）时回落到 `builtin(c, t, out)`：候选取 `titleId`、`baseOf(titleId, ...)`、`Aliases.source(titleId)`，解码为 PNG 写入 `files/icons/<ID>.png`。
- **`ui/GameCatalogPage`**：
  - 未安装游戏封面由首字母方块改为「方块 + 后台加载内置封面」；已安装但 `files/icons` 与库封面都取不到时也回落到 `GamePictures.builtin`；
  - 新增 `writeUpOf` / `writeUp`：读取 `covers/info.json`（按 Title ID 查表），在详情页渲染「游戏介绍」（类型 `g`、描述 `d`）与「玩法特色」（`f` 列表），无数据时不显示该区；
  - 标题/封面 tile 继续使用中文名（`GameNames.catalog`）。
- **`ui/GamePage`**：保留图标解码失败时回落到 `GamePictures.builtin(a, titleId)`（含别名回落）。
- **`ui/AboutPage`**：卡片封面改为 `thumb(...)`：
  - 优先库封面，其次 `THUMB_CACHE` 缓存的内置缩略图；
  - 后台线程用 `builtinThumb` 对 `{titleId, Aliases.source(titleId)}` 的 webp 做边界采样（RGB_565，缩放到 44dp 目标像素）并 `PUi.tileIcon` 显示；
  - 带 `THUMB_LOADING`/`THUMB_MISSING`/`THUMB_RETRY`（最多 3 次、20s 退避）与 LRU 缓存（256 项），避免滚动时重复解码。
- **测试**：新增 `tests/test_p5_covers.py`（资产数量/完整性、目录与封面覆盖关系、5 个无封面 ID、`GamePictures/LibraryScanner/AboutPage/GameCatalogPage/GamePage` 接入与 `Aliases.source` 回落断言）。

## 冲突风险与同步预案
- 冲突风险：**med**。`AboutPage`/`GameCatalogPage`/`GamePage`/`LibraryScanner`/`GamePictures` 为上游活跃文件；`app/src/main/assets/covers/` 为纯新增资产。
- 同步预案：上游合并后保留 `GamePictures.builtin` 与三处回落；若上游将来自己引入 `assets/covers/`，以本批为基线保留别名候选并核对 `info.json` 字段 `g/d/f`；封面资产与目录条目由测试 `test_p5_covers` 保持完整性。
- `info.json` 是 c450 的中文文案表，无对应界面时也不影响启动；上游目录新增无封面条目时 `test_catalog_coverage` 会提示补齐或更新期望集合。

## 验证
- `python fork/tools/scan_literals.py --working`：0 error / 0 warning。
- `run_gradle_compile.sh`：BUILD SUCCESSFUL（49s）。
- `python -m unittest tests.test_p5_covers`：4 tests OK；`tests.test_p5_regional`、`tests.test_game_search`、`tests.test_docs_style` 通过。
- native APK（229 MB，含 `assets/covers`）构建成功；开发期已观察到关于页卡片封面与详情页「游戏介绍/玩法特色」渲染。后续真机验证由用户手动执行（路径见交付说明）。

## 回滚
- `git revert` 本批提交（删除 `assets/covers/`、`GamePictures.builtin`、`LibraryScanner.builtin`、`AboutPage` 缩略图、`GameCatalogPage` 封面/介绍、`GamePage` 回落、测试与 ADR）。

## 相关提交
- P5-covers：`ui/covers: add built-in cover assets, alias fallback and game write-ups`
