package com.sm64port.alo;

import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.system.ErrnoException;
import android.system.Os;
import android.util.Log;
import android.view.View;

import org.libsdl.app.SDLActivity;

import java.io.File;

public class Sm64Activity extends SDLActivity {
    private static final String TAG = "Sm64Activity";
    private static boolean sRequestedStorageOnce = false;

    @Override
    protected String getMainFunction() {
        return "main";
    }

    @Override
    protected String[] getLibraries() {
        return new String[] {
            "hidapi",
            "SDL2",
            "main"
        };
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
                && !Sm64GameStorage.hasAllFilesAccess(this)
                && !sRequestedStorageOnce) {
            sRequestedStorageOnce = true;
            try {
                Intent intent = new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION);
                intent.setData(Uri.parse("package:" + getPackageName()));
                startActivity(intent);
            } catch (Exception e) {
                Log.w(TAG, "Could not launch all-files access settings", e);
            }
        }

        File dataRoot = Sm64GameStorage.resolveDataRoot(this);
        Sm64GameStorage.extractBundledBaseZipIfNeeded(this, dataRoot);
        try {
            Os.setenv("SM64_DATA_ROOT", dataRoot.getAbsolutePath(), true);
            Log.i(TAG, "SM64_DATA_ROOT=" + dataRoot.getAbsolutePath());
        } catch (ErrnoException e) {
            Log.e(TAG, "Failed to set SM64_DATA_ROOT", e);
        }

        super.onCreate(savedInstanceState);
        hideSystemUi();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            hideSystemUi();
        }
    }

    private void hideSystemUi() {
        View decor = getWindow().getDecorView();
        decor.setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        | View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
    }
}
