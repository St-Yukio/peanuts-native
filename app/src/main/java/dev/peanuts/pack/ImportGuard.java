package dev.peanuts.pack;

/**
 * Whether a game's pack import is running, for the upstream files that must not name {@link PackImport} (tests/test_first_import.py's
 * test_no_upstream_file_changed_for_it): the uninstall guard of GamePagePort asks here (P5-1).
 */
public final class ImportGuard {
    private ImportGuard() {}

    public static boolean busy(String titleId) { return PackImport.busy(titleId); }
}
