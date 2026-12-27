<!-- 本文件原在 fork/analysis/INVENTORY.md，2026-12-27 随复刻计划移入 fork/plans/2026-12-26-replication/ 并改名为 2026-12-26-INVENTORY.md（完整版，未精简，作为后续工作的依赖）。原始分析产物还依赖工作区中的 443.apk、原版 0.2.3 APK、反编译目录 apk_jadx/ / apk_jadx_official/ 等，见 fork/analysis/README.md。 -->

# 花生汉化版 c443 复刻清单（相对原版 0.2.3）

> 目的：把橙子版 `443.apk`（0.2.3c443，共存版，包名 `dev.nxnative.android.peanuts.co`）拆成可逐项实施的清单，后续按批次移植到原版仓库。
> 基线：原版 `PeanutsNative-0.2.3.apk`（tag `v0.2.3-1`）+ 仓库 `repo/`（注意：`main` 已前进到 12-26，**动手前应把仓库固定到 tag `v0.2.3-1`**，避免把上游新改动混进来）。
> 数据来源：两份 APK 逐文件对比 + jadx 反编译源码对比（`apk_jadx/` 橙子版 vs `apk_jadx_official/` 原版）。
> 配套附件：`inventory-files.tsv`（810 个文件逐行：状态/改动行/中文数/所属模块）、`inventory-new-classes.tsv`（65 个新类）。

---

## 0. 规模总览

| 层 | 原版 0.2.3 | 橙子版 c443 | 差异 |
|---|---|---|---|
| Java 文件（顶层类） | 740 | 810 | 244 个完全相同；**484 个有改动**（churn 54,099 行）；**65 个新类 + 17 个合成 lambda**（约 3.0 万行反编译代码） |
| 含中文字符串的文件 | 0 | 415 | 汉化覆盖面：整个 UI 层 |
| `classes.dex` | 5.44 MB | 6.24 MB | 5,012 类 → 5,650 类 |
| 原生库 | — | — | **仅 2 个实质改动**（`libnxhost.so`、`libnxlaunch.so`）；其余 12 个 `.so` 仅工具链版本差 |
| `assets/pack/tools.zip`（Python 工具+数据） | 2.1 MB | 99.4 MB | 与仓库对比：1673 同 / 10 个版本差 / **无 mod 专属脚本** → packer 侧几乎未改 |
| 资源与资产 | 768 条目 | 1009 条目 | 新增 245 文件、删除 4、改动 259（含 250 个仅资源 ID 重排的 xml） |

改动行统计口径：jadx 反编译源码去掉注释行后的 `difflib` 行级 churn；反编译会比原始源码啰嗦，但用于**相对比较与排序**是可靠的。

---

## 1. 功能模块清单（A–J）

