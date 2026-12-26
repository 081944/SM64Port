package com.sm64port.alo;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Environment;
import android.util.Log;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

/**
 * Unified external game root under {@code /sdcard/Games/SuperMario64/}, matching
 * FF13LRPort's storage layout so saves, configs, and external resources survive
 * APK uninstall/reinstall.
 */
final class Sm64GameStorage {
    private static final String TAG = "Sm64GameStorage";
    static final String DEFAULT_FOLDER_NAME = "SuperMario64";
    static final String TITLE_ID = "sm64";
    private static final String[] TITLE_IDS = { "sm64", "supermario64", "sm64cn", "sm64ex" };

    private Sm64GameStorage() {}

    static boolean hasAllFilesAccess(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            return Environment.isExternalStorageManager();
        }
        return context.checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                == PackageManager.PERMISSION_GRANTED;
    }

    static File externalGamesBase() {
        return new File(Environment.getExternalStorageDirectory(), "Games");
    }

    private static boolean matchesTitleId(File dir) {
        File f = new File(dir, "titleid.txt");
        if (!f.isFile()) return false;
        byte[] buf = new byte[128];
        try (FileInputStream in = new FileInputStream(f)) {
            int n = in.read(buf);
            if (n <= 0) return false;
            String s = new String(buf, 0, n, StandardCharsets.UTF_8).trim().toLowerCase(Locale.ROOT);
            int sp = 0;
            while (sp < s.length() && !Character.isWhitespace(s.charAt(sp))) ++sp;
            s = s.substring(0, sp);
            for (String id : TITLE_IDS) {
                if (id.equals(s)) return true;
            }
        } catch (IOException ignored) {
        }
        return false;
    }

    static File resolveDataRoot(Context context) {
        if (hasAllFilesAccess(context)) {
            File base = externalGamesBase();
            File[] children = base.listFiles();
            if (children != null) {
                for (File cand : children) {
                    if (!cand.isDirectory() || cand.getName().startsWith(".")) continue;
                    if (matchesTitleId(cand)) {
                        ensureSubdirs(cand);
                        return cand;
                    }
                }
            }
            File target = new File(base, DEFAULT_FOLDER_NAME);
            if (target.isDirectory() || target.mkdirs()) {
                ensureSubdirs(target);
                writeTitleIdIfMissing(target);
                return target;
            }
        }
        File fallback = context.getExternalFilesDir(null);
        if (fallback == null) fallback = context.getFilesDir();
        ensureSubdirs(fallback);
        return fallback;
    }

    private static void ensureSubdirs(File root) {
        new File(root, "user").mkdirs();
        new File(root, "res").mkdirs();
    }

    private static void writeTitleIdIfMissing(File root) {
        File f = new File(root, "titleid.txt");
        if (f.exists()) return;
        try (OutputStream out = new FileOutputStream(f)) {
            out.write((TITLE_ID + "\n").getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            Log.w(TAG, "Failed to write titleid.txt", e);
        }
    }

    static void extractBundledBaseZipIfNeeded(Context context, File root) {
        File resDir = new File(root, "res");
        File target = new File(resDir, "base.zip");
        if (target.isFile() && target.length() > 0) {
            return;
        }
        try (InputStream in = context.getAssets().open("base.zip")) {
            resDir.mkdirs();
            File tmp = new File(resDir, "base.zip.tmp");
            try (OutputStream out = new FileOutputStream(tmp)) {
                byte[] buf = new byte[65536];
                int n;
                while ((n = in.read(buf)) > 0) {
                    out.write(buf, 0, n);
                }
            }
            if (!tmp.renameTo(target)) {
                Log.w(TAG, "Failed to rename base.zip.tmp to base.zip");
            }
        } catch (IOException ignored) {
            // No bundled base.zip in assets (expected when compiled with EXTERNAL_DATA=0)
        }
    }
}
