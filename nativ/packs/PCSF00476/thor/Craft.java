package org.projectnativ.thor;

import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import java.util.Random;

/* The bottom screen's look, the game's own menu's: a paper sky and hills, sheets of coloured card, its lettering, buttons
 * covered in fingerprints, and the sheet of shapes it puts wherever the rear panel is to be touched. The papers, letters
 * and pictures come from the player's copy of the game (GameArt); without them, plain colours and a system font. */
final class Craft {
    static final int SKY = 0xFF5A98CC, SKY_LOW = 0xFF93C2E8, HILL = 0xFF7DB36A, HILL_FAR = 0xFF4C9A86;
    static final int SHEET = 0xFF78BABF, HEADING = 0xFF2E4D55, NOTE = 0xFF3A5E66, YELLOW = 0xFFFDE07C, WHITE = 0xFFFFFFFF;
    static final int GOLD = 0xFFDDA83E, TEAL = 0xFF438384, ORANGE = 0xFFE2703C, STRIP = 0xFFA9A9A9, BLACK = 0xFF1D1D1D;
    /* the names the import screen knows */
    static final int PAPER = TEAL, INK = WHITE, RED = GOLD, FELT_DARK = 0xFF4F8C92, THREAD = 0x00FFFFFF, ON_PAD = HEADING;