| 组 | 功能 | 新类（个） | 直接引用到的文件数 | 关联 churn | 难度 | 说明 |
|---|---|---|---|---|---|---|
| **D** | 新版界面设计系统 | 12 | 172 | 41,945 | 高 | `design/DesignWidgets`(2598)、`HomeLayout`(1958)、`DesignChrome`、`DesignTokens`(被 164 文件引用!)、环形/开关行滚动条、首页规格；几乎所有 UI 文件都被重排 |
| **A** | 汉化与中文名 | 5 | 68 | 30,540 | 中（量大机械） | `ZhNames`(设置项中文名/说明)、`GameNames`(1047 行，被 63 文件引用)、`GameNamesAsset`、`NotesZh`、`ModNames`；415 个文件里有中文字符串 |
| **C** | WebDAV 云备份 + 双机同步 | 15 | 64 | 26,727 | 高 | `cloud/`(WebDavClient 1223、CloudSection、SaveCloud、DavAccount、CloudConfig、CheatSync、CheatMerge、BackupName)、`sync/`(SyncHub 2572、SyncPage 1392、SyncApply/Busy/Note)、`SaveVault`(1195)、`CloudCmd` |
| **F** | 构建 / 游戏库合并 / 区域版 | 10 | 40 | 22,953 | 中高 | `Originals`、`RegionalResolver`、`Aliases`、`GameListMerge`、`SyncKeys`、`SyncMerge`、`ThreeWay`、`BuildPort`、`ReadinessGate`、`KeyWrap`；`Prepare`、`PackService`、`DumpLayout` 等跟着改 |
| **H** | 纯净版 / 无媒体防护 | 3 | 26 | 21,110 | 中 | `PureMode`(11 行开关)、`NoMedia`、`NoMediaGuard`；影响 `Library`、`MainActivity`、`BuildService` 等多处 |
| **J** | 卸载 / 伴随版本 | 2 | 6 | 11,483 | 中 | `GameUninstall`(1205，卸载清单区分原件/存档/合集)、`CompanionVersions`(787) |
| **B** | 金手指 / Mod 在线获取与汉化 | 5 | 14 | 11,722 | 中 | `CheatFetch`(1282，在线获取+校验)、`CheatNames`(605，乱码/按键图标修复)、`ModFetch`、`CheatGuard`、`Pchtxt`；`CheatsPage`/`ModsTab`/`ModImporter` 大改 |
| **E** | HD 震动 / 手柄输入 | 8 | 15 | 8,248 | 中（含 C 层） | `HidRumble`、`PadChannel`、`PadHaptics`、`PadNodes`、`PadRumbleStatus`、`RumbleRule`、`StickKeyDriver`、`StickNav`；需配套改 `libnxlaunch.so`（JNI） |
| **I** | 网盘分享链接 | 3 | 8 | 5,887 | 低中 | `ShareLinks`、`ShareRemote`、`ShareTable`（夸克/115 双卡片、待验证标记、启动/打开时自动拉取 links.json） |
| **G** | 内置资产 | 2 | 8 | 5,322 | 低中 | `BuiltinAssets`(1009，解包内置固件/keys/driver/Lossless.dll)、`NupCache` |

> 列之间不是相加关系：多个组会改同一个文件（如 `MainActivity`、`Library`），归属按「引用了该组新类」判定，仅用于估算影响面。

---

## 2. 新增类逐个清单（65 个，按模块）

完整机器可读版见 `inventory-new-classes.tsv`。按行数排序的重点：

