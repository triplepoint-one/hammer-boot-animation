package com.nxextras.bootanim;

import android.content.Context;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ImageDecoder;
import android.graphics.Movie;
import android.graphics.Paint;
import android.graphics.RectF;
import android.net.Uri;
import android.provider.OpenableColumns;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.zip.CRC32;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

/**
 * Turns a picture, a GIF or somebody else's boot animation into one that fits this screen. The player skips pictures
 * that are compressed inside the zip, and it keeps every picture of a loop in graphics memory, so both are seen to here.
 */
final class Adder {
    static final int W = 1024, H = 768;
    private static final int LOOP = 60, ALL = 300, GIF_FRAMES = 45, FADE = 14, MAX_FILE = 64 << 20, MAX_PICTURE = 16 << 20;

    /** Says in plain words why a file was turned down. */
    static final class Refused extends Exception { Refused(String why) { super(why); } }

    private Adder() {}

    static File add(Context c, Uri u) throws Exception {
        String base = BootAnim.MINE + clean(displayName(c, u));
        File to = new File(BootAnim.DIR, base + ".zip");
        for (int k = 2; to.exists(); k++) to = new File(BootAnim.DIR, base + "_" + k + ".zip");
        File part = new File(to.getPath() + ".part"), copy = File.createTempFile("add", null, c.getCacheDir());
        try {
            try (InputStream in = c.getContentResolver().openInputStream(u); FileOutputStream out = new FileOutputStream(copy)) {
                byte[] b = new byte[1 << 16];
                for (int n, all = 0; (n = in.read(b)) > 0; out.write(b, 0, n)) if ((all += n) > MAX_FILE) throw new Refused("That file is over 64 MB");
            }
            byte[] head = new byte[4];
            try (InputStream in = new java.io.FileInputStream(copy)) { in.read(head); }
            try (Out out = new Out(part)) {
                if (head[0] == 'P' && head[1] == 'K') animation(copy, out);
                else if (head[0] != 'G' || head[1] != 'I' || !gif(copy, out)) picture(copy, out);
            }
            if (!Player.readable(part)) throw new Refused("There was nothing to play in it");
            BootAnim.publish(part, to);
            return to;
        } finally { part.delete(); copy.delete(); }
    }

    /** Fades in and stays. */
    private static void picture(File f, Out out) throws Exception {
        Bitmap b;
        try {
            b = ImageDecoder.decodeBitmap(ImageDecoder.createSource(f), (d, info, src) -> {
                d.setAllocator(ImageDecoder.ALLOCATOR_SOFTWARE);
                float s = Math.min((float) W / info.getSize().getWidth(), (float) H / info.getSize().getHeight());
                if (s < 1) d.setTargetSize(Math.max(1, Math.round(info.getSize().getWidth() * s)), Math.max(1, Math.round(info.getSize().getHeight() * s)));
            });
        } catch (java.io.IOException e) { throw new Refused("That isn't a picture or a boot animation"); }
        out.text("desc.txt", W + " " + H + " 30\np 1 0 part0\np 0 30 part1\n");
        Bitmap page = Bitmap.createBitmap(W, H, Bitmap.Config.ARGB_8888);
        for (int k = 1; k <= FADE; k++) { fit(page, b, 255 * k / FADE); out.picture("part0", k, page); }
        out.picture("part1", 0, page);
    }

    /** The whole GIF is the loop. False when it doesn't move, and then it's a picture. */
    @SuppressWarnings("deprecation")   // Movie is old, but nothing newer hands out a GIF's single pictures
    private static boolean gif(File f, Out out) throws Exception {
        Movie m = Movie.decodeFile(f.getPath());
        if (m == null || m.duration() <= 0 || m.width() <= 0 || m.height() <= 0) return false;
        int n = Math.max(2, Math.min(GIF_FRAMES, Math.round(m.duration() * 12 / 1000f)));
        int fps = Math.max(5, Math.min(30, Math.round(n * 1000f / m.duration())));
        out.text("desc.txt", W + " " + H + " " + fps + "\np 0 0 part0\n");
        Bitmap one = Bitmap.createBitmap(m.width(), m.height(), Bitmap.Config.ARGB_8888), page = Bitmap.createBitmap(W, H, Bitmap.Config.ARGB_8888);
        for (int k = 0; k < n; k++) {
            one.eraseColor(Color.TRANSPARENT);
            m.setTime((int) ((long) k * m.duration() / n));
            m.draw(new Canvas(one), 0, 0);
            fit(page, one, 255);
            out.picture("part0", k, page);
        }
        return true;
    }