    final float dp;
    final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG), line = new Paint(Paint.ANTI_ALIAS_FLAG), text = new Paint(Paint.ANTI_ALIAS_FLAG), pic = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Paint card = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Typeface hand = Typeface.create("casual", Typeface.BOLD);

    Craft(float dp) {
        this.dp = dp;
        line.setStyle(Paint.Style.STROKE); line.setStrokeCap(Paint.Cap.ROUND); line.setStrokeJoin(Paint.Join.ROUND);
        text.setTextAlign(Paint.Align.CENTER); letters(0);
    }

    /* ---- letters */
    void letters(int lang) { face(false); }
    void face(boolean heavy) { Typeface t = GameArt.font(heavy); text.setTypeface(t != null ? t : lettersFallback); }
    private final Typeface lettersFallback = Typeface.DEFAULT_BOLD;
    void fit(String s, float size, float room) {
        text.setTextSize(size); float w = text.measureText(s); if (w > room && w > 0) text.setTextSize(size * Math.max(.45f, room / w));
    }
    /* words with the soft shadow the game's have */
    void words(Canvas c, String s, float x, float y, int colour) {
        if (colour != HEADING && colour != NOTE) { text.setColor(0x70204048); c.drawText(s, x, y + 1.6f * dp, text); }
        text.setColor(colour); c.drawText(s, x, y, text);
    }

    /* ---- paper */
    private Paint paper(String name, int colour, float scale) {   /* that texture, in that colour */
        Bitmap b = GameArt.get(name);
        card.setShader(null); card.setColorFilter(null); card.setColor(colour); card.setAlpha(255);
        if (b != null) {
            BitmapShader s = new BitmapShader(b, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT); Matrix m = new Matrix(); m.setScale(scale * dp, scale * dp); s.setLocalMatrix(m);
            card.setColor(0xFFFFFFFF); card.setShader(s); card.setColorFilter(new PorterDuffColorFilter(colour, PorterDuff.Mode.MULTIPLY));
        }
        return card;
    }
    private Path torn(RectF r, float wob, long seed) {
        Random n = new Random(seed); Path p = new Path(); float st = 5 * dp;
        p.moveTo(r.left, r.top);
        for (float x = r.left + st; x < r.right; x += st * (.5f + n.nextFloat())) p.lineTo(x, r.top + (n.nextFloat() - .5f) * wob);
        p.lineTo(r.right, r.top);
        for (float y = r.top + st; y < r.bottom; y += st * (.5f + n.nextFloat())) p.lineTo(r.right + (n.nextFloat() - .5f) * wob, y);
        p.lineTo(r.right, r.bottom);
        for (float x = r.right - st; x > r.left; x -= st * (.5f + n.nextFloat())) p.lineTo(x, r.bottom + (n.nextFloat() - .5f) * wob);
        p.lineTo(r.left, r.bottom);
        for (float y = r.bottom - st; y > r.top; y -= st * (.5f + n.nextFloat())) p.lineTo(r.left + (n.nextFloat() - .5f) * wob, y);
        p.close(); return p;
    }
    private void shadow(Canvas c, Path p, float far) {
        fill.setStyle(Paint.Style.FILL); fill.setColor(0xFF102028);
        for (int i = 3; i >= 1; i--) { fill.setAlpha(22); c.save(); c.translate(far * .3f * i, far * .55f * i); c.drawPath(p, fill); c.restore(); }
        fill.setAlpha(255);
    }
    /* a sheet of card: its shadow, the white core where it tore, its face */
    void sheet(Canvas c, RectF r, int colour, long seed, String texture, float scale) {
        Path out = torn(new RectF(r.left - 2.4f * dp, r.top - 2.4f * dp, r.right + 2.4f * dp, r.bottom + 2.4f * dp), 3.4f * dp, seed + 1);
        shadow(c, out, 5 * dp);
        fill.setColor(0xFFF4F1EA); c.drawPath(out, fill);
        c.drawPath(torn(r, 2.6f * dp, seed), paper(texture, colour, scale));
    }
    private void hill(Canvas c, float w, float h, float left, float mid, float right, int colour, long seed) {
        Random n = new Random(seed);
        for (int pass = 0; pass < 3; pass++) {
            Path p = new Path(); p.moveTo(-9, h + 9); Random k = new Random(seed + (pass == 2 ? 1 : 0));
            for (float x = -9; x <= w + 9; x += 6 * dp) { float u = x / w, y = left * (1 - u) * (1 - u) + 2 * mid * u * (1 - u) + right * u * u; p.lineTo(x, y + (k.nextFloat() - .5f) * 3 * dp + (pass == 2 ? 2.6f * dp : 0)); }
            p.lineTo(w + 9, h + 9); p.close();
            if (pass == 0) { fill.setColor(0x30102028); c.save(); c.translate(0, -5 * dp); c.drawPath(p, fill); c.restore(); }
            else if (pass == 1) { fill.setColor(0xFFF4F1EA); c.drawPath(p, fill); }
            else c.drawPath(p, paper("paper", colour, .5f));
        }
    }

    /* the board: the menu's paper sky, with hills below */
    void cardboard(Canvas c, float w, float h) {
        fill.setStyle(Paint.Style.FILL); fill.setShader(new LinearGradient(0, 0, 0, h, SKY, SKY_LOW, Shader.TileMode.CLAMP)); fill.setAlpha(255); c.drawRect(0, 0, w, h, fill); fill.setShader(null);
        Bitmap b = GameArt.get("paper");
        if (b != null) { Paint p = paper("paper", 0xFFFFFFFF, .5f); p.setColorFilter(null); p.setXfermode(new android.graphics.PorterDuffXfermode(PorterDuff.Mode.MULTIPLY)); c.drawRect(0, 0, w, h, p); p.setXfermode(null); }
        hill(c, w, h, h * .80f, h * .62f, h * .78f, HILL_FAR, 5);
        hill(c, w, h, h * .93f, h * .84f, h * .80f, HILL, 9);
    }
    /* the settings' paper: the menu's blue sheet, its torn edge to the left */
    void drawer(Canvas c, float w, float h) {
        sheet(c, new RectF(14 * dp, -12 * dp, w + 12 * dp, h + 12 * dp), SHEET, 21, "paper", .5f);
        fill.setColor(0xFFFFFFFF); fill.setAlpha(20);   /* a fold or two across it */
        Path p = new Path(); p.moveTo(w * .42f, 0); p.lineTo(w * .66f, 0); p.lineTo(w * .52f, h); p.lineTo(w * .2f, h); p.close(); c.drawPath(p, fill); fill.setAlpha(255);
    }
    /* the touch sheet: white, all over the shapes that mean the rear panel in the game */
    void pad(Canvas c, RectF r) { sheet(c, r, 0xFFFBFAF6, 77, "drum", .42f); }
    /* a plain card (the first start's) */
    void felt(Canvas c, RectF r, float radius) { sheet(c, r, SHEET, 77, "paper", .5f); }
    void stitch(Canvas c, RectF r, float radius, int colour) {}

    /* ---- the menu's parts */
    void picture(Canvas c, String name, RectF to) { Bitmap b = GameArt.get(name); if (b != null) c.drawBitmap(b, null, to, pic); }
    void picture(Canvas c, String name, RectF to, int tint) { pic.setColorFilter(new PorterDuffColorFilter(tint, PorterDuff.Mode.SRC_IN)); picture(c, name, to); pic.setColorFilter(null); }
    boolean has(String name) { return GameArt.get(name) != null; }

    /* the paper ball in the corner, or a stand-in */
    void ball(Canvas c, RectF r, boolean pressed) {
        RectF q = new RectF(r); if (pressed) q.inset(r.width() * .03f, r.height() * .03f);
        if (has("c1")) { picture(c, "c1", q); return; }
        Random n = new Random(4); int[] col = {0xFF2F6B4A, 0xFF8BC34A, 0xFF33408F, 0xFF8B2A2A, 0xFFE2703C};
        for (int i = 0; i < 14; i++) { float x = q.left + n.nextFloat() * q.width() * .7f, y = q.top + (.2f + n.nextFloat() * .7f) * q.height(); fill.setColor(col[i % 5]); c.save(); c.rotate(n.nextInt(90), x, y); c.drawRect(x - 24 * dp, y - 20 * dp, x + 24 * dp, y + 20 * dp, fill); c.restore(); }
    }
    /* the grey strip of card with the menu's name on it */
    void strip(Canvas c, RectF r, float deg, String s) {
        c.save(); c.rotate(deg, r.left, r.centerY());
        sheet(c, r, STRIP, 61, "paper", .5f);
        face(true); text.setTextAlign(Paint.Align.CENTER); fit(s, r.height() * .62f, r.width() * .62f); text.setColor(BLACK);
        c.drawText(s, r.left + r.width() * .6f, r.centerY() + text.getTextSize() * .33f, text); face(false);
        c.restore();
    }
    /* a heading, and the line that runs on from it */
    void heading(Canvas c, String s, float x, float y, float right) {
        face(true); text.setTextAlign(Paint.Align.LEFT); text.setLetterSpacing(.05f); fit(s, 25 * dp, right - x - 60 * dp); words(c, s, x, y, HEADING);
        float e = x + text.measureText(s) + 14 * dp; text.setLetterSpacing(0); face(false);
        line.setPathEffect(null); line.setStrokeWidth(3.4f * dp); line.setColor(HEADING); if (e < right) c.drawLine(e, y - 8 * dp, right, y - 8 * dp, line);
    }
    /* a button: a blob of colour, all fingerprints */
    void blob(Canvas c, RectF r, int colour, boolean pressed) {
        RectF q = new RectF(r); if (pressed) q.inset(2 * dp, 2 * dp);
        Random n = new Random((long) (r.left * 3 + r.top)); float rad = Math.min(q.height() / 2, 26 * dp); Path p = new Path(); int N = 44; float[] x = new float[N], y = new float[N];
        for (int i = 0; i < N; i++) {
            double a = i * Math.PI * 2 / N; float ux = (float) Math.cos(a), uy = (float) Math.sin(a), m = 5f;
            float k = (float) Math.pow(Math.pow(Math.abs(ux), m) + Math.pow(Math.abs(uy), m), -1 / m); float w = q.width() / 2, h = q.height() / 2;
            float px = ux * k * w, py = uy * k * h; if (Math.abs(px) > w - rad) { float over = Math.abs(px) - (w - rad); float cap = (float) Math.sqrt(Math.max(0, rad * rad - over * over)) + (h - rad); py = Math.signum(py) * Math.min(Math.abs(py), cap); }
            float j = (n.nextFloat() - .5f) * 2.2f * dp; x[i] = q.centerX() + px + j; y[i] = q.centerY() + py + j;
        }
        p.moveTo((x[0] + x[N - 1]) / 2, (y[0] + y[N - 1]) / 2); for (int i = 0; i < N; i++) { int k = (i + 1) % N; p.quadTo(x[i], y[i], (x[i] + x[k]) / 2, (y[i] + y[k]) / 2); } p.close();
        if (!pressed) shadow(c, p, 2.4f * dp);
        c.drawPath(p, paper("touch", colour, .5f));
        line.setPathEffect(null); line.setStrokeWidth(2.4f * dp); line.setColor(0xFF000000); line.setAlpha(36); c.drawPath(p, line); line.setAlpha(255);
    }
    void button(Canvas c, RectF r, int colour, boolean pressed, String s) {
        blob(c, r, colour, pressed); face(true); text.setTextAlign(Paint.Align.CENTER); fit(s, Math.min(22 * dp, r.height() * .5f), r.width() - 30 * dp); words(c, s, r.centerX(), r.centerY() + text.getTextSize() * .33f, WHITE); face(false);
    }
    void tag(Canvas c, float cx, float cy, float w, float h, float deg, int colour, int ink, String title, String value) { button(c, new RectF(cx - w / 2, cy - h / 2, cx + w / 2, cy + h / 2), colour, false, title); }

    /* a setting: its name and what it is, and to the right its box with the tick, its value, or a picture */
    void row(Canvas c, RectF r, boolean pressed, String title, String note, String value, int on, String image) {
        if (pressed) { fill.setStyle(Paint.Style.FILL); fill.setColor(0x24FFFFFF); c.drawRoundRect(r, 10 * dp, 10 * dp, fill); }
        float x = r.left + 4 * dp, end = r.right - 6 * dp, cy = r.centerY(), room = end - x - 10 * dp;
        if (on >= 0) {
            float s = 46 * dp; RectF b = new RectF(end - s, cy - s / 2, end, cy + s / 2); room -= s;
            if (has("box")) { b.offset(0, 1.5f * dp); picture(c, "box", b, 0x50204048); b.offset(0, -1.5f * dp); picture(c, "box", b, WHITE); if (on == 1) { b.inset(-4 * dp, -4 * dp); b.offset(3 * dp, -4 * dp); picture(c, "tick", b, YELLOW); } }
            else { line.setColor(WHITE); line.setStrokeWidth(4 * dp); b.inset(8 * dp, 8 * dp); c.drawRoundRect(b, 4 * dp, 4 * dp, line); if (on == 1) { line.setColor(YELLOW); c.drawLine(b.left + 6 * dp, cy, b.centerX(), b.bottom - 6 * dp, line); c.drawLine(b.centerX(), b.bottom - 6 * dp, b.right + 4 * dp, b.top - 2 * dp, line); } }
        } else if (image != null && has(image)) {
            Bitmap b = GameArt.get(image); float h = r.height() * .96f, w = h * b.getWidth() / b.getHeight(); picture(c, image, new RectF(end - w, cy - h / 2, end, cy + h / 2)); room -= w;
        } else if (value != null) {
            boolean number = !value.isEmpty() && Character.isDigit(value.charAt(0));
            face(true); text.setTextAlign(Paint.Align.RIGHT); fit(value, (number ? 30 : 21) * dp, r.width() * .42f); float w = text.measureText(value); words(c, value, end, cy + text.getTextSize() * .34f, number ? YELLOW : WHITE); room -= w; face(false);
        }
        text.setTextAlign(Paint.Align.LEFT); face(true); fit(title, 19 * dp, room); words(c, title, x, cy - 1 * dp, WHITE); face(false);
        fit(note, 14 * dp, room); words(c, note, x, cy + 18 * dp, HEADING);
        line.setPathEffect(null); line.setStrokeWidth(1.6f * dp); line.setColor(HEADING); line.setAlpha(60); c.drawLine(r.left, r.bottom + 2 * dp, r.right, r.bottom + 2 * dp, line); line.setAlpha(255);
        text.setTextAlign(Paint.Align.CENTER);
    }

    /* a finger through the paper: the hole, the flaps folded back out of it, and the dark behind */
    void hole(Canvas c, float x, float y, float turn, float scale, long seed) {
        final int N = 9; float rad = 34 * dp * scale; Random n = new Random(seed); float[] hx = new float[N], hy = new float[N];
        Path h = new Path();
        for (int i = 0; i < N; i++) {
            double a = (i + (n.nextFloat() - .5f) * .5f) * Math.PI * 2 / N; float q = rad * (.84f + n.nextFloat() * .28f);
            hx[i] = x + (float) Math.cos(a) * q; hy[i] = y + (float) Math.sin(a) * q; if (i == 0) h.moveTo(hx[i], hy[i]); else h.lineTo(hx[i], hy[i]);
        }
        h.close();
        fill.setStyle(Paint.Style.FILL); fill.setColor(0x2A102028); c.save(); c.translate(2 * dp, 6 * dp); c.scale(1.45f, 1.45f, x, y); c.drawPath(h, fill); c.restore();
        fill.setColor(0xFFD9F6F2); c.drawPath(h, fill);
        fill.setColor(0xFF78BABF); fill.setAlpha(70); c.drawCircle(x, y + rad * .12f, rad * .62f, fill); fill.setAlpha(255);   /* daylight through it */
        for (int i = 0; i < N; i++) {
            int k = (i + 1) % N; double m = Math.atan2((hy[i] + hy[k]) / 2 - y, (hx[i] + hx[k]) / 2 - x); float q = rad * (1.5f + n.nextFloat() * .35f + (float) Math.sin(Math.toRadians(turn) + i) * .04f);
            Path f = new Path(); f.moveTo(hx[i], hy[i]); f.lineTo(x + (float) Math.cos(m) * q, y + (float) Math.sin(m) * q); f.lineTo(hx[k], hy[k]); f.close();
            int v = 214 + (int) (34 * (.5 - .5 * Math.sin(m))) ; c.drawPath(f, paper("paper", 0xFF000000 | v << 16 | v << 8 | (v - 8), .5f));
            line.setPathEffect(null); line.setColor(0xFF9AA0A0); line.setAlpha(120); line.setStrokeWidth(1 * dp); c.drawPath(f, line); line.setAlpha(255);
        }
    }
    /* the scraps that fly off as it tears: t 0-1 */
    void scraps(Canvas c, float x, float y, float t) {
        Random n = new Random((long) (x * 7 + y * 13)); fill.setStyle(Paint.Style.FILL); int[] col = {0xFFF39A2B, 0xFF2E5BD6, 0xFF1B9E3E, 0xFFE63E9B, 0xFF8A5A2B, 0xFFFFFFFF};
        for (int i = 0; i < 10; i++) {
            float a = n.nextFloat() * 6.283f, q = (26 + (40 + n.nextFloat() * 60) * t) * dp, s = (3 + n.nextFloat() * 5) * dp, px = x + (float) Math.cos(a) * q, py = y + (float) Math.sin(a) * q + 34 * dp * t * t;
            c.save(); c.rotate(n.nextFloat() * 360 + t * 300, px, py); fill.setColor(col[n.nextInt(6)]); fill.setAlpha((int) (255 * (1 - t)));
            Path p = new Path(); p.moveTo(px - s, py - s * .5f); p.lineTo(px + s * .8f, py - s * .7f); p.lineTo(px + s, py + s * .4f); p.lineTo(px - s * .5f, py + s * .7f); p.close(); c.drawPath(p, fill); c.restore();
        }
        fill.setAlpha(255);
    }
    /* while the game loads: the hills again, the sun turning, and a letter for You hopping along among confetti. land is
     * the sky and hills, t seconds (in twelfths, as paper is filmed) */
    void letter(Canvas c, float w, float h, Bitmap land, float t) {
        Path rim = torn(new RectF(-8 * dp, -9 * dp, w + 8 * dp, 30 * dp), 6 * dp, 31);
        shadow(c, rim, -5 * dp); fill.setStyle(Paint.Style.FILL); fill.setColor(0xFFF4F1EA); c.drawPath(rim, fill);
        if (land != null) c.drawBitmap(land, 0, 0, null);
        float cx = w / 2, cy = h * .42f;
        for (int ring = 0; ring < 2; ring++) for (int i = 0; i < 22; i++) {   /* the sun */
            Random n = new Random((i + 1 + ring * 40) * 0x9E3779B97F4A7C15L); double a = (ring == 0 ? .12 : -.16) * t + i * Math.PI / 11; float r1 = (ring == 0 ? 196 : 160) * (.94f + .12f * n.nextFloat()) * dp, r0 = 92 * dp;
            Path p = new Path(); p.moveTo(cx + (float) Math.cos(a - .13) * r0, cy + (float) Math.sin(a - .13) * r0); p.lineTo(cx + (float) Math.cos(a) * r1, cy + (float) Math.sin(a) * r1); p.lineTo(cx + (float) Math.cos(a + .13) * r0, cy + (float) Math.sin(a + .13) * r0); p.close();
            fill.setColor(0x22301800); c.save(); c.translate(2 * dp, 4 * dp); c.drawPath(p, fill); c.restore();
            fill.setColor(ring == 0 ? 0xFFF59A2E : 0xFFFFD24A); c.drawPath(p, fill);
        }
        fill.setColor(0xFFFFFDF2); c.drawCircle(cx, cy, 112 * dp, fill); fill.setColor(0xFFFFDD62); c.drawCircle(cx, cy, 107 * dp, fill);
        float hop = (float) Math.abs(Math.sin(t * 4.2)), y = cy + 24 * dp - hop * 26 * dp, ew = 278 * dp, eh = 186 * dp;
        fill.setColor(0x38102028); float sw = (112 - 20 * hop) * dp; c.drawOval(new RectF(cx - sw, h * .87f - 9 * dp, cx + sw, h * .87f + 9 * dp), fill);
        c.save(); c.rotate((float) Math.sin(t * 4.2) * 4 - 3, cx, y);
        RectF r = new RectF(cx - ew / 2, y - eh / 2, cx + ew / 2, y + eh / 2); sheet(c, r, 0xFFF3C79A, 41, "paper", .5f);
        line.setPathEffect(null); line.setStrokeWidth(2 * dp); line.setColor(0xFFB07A4C); line.setAlpha(90);   /* the folds of it */
        Path f = new Path(); f.moveTo(r.left, r.bottom); f.lineTo(cx, cy = y + 4 * dp); f.lineTo(r.right, r.bottom); c.drawPath(f, line); line.setAlpha(255);
        if (has("stamp")) { Bitmap b = GameArt.get("stamp"); float sh = 92 * dp, sx = sh * b.getWidth() / b.getHeight(); RectF q = new RectF(r.right - sx - 12 * dp, r.top + 10 * dp, r.right - 12 * dp, r.top + 10 * dp + sh); fill.setColor(0x30102028); c.drawRect(q.left + 3 * dp, q.top + 4 * dp, q.right + 1 * dp, q.bottom + 1 * dp, fill); picture(c, "stamp", q); }
        line.setColor(HEADING); line.setAlpha(150); line.setStrokeWidth(3 * dp);   /* the postmark */
        c.drawCircle(r.right - 112 * dp, r.top + 56 * dp, 30 * dp, line); c.drawCircle(r.right - 112 * dp, r.top + 56 * dp, 21 * dp, line);
        for (int i = 0; i < 3; i++) { Path q = new Path(); float qy = r.top + (44 + i * 12) * dp; q.moveTo(r.right - 82 * dp, qy); for (int j = 1; j < 9; j++) q.lineTo(r.right - (82 - j * 6) * dp, qy + (j % 2 == 0 ? 0 : 4) * dp); c.drawPath(q, line); }
        line.setColor(0xFF5A3A24); line.setAlpha(200); line.setStrokeWidth(4 * dp);   /* who it's for */
        for (int i = 0; i < 3; i++) { Random n = new Random(i + 5); Path q = new Path(); float qy = r.top + (112 + i * 22) * dp, qx = r.left + 28 * dp; q.moveTo(qx, qy); for (int j = 0; j < (i == 2 ? 5 : 9); j++) { float x1 = qx + 12 * dp; q.quadTo(qx + 6 * dp, qy - (4 + 7 * n.nextFloat()) * dp, x1, qy); qx = x1; } c.drawPath(q, line); }
        line.setAlpha(255); c.restore();
        int[] col = {0xFFF39A2B, 0xFF2E5BD6, 0xFF1B9E3E, 0xFFE63E9B, 0xFFFFFFFF, 0xFF6EC6F0};   /* confetti */
        for (int i = 0; i < 30; i++) {
            Random n = new Random((i + 1) * 0x9E3779B97F4A7C15L); float span = h + 60 * dp, px = n.nextFloat() * w + 16 * dp * (float) Math.sin(t * 1.4f + i), py = (n.nextFloat() * span + t * (34 + 50 * n.nextFloat()) * dp) % span - 30 * dp, s = (5 + 5 * n.nextFloat()) * dp, sq = .35f + .65f * (float) Math.abs(Math.sin(t * 2.2f + i));
            c.save(); c.rotate((t * 70 + i * 47) % 360, px, py); fill.setColor(0x22102028); c.drawRect(px - s + 2 * dp, py - s * sq * .7f + 3 * dp, px + s + 2 * dp, py + s * sq * .7f + 3 * dp, fill); fill.setColor(col[i % 6]); c.drawRect(px - s, py - s * sq * .7f, px + s, py + s * sq * .7f, fill); c.restore();
        }
    }
}
