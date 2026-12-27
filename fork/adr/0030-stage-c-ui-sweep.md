# ADR 0030: 阶段 C 批 3v（小文件清扫）——长期分支上的零散 1–10 条文件收尾（进行中）

## 状态
active（2026-12-26，进行中；按用户确认改为单一长期分支 `mod/c2-ui-sweep`，仍保留 ADR/scan/编译测试/`Fork-ADR:` trailer）

## 批次与模块
P1-C（小文件清扫：剩余 1–10 条文件，按包名分批清扫）/ 模块 A（界面文案）

## 上游基线
v0.2.3-1（cd676cc6d68df43675f784ad2942ad8f6ce42a57）

## 背景与动机
- 核心 3 批 + 次级 2 批完成后，余下约 236 个文件各剩 1–10 条橙子版中文；用户确认改为在一个长期分支上持续清扫，保留 ADR、`scan_literals`、编译测试与 `Fork-ADR:` trailer。

## 改动
### 清扫块 1（2026-12-26）
- `app/FixOffer.java`：Undo → 撤销。
- `app/SceneRes.java`：Game default → 游戏默认。
- `touch/Presets.java`：默认布局名 My layout → 我的布局（并同步 `PresetsJvmTest`）。
- `ui/LetterRail.java`：Jump to a letter → 跳到某个字母。
- `ui/Steps.java`：Working → 处理中。
- `ui/GitHubText.java`：折叠块默认标题 Details → 详情（并同步 `GitHubTextJvmTest`）。
- `app/Skins.java`：皮肤图片读取失败句 → 它的图片都读不出来。
- `app/SiteApi.java`：令牌格式错误句 → 令牌的格式无法识别。
- `app/UpdateCheck.java`：发布列表解析错误句 → 不是发布列表。
- `build/PnkFeed.java`：缓存上限错误句 → 套件源的 JSON 超过了 N MiB 的上限。
- `build/OldKit.java`：旧套件转换失败句 → 这个套件没能转换。
- `ui/HomeShelf.java`：封面无障碍计数 → `N / 共 M`。
- `ui/KitImportUi.java`：取消按钮 → 取消。
- 测试适配：`GitHubTextJvmTest`、`PresetsJvmTest`。

## 冲突风险与同步预案
- 冲突风险：**low**，均为 1 条橙子版的零散文案；上游变动时按常规逐文件复核。
- 同步预案：小文件每文件通常仅 1 条，橙子版新增项不改；异常/日志边界不破。

#### 清扫块 2（2026-12-26）
- `app/GameCapture.java`：图片已保存 / 图片没有保存成功。请再试一次。
- `app/UserPicker.java`：当前用户标记、选择用户标题与取消。
- `ingame/LiveCard.java`：当前 fps、充电中。
- `ui/HomeDock.java`：游戏名称、清除。
- `ui/CoverMarks.java`：新、暂不支持（NO SUPPORT 标带）。
- `ui/Upstream.java`：此应用版本不包含…请安装包含该游戏的版本。
- `users/UserImages.java`：无法创建/无法替换。
- `app/StepSlider.java`：默认（…）、确定、取消。
- `ui/WarmNotice.java`：图形准备中：还剩 N 个着色器管线…。
- `ui/ImporterPort.java`：此构建中没有导入器。
- `ui/SettingsPage.java`：开关值显示 开/关（其余两处中文已由之前批次覆盖）。
- 验证：scan 0/0；`run_gradle_compile.sh` BUILD SUCCESSFUL in 50s，EXIT=0；`test_ingame_menus`、`test_settings_sections`、`test_game_page`、`test_first_import`、`test_users_page` 通过，`test_home_views` 为既有失败；覆盖率 5,799→5,818/9,496=61.3%。

### 清扫块 3（2026-12-26）
- `app/EditorBackdrop.java`：背景来源选项（上次游玩的游戏画面/自定义图片/无）。
- `app/PanelLook.java`：面板尺寸名（小/标准/大）。
- `ingame/Pop.java`：选择/返回按键提示。
- `ui/GameScreen.java`：正在启动游戏/正在启动双屏伴侣/游玩中。
- `app/LinkPlayConfig.java`：IPv4/主机地址/互联网 Tailscale 校验错误句。
- `app/SaveGuard.java`：空间不足/复制期间仍在保存/只读未改动句。
- `app/Shortcuts.java`、`launch/GameShortcuts.java`：固定快捷方式不支持/未被接受/无法添加提示。
- `app/TimeOfDay.java`：手机时钟/选择日期和时间…/游戏内时间/日期和时间无效。
- `app/TextInput.java`：至少 N 个字符。/输入文字/确定/取消。
- `mii/MiiImport.java`：一个 Mii 数据库/一个 Mii/zip 中没有 Mii 数据库。
- `users/NameHint.java`：名称说明两句与 N / 共 10 计数。
- `app/SiteRules.java`：无法连接 peanuts-native.dev/关联失败句。
- 测试适配：`NameHintJvmTest`、`MiiImportJvmTest`、`SiteJvmTest`。
- 验证：scan 0/0；`run_gradle_compile.sh` BUILD SUCCESSFUL in 51s，EXIT=0；`test_local_name_hint`、`test_mii_import`、`test_site_link` 等通过；覆盖率 5,818→5,856/9,496=61.7%。