| 类 | 行数 | 职责（按方法名/字段判断） |
|---|---|---|
| `design/DesignWidgets` | 2598 | `SwitchStripView`/`SmoothCarouselStripView`/`CompactPager` 等新版自绘控件 |
| `sync/SyncHub` | 2572 | 双机/双版本同步中枢：apply、applyFromMate、appendLog、BuildLock |
| `design/HomeLayout` | 1958 | 首页布局：buildChipsBar、makeChip、lockScrollToViewport、alwaysChips |
| `sync/SyncPage` | 1392 | 同步页 UI：import/export、dirBytes、confirmImport |
| `mods/CheatFetch` | 1282 | 在线金手指获取：MainReader、CrossCheck、校验、失败分类 |
| `cloud/WebDavClient` | 1223 | WebDAV 协议客户端：GET/PUT/PROPFIND/分块、basic 认证、超时与限额 |
| `ui/GameUninstall` | 1205 | 卸载确认与清单：deletableOriginals、deleteListedSource、clearDownloads |
| `app/SaveVault` | 1195 | 存档保险库：adopt、bundles、applyConfig |
| `design/DesignChrome` | 1077 | 窗口 chrome/子栏/内容列的对齐与内边距 |
| `GameNames` | 1047 | 游戏中文名解析：byName、catalog、attach、indexZh、isRegion |
| `BuiltinAssets` | 1009 | 解包 assets/builtin 到应用目录：copyAssetIfMissing、crc、bundledDllCrc |
| `app/PadChannel` | 949 | 手柄震动通道：hid 节点、模块导出、prepare 阶段 |
| `app/StickKeyDriver` | 820 | 摇杆当方向键（dispatchKeyEvent/GenericMotionEvent 拦截） |
| `ui/CompanionVersions` | 787 | 伴随端/套件版本列表与管理 |
| `design/SwitchRowStripView` | 749 | 开关行滑动条控件 |
| `cloud/CloudSection` | 743 | 「设置›云备份」分区 UI 与操作流 |
| `design/RingCarouselStripView` | 725 | 环形轮播控件 |
| `mods/CheatNames` | 605 | 金手指名汉化：fixMojibake、icon、dict、foldAccents |
| `design/DesignTokens` | 548 | 尺寸/颜色/动画 token，被 164 个文件引用 |
| `build/Originals` | 546 | 原始游戏文件识别与可删判定（本体/升级档/DLC） |
| `build/RegionalResolver` | 514 | 区域版解析：familyIndex、matchByName、hasBuild |
| `mods/ModFetch` | 490 | 在线 Mod 获取/下载/校验 |
| `ui/ShareLinks` | 380 | 网盘链接表：fetch、drives、parse |
| `app/HidRumble` | 367 | 手柄 HD 震动：openNode、encodeRaw、ampCode（配套 JNI） |
| `build/Aliases` | 296 | 标题 ID 别名表（区域版回落） |
| `build/SyncMerge` | 277 | 同步合并 prefs/游戏列表 |
| `cloud/SaveCloud` | 255 | 存档云备份执行 |
| `mods/Pchtxt` | 247 | pchtxt → ips 转换（新格式支持） |
| `app/StickNav` | 231 | 摇杆导航方向/聚焦 |
| `app/PadRumbleStatus` | 227 | 震动模块状态/安装提示 |
| `app/PadNodes` | 222 | /dev 下 hid 节点扫描 |
| `cloud/CheatMerge` | 215 | 金手指文件三方合并 |
| `NoMediaGuard` | 211 | 阻止媒体扫描器把存档/工作目录收进相册 |
| `app/PadHaptics` | 183 | 手机自身马达的震动回放 |
| `sync/SyncBusy` | 182 | 同步互斥/提示 |
| `app/FocusPart` | 170 | 焦点框外形（圆/胶囊/矩形） |
| `cloud/DavAccount` | 162 | WebDAV 地址/路径解析与测试 |
| `ui/ShareTable` | 153 | 链接表解析与「待验证」行 |
| `app/CheatGuard` | 146 | 金手指导致失败启动的保护/回滚 |
| `cloud/BackupName` | 145 | 备份文件名时间戳/排序 |
| `NoMedia` | 141 | 无媒体目录判定 |
| `app/NupCache` | 141 | nup 文件缓存索引 |
| `ctl/CloudCmd` | 137 | ctl 远程控制云命令 |
| `app/RumbleRule` | 133 | 震动规则/静音/重绑 |
| `ui/FullBounds` | 123 | Drawable 全边界绘制（图标对齐） |
| `ui/BuildPort` | 121 | 构建管线端口/桩 |
| `mods/ModNames` | 117 | Mod 名称中文表 |
| `cloud/CloudConfig` | 111 | 云配置加密存取 |
| `ui/HomeSpec` | 111 | 首页尺寸规格 |
| `cloud/CheatSync` | 108 | 金手指云同步 |
| `build/GameListMerge` | 106 | 游戏列表合并/移除记录 |
| `ui/CoverRing` | 100 | 封面焦点环 |
| `ui/ShareRemote` | 92 | 远程 links.json 地址与校验 |
| `GameNamesAsset` | 91 | 读取中文名表 asset |
| `app/ZhNames` | 85 | 设置项中文名/说明/默认值/警告/选项 表 |
| `ingame/KeyWrap` | 77 | 游戏内菜单按键组合换行 |
| `update/NotesZh` | 76 | 更新说明中文化 |
| `launch/ReadinessGate` | 53 | 就绪检查首帧门 |
| `build/ThreeWay` | 45 | 三方合并通用算法 |
| `sync/SyncNote` | 45 | 同步结果提示文案 |
| `sync/SyncApply` | 38 | 应用同步包 |
| `ui/PanelRows` | 37 | 面板行名工具 |
| `build/SyncKeys` | 27 | 同步的 prefs key 清单 |
| `app/FocusRadius` | 23 | 焦点圆角计算 |
| `PureMode` | 11 | 纯净版开关（BuildConfig 级） |

合成 lambda 文件 17 个（`*$$ExternalSyntheticLambda*.java`）不需要单独移植，属于上面各类的匿名回调。

---

