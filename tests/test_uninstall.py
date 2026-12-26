"""P5-1 uninstall safety (GameUninstall, Originals, NoMedia): the safe uninstall entry, the original-file
classification helpers and the settings rows."""
import re
import unittest
from pathlib import Path

REPO = Path(__file__).resolve().parents[1]
JAVA = REPO / 'app/src/main/java/dev/peanuts'


class Wiring(unittest.TestCase):
    def test_uninstall_entry(self):
        main = (JAVA / 'app/MainActivity.java').read_text(encoding='utf-8')
        self.assertIn('"卸载游戏"', main)
        self.assertIn('GameUninstall.ask(this, g.titleId, g.name, g.gameDir, g.packDir', main)
        self.assertIn('"从列表移除"', main)
        guard = (JAVA / 'ui/GameUninstall.java').read_text(encoding='utf-8')
        self.assertIn('static final class Choice', guard)
        self.assertIn('deleteFetched = true', guard)
        self.assertIn('原始游戏文件（删掉后无法恢复', guard)
        self.assertIn('默认保留，要删请勾选', guard)
        self.assertIn('Originals.saveContainerWhy', guard)
        self.assertIn('Originals.sharedBy', guard)
        self.assertIn('Originals.isPlayerData', guard)
        self.assertIn('NoMedia.FILE', guard)

    def test_originals_helpers(self):
        orig = (JAVA / 'build/Originals.java').read_text(encoding='utf-8')
        for m in ('afterBuildMode', 'deletable', 'sourceFiles', 'sharedBy', 'saveContainerWhy',
                  'isSaveSibling', 'isSaveWorkSibling', 'isModWorkDir', 'isPlayerData',
                  'classifyGameDir', 'packSharedByOthers', 'isDumpLayoutEntry'):
            self.assertIn(m, orig)
        self.assertNotIn('ExternalSyntheticLambda', orig)

    def test_no_media(self):
        no = (JAVA / 'NoMedia.java').read_text(encoding='utf-8')
        self.assertIn('".nomedia"', no)
        self.assertIn('isSaveContainerName', no)
        self.assertIn('isProtectedPath', no)

    def test_prefs_and_settings(self):
        prefs = (JAVA / 'PeanutsPrefs.java').read_text(encoding='utf-8')
        for m in ('uninstallAskSave', 'uninstallSaveDefault', 'buildDoneAskOriginal', 'buildDoneOriginalDefault', 'forgetTitle'):
            self.assertIn(m, prefs)
        settings = (JAVA / 'ui/LibrarySettings.java').read_text(encoding='utf-8')
        self.assertIn('卸载时询问存档', settings)
        self.assertIn('构建后询问删原件', settings)
        lib = (JAVA / 'ui/Library.java').read_text(encoding='utf-8')
        self.assertIn('GameUninstall.afterBuild', lib)

    def test_game_page_port_and_cheat_sources(self):
        port = (JAVA / 'app/GamePagePort.java').read_text(encoding='utf-8')
        for m in ('saveFolders', 'sharingGames', 'busyWhy', 'removeListed', 'forgetTitle', 'isNup', 'appSaveFolder', 'appVariantPacks'):
            self.assertIn(m, port)
        cs = (JAVA / 'mods/CheatSources.java').read_text(encoding='utf-8')
        self.assertIn('origin", "fetch"', cs)
        self.assertIn('fetchedSources', cs)
        self.assertIn('removeFetched', cs)
