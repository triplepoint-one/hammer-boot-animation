package com.nxextras.bootanim;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.FileUtils;
import android.system.Os;
import android.util.Log;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.concurrent.TimeUnit;

/**
 * The setting itself, and the folder the animations live in. TrimUI's boot animation player (libbootanimation.so)
 * plays the zip that the property persist.sys.customanim.boot names, and its own animation when the property is empty
 * or the file can't be read. An ordinary app may write that property only while the firmware's SELinux is permissive,
 * so every change is read back, and the caller is told when it didn't take.
 */
final class BootAnim {
    static final String PROP = "persist.sys.customanim.boot";
    /**
     * Made once from a computer by install.sh. The boot animation starts long before apps and their storage are
     * ready, and this is a place it can read that early.
     */
    static final File DIR = new File("/data/local/tmp/nx-boot");
    /** Files somebody added in the app start with this, so that they come last and can be removed there. */
    static final String MINE = "90_";

    private BootAnim() {}

    static List<File> files() {
        File[] all = DIR.listFiles((d, n) -> n.endsWith(".zip"));
        List<File> out = new ArrayList<>();
        if (all == null) return out;
        Arrays.sort(all);
        for (File f : all) if (f.canRead() && Player.readable(f)) out.add(f);
        return out;
    }

    /** "41_Landing.zip" reads as "Landing". */
    static String name(File f) {
        return f.getName().replaceFirst("\\.zip$", "").replaceFirst("^\\d+_", "").replace('_', ' ');
    }

    /** Puts the animations that come with the app into the folder. True when something was new. */
    static boolean unpack(Context c) {
        boolean fresh = false;
        String[] names = {};
        if (DIR.canWrite()) try { names = c.getAssets().list("animations"); } catch (IOException e) { /* then there are none */ }
        for (String n : names) {
            File to = new File(DIR, n), part = new File(DIR, n + ".part");
            try (InputStream in = c.getAssets().open("animations/" + n)) {
                if (to.length() == in.available()) continue;
                try (FileOutputStream out = new FileOutputStream(part)) { FileUtils.copy(in, out); }
                publish(part, to);
                fresh = true;
            } catch (Exception e) { Log.w("NXBoot", "can't unpack " + n, e); part.delete(); }
        }
        return fresh;
    }

    /** A finished file gets its real name, and everybody may read it: the boot animation runs as another user. */
    static void publish(File part, File to) throws Exception {
        Os.chmod(part.getPath(), 0644);
        Os.rename(part.getPath(), to.getPath());
    }

    static String current() { return run("getprop", PROP); }

    /** Sets the animation for the next start; an empty path gives TrimUI's own. False when the firmware refused. */
    static boolean set(String path) {
        run("setprop", PROP, path);
        return current().equals(path);
    }

    static boolean random(Context c) { return prefs(c).getBoolean("random", false); }
    static void random(Context c, boolean on) { prefs(c).edit().putBoolean("random", on).commit(); }

    /** Picks any animation except the one that is set now, so the same one never plays twice in a row. */
    static boolean pickRandom() {
        List<File> l = files();
        String now = current();
        if (l.size() > 1) l.removeIf(f -> f.getPath().equals(now));
        return !l.isEmpty() && set(l.get(new Random().nextInt(l.size())).getPath());
    }

    private static SharedPreferences prefs(Context c) { return c.getSharedPreferences("boot", Context.MODE_PRIVATE); }

    private static String run(String... cmd) {
        Process p = null;
        try {
            p = new ProcessBuilder(cmd).redirectErrorStream(true).start();
            if (!p.waitFor(2, TimeUnit.SECONDS)) return "";
            InputStream in = p.getInputStream();
            byte[] b = new byte[256];
            int n = in.read(b);
            return n <= 0 ? "" : new String(b, 0, n).trim();
        } catch (Exception e) {
            return "";
        } finally {
            if (p != null) p.destroy();
        }
    }
}