## 3. 重点改动文件（Top 40，按 churn）

| 文件（`dev/peanuts/` 下） | churn | +/− | 中文字符数 | 关联模块 |
|---|---|---|---|---|
| `ui/Library.java` | 5186 | +3172/-2014 | 2127 | A,C,D,H,J |
| `app/PackService.java` | 3442 | +2262/-1180 | 692 | A,C,F |
| `build/Prepare.java` | 2125 | +1022/-1103 | 2056 | F |
| `app/MainActivity.java` | 1762 | +1092/-670 | 3409 | A,B,C,D,E,F,G,H,I,J |
| `ui/GameSheet.java` | 1586 | +864/-722 | 3166 | A,D,I,J |
| `app/GameActivity.java` | 1520 | +928/-592 | 1080 | A,B,D,E,F,G |
| `mods/CheatsPage.java` | 1339 | +984/-355 | 1420 | A,B,D,H |
| `mods/ModsTab.java` | 1298 | +1097/-201 | 647 | B,D |
| `app/SidePanel.java` | 1287 | +926/-361 | 1589 | B,D |
| `ui/AboutPage.java` | 1206 | +896/-310 | 496 | A,D,F,I |
| `mods/ModImporter.java` | 1012 | +659/-353 | 356 | —（Mod 导入流程重写） |
| `mods/CheatFile.java` | 972 | +601/-371 | 205 | D |
| `ui/LibrarySettings.java` | 957 | +613/-344 | 2257 | C,F,H,J |
| `build/BuildService.java` | 880 | +479/-401 | 1784 | A,C,F,H |
| `build/BuildLogShare.java` | 842 | +489/-353 | 181 | —（构建日志分享） |
| `settings/ModsSection.java` | 787 | +557/-230 | 1292 | A,B,H |
| `app/R.java` | 779 | +397/-382 | 0 | 资源 ID 变化（不手改，随资源重生成） |
| `mods/ModImportUi.java` | 764 | +484/-280 | 329 | B,H |
| `app/GameSettings.java` | 687 | +345/-342 | 2178 | A,D |
| `ui/GameCatalogPage.java` | 667 | +433/-234 | 629 | A,D,I |
| `controllers/ControllersActivity.java` | 664 | +338/-326 | 1290 | D,E |
| `app/Rumble.java` | 658 | +598/-60 | 22 | D,E |
| `ui/BuildsPage.java` | 652 | +351/-301 | 975 | A,D |
| `ui/GamePage.java` | 574 | +394/-180 | 405 | A,D |
| `app/DumpLayout.java` | 489 | +325/-164 | 717 | F |
| `ingame/Rail.java` | 476 | +351/-125 | 28 | D,F |
| `ui/SetupPage.java` | 446 | +243/-203 | 1103 | C,D,G |
| `app/PadFocus.java` | 444 | +415/-29 | 0 | D,E |
| `app/InGamePanel.java` | 426 | +276/-150 | 322 | A,D |
| `ui/LibraryScanner.java` | 416 | +367/-49 | 18 | A,F |
| `build/Kits.java` | 402 | +270/-132 | 1296 | C |
| `online/NextendoText.java` | 386 | +190/-196 | 2030 | C |
| `build/ModBuildService.java` | 381 | +184/-197 | 114 | A,C |
| `app/SaveUi.java` | 376 | +226/-150 | 948 | A,C,H |
| `mods/CheatSources.java` | 367 | +352/-15 | 92 | 金手指源管理（新增收藏/删除源流程） |
| `app/Profile.java` | 365 | +342/-23 | 150 | F |
| `app/Lsfg.java` | 340 | +254/-86 | 231 | G |
| `ui/HomeShelf.java` | 326 | +241/-85 | 1 | D |
| `ui/SettingsPage.java` | 320 | +198/-122 | 137 | D |
| `app/TouchPage.java` | 309 | +153/-156 | 1563 | A,D |

其余 444 个改动文件的逐条数据在 `inventory-files.tsv`（按 churn 降序）。

---

## 4. 数据与资产清单（可原样搬运，不进代码）

### 4.1 新增（245 个文件）