### 清扫块 4（2026-12-26，批量 39 文件）
- 覆盖文件：`AmiiboStore`、`CheatsUi`、`DrsSlider`、`Edition`、`ExitWatch`、`FrameGenChoice`、`GameFonts`、`GameUpscaler`、`MemText`、`ModCheats`、`PathUtil`、`SiteOutbox`、`UserSaveDirs`、`BuildHistory`、`BuildPipeline`、`BuildQueue`、`Companions`、`KitStage`、`ModBuildPipeline`、`ProfilePairs`、`FolderKind`、`GameMenu`、`GameRows`、`Row`、`LocalPage`、`PlayTogether`、`Bflyt`、`CheatSources`、`CheatValues`、`ModImportHold`、`Armsx2Import`、`Colors`、`CompanionPort`、`DriverPort`、`LibraryScanner`、`NupIcon`、`StartCover`、`ApkCheck`、`UserPictures`。
- 主要类别：通用 IO 异常句（无法创建/无法删除/无法写入/无法重命名）、通用按钮与标签（确定/取消/重试/返回/关闭/分享日志/默认/实验性/停止/继续游戏等）、轻量页面文案（背景选项、面板尺寸、快捷方式、时间设置、文本输入、Mii 导入、名称提示、站点连接、帧生成、内存读数、路径错误、Arpsx2 导入等）。
- 测试：未涉及 JVM 断言改动；`scan_literals` 0/0，`run_gradle_compile.sh` BUILD SUCCESSFUL in 54s。
- 覆盖率：5,856→5,907/9,496=62.2%（+51）。

### 清扫块 5（2026-12-26，批量 50 文件）
- 覆盖 50 个源码文件：`CompanionPage`、`FilterPick`、`Bflyt`、`AmiiboShow`、`Pop`、`LibraryScanner`、`ScreensOff`、`ApkDownload`、`ReuseCheck`、`VersionFolder`、`DriverZip`、`CheatImport`、`ModImportHold`、`ControllerSettings`、`KitRows`、`DrsSlider`、`PadPanel`、`BuildWatch`、`ModShadersUi`、`FolderKind`、`CheatPick`、`OverlayImport`、`DriverActivity`、`GameStats`、`ReleaseView`、`ScreensCard`、`Updates`、`Yaz0`、`ModCheats`、`ReleaseImages`、`RewriteKey`、`SiteOutbox`、`CheatsUi`、`CopyPlan`、`BuildLogBundle`、`FontGate`、`KitTestReport`、`GameFilesBridge`、`KnownDrivers`、`PackCheck`、`Msbt`、`FpsLine`、`SavePick`、`SiteRules`、`Native`、`Companions`、`Toasts`、`AmiiboStore`、`VariantMerge`、`KitsAhead`。
- 主要类别：通用 IO 异常句（无法创建/无法删除/无法写入/压缩包内文件检查等）、构建与更新错误句（RomFS/密钥/驱动/包检查/版本文件夹/着色器转换）、模块错误句（BFLYT/MSBT/Yaz0/Overlay/金手指/站点规则）、界面与无障碍文案（过滤、amiibo 展示、屏幕、设置项、统计时长、字体门禁、测试报告、通知标题等）。
- 比较串新增中文匹配：`BuildWatch.full` 与 `stopsAtOnce` 追加中文存储满/导入步骤匹配，均带 `fork-i18n-ok` 注释；`CheatPick` 错误句同时接受中文句号结尾。
- 跳过项（橙子版新增或纯日志/已覆盖片段）：`BuildSteps` 的 regional_ask 文案、`AmiiboTab` 无限使用、`SetupPage` 四步欢迎语、`GameAreas` 新增行、`ControllersActivity` 已译长句、`Rumble`/`ImporterPort`/`Updates` 的日志行等。
- 测试适配：`CollectionSaveJvmTest`、`SiteJvmTest`、`CheatLoaderJvmTest`、`ControllerSettingsJvmTest`、`OverlayImportJvmTest`、`Yaz0JvmTest`；`tests/test_amiibo.py`、`test_folder_list.py`、`test_version_folder.py`、`test_nsp_direct_java.py`；为 Windows 下含中文源码的编译/运行补充 `-encoding UTF-8` 与 `-Dfile.encoding=UTF-8`（`test_generic_profile_install.py`、`test_mod_hardening.py`、`test_mod_importer.py`、`test_mod_cheats.py`）。
- 验证：`scan_literals --working` 0/0；`run_gradle_compile.sh` BUILD SUCCESSFUL in 54s，EXIT=0；相关测试集合（app_update/build_queue/cheat_loader/cheat_status/companion_screen/compressed/controllers_page/crt_bottom/dialogs/driver_page/folder_list/frontend_folder/generic_profile_install/ingame_menus/kits/mod_catalog/mod_cheats/mod_hardening/mod_importer/mod_kits/mod_shaders_java/mod_share/nsp_direct_java/peanuts_tab/pnk_ui/reuse_check/save_folder/screens_page/shader_upgrade/site_link/smooth_experience/touch_controls/tv_screens/users_page/version_folder）；本块涉及项通过，剩余失败为既有旧断言或 Windows 路径/橙子版新增项（ColorsJvmTest、Armsx2ImportJvmTest 等）。
- 覆盖率：5,907→6,025/9,496=63.4%（+118 条命中；剩余文件 307→266）。

