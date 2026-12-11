package org.projectnativ.thor;

import java.io.ByteArrayOutputStream;
import java.io.Closeable;
import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.zip.Inflater;

/* Reads the pictures and the lettering out of the player's own copy of Tearaway, so the bottom screen and the loading
 * picture can look as the game does: its archives (PSARC), its textures (GXT) and its outline font, which is written out
 * as a TrueType file. Nothing of the game's is in this app. Plain Java, so it runs on a computer too. */
final class GamePack implements Closeable {
    private final RandomAccessFile f;
    private final Map<String, Integer> index = new HashMap<>();
    private final int[] first; private final long[] size, off; private final int[] blocks; private final int blockSize;

    GamePack(File file) throws IOException {
        f = new RandomAccessFile(file, "r");
        if (f.readInt() != 0x50534152) throw new IOException("not a PSARC");
        f.readInt(); f.readInt(); int toc = f.readInt(), ent = f.readInt(), n = f.readInt(); blockSize = f.readInt(); f.readInt();
        byte[] t = new byte[toc - 32]; f.readFully(t);
        first = new int[n]; size = new long[n]; off = new long[n];
        for (int i = 0; i < n; i++) { int p = i * ent + 16; first[i] = (int) be(t, p, 4); size[i] = be(t, p + 4, 5); off[i] = be(t, p + 9, 5); }
        int z = n * ent, w = blockSize <= 65536 ? 2 : 3;
        blocks = new int[(t.length - z) / w];
        for (int i = 0; i < blocks.length; i++) blocks[i] = (int) be(t, z + i * w, w);
        String[] names = new String(read(0), StandardCharsets.UTF_8).split("\n");
        for (int i = 0; i < names.length; i++) index.put(names[i].trim().replaceFirst("^/", ""), i + 1);
    }
    @Override public void close() throws IOException { f.close(); }
    private static long be(byte[] b, int p, int n) { long v = 0; for (int i = 0; i < n; i++) v = v << 8 | b[p + i] & 255; return v; }
    byte[] get(String name) throws IOException { Integer i = index.get(name); if (i == null || i >= first.length) throw new IOException("no " + name); return read(i); }
    private byte[] read(int i) throws IOException {
        byte[] out = new byte[(int) size[i]]; int at = 0, b = first[i]; f.seek(off[i]);
        while (at < out.length) {
            int c = blocks[b++]; if (c == 0) c = blockSize;
            byte[] d = new byte[c]; f.readFully(d);
            int got = 0;
            if (c > 2 && d[0] == 0x78) { Inflater inf = new Inflater(); inf.setInput(d); try { got = inf.inflate(out, at, out.length - at); } catch (Exception e) { got = 0; } inf.end(); }
            if (got == 0) { got = Math.min(c, out.length - at); System.arraycopy(d, 0, out, at, got); }
            at += got;
        }
        return out;
    }