| 路径 | 数量 | 大小 | 说明 / 去向 |
|---|---|---|---|
| `assets/cheats/` | 10 | 2.23 MB | **金手指/Mod 索引 + 中文数据表**：`cheat-index.tsv`(511KB)、`mod-index.tsv`(39KB)、`cheat-revs.tsv`、`mod-revs.tsv`、`db-rev.txt`、`zh-game-ids.tsv`(971KB)、`zh-game-names.tsv`(144KB)、`zh-mods.tsv`、`zh-names.tsv`(502KB)、`zh-words.tsv`(58KB)。原版 0.2.3 包**没有** `assets/cheats`；橙子版用它们支撑「在线获取金手指/Mod」（c424 起不再随包内置合集）及中文名 |
| `assets/covers/` | 202 | 4.53 MB | 未安装游戏的封面图（原版 0.2.3 包无 cover 资产） |
| `assets/profiles/` | 18（9 个游戏 × bin+seed） | 80 KB | 橙子版内置游戏表新增/差异 profile：`01001E9023920000`、`0100317013770000`、`01004B10157F2000`、`010054B01AD92000`、`01008D7016438000`、`0100CD4012DCA000`、`0100E8B028B54000`、`0100F3400332C000`、`0100FC60185AE000`（含 4 个亚洲版：空之轨迹FC/空之轨迹2nd/圣兽之王/P5R） |
| `assets/builtin/` | 8 | 47.1 MB | `Lossless.dll`、`drivers/Turnip_Adreno_Driver_T30_Mr_Purple_666_.zip`、`drivers/Turnip_Gen8_V39.zip`、`firmware-avatar.zip`、`firmware-fonts.zip`、`firmware-miimodel.zip`、`prod.keys`、`title.keys` —— **⚠ 含密钥/任天堂固件/第三方 dll，不能进公开仓库** |
| `assets/update/notes-zh/` | 4 | 18 KB | 中文更新说明（v0.1.10-1、v0.1.11-1、v0.2.0-1、v0.2.2.1-1） |
| `assets/quark.json` | 1 | 28 KB | 网盘链接表快照（云端源：`notEatOranges/peanuts-native@share-links/links.json`） |
| `assets/kits/mods/` | 1 | 48 KB | `modkit-0100152000022000-ctgpdx-dd1a12af20de.zip` |
| `assets/pad/` | 1 | 10 KB | `peanuts_pad_rumble-v3.1.zip`（新版震动模块） |

### 4.2 改动（非资源文件）

| 文件 | 原版 → 橙子版 | 说明 |
|---|---|---|
| `classes.dex` | 5.44 → 6.24 MB | 见模块清单 |
| 14 个 `.so` | 仅 `libnxhost.so`、`libnxlaunch.so` 有实质差异 | 其余 12 个为编译器/dotnet 版本差 |
| `assets/pack/tools.zip` | 2.1 → 99.4 MB | 打包了完整 games/ 数据；脚本与原版一致 |
| `assets/pack/python.zip`、`version.txt` | 大小不变/微变 | 随包 digest |
| `assets/advanced/advanced_settings.tsv` | +100 B | 新增开关说明行（DM_VK_UBWC_RAWVIEW 等） |
| `assets/fonts/nintendo_ext.ttf` | 同大小 CRC 变 | 按键图标字形扩充（方向/＋－/L3R3，对应 c443） |
| `assets/profiles/01003D100E9C6000.profile.bin` | 同大小 CRC 变 | 单个 profile 调整 |
| `res/cg.json` | 117.5 → 122.9 KB | 游戏目录中文名/分类数据 |
| `AndroidManifest.xml`、`resources.arsc` | 20.7→22.3 KB、35.4→36.3 KB | 新增 sync 组件/权限/queries 与 9 个资源，明细见 4.4 |
| `res/*.xml`（约 250 个） | 大小相同 CRC 不同 | **仅资源 ID 重排**，不是内容改 |

### 4.3 删除

`assets/kits/{history,index,manifest,patches-sha256}.tsv`（4 个）——橙子版去掉了随包 kits 索引（内置套件机制改了）。

### 4.4 资源级明细（apktool 2.12.0 解码 `res/` + `AndroidManifest.xml`，产物：`apktool_official/`、`apktool_443/`）