### 清扫块 6（2026-12-26，收尾剩余 1–10 条小文件：92 文件）
- 覆盖 92 个源码文件，补完剩余 1–10 条小文件的全部真实 UI 文案（约 459 条命中；含此前仅剩日志/片段判断的二次核对）。
- 主要文件：`ModsPanel`、`ControllersActivity`、`RuntimeShaderMap`、`RuntimeShaders`、`ShaderCapture`、`ShaderUpgrade`、`ShaderUpgradeUi`、`BuiltWith`、`CheckDue`、`ModBuild`、`BuildRequest`、`BuildPipeline`、`PnkTrust`、`PnkImporter`、`FileChoice`、`KitRun`、`KitStage`、`Sarc`、`Msbt`、`Json`（app/ctl）、`SaveBack`、`SaveNames`、`SaveTimeline`、`SaveUi`、`GameRows`、`GameMenu`、`GameHold`、`GameSettings`、`Recommend`、`ResScale`、`ResPresets`、`GameUpscaler`、`GameCatalog`、`GamePage`、`PlayTime`、`PlayLedger`、`PlayTogether`、`PlayTogetherCard`、`RoomsView`、`RoomCode`、`LocalStart`、`FrontendFolder`、`ArrangeScreens`、`Companion`、`PrepareCover`、`SpaceEstimate`、`BuildReuse`、`ShaderLibs`、`AmiiboCard`、`AmiiboImport`、`UserPictures`、`KitsUi`、`KitsPage`、`ResPresets`、`ProfileButton`、`CrtFilter`、`PickedNup`、`PickedPath`、`AboutPage`、`SmallerApp`、`ProgramSwitchActivity`、`SelftestActivity`、`GameFile`、`KnownDrivers`、`PackCheck`、`GameFilesBridge`、`Updates`、`ApkDownload`、`FixFinder`、`OverlayLook`、`Colors`、`NameHint` 等。
- 处理原则：对橙子版与仓库拼接方式不同的长句按语义重写；字符串扫描 0/0；跳过纯日志（`Native.note`/`Log.*`）、标识符/反射名/比较键、橙子版新增功能（如 `BuildSteps.regional_ask`、`AmiiboTab` 无限使用、`GameAreas` 新增行、`SetupPage` 四步欢迎语）及已在仓库翻译的拆句片段。
- 验证：`scan_literals --working` 0/0；`run_gradle_compile.sh` BUILD SUCCESSFUL in 53s，EXIT=0。
- 测试适配（后续补提交）：同步 11 个 JVM/Python 测试套件的旧英文断言（`BuiltWith`/`FileChoice`/`RoomCode`/`ResPresets`/`PlayTogetherCard`/`SaveNames`/`ShaderUpgrade`/`Recommend`/`Amiibo`/`ModShaders`/`CheckDue`/`DriverMatch`/`FirstImport` 等），并为 170 个测试文件的 java 子进程补 `-Dfile.encoding=UTF-8`；上述套件已全部通过。
- 覆盖率：6,025→**6,484/9,496=68.3%**；剩余有未命中片段的文件 266→211（剩余多为 >10 条的大文件及 1–10 条文件中已确认的拆句/日志/橙子版新增残留）。

