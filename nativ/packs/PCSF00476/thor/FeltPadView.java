package org.projectnativ.thor;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.RectF;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;

/* The Thor's bottom screen, as Tearaway's own menu looks: the sheet of shapes that is the Vita's rear touch panel, and the
 * menu's ball of paper in the corner, which unfolds into the settings. The paper is drawn once into a bitmap; only the
 * holes the fingers make move. */
public class FeltPadView extends View {
    private static final int MAX = 4;
    private final Craft k;
    private final SharedPreferences prefs;
    private Bitmap board, land;
    private static boolean began; private static final long born = SystemClock.uptimeMillis(); private boolean loading = !began; private long loadAt; private float loadFrom = loading ? 1 : 0;   /* the game loading: a letter on its way, over it all */
    private final RectF pad = new RectF();
    private final RectF ball = new RectF(), strip = new RectF(), back = new RectF(), shake = new RectF();
    private boolean shakePress; private long shookAt = -9999;   /* Iota, shaking the world: the game asks for the handheld to be shaken */
    private long foldAt = -1;   /* the ball unfolding, or folding up again */
    private final float[] fx = new float[MAX], fy = new float[MAX];
    private final boolean[] fdown = new boolean[MAX];
    private final int[] fid = new int[MAX];
    private final float[] rx = new float[8], ry = new float[8]; private final long[] rt = new long[8]; private int rn;
    private boolean drawer, welcome, btnPressed;
    private int drawerPress = -1;
    private final RectF[] tags = new RectF[8];   /* the settings, a row each */
    private final RectF[] langs = new RectF[Lang.KEYS.length];   /* the languages page */
    private final RectF restart = new RectF();
    private boolean page;   /* the languages, over the settings */
    private int lang, started;   /* the language chosen, and the one the game started in */
    private int rw;   /* the next ripple's slot */
    private android.os.Vibrator buzz;

    public FeltPadView(Context c) {
        super(c);
        GameArt.ready(c.getApplicationContext());
        k = new Craft(c.getResources().getDisplayMetrics().density);
        prefs = c.getSharedPreferences("thor", Context.MODE_PRIVATE);
        welcome = !prefs.getBoolean("welcome_seen", false);
        for (int i = 0; i < MAX; i++) fid[i] = -1;
        for (int i = 0; i < tags.length; i++) tags[i] = new RectF();
        for (int i = 0; i < langs.length; i++) langs[i] = new RectF();
        lang = started = Lang.chosen(c.getApplicationContext());
    }