**res 文件树**：原版 333 个 → 橙子版 334 个；**新增 1 个文件、改动 4 个，其余全部一致**（此前 zip 层的「250 个 xml CRC 变」全部是资源 ID 重排导致的编译产物差异，源码级没有变化）。

| 文件 | 变化 | 内容 |
|---|---|---|
| `res/values/arrays.xml`（**新增**） | 2 个 string-array | `render_gfx`：质量优先 / 性能优先；`render_upscale`：原生 / 质量优先 / 均衡 / 性能优先 / 极限性能 |
| `res/values/strings.xml` | 改 | 原有 20 条全部译为中文；新增 7 条：`render_gfx_title`（画质档位）、`render_upscale_title`（放大质量）、`render_res_title`（分辨率）、`render_res_height`、`render_res_original`、`render_heavy`、`render_restart_note`（「此更改将在游戏重启后生效。」）；`app_name` → `Peanuts Native 汉化` |
| `res/values/colors.xml` | 改 | `ic_launcher_background`：`#ff1e5b3a` → `#fff2a03d`（应用图标背景改橙色） |
| `res/values/public.xml` | 改 | 无删除；**新增 9 个资源**（2 个 array + 7 个 string），其余 ID 整体重排 → 对应 `R.java` +397 行，R.java 不需手改 |
| `res/raw/peanuts_games.json` | 改 | 117,510 → 122,910 B（内置游戏目录数据，对应 `res/cg.json` 在 APK 里的路径；改动内容与 `assets/quark.json` 属同一批游戏条目） |
| 其余 `res/layout`、`drawable`、`mipmap`、`values/styles`、`themes` 等 | 无改动 | — |

**AndroidManifest.xml**（在包名重命名 `.co` 之外的实质新增）：

- 权限：新增 `dev.peanuts.sync.permission.PAIR`（signature）及其 `uses-permission`；
- `<queries>`：`package dev.nxnative.android.peanuts`、`com.antutu.ABenchMark`，`intent ACTION dev.peanuts.sync.action.APPLY`（给双版本同步与纯净版安兔兔包名版用）；
- 新增 Activity：`dev.peanuts.sync.SyncPage`（label「双版本同步」，`Theme.Peanuts`）、`dev.peanuts.sync.SyncApply`（exported、`PAIR` 权限、`noHistory`、`Theme.Peanuts.Share`、intent-filter `dev.peanuts.sync.action.APPLY`）；
- 其余 provider authority / activity-alias / scheme 前缀均随包名改为 `dev.nxnative.android.peanuts.co.*`；
- 包名：`dev.nxnative.android.peanuts.co`；`versionCode 443`，`versionName 0.2.3`（版本号显示由代码里的 c 号负责）。

**结论**：资源层的搬移量很小（1 个 arrays.xml + strings.xml 20 条译文/7 条新译 + 1 个颜色 + games.json + Manifest 的 sync 组件/权限/queries），真正的体量在 Java 层与数据表。

---

## 5. 原生库改动（2 个 .so）

| 库 | 大小变化 | 证据 | 对应功能 | 复刻方式 |
|---|---|---|---|---|
| `libnxhost.so` | 9,928,440 → 9,930,328（+1.9 KB） | 新增字符串 `[dm] amiibo: fresh scan: the game's writes are answered but not kept`、符号 `nxhost_rumble_raw_callback` | **amiibo 无限使用**（每次扫描当全新标签读给游戏；写入应答但不落盘） | 在 `engine/host` 的 amiibo 服务里加「fresh scan」模式（按 AmiiboTag 的扫描计数/写入路径改），由设置开关传入；对照原版源码写，用 Ghidra 定位改动函数 |
| `libnxlaunch.so` | 60,064 → 60,992（+0.9 KB） | 新增 JNI `Java_dev_peanuts_app_Native_setHdRumbleListener`、`onHdRumble` | **手柄 HD 震动**（Java 侧 `HidRumble` 通过此回调收震动包） | 在 `app/host` 启动桥加 JNI 回调 + 原生 rumble 包回调，配套 `app/host` 的 rumble 输出改道 |