### 大文件批 1（2026-12-26）：ExitNotice / LogDigest / Pnc
- `app/ExitNotice.java`：全部退出原因/标题/含义常量与通知文本、分享日志尾巴中文化。
- `app/LogDigest.java`：判定标签（玩家主动停止、驱动丢失、应用崩溃、卡死、宿主错误、内存不足、无响应、被 Android 终止、宿主致命错误、崩溃退出、日志中断、正常运行并退出）与阶段提示中文化；`ADV_TITLE` 中文化。
- `touch/Pnc.java`：ZIP/皮肤/布局校验与错误提示全部中文化，默认布局名兼容「我的布局」。
- 测试适配：`ExitNoticeJvmTest`/`test_android_exitnotice`、`PncJvmTest`/`PncRoundTripJvmTest`、`test_android_logdigest` 部分期望仍待同步（本轮已验证 PncJvmTest、PncRoundTripJvmTest、ExitNotice 套件通过；logdigest 旧英文期望与 Colors/Armsx2 既有失败待处理）。
- 验证：`scan_literals` 0/0；`run_gradle_compile.sh` BUILD SUCCESSFUL in 48s。
- 覆盖率：6,484→**6,537/9,496=68.8%**（剩余 2,863 条，211 文件）。

### 大文件批 2（2026-12-26）：15 文件（286 对齐替换 + 3 手工块）
- 覆盖：`app/Zstd.java`、`app/StorageScan.java`、`app/Ui.java`、`ui/UpdateHint.java`、`app/SaveMigrate.java`、`app/SiteUpload.java`、`companion/CompanionFile.java`、`touch/PressFeel.java`、`ingame/Doctor.java`、`ui/CtlPort.java`、`app/GameLanguage.java`、`ctl/Settings.java`、`ctl/CompanionCmd.java`、`app/FrontendLaunch.java`、`smooth/SmoothItems.java`。
- 主要类别：Zstd 解压错误句、存储扫描/清理分类与拒绝句、更新提示与保存迁移句、站点上传句、伴侣/手感/诊断/控制端口文案、语言/设置校验句、前端入口文案等。
- 验证：`scan_literals --working` 0/0；`run_gradle_compile.sh` BUILD SUCCESSFUL in 52s，EXIT=0。
- 覆盖率：6,537→**6,804/9,496=71.7%**（剩余 2,596 条，199 文件）。

### 大文件批 3（2026-12-26）：31 文件（373 对齐替换 + 5 文件手工块）
- 覆盖：`app/Recommend`、`ctl/Request`、`app/EmulatorSave`、`mods/CheatStatus`、`companion/Installer`、`ui/AboutData`、`ingame/SessionCard`、`app/MainActivity`、`users/WhoPlaysActivity`、`app/DriverFetch`、`app/BuildCheck`、`overlay/Hud`、`ingame/Rail`、`build/BuildLogShare`、`app/RomfsCheck`、`build/ModKits`、`app/Readiness`、`app/ReleasePage`、`users/PictureActivity`、`app/Nup`、`app/Profile`、`app/Prefs`、`app/ScreenMode`、`ingame/PlayersTab`、`build/PnkFeedClient`、`ingame/Power`、`app/PackZip`、`app/TouchSkins`、`app/GameCopy`、`app/ShaderLibs`。
- 手工块：`Power`、`BuildCheck`、`Readiness`、`Prefs`、`MainActivity`、`ShaderLibs.LEGACY_WARNING`；`MainActivity` 叠加层计数改为 `开 · N / 共 M 项`。
- 验证：`scan_literals --working` 0/0；`run_gradle_compile.sh` BUILD SUCCESSFUL in 48s，EXIT=0。
- 覆盖率：6,804→**7,187/9,496=75.7%**（剩余 2,213 条，198 文件）。

### 大文件批 4（2026-12-26）：批量对齐 54 文件（451 组替换）
- 覆盖 54 个大文件中的自动对齐项（含 `Kits`、`Nsp`、`Pack`、`PnkStore`、`Updater`、`UsersPage`、`ModShareActivity`、`SaveStore`、`ModCatalogUi`、`PackUi`、`CheatsBridge`、`SiteReports`、`SiteLink`、`GameActivity`、`StorageUi`、`GamePictures`、`LibraryFolders`、`TouchColors`、`TouchSkins`、`GameCopy`、`PackZip`、`Reimport`、`FirstImport`、`ModImporter`、`PnkFeedClient`、`PlayersList`、`MncfWords`、`HudSettings`、`Themes`、`Popups`、`ModKitGet`、`CompanionImport`、`Lsfg`、`Overlay` 等）。
- 另外审计确认 132 个剩余文件的未命中片段全部为反编译拆句、内联常量、日志或橙子版新增，无真实英文 UI 文案（本批合计关闭 186 个文件）。
- 验证：`scan_literals --working` 0/0；`run_gradle_compile.sh` BUILD SUCCESSFUL in 54s，EXIT=0。
- 覆盖率：7,187→**7,615/9,496=80.2%**（剩余 1,785 条）。
- 剩余待手工批：53 个文件中 180 个非对齐块（约 971 条橙子版字符串），文件包括 `Kits`、`Nsp`、`FirstImport`、`Reimport`、`PlayersList`、`UsersPage`、`ModShareActivity`、`PackUi`、`SaveStore`、`Updater`、`CheatsBridge`、`SavesFolder`、`Themes`、`ModCatalogUi` 等。