    @Override protected void onSizeChanged(int w, int h, int ow, int oh) {
        float dp = k.dp, bar = 92 * dp, b = 148 * dp;
        pad.set(18 * dp, 16 * dp, w - 18 * dp, h - bar);
        ball.set(-b * .1f, h - b * .9f, b * .9f, h + b * .1f);
        strip.set(60 * dp, h - 76 * dp, 340 * dp, h - 20 * dp);
        shake.set(w - 164 * dp, h - 47 * dp, w - 12 * dp, h - 7 * dp);
        back.set(w - 244 * dp, h - 72 * dp, w - 20 * dp, h - 18 * dp);
        restart.set(34 * dp, h - 72 * dp, 250 * dp, h - 18 * dp);
        board = Bitmap.createBitmap(Math.max(1, w), Math.max(1, h), Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(board);
        k.cardboard(c, w, h); k.pad(c, pad);
        land = Bitmap.createBitmap(Math.max(1, w), Math.max(1, h), Bitmap.Config.ARGB_8888); k.cardboard(new Canvas(land), w, h);
        float l = 36 * dp, r = w - 20 * dp, top = 62 * dp, end = h - 88 * dp, gap = 26 * dp, rh = (end - top) / 4, half = (r - l - gap) / 2;
        for (int i = 0; i < tags.length; i++) { float x = l + (i % 2) * (half + gap), y = top + (i / 2) * rh; tags[i].set(x, y + 3 * dp, x + half, y + rh - 5 * dp); }
        float g = 10 * dp, lh = (end - top - g * 4) / 5, third = (r - l - g * 2) / 3;
        for (int i = 0; i < langs.length; i++) { float x = l + (i % 3) * (third + g), y = top + (i / 3) * (lh + g); langs[i].set(x, y, x + third, y + lh); }
    }

    /* ---- drawing */
    private static final float FOLD = 420f;
    @Override protected void onDraw(Canvas c) {
        k.letters(lang);
        long now = SystemClock.uptimeMillis(); boolean anim = false;
        float f = drawer ? 1 : 0;
        if (foldAt >= 0) { f = Math.min(1, (now - foldAt) / FOLD); if (f >= 1) foldAt = -1; else anim = true; if (!drawer) f = 1 - f; }
        int frame = foldAt >= 0 || (f > 0 && f < 1) ? (int) (f * 9) : drawer ? 9 : 0;
        float load = loadedUp(now);
        if (load >= 1 && !drawer && foldAt < 0 && !welcome) { drawLoading(c, now, 1); postInvalidateDelayed(83); return; }
        if (frame < 5) {
            if (board != null) c.drawBitmap(board, 0, 0, null);
            for (int i = 0; i < rn; i++) { float t = (now - rt[i]) / 520f; if (t < 1) { k.scraps(c, rx[i], ry[i], t); anim = true; } }
            float turn = (now % 1600) * 360f / 1600f;
            for (int i = 0; i < MAX; i++) if (fdown[i]) { k.hole(c, fx[i], fy[i], turn, 1f, i * 31 + 7); anim = true; }
            if (now - shookAt < 1200) anim = true;
            iota(c, now);
            k.button(c, shake, Craft.GOLD, shakePress, tr(Lang.SHAKE));
            k.strip(c, strip, -4, tr(Lang.SETTINGS).toUpperCase());
        } else drawDrawer(c);
        if (frame == 0) k.ball(c, ball, btnPressed);
        else if (frame < 9) unfold(c, frame);
        if (load > 0 && frame == 0 && !welcome) { drawLoading(c, now, load); anim = true; }
        if (welcome) drawWelcome(c);
        if (anim) postInvalidateOnAnimation();
    }
    /* how far up the loading's sheet is, 0-1 */
    private float loadedUp(long now) { float t = (now - loadAt) / (loading ? 900f : 600f); return loading ? Math.min(1, loadFrom + t) : Math.max(0, loadFrom - t); }
    private void drawLoading(Canvas c, long now, float up) {
        float w = getWidth(), h = getHeight(), e = up * up * (3 - 2 * up);
        c.save(); c.translate(0, (1 - e) * (h + 24 * k.dp)); k.letter(c, w, h, land, (now / 83) * 83 / 1000f % 3600); c.restore();
    }
    /* Iota, peeking over the hill */
    private void iota(Canvas c, long now) {
        Bitmap b = GameArt.get("iota"); if (b == null) return;
        float h = 176 * k.dp, w = h * b.getWidth() / b.getHeight(), x = getWidth() - w - 14 * k.dp, y = getHeight() - 122 * k.dp, s = now - shookAt < 1200 ? (float) Math.sin((now - shookAt) * .03) : 0;
        x += s * 7 * k.dp; c.save(); c.rotate(-3 + s * 6, x + w / 2, y + h / 2); k.picture(c, "iota", new RectF(x, y, x + w, y + h)); c.restore();
    }
    /* the game's own pictures of its paper ball opening out */
    private void unfold(Canvas c, int frame) {
        String n = "c" + Math.max(1, Math.min(8, frame)); Bitmap b = GameArt.get(n); if (b == null) { k.ball(c, ball, false); return; }
        float w = getWidth(), h = getHeight();
        if (frame <= 4) { float s = ball.width() / 256f * (1 + frame * .45f), bw = b.getWidth() * s, bh = b.getHeight() * s; k.picture(c, n, new RectF(ball.left, h - bh + 10 * k.dp, ball.left + bw, h + 10 * k.dp)); }
        else k.picture(c, n, new RectF(-w * .02f, -h * .02f, w * 1.02f, h * 1.02f));
    }

    private void drawDrawer(Canvas c) {
        float w = getWidth(), h = getHeight();
        k.cardboard(c, w, h); k.drawer(c, w, h);
        String head = tr(page ? Lang.LANGUAGE : Lang.SETTINGS).toUpperCase();
        k.heading(c, head, tags[0].left, 42 * k.dp, tags[1].right);
        if (page) for (int i = 0; i < langs.length; i++) k.button(c, langs[i], lang == i ? Craft.GOLD : Craft.TEAL, drawerPress == i, Lang.NAMES[i]);
        else {
            k.row(c, tags[0], drawerPress == 0, tr(Lang.PHOTO), tr(Lang.PHOTO_NOTE), tr(Lang.PHOTO_CHOOSE), -1, "stamp");
            row(c, 1, tr(Lang.LANGUAGE), tr(Lang.LANGUAGE_NOTE), Lang.NAMES[lang], -1);
            row(c, 2, tr(Lang.FPS), tr(Lang.FPS_NOTE), null, ThorBridge.fps() ? 1 : 0);
            row(c, 3, tr(Lang.RES), tr(Lang.RES_NOTE), ThorBridge.renderScale() + "x", -1);
            row(c, 4, tr(Lang.L2), tr(Lang.L2_NOTE), null, ThorBridge.getInt("thor_l2_rear", 1));
            row(c, 5, tr(Lang.SHARP), tr(Lang.SHARP_NOTE), sharpName(), -1);
            row(c, 6, tr(Lang.BUZZ), tr(Lang.BUZZ_NOTE), null, ThorBridge.getInt("thor_buzz", 1));
            row(c, 7, tr(Lang.VOLUME), tr(Lang.VOLUME_NOTE), Math.round(ThorBridge.getFloat("volume", 1f) * 100) + "%", -1);
        }
        boolean change = lang != started;
        if (change) k.button(c, restart, Craft.ORANGE, drawerPress == RESTART, tr(Lang.RESTART));
        else if (page) { k.text.setTextAlign(android.graphics.Paint.Align.LEFT); k.fit(tr(Lang.LOSS), 15 * k.dp, back.left - tags[0].left - 16 * k.dp); k.words(c, tr(Lang.LOSS), tags[0].left, back.centerY() + 5 * k.dp, Craft.HEADING); k.text.setTextAlign(android.graphics.Paint.Align.CENTER); }
        k.button(c, back, Craft.GOLD, btnPressed, tr(page ? Lang.BACK : Lang.TO_GAME));
    }
    private static final int RESTART = 100;
    private String tr(int what) { return Lang.tr(lang, what); }
    private void row(Canvas c, int i, String title, String note, String value, int on) { k.row(c, tags[i], drawerPress == i, title, note, value, on < 0 ? -1 : on != 0 ? 1 : 0, null); }

    private void drawWelcome(Canvas c) {
        c.drawColor(0x90102028);
        float w = getWidth(), h = getHeight(), cw = w * .86f, ch = h * .60f, cx = w / 2, cy = h * .43f, dp = k.dp;
        c.save(); c.rotate(-1.2f, cx, cy);
        RectF r = new RectF(cx - cw / 2, cy - ch / 2, cx + cw / 2, cy + ch / 2);
        k.sheet(c, r, Craft.SHEET, 13, "paper", .5f);
        k.heading(c, tr(Lang.HELP_TITLE).toUpperCase(), r.left + 24 * dp, r.top + 48 * dp, r.right - 24 * dp);
        k.text.setTextAlign(android.graphics.Paint.Align.LEFT);
        String[] lines = {tr(Lang.HELP1), tr(Lang.HELP2), null, tr(Lang.HELP3), tr(Lang.HELP4)};
        float y = r.top + 96 * dp;
        for (int i = 0; i < lines.length; i++) { if (lines[i] == null) { y += 18 * dp; continue; } k.fit(lines[i], 20 * dp, cw - 48 * dp); k.words(c, lines[i], r.left + 24 * dp, y, i < 2 ? Craft.WHITE : Craft.HEADING); y += 34 * dp; }
        k.text.setTextAlign(android.graphics.Paint.Align.CENTER);
        c.restore();
        k.button(c, new RectF(cx - 100 * dp, r.bottom + 14 * dp, cx + 100 * dp, r.bottom + 72 * dp), Craft.GOLD, false, tr(Lang.GOT_IT));
    }

    private String sharpName() { float s = ThorBridge.getFloat("sharpen", 0.35f); return s <= 0.01f ? tr(Lang.OFF) : s < 0.5f ? tr(Lang.SOFT) : tr(Lang.STRONG); }

    /* ---- touch */
    @Override public boolean onTouchEvent(MotionEvent e) {
        int a = e.getActionMasked(), idx = e.getActionIndex();
        if (loading && !welcome && !drawer) return true;
        if (welcome) {
            if (a == MotionEvent.ACTION_UP) { welcome = false; prefs.edit().putBoolean("welcome_seen", true).apply(); invalidate(); }
            return true;
        }
        if (drawer) return drawerTouch(e, a);
        switch (a) {
            case MotionEvent.ACTION_DOWN: case MotionEvent.ACTION_POINTER_DOWN: {
                float x = e.getX(idx), y = e.getY(idx);
                if (shaker(x, y)) { shakePress = true; shookAt = SystemClock.uptimeMillis(); ThorBridge.shake(); buzz(); invalidate(); return true; }
                if (corner(x, y)) { btnPressed = true; invalidate(); return true; }
                if (!pad.contains(x, y)) return true;
                int s = slot(-1); if (s < 0) return true;
                fid[s] = e.getPointerId(idx); fdown[s] = true; fx[s] = x; fy[s] = y;
                rx[rw] = x; ry[rw] = y; rt[rw] = SystemClock.uptimeMillis(); rw = (rw + 1) % 8; rn = Math.min(rn + 1, 8);
                buzz();
                send(s); break;
            }
            case MotionEvent.ACTION_MOVE:
                for (int i = 0; i < e.getPointerCount(); i++) {
                    int s = slot(e.getPointerId(i)); if (s < 0) continue;
                    fx[s] = clamp(e.getX(i), pad.left, pad.right); fy[s] = clamp(e.getY(i), pad.top, pad.bottom); send(s);
                }
                break;
            case MotionEvent.ACTION_UP: case MotionEvent.ACTION_POINTER_UP: case MotionEvent.ACTION_CANCEL: {
                shakePress = false;
                if (btnPressed && a != MotionEvent.ACTION_POINTER_UP) {
                    btnPressed = false;
                    if (a == MotionEvent.ACTION_UP && corner(e.getX(idx), e.getY(idx))) openDrawer(true);
                }
                if (a == MotionEvent.ACTION_CANCEL) { for (int s = 0; s < MAX; s++) if (fdown[s]) { fdown[s] = false; send(s); fid[s] = -1; } break; }
                int s = slot(e.getPointerId(idx));
                if (s >= 0) { fdown[s] = false; send(s); fid[s] = -1; }
                break;
            }
        }
        invalidate();
        return true;
    }

    private boolean shaker(float x, float y) { return x > shake.left - 8 * k.dp && y > pad.bottom; }
    private boolean corner(float x, float y) { return ball.contains(x, y) && y > ball.top + ball.height() * .2f || y > pad.bottom && x < strip.right; }

    private boolean drawerTouch(MotionEvent e, int a) {
        float x = e.getX(), y = e.getY();
        RectF[] rows = page ? langs : tags;
        int hit = -1; for (int i = 0; i < rows.length; i++) if (rows[i].contains(x, y)) hit = i;
        if (lang != started && restart.contains(x, y)) hit = RESTART;
        if (a == MotionEvent.ACTION_DOWN) { drawerPress = hit; btnPressed = hit < 0 && back.contains(x, y); }
        else if (a == MotionEvent.ACTION_UP) {
            if (hit == RESTART && drawerPress == RESTART) restart();
            else if (hit >= 0 && hit == drawerPress && page) { lang = hit; ThorBridge.setString("game_language", Lang.KEYS[hit]); }
            else if (hit >= 0 && hit == drawerPress) choose(hit);
            else if (btnPressed && back.contains(x, y)) { if (page) page = false; else openDrawer(false); }
            drawerPress = -1; btnPressed = false;
        } else if (a == MotionEvent.ACTION_CANCEL) drawerPress = -1;
        invalidate();
        return true;
    }

    private void choose(int i) {
        switch (i) {
            case 0: openDrawer(false); if (ThorBottom.pickPhoto != null) ThorBottom.pickPhoto.run(); break;
            case 1: page = true; break;
            case 2: ThorBridge.setFps(!ThorBridge.fps()); break;
            case 4: ThorBridge.setInt("thor_l2_rear", ThorBridge.getInt("thor_l2_rear", 1) != 0 ? 0 : 1); break;
            case 6: ThorBridge.setInt("thor_buzz", ThorBridge.getInt("thor_buzz", 1) != 0 ? 0 : 1); buzz(); break;
            case 3: { int n = ThorBridge.renderScale() % maxScale() + 1; ThorBridge.setRenderScale(n); break; }
            case 5: { float s = ThorBridge.getFloat("sharpen", 0.35f); ThorBridge.setFloat("sharpen", s <= 0.01f ? 0.35f : s < 0.5f ? 0.7f : 0f); break; }
            case 7: { float v = ThorBridge.getFloat("volume", 1f); v = v > 0.99f ? 0.25f : Math.min(1f, Math.round(v * 4 + 1) / 4f); ThorBridge.setFloat("volume", v); break; }
        }
    }

    /* the Thor Lite (Snapdragon 865) is offered up to 2x, the others 3x: the picture past that isn't worth its frames on a
     * 1920x1080 screen */
    private static int maxScale() { return ThorBottom.lite() ? 2 : 3; }

    /* a short, soft buzz as a finger lands on the felt: the touch is felt behind, where it can't be seen */
    private void buzz() {
        if (ThorBridge.getInt("thor_buzz", 1) == 0) return;
        try {
            if (buzz == null) buzz = (android.os.Vibrator) getContext().getSystemService(Context.VIBRATOR_SERVICE);
            if (buzz == null || !buzz.hasVibrator()) return;
            if (android.os.Build.VERSION.SDK_INT >= 26) buzz.vibrate(android.os.VibrationEffect.createOneShot(14, 70));
        } catch (Exception ignored) {}
    }

    private void openDrawer(boolean open) {
        if (open != drawer) foldAt = SystemClock.uptimeMillis();
        drawer = open; page = false; btnPressed = false;
        if (open) for (int s = 0; s < MAX; s++) if (fdown[s]) { fdown[s] = false; send(s); fid[s] = -1; }
        ThorBridge.setPaused(open);
        invalidate();
    }

    /* the game again from its start, on its own screen, in the language chosen */
    private void restart() {
        Context app = getContext().getApplicationContext();
        android.content.Intent i = android.content.Intent.makeRestartActivityTask(new android.content.ComponentName(app.getPackageName(), ImportActivity.class.getName()));
        app.startActivity(i, android.app.ActivityOptions.makeBasic().setLaunchDisplayId(android.view.Display.DEFAULT_DISPLAY).toBundle());
        Runtime.getRuntime().exit(0);
    }

    /* Select + Start: the settings, opened and closed from the controller */
    private int menus = -1;
    private final Runnable menuPoll = new Runnable() { @Override public void run() {
        if (ThorBridge.ready()) {
            int n = ThorBridge.menu();
            if (menus >= 0 && n != menus) { if (drawer && page) { page = false; invalidate(); } else openDrawer(!drawer); }
            menus = n;
            boolean l = ThorBridge.loading(); if (l) began = true; else if (!began && SystemClock.uptimeMillis() - born < 8000) l = true;   /* (the app starting, up to the first of it) */
            if (l != loading) {
                long now = SystemClock.uptimeMillis(); loadFrom = loadedUp(now); loadAt = now; loading = l; btnPressed = false;
                for (int s = 0; s < MAX; s++) if (fdown[s]) { fdown[s] = false; send(s); fid[s] = -1; }
                invalidate();
            }
        }
        postDelayed(this, 80);
    } };
    @Override protected void onAttachedToWindow() { super.onAttachedToWindow(); post(menuPoll); }
    @Override protected void onDetachedFromWindow() { removeCallbacks(menuPoll); super.onDetachedFromWindow(); }

    private int slot(int pointer) {
        for (int i = 0; i < MAX; i++) if (pointer >= 0 ? fid[i] == pointer : fid[i] < 0) return i;
        return -1;
    }
    private void send(int s) {
        ThorBridge.rearTouch(s, (fx[s] - pad.left) / pad.width(), (fy[s] - pad.top) / pad.height(), fdown[s]);
    }
    private static float clamp(float v, float lo, float hi) { return v < lo ? lo : v > hi ? hi : v; }
}