    /** Somebody else's bootanimation.zip: same parts, same speed, every picture made to fit and stored. */
    private static void animation(File f, Out out) throws Exception {
        try (ZipFile z = new ZipFile(f)) {
            Player.Movie m;
            try { m = Player.parse(z, true); } catch (Exception e) { throw new Refused("That zip isn't a boot animation"); }
            StringBuilder desc = new StringBuilder(W + " " + H + " " + m.fps + "\n");
            int n = 0, all = 0;
            for (Player.Part p : m.parts) {
                if (p.frames.isEmpty()) continue;
                if ((all += p.frames.size()) > ALL) throw new Refused("It has more than " + ALL + " pictures");
                if (p.count != 1 && p.frames.size() > LOOP) throw new Refused("Its loop has " + p.frames.size() + " pictures, and " + LOOP + " is the most");
                desc.append(p.kind).append(' ').append(p.count).append(' ').append(p.pause).append(" part").append(n++).append('\n');
            }
            if (n == 0) throw new Refused("There are no pictures in that zip");
            Player.Part last = null;
            for (Player.Part p : m.parts) if (!p.frames.isEmpty()) last = p;
            boolean ends = last.count > 0;                       // or the screen would go black before Android is up
            if (ends) desc.append("p 0 10 part").append(n).append('\n');
            out.text("desc.txt", desc.toString());
            n = 0;
            for (Player.Part p : m.parts) {
                if (p.frames.isEmpty()) continue;
                int k = 0;
                for (ZipEntry e : p.frames) frame(z, e, "part" + n, k++, out);
                n++;
            }
            if (ends) frame(z, last.frames.get(last.frames.size() - 1), "part" + n, 0, out);
        }
    }

    private static void frame(ZipFile z, ZipEntry e, String part, int k, Out out) throws Exception {
        byte[] data = null;
        if (e.getSize() <= MAX_PICTURE) try (InputStream in = z.getInputStream(e)) { data = in.readAllBytes(); }
        if (data == null) throw new Refused("One of its pictures is over 16 MB");
        Bitmap b = BitmapFactory.decodeByteArray(data, 0, data.length);
        if (b == null) throw new Refused("One of its pictures is broken");
        if (b.getWidth() == W && b.getHeight() == H && e.getName().endsWith(".png")) { out.bytes(name(part, k), data); return; }
        Bitmap page = Bitmap.createBitmap(W, H, Bitmap.Config.ARGB_8888);
        fit(page, b, 255);
        out.picture(part, k, page);
    }

    /** As large as fits, in the middle, on black. Small pictures grow in whole steps, so that a dot stays a square. */
    private static void fit(Bitmap page, Bitmap b, int alpha) {
        float s = Math.min((float) W / b.getWidth(), (float) H / b.getHeight());
        boolean dots = s >= 2;
        if (dots) s = (int) s;
        Paint p = new Paint();
        p.setFilterBitmap(!dots);
        p.setAlpha(alpha);
        float w = Math.round(b.getWidth() * s), h = Math.round(b.getHeight() * s), x = Math.round((W - w) / 2), y = Math.round((H - h) / 2);
        Canvas c = new Canvas(page);
        c.drawColor(Color.BLACK);
        c.drawBitmap(b, null, new RectF(x, y, x + w, y + h), p);
    }

    private static String displayName(Context c, Uri u) {
        try (Cursor q = c.getContentResolver().query(u, new String[] {OpenableColumns.DISPLAY_NAME}, null, null, null)) {
            if (q != null && q.moveToFirst() && q.getString(0) != null) return q.getString(0);
        } catch (RuntimeException e) { /* some providers don't say */ }
        return "";
    }

    /** The property holds 91 signs at most, and plain letters are safe everywhere. */
    private static String clean(String n) {
        n = n.replaceFirst("\\.[A-Za-z0-9]{1,5}$", "").replaceAll("[^A-Za-z0-9]+", "_").replaceAll("^_+|_+$", "");
        if (n.length() > 24) n = n.substring(0, 24).replaceAll("_+$", "");
        return n.isEmpty() ? "My_picture" : n;
    }

    private static String name(String part, int k) { return String.format(java.util.Locale.ROOT, "%s/%04d.png", part, k); }

    /** A zip with nothing compressed in it. */
    private static final class Out implements AutoCloseable {
        private final ZipOutputStream z;
        Out(File f) throws Exception { z = new ZipOutputStream(new java.io.BufferedOutputStream(new FileOutputStream(f))); z.setMethod(ZipOutputStream.STORED); }
        void text(String n, String s) throws Exception { bytes(n, s.getBytes(java.nio.charset.StandardCharsets.UTF_8)); }
        void picture(String part, int k, Bitmap b) throws Exception {
            ByteArrayOutputStream o = new ByteArrayOutputStream(1 << 18);
            b.compress(Bitmap.CompressFormat.PNG, 100, o);
            bytes(name(part, k), o.toByteArray());
        }
        void bytes(String n, byte[] d) throws Exception {
            CRC32 c = new CRC32(); c.update(d);
            ZipEntry e = new ZipEntry(n); e.setMethod(ZipEntry.STORED); e.setSize(d.length); e.setCompressedSize(d.length); e.setCrc(c.getValue());
            z.putNextEntry(e); z.write(d); z.closeEntry();
        }
        @Override public void close() throws Exception { z.close(); }
    }
}