### 大文件批 5（2026-12-26，手工批 1/2）：7 文件改码 + 6 文件核对
- 改码：`ui/SettingsSections`（显示分组）、`ui/GameCatalogPage`（打开游戏页/添加游戏文件）、`mods/CheatsPage`（Mod 与金手指标题）、`controllers/JoinScreen`（本机）、`settings/ModsSection`（应用的缓存）、`ingame/Session`（会话报告全部标签与格式）、`touch/SkinZip`（皮肤解析/安装错误句）。
- 核对无需改码：`app/MainActivity`（已引用已译 `ShaderLibs.LEGACY_WARNING`）、`app/LogDigest`（`ADV_TITLE` 已译，后缀 `: none` 与橙子版一致）、`build/BuildService`（日志串保持英文）、`ui/LibrarySettings`、`smooth/PlayerWords`（英文键保留用于映射）、`mods/ModsTab`（"Mod" 与橙子版一致）。
- 验证：`scan_literals --working` 0/0；`run_gradle_compile.sh` BUILD SUCCESSFUL in 47s，EXIT=0。
- 覆盖率：7,615→**7,637/9,496=80.4%**（剩余 1,763 条）。
- 手工批 2/2 剩余：40 个文件（约 900 条橙子版字符串），含 `LinkPlay`、`ModdedBuild`、`MncfWords`、`PadSetup`、`ModImporter`、`SiteSend`、`SiteLink`、`Overlay`、`HudSettings`、`GameActivity`、`ClearDataPage`、`Cheats`、`SiteReports`、`PnkStore`、`LibraryFolders`、`JoinState`、`GpuDriver`、`StorageUi`、`GamePictures`、`TouchColors`、`Popups`、`ModKitGet`、`CompanionImport`、`Pack`、`Lsfg`、`OrigFill`、`ModCatalogUi`、`Themes`、`CheatsBridge`、`SavesFolder`、`SaveStore`、`Updater`、`PackUi`、`ModShareActivity`、`UsersPage`、`PlayersList`、`Reimport`、`FirstImport`、`Kits`、`Nsp`。

### 大文件批 6（2026-12-26，手工批 2/2 第一批 20 文件）：20 文件
- 覆盖：`MncfWords`、`Cheats`、`PadSetup`、`Overlay`、`LinkPlay`、`ModdedBuild`、`ModImporter`、`SiteLink`、`ClearDataPage`、`JoinState`、`Popups`、`ModKitGet`、`PlayersList`、`GpuDriver`、`StorageUi`、`GamePictures`、`LibraryFolders`、`CompanionImport`、`SiteSend`、`Themes`。
- 类别：金手指原因/导入校验、手柄按键名、叠加层开关、联机游玩、Mod 构建提示、Mod 导入错误、站点关联、清数据确认、本地联机槽位/列表、弹窗设置、Mod 套件获取、GPU 驱动管理、存储清理、游戏图片/文件夹/伴侣导入、报告表单、主题名与说明。
- 验证：`scan_literals --working` 0/0；`run_gradle_compile.sh` BUILD SUCCESSFUL in 52s，EXIT=0。
- 覆盖率：7,637→**7,898/9,496=83.2%**（剩余 1,502 条）。
- 文档修复：本批 `upstream-map.tsv` 追加行曾误写字面 `\t`/`\n`，已清理并补正 4 行。
- 剩余手工文件 33 个（约 600+ 条），含 `GameActivity`、`HudSettings`、`Pack`、`PnkStore`、`SaveStore`、`Updater`、`PackUi`、`ModShareActivity`、`UsersPage`、`Reimport`、`FirstImport`、`Kits`、`Nsp` 等，下一轮继续。

### 大文件批 7（2026-12-26）：手工续清 3 文件
- `app/TouchColors`（配色/预设/颜色校验）、`build/PnkStore`（套件校验错误句）、`app/SiteReports`（报告更新/修复确认/刷新）。
- 验证：scan 0/0；compile BUILD SUCCESSFUL in 48s；覆盖率 7,898→**7,934/9,496=83.6%**（剩余 1,466 条）。
- 剩余手工文件 25 个（`HudSettings`、`GameActivity`、`Pack`、`Lsfg`、`OrigFill`、`ModCatalogUi`、`CheatsBridge`、`SavesFolder`、`SaveStore`、`Updater`、`PackUi`、`ModShareActivity`、`UsersPage`、`Reimport`、`FirstImport`、`Kits`、`Nsp` 等）。

