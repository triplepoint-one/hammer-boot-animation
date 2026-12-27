package com.nxextras.bootanim;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.view.View;
import java.io.File;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/** Plays boot animation zips (desc.txt and its parts) into bitmaps the way Android's boot animation does. */
final class Player extends Thread {
    static final class Part { String kind; int count, pause; final List<ZipEntry> frames = new ArrayList<>(); }
    static final class Movie { int fps; final List<Part> parts = new ArrayList<>(); }

    private final List<File> files;
    private final int sample;
    private final View view;
    private final Bitmap[] ring = new Bitmap[3];   // one on screen, one maybe still being drawn, one to decode into
    private int shown = -1;
    private byte[] buf = new byte[1 << 17];
    private volatile boolean stop;

    /** One file loops for ever; several play one after another, each through its loop once. */
    Player(List<File> files, int sample, View view) {
        super("player");
        this.files = new ArrayList<>(files); this.sample = sample; this.view = view;
    }

    void quit() { stop = true; interrupt(); }

    synchronized Bitmap frame() { return shown < 0 ? null : ring[shown]; }

    static boolean readable(File f) {
        try (ZipFile z = new ZipFile(f)) {
            Movie m = parse(z, false);
            for (Part p : m.parts) if (!p.frames.isEmpty()) return true;
        } catch (Exception e) { /* a file still being copied, or not an animation */ }
        return false;
    }

    /** With inFolder, desc.txt may also sit in a folder of the zip, as it does when somebody zipped the folder itself. */
    static Movie parse(ZipFile z, boolean inFolder) throws Exception {
        String desc, at = "";
        ZipEntry d = z.getEntry("desc.txt");
        if (d == null && inFolder) for (ZipEntry e : Collections.list(z.entries())) if (e.getName().endsWith("/desc.txt")) {
            d = e; at = e.getName().substring(0, e.getName().length() - "desc.txt".length()); break;
        }
        try (InputStream in = z.getInputStream(d)) {
            byte[] b = new byte[4096]; int n = 0, r;
            while (n < b.length && (r = in.read(b, n, b.length - n)) > 0) n += r;
            desc = new String(b, 0, n, StandardCharsets.UTF_8);
        }
        List<ZipEntry> all = new ArrayList<>(Collections.list(z.entries()));
        all.sort((a, b) -> a.getName().compareTo(b.getName()));
        Movie m = new Movie();
        for (String line : desc.split("\n")) {
            String[] w = line.trim().split("\\s+");
            if (m.fps == 0) { if (w.length >= 3) m.fps = Math.max(1, Integer.parseInt(w[2])); continue; }
            if (w.length < 4 || !(w[0].equals("p") || w[0].equals("c"))) continue;
            Part p = new Part(); p.kind = w[0]; p.count = Integer.parseInt(w[1]); p.pause = Integer.parseInt(w[2]);
            for (ZipEntry e : all) if (e.getName().startsWith(at + w[3] + "/") && e.getName().matches(".*\\.(png|jpg)")) p.frames.add(e);
            m.parts.add(p);
        }
        return m;
    }

    @Override public void run() {
        List<File> order = new ArrayList<>(files);
        try {
            while (!stop && !order.isEmpty()) {
                if (order.size() > 1) Collections.shuffle(order);
                for (File f : order) {
                    long t0 = System.nanoTime();
                    play(f, order.size() > 1);
                    if (System.nanoTime() - t0 < 100_000_000L) sleep(100);   // an empty file must not spin
                }
            }
        } catch (InterruptedException e) { /* quit */ }
    }

    private void play(File f, boolean once) throws InterruptedException {
        try (ZipFile z = new ZipFile(f)) {
            Movie m = parse(z, false);
            long step = 1_000_000_000L / m.fps, due = System.nanoTime();
            for (Part p : m.parts) {
                if (p.frames.isEmpty()) continue;
                int times = p.count > 0 ? p.count : once ? 1 : Integer.MAX_VALUE;
                for (int k = 0; k < times; k++) {
                    for (ZipEntry e : p.frames) {
                        int slot = decode(z, e);
                        long now = System.nanoTime();
                        if (due < now - step) due = now;             // fell behind: go on from here, don't race
                        if (due > now) sleep((due - now) / 1_000_000L, (int) ((due - now) % 1_000_000L));
                        if (stop) return;
                        synchronized (this) { shown = slot; }
                        view.postInvalidateOnAnimation();
                        due += step;
                    }
                    due += step * p.pause;
                }
            }
            long rest = due - System.nanoTime();
            if (rest > 0) sleep(rest / 1_000_000L);
        } catch (InterruptedException e) {
            throw e;
        } catch (Exception e) {
            if (!stop) android.util.Log.w("NXBoot", "can't play " + f, e);
        }
    }

    private int decode(ZipFile z, ZipEntry e) throws Exception {
        int n = 0, size = (int) e.getSize();
        if (buf.length < size) buf = new byte[size];
        try (InputStream in = z.getInputStream(e)) { for (int r; n < size && (r = in.read(buf, n, size - n)) > 0; ) n += r; }
        int slot = (shown + 1) % ring.length;
        BitmapFactory.Options o = new BitmapFactory.Options();
        o.inSampleSize = sample; o.inMutable = true; o.inBitmap = ring[slot];
        Bitmap b;
        try { b = BitmapFactory.decodeByteArray(buf, 0, n, o); }
        catch (IllegalArgumentException x) { o.inBitmap = null; b = BitmapFactory.decodeByteArray(buf, 0, n, o); }   // another size
        if (b == null) throw new java.io.IOException("bad picture " + e.getName());
        ring[slot] = b;
        return slot;
    }
}
