package com.nxextras.bootanim;

import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.Build;
import android.view.MotionEvent;
import android.view.View;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** The list on the left, the chosen row's animation playing on the right. Measures and colours follow NX Redux Mobile. */
@SuppressLint("ViewConstructor")
final class PickerView extends View {
    private static final int INK = 0xFFD8D8D8, HINT = 0xFF999999, ACCENT = 0xFFE4E4E7, BLACK = 0xFF000000, EDGE = 0xFF333333;

    private enum Kind { RANDOM, FILE, ADD, ORIGINAL }
    private static final class Row { final Kind kind; final String label; final File file;
        Row(Kind k, String l, File f) { kind = k; label = l; file = f; } }

    private final Runnable close, choose;
    private final float dp;
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG), line = new Paint(Paint.ANTI_ALIAS_FLAG),
        text = new Paint(Paint.ANTI_ALIAS_FLAG), pic = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final RectF box = new RectF(), tmp = new RectF();
    private final Path path = new Path();
    private final List<Row> rows = new ArrayList<>();
    private final Runnable load = this::load;
    private int at, top, used = -1;
    private float pill;
    private ValueAnimator glide;
    private boolean full, busy, sure, unpacked;
    private String note;      // what just happened, shown until the next move
    private Player player;

    PickerView(Context c, Runnable close, Runnable choose) {
        super(c);
        this.close = close; this.choose = choose;
        dp = getResources().getDisplayMetrics().density;
        text.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        if (!Build.MODEL.equals("TG4070") && !Build.HARDWARE.equals("ranchu")) note = "Made for the Hammer Pro U, not for this " + Build.MODEL;
        line.setStyle(Paint.Style.STROKE); line.setStrokeCap(Paint.Cap.ROUND); line.setStrokeJoin(Paint.Join.ROUND);
        setFocusable(true); setFocusableInTouchMode(true);   // or the first press after a touch is swallowed
        setBackgroundColor(BLACK);
        setDefaultFocusHighlightEnabled(false);   // or Android greys the whole screen when a pad button is pressed
    }

    void start() {
        fill(rows.isEmpty() ? null : rows.get(at).label);
        new Thread(() -> {
            boolean fresh = BootAnim.unpack(getContext());
            post(() -> { unpacked = true; if (fresh) fill(rows.isEmpty() ? null : rows.get(at).label); else invalidate(); });
        }).start();
    }

    /** Reads the folder and stands on the row with this name, or on the one the console will play. */
    private void fill(String on) {
        rows.clear();
        List<File> files = BootAnim.files();
        if (!files.isEmpty()) {
            rows.add(new Row(Kind.RANDOM, "Random", null));
            for (File f : files) rows.add(new Row(Kind.FILE, BootAnim.name(f), f));
            rows.add(new Row(Kind.ADD, "Add your own", null));
            rows.add(new Row(Kind.ORIGINAL, "TrimUI Original", null));
        }
        readUsed();
        at = Math.max(0, used);
        for (int i = 0; i < rows.size(); i++) if (rows.get(i).label.equals(on)) at = i;
        sure = false;
        if (glide != null) glide.cancel();
        pill = at;
        requestFocus(); load(); invalidate();
    }

    void tell(String s) { note = s; invalidate(); }

    /** A file from Android's chooser. Making it fit can take some seconds, so it happens on the side. */
    void add(android.net.Uri u) {
        busy = true; tell("Making it fit...");
        new Thread(() -> {
            String done = "Press A to use it"; File f = null;
            try { f = Adder.add(getContext(), u); }
            catch (Adder.Refused e) { done = e.getMessage(); }
            catch (Exception | OutOfMemoryError e) { android.util.Log.w("NXBoot", "can't add " + u, e); done = "It couldn't be added"; }
            final String say = done; final File made = f;
            post(() -> { busy = false; if (made != null) fill(BootAnim.name(made)); tell(say); });
        }).start();
    }

    private void remove() {
        Row r = rows.get(at);
        if (!sure) { sure = true; tell("Press Y again to delete it"); return; }
        sure = false;
        boolean gone = r.file.delete();
        if (gone && r.file.getPath().equals(BootAnim.current())) {
            if (!BootAnim.random(getContext()) || !BootAnim.pickRandom()) BootAnim.set("");
        }
        fill(null); tell(gone ? "Deleted" : "It couldn't be deleted");
    }

    private boolean mine() { Row r = rows.get(at); return r.kind == Kind.FILE && r.file.getName().startsWith(BootAnim.MINE); }

    void stop() { removeCallbacks(load); if (player != null) player.quit(); player = null; }

    /** Which row the console will play next, read from the setting itself. -1: something this app doesn't list. */
    private void readUsed() {
        String now = BootAnim.current();
        used = -1;
        for (int i = 0; i < rows.size(); i++) {
            Row r = rows.get(i);
            if (r.kind == Kind.RANDOM ? !now.isEmpty() && BootAnim.random(getContext())
                : r.kind == Kind.FILE ? r.file.getPath().equals(now) : r.kind == Kind.ORIGINAL && now.isEmpty()) { used = i; return; }
        }
    }

    private void load() {
        stop();
        if (rows.isEmpty()) return;
        Row r = rows.get(at);
        List<File> play = new ArrayList<>();
        if (r.kind == Kind.RANDOM) { for (Row o : rows) if (o.file != null) play.add(o.file); }
        else if (r.file != null) play = Collections.singletonList(r.file);
        if (play.isEmpty()) return;
        player = new Player(play, full ? 1 : 2, this);
        player.start();
    }

    void press(char k, boolean repeat) {
        if (full) { if (!repeat && "ABXM".indexOf(k) >= 0) { full = false; load(); invalidate(); } return; }
        if (k == 'u') move(at - 1, !repeat);
        else if (k == 'd') move(at + 1, !repeat);
        else if (k == 'l') move(at - visible(), false);
        else if (k == 'r') move(at + visible(), false);
        else if (repeat || busy) return;
        else if (k == 'Y') { if (!rows.isEmpty() && mine()) remove(); }
        else if (k == 'A') use();
        else if (k == 'X') { if (player != null) { full = true; load(); invalidate(); } }
        else close.run();
    }

    private void move(int to, boolean wrap) {
        int n = rows.size();
        if (n == 0) return;
        to = wrap ? (to + n) % n : Math.max(0, Math.min(n - 1, to));
        if (to == at) return;
        at = to; note = null; sure = false;
        if (glide != null) glide.cancel();
        glide = ValueAnimator.ofFloat(pill, at).setDuration(80);
        glide.addUpdateListener(a -> { pill = (float) a.getAnimatedValue(); invalidate(); });
        glide.start();
        if (player != null) player.quit();
        player = null;
        removeCallbacks(load); postDelayed(load, 120);   // don't start one for every row passed while scrolling
        invalidate();
    }

    private void use() {
        if (rows.isEmpty()) return;
        Row r = rows.get(at);
        if (r.kind == Kind.ADD) {
            if (BootAnim.DIR.canWrite()) choose.run(); else tell("Run install.sh once more to allow this");
            return;
        }
        boolean ok = r.kind == Kind.RANDOM ? BootAnim.pickRandom() : BootAnim.set(r.file == null ? "" : r.file.getPath());
        if (ok) BootAnim.random(getContext(), r.kind == Kind.RANDOM);
        note = ok ? null : "This firmware didn't allow the change"; sure = false;
        readUsed(); invalidate();
    }

    private float barH() { return 40 * dp; }
    private int visible() { return Math.max(1, (int) ((getHeight() - 2 * barH()) / (32.5f * dp))); }
    private float rowH() { return (getHeight() - 2 * barH()) / visible(); }

    private float word(Canvas c, String s, float x, float mid, float size, int colour, Paint.Align a) {
        text.setTextSize(size); text.setColor(colour); text.setTextAlign(a);
        Paint.FontMetrics m = text.getFontMetrics();
        c.drawText(s, x, mid - (m.ascent + m.descent) / 2, text);
        return text.measureText(s);
    }

    @Override protected void onDraw(Canvas c) {
        int w = getWidth(), h = getHeight();
        Bitmap b = player == null ? null : player.frame();
        if (full) {
            if (b != null) { float s = Math.min((float) w / b.getWidth(), (float) h / b.getHeight());
                tmp.set((w - b.getWidth() * s) / 2, (h - b.getHeight() * s) / 2, (w + b.getWidth() * s) / 2, (h + b.getHeight() * s) / 2);
                c.drawBitmap(b, null, tmp, pic); }
            return;
        }
        float in = 14 * dp, bar = barH();
        word(c, "Boot Animation", in, bar / 2, 14 * dp, HINT, Paint.Align.LEFT);
        if (rows.isEmpty()) {
            if (unpacked) nothing(c, w / 2f, h / 2f);
            hints(c, w, h, "B", "Back");
            return;
        }
        word(c, (at + 1) + "/" + rows.size(), w - in, bar / 2, 14 * dp, HINT, Paint.Align.RIGHT);

        // the list: scrolls only as far as it must, and the pill hugs its row's words
        int n = visible(); float rh = rowH(), size = 32.5f * .62f * dp;
        top = Math.max(0, Math.min(rows.size() - n, at < top ? at : at >= top + n ? at - n + 1 : top));
        boolean there = pill == at;
        text.setTextSize(size);
        float mark = 20 * dp, end = in + text.measureText(rows.get(at).label) + (at == used ? mark : 0) + 10 * dp;
        float y = bar + rh * Math.max(0, Math.min(n - 1, pill - top));
        fill.setColor(ACCENT); tmp.set(4 * dp, y, end, y + rh); c.drawRoundRect(tmp, rh / 2, rh / 2, fill);
        for (int i = top; i < Math.min(rows.size(), top + n); i++) {
            float mid = bar + rh * (i - top + .5f); int ink = i == at && there ? BLACK : INK;
            float x = in + word(c, rows.get(i).label, in, mid, size, ink, Paint.Align.LEFT);
            if (i == used) {   // a tick on the one the Hammer will play
                line.setColor(ink); line.setStrokeWidth(2 * dp); path.rewind();
                path.moveTo(x + 8 * dp, mid + .5f * dp); path.lineTo(x + 12 * dp, mid + 4.5f * dp); path.lineTo(x + 19 * dp, mid - 4.5f * dp);
                c.drawPath(path, line);
            }
        }

        // the preview, 4:3 like the screen, and one line under it
        float bw = w / 2f - in, bh = bw * 3 / 4, bt = bar + (h - 2 * bar - bh - 30 * dp) / 2;
        box.set(w - in - bw, bt, w - in, bt + bh);
        path.rewind(); path.addRoundRect(box, 8 * dp, 8 * dp, Path.Direction.CW);
        if (b != null) { c.save(); c.clipPath(path); c.drawBitmap(b, null, box, pic); c.restore(); }
        Row r = rows.get(at);
        if (r.kind == Kind.ADD) {
            line.setColor(HINT); line.setStrokeWidth(2 * dp); float x = box.centerX(), m = box.centerY(), q = 12 * dp;
            c.drawLine(x - q, m, x + q, m, line); c.drawLine(x, m - q, x, m + q, line);
        } else if (r.kind == Kind.ORIGINAL) word(c, "No preview for this one", box.centerX(), box.centerY(), 12 * dp, HINT, Paint.Align.CENTER);
        path.rewind(); path.addRoundRect(box, 8 * dp, 8 * dp, Path.Direction.CW);
        line.setColor(EDGE); line.setStrokeWidth(dp); c.drawPath(path, line);
        String say = note != null ? note
            : at == used ? (r.kind == Kind.RANDOM ? "On: a new one at every start" : "Plays at the next start")
            : r.kind == Kind.RANDOM ? "A different one at every start"
            : r.kind == Kind.ADD ? "A picture, a GIF or a boot animation"
            : r.kind == Kind.ORIGINAL ? "The animation it came with" : "";
        word(c, say, box.centerX(), box.bottom + 18 * dp, 12 * dp, note != null ? INK : HINT, Paint.Align.CENTER);
        if (r.kind == Kind.ADD) hints(c, w, h, "B", "Back", "A", "Choose");
        else if (r.kind == Kind.ORIGINAL) hints(c, w, h, "B", "Back", "A", "Use");
        else if (mine()) hints(c, w, h, "B", "Back", "Y", "Delete", "X", "Full screen", "A", "Use");
        else hints(c, w, h, "B", "Back", "X", "Full screen", "A", "Use");
    }

    /** No list: the folder isn't there yet, or the firmware keeps the app out of it. */
    private void nothing(Canvas c, float x, float y) {
        boolean there = BootAnim.DIR.isDirectory();
        word(c, there ? "This firmware keeps the app out of its folder" : "One step on a computer is left", x, y - 30 * dp, 16 * dp, INK, Paint.Align.CENTER);
        word(c, there ? "Nothing is broken, but the animation can't be changed here:" : "Run install.sh, or this line, then open the app again:", x, y - 4 * dp, 12 * dp, HINT, Paint.Align.CENTER);
        word(c, there ? BootAnim.DIR.getPath() : "adb shell mkdir -m 1777 " + BootAnim.DIR, x, y + 20 * dp, 12 * dp, INK, Paint.Align.CENTER);
    }

    private void hints(Canvas c, int w, int h, String... kv) {
        float mid = h - barH() / 2, x = w - 14 * dp;
        for (int i = kv.length - 2; i >= 0; i -= 2) {
            x -= word(c, kv[i + 1].toUpperCase(java.util.Locale.ROOT), x, mid, 10.8f * dp, HINT, Paint.Align.RIGHT) + 6 * dp + 9 * dp;
            fill.setColor(INK); c.drawCircle(x, mid, 9 * dp, fill);
            word(c, kv[i], x, mid, 11 * dp, BLACK, Paint.Align.CENTER);
            x -= 9 * dp + 14 * dp;
        }
    }

    /** Touch: tap a row to look at it, tap it again to use it, tap the preview for full screen. */
    @SuppressLint("ClickableViewAccessibility")
    @Override public boolean onTouchEvent(MotionEvent e) {
        if (e.getAction() != MotionEvent.ACTION_UP) return true;
        float x = e.getX(), y = e.getY();
        if (full || box.contains(x, y)) { press('X', false); return true; }
        if (y > getHeight() - barH() || y < barH() || x > box.left || rows.isEmpty()) return true;
        int i = top + (int) ((y - barH()) / rowH());
        if (busy) return true;
        if (i == at) use(); else if (i < rows.size()) move(i, false);
        return true;
    }
}