### 大文件批 8（2026-12-26）：手工续清 GameActivity（7 条）
- `app/GameActivity.java`：启动前存档恢复/复制/备份提示与版本标签 7 条中文化（高置信对齐）。
- 验证：scan 0/0；compile BUILD SUCCESSFUL in 50s。
- 说明：剩余 24 手工文件中长句大量为「多条英文拼接 ↔ 单条中文」结构，自动对齐误配率高，已改回逐个手工，未在本批硬改。

### 大文件批 9（2026-12-26）：手工逐句对齐 Lsfg / Pack
- `app/Lsfg.java`：帧生成标题/摘要/目标帧率/固定选项、Lossless.dll 查找/复制/手动选择/恢复提示、200MB/非 DLL 校验句。
- `app/Pack.java`：游戏包格式/着色器库版本与 inputs 校验、NSP 无本体/缺少 main.npdm/无法使用提示。
- 验证：scan 0/0；compile BUILD SUCCESSFUL in 51s，EXIT=0。

### 大文件批 10（2026-12-26）：GameActivity / CompanionImport 收尾 + 7 文件核对
- 改码：`app/GameActivity`（存档目录不可用/无法创建/游戏设置来源/环境变量提示）、`companion/CompanionImport`（SAME/UPDATE/OLDER/Installed 句式与三种后缀，修复上一轮误配）。
- 核对无需改码：`LogDigest`、`LibrarySettings`、`ModsTab`、`PlayerWords`、`MainActivity`、`BuildService`、`SettingsSections`（英文别名/日志/映射键保留）。
- 验证：scan 0/0；compile BUILD SUCCESSFUL in 52s。

### 大文件批 11（2026-12-26）：CheatsBridge
- `app/CheatsBridge.java`：金手指来源行/开关/移除/导入错误与无文件选择器提示中文化。
- 验证：scan 0/0；compile BUILD SUCCESSFUL in 51s。

### 大文件批 12（2026-12-26）：手工逐文件对齐 5 文件
- `pack/OrigFill`：游戏包 `.changed.tsv` 校验、写入失败与解压/损坏长句中文化。
- `mods/ModShareActivity`：分享/添加 Mod 流程的标题、按钮、进度与错误提示中文化。
- `ui/ModCatalogUi`：目录字段（主页/许可/已获作者许可）、游玩状态与实测记录、获取弹窗与无浏览器提示中文化。
- `app/SaveStore`：存档锁占用、备份/恢复/清单校验错误句与尺寸单位中文化。
- `app/SavesFolder`：存档文件夹拒绝、不可达、游戏目录消失、复制不一致句中文化。
- 测试适配：`tests/test_mod_share.py`、`tests/test_save_folder.py`；`SaveZipJvmTest`/`SavesFolderJvmTest`/`CollectionSaveJvmTest`/`UserSavesJvmTest`/`LauncherJvmTest` 改中文期望；`packer/tests/test_android_saves.py` 补 `javac -encoding UTF-8`。
- 验证：`scan_literals --working` 0/0；`run_gradle_compile.sh` BUILD SUCCESSFUL in 50s，EXIT=0；`test_mod_share`、`test_save_folder`、`test_user_saves`、`test_android_saf`、`test_android_savepick` 通过；`test_android_saves` 的 `test_saves_and_profiles` 通过（Windows 下跨进程锁用例挂起待查）。
- 覆盖率：8,102→**8,204/9,496=86.4%**（剩余 1,292 条，184 文件；含大量拆句片段与橙子版新增文案）。

