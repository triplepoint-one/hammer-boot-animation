package com.nxextras.bootanim;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;

/** Boot Animation: choose what the Hammer plays while it starts. Drawn like NX Redux Mobile's own lists. */
public final class MainActivity extends Activity {
    private PickerView picker;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        picker = new PickerView(this, this::finish, this::choose);
        setContentView(picker);
        hideBars();
    }

    @Override protected void onResume() { super.onResume(); picker.start(); }
    @Override protected void onPause() { picker.stop(); super.onPause(); }
    @Override public void onWindowFocusChanged(boolean on) { super.onWindowFocusChanged(on); if (on) hideBars(); }

    /** Android's own file chooser hands over the one file that was picked, so the app needs no storage permission. */
    private void choose() {
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*")
            .putExtra(Intent.EXTRA_MIME_TYPES, new String[] {"image/*", "application/zip", "application/x-zip-compressed", "application/octet-stream"});
        try { startActivityForResult(i, 1); } catch (ActivityNotFoundException e) { picker.tell("There's no file chooser on this console"); }
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (result == RESULT_OK && data != null && data.getData() != null) picker.add(data.getData());
    }

    private void hideBars() {
        if (android.os.Build.VERSION.SDK_INT >= 30) {
            getWindow().setDecorFitsSystemWindows(false);
            WindowInsetsController c = getWindow().getInsetsController();
            if (c == null) return;
            c.hide(WindowInsets.Type.systemBars());
            c.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
        } else getWindow().addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
    }

    @Override public boolean dispatchKeyEvent(KeyEvent e) {
        char k = key(e.getKeyCode());
        if (k == 0) return super.dispatchKeyEvent(e);
        if (e.getAction() == KeyEvent.ACTION_DOWN) picker.press(k, e.getRepeatCount() > 0);
        return true;   // every pad key belongs to the app; never let the system act on B as Back by itself
    }

    private static char key(int code) {
        switch (code) {
            case KeyEvent.KEYCODE_DPAD_UP: return 'u';
            case KeyEvent.KEYCODE_DPAD_DOWN: return 'd';
            case KeyEvent.KEYCODE_DPAD_LEFT: case KeyEvent.KEYCODE_BUTTON_L1: return 'l';
            case KeyEvent.KEYCODE_DPAD_RIGHT: case KeyEvent.KEYCODE_BUTTON_R1: return 'r';
            case KeyEvent.KEYCODE_BUTTON_A: case KeyEvent.KEYCODE_DPAD_CENTER: case KeyEvent.KEYCODE_ENTER: return 'A';
            case KeyEvent.KEYCODE_BUTTON_B: case KeyEvent.KEYCODE_BACK: case KeyEvent.KEYCODE_ESCAPE: return 'B';
            case KeyEvent.KEYCODE_BUTTON_X: case KeyEvent.KEYCODE_X: return 'X';
            case KeyEvent.KEYCODE_BUTTON_Y: case KeyEvent.KEYCODE_Y: return 'Y';
            case KeyEvent.KEYCODE_BUTTON_MODE: case KeyEvent.KEYCODE_MENU: return 'M';
            default: return 0;
        }
    }
}
