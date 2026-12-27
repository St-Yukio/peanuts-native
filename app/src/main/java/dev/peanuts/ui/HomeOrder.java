package dev.peanuts.ui;

import java.lang.reflect.Method;
import java.text.Normalizer;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Home beyond Sort (Library): the "New" mark until a game's first start, and the jump to the next letter (ZL/ZR, the letter rail). Plain Java, no
 * Android, so app/src/jvmtest's HomeOrderJvmTest checks it (tests/test_home_more.py).
 */
final class HomeOrder {
    private HomeOrder() {}

    static final long DAY = 24L * 60 * 60 * 1000;
    /** A game is new this long after the library first saw it, until its first start */
    static final long NEW_FOR = 14 * DAY;
    private static final Map<String, String> LETTERS = Collections.synchronizedMap(new HashMap<>());
    private static Pinyin pinyin;
    private static boolean pinyinLooked;

    /** A code point's pinyin initial for Chinese names (the app uses android.icu's Han-Latin transliterator; tests inject their own) */
    interface Pinyin { String latin(int codePoint); }

    static void pinyin(Pinyin p) { pinyin = p; pinyinLooked = true; }

    /** New: the library saw it less than NEW_FOR ago and it was never started (lastPlayed 0). added 0: not known yet, not new */
    static boolean isNew(long added, long lastPlayed, long now) {
        return added > 0 && lastPlayed <= 0 && now - added >= 0 && now - added < NEW_FOR;
    }

    // ---- The jump by letter ----

    /** The letter a name files under: its first letter or digit, A to Z upper case; Chinese names under their pinyin initial; digits and the rest "#" */
    static String letter(String name) {
        if (name == null) return "#";
        String cached = LETTERS.get(name);
        if (cached != null) return cached;
        String l = letterOf(name);
        if (LETTERS.size() >= 4096) LETTERS.clear();
        LETTERS.put(name, l);
        return l;
    }

    private static String letterOf(String name) {
        String n = Normalizer.normalize(name, Normalizer.Form.NFKC);
        for (int i = 0; i < n.length(); ) {
            int cp = n.codePointAt(i);
            i += Character.charCount(cp);
            if (Character.isLetter(cp)) {
                return Character.UnicodeScript.of(cp) == Character.UnicodeScript.HAN ? hanLetter(cp) : latinLetter(cp);
            }
            if (Character.isDigit(cp)) return "#";
        }
        return "#";
    }

    private static String latinLetter(int cp) {
        char b = Character.toUpperCase(Normalizer.normalize(new String(Character.toChars(cp)), Normalizer.Form.NFD).charAt(0));
        return b >= 'A' && b <= 'Z' ? String.valueOf(b) : "#";
    }

    private static String hanLetter(int cp) {
        if (!pinyinLooked) {
            pinyinLooked = true;
            pinyin = icu();
        }
        Pinyin p = pinyin;
        String latin = p == null ? null : p.latin(cp);
        if (latin != null) {
            for (int i = 0; i < latin.length(); ) {
                int c = latin.codePointAt(i);
                i += Character.charCount(c);
                if (Character.isLetter(c)) return latinLetter(c);
            }
        }
        return "#";
    }

    /** android.icu's Han-Latin transliterator by reflection (absent in JVM tests and older Androids: Chinese names then file under "#") */
    private static Pinyin icu() {
        try {
            Class<?> k = Class.forName("android.icu.text.Transliterator");
            final Object tr = k.getMethod("getInstance", String.class).invoke(null, "Han-Latin; Latin-ASCII; Upper()");
            final Method m = k.getMethod("transliterate", String.class);
            return cp -> {
                try { return (String) m.invoke(tr, new String(Character.toChars(cp))); }
                catch (ReflectiveOperationException | RuntimeException e) { return null; }
            };
        } catch (ReflectiveOperationException | RuntimeException e) {
            return null;
        }
    }

    /**
     * Where L2 (dir -1) or R2 (dir 1) goes from the game at index from: the first game of the next letter group in that direction (going back: the start
     * of the group before, or of its own group when from is inside one). -1 when there is none.
     */
    static int jump(List<String> names, int from, int dir) {
        int n = names.size();
        if (n == 0 || from < 0 || from >= n) return -1;
        String here = letter(names.get(from));
        if (dir > 0) {
            for (int i = from + 1; i < n; i++) if (!letter(names.get(i)).equals(here)) return i;
            return -1;
        }
        int start = from;
        while (start > 0 && letter(names.get(start - 1)).equals(here)) start--;
        if (start < from) return start;   // inside a group: to its first game
        if (start == 0) return -1;
        String before = letter(names.get(start - 1));
        int i = start - 1;
        while (i > 0 && letter(names.get(i - 1)).equals(before)) i--;
        return i;
    }

    /** The letters a list has, in its order, each with the index of its first game (the letter rail) */
    static LinkedHashMap<String, Integer> letters(List<String> names) {
        LinkedHashMap<String, Integer> out = new LinkedHashMap<>();
        for (int i = 0; i < names.size(); i++) out.putIfAbsent(letter(names.get(i)), i);
        return out;
    }


}