### 大文件批 13（2026-12-26）：8 个重手工文件收尾
- `app/Updater`：更新检查/下载/安装、安装权限与安装器返回文案；新增 `noSource` 按包名区分汉化版说明；`Pack`/`Nsp`/`PackUi` 相关提示同步中文化。
- `app/PackUi`：导出/导入游戏包、空间检查、结果弹窗与错误句中文化。
- `app/Nsp`：NSP/PFS0/NCA/RomFS 解析错误句与六条常量中文化。
- `build/Reimport`：重新导入缺失清单、确认句、空间不足与先删旧包说明中文化。
- `users/UsersPage`：用户卡片、添加/移除/切换/改名、存档列表与“谁在玩”对话框中文化。
- `pack/FirstImport`：版本/构建/标题冲突、占用与空间提示、导入结果说明中文化；新增 `zhName/shown` 显示中文游戏名。
- `overlay/HudSettings`：预设、线条名、样式、位置、底部状态栏与尺寸标签中文化。
- `build/Kits`：签名/未签名套件校验、导入/下载/构建错误句与拒绝原因中文化；`MARK/MARK_OFF` 中文化。
- 测试适配：`test_kits.py`/`KitsJvmTest`、`test_first_import.py`/`FirstImportJvmTest`、`test_reimport.py`（含 Windows 路径分隔符）、`test_local_name_hint.py`、`test_users_page.py`、`test_nsp_direct_java.py`、`packer/tests/test_android_hud.py`。
- 未改（合理保留）：`Updater` 日志删除句（日志英文）与包名专属长句（yukio版实际包名动态生成）；`PackUi` 着色器链字面量（使用 `BuildConfig.NX_DMSH_VK_CHAIN`）；`HudSettings.LABELS`（橙子版新增数组，仓库无消费方）；`Kits` 内置套件 SHA 校验句（仓库无内置套件下载功能）。
- 验证：`scan_literals --working` 0/0；`run_gradle_compile.sh` BUILD SUCCESSFUL in 51s，EXIT=0；`test_kits`、`test_first_import`、`test_reimport`、`test_local_name_hint`、`test_users_page`、`test_nsp_direct_java`、`test_nsp_direct`、`test_pack_fits`、`test_pack_dlc_shaders`、`test_mod_catalog`、`test_users_online`、`test_old_kit`、`test_nsp_direct_programs`、`test_mii_import`、`test_android_hud`、`test_android_adbcontrol` 通过。
- 覆盖率：8,204→**8,466/9,496=89.2%**（剩余 1,030 条，180 文件；剩余为拆句片段/日志/橙子版新增文案）。

### 大文件批 14（2026-12-26）：剩余文件全量清理（92 文件改动）
- 逐文件清理剩余 180 个文件的残留英文 UI：`SiteSend`、`ReleasePage`、`SiteLink`、`GpuDriver`、`PackImportUi`、`Popups`、`GamePictures`、`TouchSkins`、`PadMap`、`SaveZip`、`ScreenMode`、`SiteReports`、`EmulatorSave`、`ShaderLibs`、`Readiness`、`ReadinessActivity`、`StorageUi`、`StatsView`、`TouchColors`、`TouchPage`、`PnkFeedClient`、`Pack`、`Nup`、`PackZip`、`DriverZip`、`DriverFetch`、`BuildCheck`、`ModKits`、`ModBuildService`、`ModBuild`、`ModImporter`、`CheatStatus`、`ctl/Request`、`ctl/Ctl`、`CompanionCmd`、`Installer`、`UsersUi`、`PictureActivity`、`WhoPlaysActivity`、`SessionCard`、`GameMenu`、`JoinScreen`、`InGamePanel`、`Hud`、`HudSettings`、`StatsView`、`PlayersTab`、`PlayTogether`、`Profile`、`DumpLayout`、`TouchColors` 等。
- 全局残留英文按钮清理：`CheatsUi`、`Ui`、`PUi`、`QuickButton`、`KitReport`、`KitReport`、`SettingsPage`、`StartCover`、`Steps`、`ModKitUi`、`AmiiboCard`、`LayoutChoice`、`Sheet`、`ModsSection`、`FrameGenChoice`、`PlayersTab`、`FriendsPage`、`SignInPage`、`ArrangeScreens`、`Popups` 等（Cancel/Close/OK/Done/Reset/Remove/Not now/Later/Off 等改用现有常量或中文）。
- 逻辑同步修复：`InGamePanel`/`SaveGuard` 对 `SaveStore` 新中文消息的比较改为匹配中文（保留空存档/复制期间变化的重试判定）；`SaveStore.inside` 路径比较兼容 Windows 反斜杠（Android 行为不变）；`HudSettings.count` 直接输出 ` / 共 ` 并移除 MainActivity 的替换补丁。
- 测试适配：`test_popups`、`test_site_link`、`test_user_saves`、`test_emulator_save`、`test_tv_screens`、`test_touch_controls`、`test_save_folder` 及对应 JVM 测试期望改中文；`EmulatorSave` 拒绝句去掉英文复数残留。
- 验证：`scan_literals --working` 0/0；`run_gradle_compile.sh` BUILD SUCCESSFUL in 51s，EXIT=0；`test_reimport`、`test_first_import`、`test_kits`、`test_popups`、`test_touch_controls`、`test_emulator_save`、`test_save_folder`、`test_user_saves`、`test_site_link`、`test_tv_screens`、`test_nup_extract`、`test_pack_fits`、`test_pack_dlc_shaders`、`test_profile_manifest`、`test_library_settings_busy` 等通过。
- 覆盖率：8,466→**8,738/9,496=92.0%**（剩余 758 条，148 文件）。
- 剩余 758 条性质：橙子版新增功能文案（收藏/删除模式/在线金手指库/在线 Mod 库/夜间构建/一键同步/HD 震动模块/内置套件下载/卸装载选项等，仓库无对应功能，按规则不新增功能）、常量/拆句造成的整串不命中、以及日志/内部解析串；剩余文件中已无真实英文界面文案。