其余 `.so`（`libdmsh_xlate`、`libdmsh_spvn`、`libpeanuts_pack`、`libnxpack` 等）的字符串差异只有编译器版本（如 `clang 19.0.1`、`.NET 10.0.15.x` 与 `10.0.16`），判定为构建环境差异、非功能改动。

---

## 6. 版本演进（54 个 c 版本，233 条日志）

可用于排「先做哪个功能」的参考时间线（橙子版自身从 0.2.1c343 起步）：

| 版本区间 | 日期 | 主题 |
|---|---|---|
| `0.2.1c343–c358` | 12-15 ~ 12-16 | 手柄金手指快捷键、HD 震动模块准备、UBWC 开关、金手指快捷键自定义、新收录约 20 款游戏、高级页汉化 |
| `0.2.2.1c359`（0.2.2 系列起点） | 12-16 ~ 12-17 | **一键导出/导入全部存档、WebDAV 云备份**、金手指启动误判修复 |
| `c362–c384` | 12-16 ~ 12-17 | 大面积汉化、WebDAV 云备份上线，游戏内存档「备份并命名」 |
| `c388–c414` | 12-19 ~ 12-20 | **网盘分享双卡片（夸克/115）**、手柄震动修复、卸载安全修复、封面修复、分享上下架与更新 |
| `c417–c435` | 12-21 ~ 12-24 | 卸载确认框橙子版、异度神剑2 区域版适配、纯净版（普通/共存）、**金手指改在线获取**（移除内置合集）、网盘链接自动更新、上游 0.2.2.1 稳定性跟进 |
| `0.2.3c440–c443` | 12-25 ~ 12-26 | 上游 0.2.3 跟进、**amiibo 无限使用**、快捷菜单 amiibo 页精简、金手指中文名修复、亚洲版内置（4 款）、报错汉化、构建进度/历史修复 |

类型分布（233 条）：修复 95、说明 20、汉化 16、新增 13、调整 10。👉 说明「功能新增」集中在 6 个时间点，其余多数是修 bug 与汉化，可按功能模块整体移植，不必按版本逐个追。

---

## 7. 建议的复刻批次

> 原则：先拿「数据/资源 + 独立小功能」建立可跑通的移植流程，再碰动全局的 UI/构建/同步。每批都以「原版 `repo/` 能编译 + 原版测试通过 + 目标功能真机/模拟器验证」为完成标准。

| 批次 | 内容 | 涉及 | 预估性质 | 验收 |
|---|---|---|---|---|
| **P0 基线** | 仓库已固定在 tag `v0.2.3-1`、`repo/` 当前分支 `mod/c443`；改造 `app/build.gradle` 的 `nxAppId` 拼接以得到 `dev.nxnative.android.peanuts.yukio`；补 NDK 28.2 / CMake 3.22.1 / packer stage（`D://Android//sdk` 已有 SDK 与 NDK 27.2，见风险 6） | 环境 | 必做前置 | `./gradlew apk` 产出可安装的共存包 |
| **P1 纯数据** | 搬 `assets/cheats/zh-*.tsv`、`zh-game-*`、`quark.json`、`res/cg.json`、`assets/covers/`、9 个新 profile（18 个文件）；先不做 `builtin/`（含 keys 固件，需你单独决定放不含 keys 的版本或不放） | A、I 的数据面 | 低 | 应用能读到中文名/封面/链接数据 |
| **P2 独立小功能** | ① amiibo 无限使用（Java `AmiiboTab`/`AmiiboStore` + `libnxhost` fresh scan）；② HD 震动（`HidRumble`/`PadChannel`/`RumbleRule` + `libnxlaunch` JNI）；③ 金手指名识别修复（`CheatNames`、`zh-names/zh-words`）＝**已完成于 P4-1（ADR 0032）**；④ 构建进度条修复（inventory 初估 `PackService`/`Prepare`/`BuildService` 局部）＝**已完成于 P5-3（ADR 0037，实际改 `BuildTime`/`BuildPercent`/`BuildHistory`/`BuildPipeline`/`BuildService`/`BuildSteps`，`Prepare`/`PackService` 原已有 `done/total` 上报无需改）** | E、B、F 局部 | 中 | ①、② 待做；③、④ 已分别由 P4-1、P5-3 覆盖，勿重复立项 |
| **P3 汉化层** | `ZhNames`、`GameNames`、`NotesZh`、`ModNames` + 415 个文件中的中文字符串替换（可用脚本从橙子版源码提取「英→中」对照表批量生成候选，再人工校对） | A | 大但机械 | UI 全中文、中文游戏名生效 |
| **P4 金手指/Mod 与网盘** | `CheatFetch`/`ModFetch`/`Pchtxt`/`CheatGuard`/`CheatSources` + `ShareLinks`/`ShareRemote`/`ShareTable` + `CheatsPage`/`ModsTab` 改造 | B、I | 中大 | 在线获取、双卡片网盘、待验证标记 |
| **P5 构建/卸载/纯净版** | `Originals`/`RegionalResolver`/`Aliases`/`GameListMerge`/`GameUninstall`/`PureMode`/`NoMediaGuard`/`BuiltinAssets` | F、G、H、J | 中大 | 区域版回落、卸载清单安全、纯净版开关 |
| **P6 大型功能** | WebDAV 云备份 + 双机同步（`cloud/`+`sync/`+`SaveVault`）；新版设计系统（`design/` 12 个类 + 172 个 UI 文件） | C、D | 很大 | 云备份/同步可用；新 UI 与原版视觉对齐 |
| **P7 收尾** | 橙子版更新源/关于页/版本号、文档与测试、打包 | — | 小 | 发布版 APK |