    /* ---- textures */
    static final class Image { int w, h; int[] px; }   /* ARGB */
    private static int le(byte[] b, int p) { return b[p] & 255 | (b[p + 1] & 255) << 8 | (b[p + 2] & 255) << 16 | (b[p + 3] & 255) << 24; }
    private static int le16(byte[] b, int p) { return b[p] & 255 | (b[p + 1] & 255) << 8; }
    private static int pow2(int v) { int p = 1; while (p < v) p <<= 1; return p; }
    private static int morton(int x, int y, int w, int h) {
        int m = Math.min(w, h), idx = 0, bit = 0;
        for (int k = 1; k < m; k <<= 1, bit += 2) { if ((y & k) != 0) idx |= 1 << bit; if ((x & k) != 0) idx |= 2 << bit; }
        return idx + (w > h ? x / m : y / m) * m * m;
    }
    static Image gxt(byte[] d) throws IOException {
        int o = le(d, 32), type = le(d, 48), fmt = le(d, 52), w = le16(d, 56), h = le16(d, 58);
        Image im = new Image(); im.w = w; im.h = h; im.px = new int[w * h];
        if (fmt == 0x0c001000 && type == 0x60000000) {
            int st = (w + 7) / 8 * 8;
            for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) im.px[y * w + x] = le(d, o + (y * st + x) * 4);
            return im;
        }
        int kind = fmt >>> 24; if (kind != 0x85 && kind != 0x87 || (type != 0 && type != 0xa0000000)) throw new IOException("texture " + Integer.toHexString(fmt));
        int bs = kind == 0x85 ? 8 : 16, bw = (w + 3) / 4, bh = (h + 3) / 4, pw = pow2(bw), ph = pow2(bh);
        int[] c = new int[4], al = new int[8];
        for (int by = 0; by < bh; by++) for (int bx = 0; bx < bw; bx++) {
            int p = o + morton(bx, by, pw, ph) * bs; if (p + bs > d.length) continue;
            long abits = 0;
            if (bs == 16) {
                int a0 = d[p] & 255, a1 = d[p + 1] & 255; al[0] = a0; al[1] = a1;
                if (a0 > a1) for (int i = 1; i < 7; i++) al[i + 1] = ((7 - i) * a0 + i * a1) / 7;
                else { for (int i = 1; i < 5; i++) al[i + 1] = ((5 - i) * a0 + i * a1) / 5; al[6] = 0; al[7] = 255; }
                for (int i = 5; i >= 0; i--) abits = abits << 8 | d[p + 2 + i] & 255;
                p += 8;
            }
            int c0 = le16(d, p), c1 = le16(d, p + 2), bits = le(d, p + 4);
            c[0] = rgb(c0); c[1] = rgb(c1);
            if (bs == 16 || c0 > c1) { c[2] = mix(c[0], c[1], 2, 1); c[3] = mix(c[0], c[1], 1, 2); }
            else { c[2] = mix(c[0], c[1], 1, 1); c[3] = 0; }
            for (int i = 0; i < 16; i++) {
                int x = bx * 4 + (i & 3), y = by * 4 + (i >> 2), v = c[bits >>> (2 * i) & 3]; if (x >= w || y >= h) continue;
                if (bs == 16) v = v & 0xffffff | al[(int) (abits >>> (3 * i) & 7)] << 24;
                im.px[y * w + x] = v;
            }
        }
        return im;
    }
    private static int rgb(int c) { int r = c >> 11 & 31, g = c >> 5 & 63, b = c & 31; return 0xff000000 | (r << 3 | r >> 2) << 16 | (g << 2 | g >> 4) << 8 | (b << 3 | b >> 2); }
    private static int mix(int a, int b, int x, int y) { int s = x + y, v = 0xff000000; for (int k = 0; k < 24; k += 8) v |= ((a >> k & 255) * x + (b >> k & 255) * y) / s << k; return v; }

    static Image crop(Image a, int w, int h) { Image b = new Image(); b.w = w; b.h = h; b.px = new int[w * h]; for (int y = 0; y < h; y++) System.arraycopy(a.px, y * a.w, b.px, y * w, w); return b; }
    /* Iota out of the title picture: the plain blue behind goes, from the picture's edges inwards */
    static Image cutout(Image t) {
        Image im = new Image(); im.w = Math.min(t.w, 470); im.h = t.h; im.px = new int[im.w * im.h];
        for (int y = 0; y < im.h; y++) System.arraycopy(t.px, y * t.w, im.px, y * im.w, im.w);
        boolean[] gone = new boolean[im.px.length]; int[] st = new int[im.px.length * 4]; int n = 0;
        for (int x = 0; x < im.w; x++) { st[n++] = x; st[n++] = (im.h - 1) * im.w + x; }
        for (int y = 0; y < im.h; y++) { st[n++] = y * im.w; st[n++] = y * im.w + im.w - 1; }
        while (n > 0) {
            int i = st[--n]; if (gone[i] || !sky(im.px[i])) continue; gone[i] = true;
            int x = i % im.w;
            if (x > 0 && !gone[i - 1]) st[n++] = i - 1; if (x < im.w - 1 && !gone[i + 1]) st[n++] = i + 1;
            if (i >= im.w && !gone[i - im.w]) st[n++] = i - im.w; if (i < im.px.length - im.w && !gone[i + im.w]) st[n++] = i + im.w;
        }
        for (int i = 0; i < im.px.length; i++) if (!gone[i] && sky(im.px[i]) && Math.abs((im.px[i] >> 16 & 255) - 91) + Math.abs((im.px[i] >> 8 & 255) - 140) + Math.abs((im.px[i] & 255) - 174) < 40) gone[i] = true;   /* (what is shut in between arm and bag) */
        int[] of = new int[im.px.length]; int best = 0, bestN = 0, id = 0;   /* and only the biggest piece left */
        for (int s0 = 0; s0 < of.length; s0++) {
            if (gone[s0] || of[s0] != 0) continue;
            id++; int count = 0; n = 0; st[n++] = s0; of[s0] = id;
            while (n > 0) {
                int i = st[--n], x = i % im.w; count++;
                if (x > 0 && !gone[i - 1] && of[i - 1] == 0) { of[i - 1] = id; st[n++] = i - 1; } if (x < im.w - 1 && !gone[i + 1] && of[i + 1] == 0) { of[i + 1] = id; st[n++] = i + 1; }
                if (i >= im.w && !gone[i - im.w] && of[i - im.w] == 0) { of[i - im.w] = id; st[n++] = i - im.w; } if (i < of.length - im.w && !gone[i + im.w] && of[i + im.w] == 0) { of[i + im.w] = id; st[n++] = i + im.w; }
            }
            if (count > bestN) { bestN = count; best = id; }
        }
        for (int i = 0; i < of.length; i++) if (of[i] != best) gone[i] = true;
        int[] px = new int[im.px.length];
        for (int y = 0; y < im.h; y++) for (int x = 0; x < im.w; x++) {   /* a pixel in from the edge, softened */
            int i = y * im.w + x; if (gone[i]) continue; int near = 0, all = 0;
            for (int dy = -1; dy <= 1; dy++) for (int dx = -1; dx <= 1; dx++) { int X = x + dx, Y = y + dy; if (X < 0 || Y < 0 || X >= im.w || Y >= im.h) continue; all++; if (!gone[Y * im.w + X]) near++; }
            px[i] = im.px[i] & 0xffffff | 255 * Math.max(0, near * 2 - all) / Math.max(1, all) << 24;
        }
        im.px = px; return im;
    }
    private static boolean sky(int c) { int r = c >> 16 & 255, g = c >> 8 & 255, b = c & 255; return r > 52 && r < 120 && g - r > 22 && g - r < 66 && b - g > 14 && b - g < 60; }

    /* ---- the lettering: the game's own outlines as a TrueType font */
    private static int ip;
    private static int var(byte[] b) { int r = 0, s = 0, x; do { x = b[ip++] & 255; r |= (x & 127) << s; s += 7; } while (x > 127); return r; }
    private static int zz(int v) { return v >>> 1 ^ -(v & 1); }
    private static final class Out extends ByteArrayOutputStream {
        Out u8(int v) { write(v); return this; } Out u16(int v) { write(v >> 8); write(v); return this; } Out u32(long v) { u16((int) (v >> 16)); return u16((int) v); }
        void pad() { while (size() % 4 != 0) write(0); }
    }
    static synchronized byte[] ttf(byte[] d) throws Exception {
        int s = -1; for (int i = 0; i < 4096 && s < 0; i++) if (d[i] == 1 && d[i + 1] == 0x40 && (d[i + 2] & 0x80) != 0 && i > 0x80) s = i + 2;
        if (s < 0) throw new IOException("font");
        ip = s; int n = var(d); int[][] e = new int[n][4];
        for (int[] g : e) for (int k = 0; k < 4; k++) g[k] = var(d);
        ip += 1 + (d[ip] & 255) + 6; int base = ip;
        java.util.Arrays.sort(e, (a, b) -> a[0] - b[0]);
        Out glyf = new Out(), loca = new Out(), hmtx = new Out(); loca.u32(0); hmtx.u16(500).u16(0);
        loca.u32(0);   /* (.notdef: empty) */
        int maxp = 0, maxc = 0, adv = 0;
        for (int[] g : e) {
            Inflater inf = new Inflater(); inf.setInput(d, base + g[2], g[1]); byte[] u = new byte[1 << 16]; int len = inf.inflate(u); inf.end();
            ip = 0; int cnt = len > 0 ? var(u) : 0; int[] v = new int[cnt]; for (int i = 0; i < cnt; i++) v[i] = zz(var(u));
            java.util.List<java.util.List<int[]>> cs = new java.util.ArrayList<>(); java.util.List<int[]> cur = null;
            for (int q = 0; q < cnt; ) {
                int op = v[q++];
                if (op == 0) { cur = new java.util.ArrayList<>(); cs.add(cur); cur.add(new int[] {v[q], v[q + 1]}); q += 2; }
                else if (op == 1) { cur.add(new int[] {v[q], v[q + 1]}); q += 2; }
                else if (op == 3) { int[] a = cur.get(cur.size() - 1); for (int k = 1; k <= 4; k++) { double t = k / 4.0, r = 1 - t; cur.add(new int[] {
                    (int) Math.round(r * r * r * a[0] + 3 * r * r * t * v[q] + 3 * r * t * t * v[q + 2] + t * t * t * v[q + 4]), (int) Math.round(r * r * r * a[1] + 3 * r * r * t * v[q + 1] + 3 * r * t * t * v[q + 3] + t * t * t * v[q + 5])}); } q += 6; }
                else throw new IOException("outline");
            }
            int pts = 0, x0 = 9999, y0 = 9999, x1 = -9999, y1 = -9999;
            for (java.util.Iterator<java.util.List<int[]>> it = cs.iterator(); it.hasNext(); ) {
                java.util.List<int[]> c = it.next();
                for (int i = c.size() - 1; i > 0; i--) { int[] a = c.get(i), b = c.get(i - 1); if (a[0] == b[0] && a[1] == b[1]) c.remove(i); }
                while (c.size() > 1 && c.get(0)[0] == c.get(c.size() - 1)[0] && c.get(0)[1] == c.get(c.size() - 1)[1]) c.remove(c.size() - 1);
                if (c.size() < 3) { it.remove(); continue; }
                for (int[] p : c) { x0 = Math.min(x0, p[0]); y0 = Math.min(y0, p[1]); x1 = Math.max(x1, p[0]); y1 = Math.max(y1, p[1]); } pts += c.size();
            }
            int a = zz(g[3]); adv = Math.max(adv, a); hmtx.u16(a).u16(cs.isEmpty() ? 0 : x0);
            if (!cs.isEmpty()) {
                glyf.u16(cs.size()).u16(x0).u16(y0).u16(x1).u16(y1);
                int end = -1; for (java.util.List<int[]> c : cs) { end += c.size(); glyf.u16(end); }
                glyf.u16(0); for (int i = 0; i < pts; i++) glyf.u8(1);
                for (int ax = 0; ax < 2; ax++) { int last = 0; for (java.util.List<int[]> c : cs) for (int[] p : c) { glyf.u16(p[ax] - last); last = p[ax]; } }
                glyf.pad();
            }
            loca.u32(glyf.size()); maxp = Math.max(maxp, pts); maxc = Math.max(maxc, cs.size());
        }
        Out head = new Out(); head.u32(0x10000).u32(0x10000).u32(0).u32(0x5F0F3CF5L).u16(0).u16(1000).u32(0).u32(0).u32(0).u32(0).u16(-100).u16(-300).u16(1200).u16(1000).u16(0).u16(8).u16(2).u16(1).u16(0);
        Out hhea = new Out(); hhea.u32(0x10000).u16(850).u16(-250).u16(0).u16(adv).u16(0).u16(0).u16(1200).u16(1).u16(0).u16(0).u32(0).u32(0).u16(0).u16(n + 1);
        Out mx = new Out(); mx.u32(0x10000).u16(n + 1).u16(maxp).u16(maxc).u16(0).u16(0).u16(1); for (int i = 0; i < 8; i++) mx.u16(0);
        Out cmap = new Out(); int groups = 0; Out g = new Out();
        for (int i = 0; i < n; ) { int j = i; while (j + 1 < n && e[j + 1][0] == e[j][0] + 1) j++; g.u32(e[i][0]).u32(e[j][0]).u32(i + 1); groups++; i = j + 1; }
        cmap.u16(0).u16(1).u16(3).u16(10).u32(12).u16(12).u16(0).u32(16 + 12L * groups).u32(0).u32(groups); cmap.write(g.toByteArray());
        Out os2 = new Out(); os2.u16(3).u16(500).u16(400).u16(5).u16(0); for (int i = 0; i < 10; i++) os2.u16(0); os2.u16(0); for (int i = 0; i < 10; i++) os2.u8(0); for (int i = 0; i < 4; i++) os2.u32(0); os2.u32(0x4e4f4e45).u16(64).u16(32).u16(0xffff).u16(850).u16(-250).u16(0).u16(850).u16(250).u32(0).u32(0).u16(450).u16(650).u16(0).u16(32).u16(1);
        Out name = new Out(); byte[] nm = "mmpaper".getBytes(StandardCharsets.UTF_16BE); name.u16(0).u16(2).u16(30);
        for (int id = 1; id <= 2; id++) name.u16(3).u16(1).u16(0x409).u16(id).u16(nm.length).u16(0); name.write(nm);
        Out post = new Out(); post.u32(0x30000); for (int i = 0; i < 7; i++) post.u32(0);
        String[] tags = {"OS/2", "cmap", "glyf", "head", "hhea", "hmtx", "loca", "maxp", "name", "post"}; Out[] tb = {os2, cmap, glyf, head, hhea, hmtx, loca, mx, name, post};
        Out f = new Out(); f.u32(0x10000).u16(tags.length).u16(128).u16(3).u16(tags.length * 16 - 128);
        int at = 12 + 16 * tags.length;
        for (int i = 0; i < tags.length; i++) { f.write(tags[i].getBytes()); f.u32(0).u32(at).u32(tb[i].size()); at += (tb[i].size() + 3) / 4 * 4; }
        for (Out o : tb) { f.write(o.toByteArray()); f.pad(); }
        return f.toByteArray();
    }
}