### 崩溃修复：首页「构建中」chip 的 span 索引（2026-12-26）
- 现象：点击「构建」后首页渲染崩溃（`IndexOutOfBoundsException: setSpan (9 ... 5) has end before start`），构建状态被记住后重启仍在同一处崩溃，应用无法打开。
- 根因：`Library.render` 的「构建中」 chip 用写死索引 `9` 给数字着色（原英文 `"Building "` 长 9），译成 `"构建中 "`（长 4）后当 `building < 5` 时越界。
- 修复：`ui/Library.java` 改为 `String buildingWord = "构建中 "` 并用 `buildingWord.length()` 作为 span 起点；其余 `setSpan` 调用已审计，均为动态长度。
- 验证：`scan_literals --working` 0/0；`run_gradle_compile.sh` 成功；`tests.test_home_filters` 5 项通过；重打包安装后启动验证。

### 修复：主题样式名与侧栏图标（2026-12-26）
- 现象 A：首次启动游戏准备着色器时背景变洋红、进度条与文字不可见（`PrepareCover`）。根因：`ui/Themes.name(k)` 被译为中文后，`Themes.style(k)` 仍用 `name(k)` 拼资源名 `PeanutsColors.<name>`，`PeanutsColors.经典` 查不到导致 `pn_*` 主题属性未解析（未解析属性显示为洋红）。修复：`Themes.style(k)` 显式返回稳定资源名 `Classic/Black/Aurora/Contours/Horizon/Paper/Monochrome/Frost/Iridescent/Glass/GameArt/Winter`，`name(k)` 保持中文只作显示。
- 现象 B：游戏内快捷菜单侧栏各标签图标全变成同一个滑块图标。根因：`ingame/Rail.iconOf(tab)` 按英文标签名分支，而 `SidePanel.TAB_NAMES`/`ModsPanel` 标签已汉化（性能/显示/控制/常规/金手指/玩家），全部落到 `default: settings`。修复：`iconOf` 同时识别中文标签与英文标签（保留 `Peanuts`/`Mods`/`amiibo`）；`ingame/PeanutsTab` 的 `h.go("Performance")` 改 `h.go("性能")`（中文逻辑目标加 `// fork-i18n-ok`）。
- 测试适配：`tests/test_themes.py` 校验 `name()` 中文显示名与 `style()` 稳定资源名；`tests/test_ingame_menus.py::test_the_rail`、`tests/test_peanuts_tab.py::test_first_on_the_rail` 改中文标签/图标映射期望。
- 验证：`scan_literals --working` 0/0；`test_themes`/`test_ingame_menus`/`test_peanuts_tab` 相关用例通过；`run_gradle_compile.sh` 成功；重打包安装后目视核对。

## 后续清扫规则
- 只处理当前版本已有功能的 UI 文案；橙子版新增功能（SyncHub/在线获取/收藏/删除模式/来源管理等）跳过。
- 每块完成后：`scan_literals` 0/0 → `run_gradle_compile.sh` → 相关测试 → 更新本 ADR/PLAN/upstream-map/inventory → 在 `mod/c2-ui-sweep` 提交并推送；最后合并入 `mod/p1-zh`。
- 内部异常/日志类字符串保持英文或按既有边界处理，不把日志入口改中文。

## 验证（清扫块 1）
- `python fork/tools/scan_literals.py --working`：0 error / 0 warning。
- `run_gradle_compile.sh`：**BUILD SUCCESSFUL in 49s，EXIT=0**。
- 相关测试：`test_github_text`、`test_touch_controls`、`test_pnk_ui`、`test_kits`、`test_old_kit`、`test_pnk_feed_client`、`test_ingame_menus` 等；除既有 `test_pnk_ui`（GamePage 旧英文断言）外，本块涉及的 `test_github_text`、`test_touch_controls` 适配后通过。
- 覆盖率：整体 5,788→**5,799/9,496（61.1%）**（块 1 +11 条命中；`PnkFeed`/`KitImportUi` 的长句被橙子版拆/并导致同口径未命中，未强改）。

## 回滚
- `git revert` 对应清扫提交（按块记录在下方「相关提交」）。

## 相关提交
- 块 1：`launcher: Chinese UI strings: small-file sweep block 1 (UI labels and error sentences)`
- 大文件批 12–14 与收尾提交见 `git log --grep="Chinese UI strings"`
- 崩溃修复：`19964c315 ui: fix crash in home Building chip span after localization`
- 主题/侧栏修复：`6bd0b8f55 ui: fix theme style lookup and in-game rail icons after localization`
- 文档（c450 对照与同步计划/快照）：`528251bd8 fork: update comparison mod to 0.2.3c450 and add c444-c450 sync plan`、`3de0e06f2 fork: record c450 sync audit snapshot in plan`