---

## 8. 风险与红线

1. **`assets/builtin/` 里的 `prod.keys`、`title.keys`、任天堂固件 zip、`Lossless.dll`**：原版仓库 `AGENTS.md` 明确禁止入库（密钥/游戏文件/`.dll`），复刻时只能做成「用户自行提供」或引导用户从自己主机转储，不能直接拷贝。
2. **GPL-3.0**：橙子版整体为 GPL-3.0-or-later；反编译属演绎，复刻版发布需同样 GPL 并保留声明，且不得声称与上游作者有关。
3. **反编译产物不能直接提交**：jadx 风格与原版不符（无注释、lambda 名、`R.java` 全改），应以原版源码重写补丁并跑 `scripts/pr_ready.py` / 测试。
4. **基线与上游**：原版 `main` 在 0.2.3 之后还在动（games 目录重组等），固定 tag 再做，否则会混入无关差异（顺带说明：橙子版 `tools.zip` 里有 597 个 `games/` 文件不在当前 main 工作树，属发布版与 main 的出入，不是橙子版做的）。
5. **橙子版是「共存版」**（包名后缀 `.co`）：签名与包名不是 `dev.nxnative.android.peanuts`。**已定决策**：复刻版共存包名 = 原版包名 + `yukio`（`dev.nxnative.android.peanuts.yukio`），在 P0 通过调整 `app/build.gradle` 的 `nxAppId` 拼接逻辑实现（现有机制 `-PnxAppId` 会替换整段后缀，得到的是 `dev.nxnative.android.yukio`，不满足「原版包名 + yukio」，需要小改）；签名用自建 key。
6. **本机缺 Android 构建环境**：`ANDROID_HOME` 为空，没有 SDK/NDK；到 P0 需要先装（或确认只做代码/测试不打包）。
7. **网盘链接表**是作者个人账号的分享（`links.json` 注明），复刻版若直连该地址属于依赖他人资源，需自行决定数据来源。

---

## 9. 方法备注

- `apk_jadx/` 含 13 个反编译报错的类（占比 0.2%）；涉及这些类时需用 jadx 单独重试或改参数（`--show-bad-code`）核对。
- `tools.zip` 对比方法：解包后与 `repo/` 同名文件逐字节比对。
- 资源对比已用 apktool 2.12.0（`-s --no-assets`）解码后做内容级对比，结果见 4.4；产物 `apktool_official/`、`apktool_443/`。
- 本清单所有数字可在 `inventory-files.tsv`（文件级）与 `inventory-new-classes.tsv`（类级）复算。
