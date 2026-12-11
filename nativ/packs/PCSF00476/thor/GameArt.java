package org.projectnativ.thor;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Typeface;
import android.util.Log;
import java.io.File;
import java.io.FileOutputStream;
import java.util.HashMap;
import java.util.Map;

/* Tearaway's own pictures and lettering for the bottom screen and the loading picture: read from the player's copy of the
 * game (GamePack) the first time, kept in files/ui. Before there is a copy, or if reading it fails, there are none and
 * Craft draws with plain colours. */
final class GameArt {
    private GameArt() {}
    private static final String MARK = "made_3";
    private static File dir;
    private static final Map<String, Bitmap> held = new HashMap<>();
    private static Typeface bold, regular;

    private static final String[][] PICTURES = {
        {"drum", "textures/materials/drum_skin"}, {"touch", "textures/materials/hud_front_touchable"}, {"paper", "textures/materials/card_canford"},
        {"crease", "textures/materials/paper_nocolour"}, {"iota", "textures/ui/titlescreen"}, {"stamp", "textures/ui/start_menu/stamp-iota"},
        {"box", "textures/ui/checkbox"}, {"tick", "textures/ui/checkbox_tick"},
        {"c1", "textures/ui/crumple_sequence/sequence5/crumple01"}, {"c2", "textures/ui/crumple_sequence/sequence5/crumple02"}, {"c3", "textures/ui/crumple_sequence/sequence5/crumple03"},
        {"c4", "textures/ui/crumple_sequence/sequence5/crumple04"}, {"c5", "textures/ui/crumple_sequence/sequence5/crumple05"}, {"c6", "textures/ui/crumple_sequence/sequence5/crumple06"},
        {"c7", "textures/ui/crumple_sequence/sequence5/crumple07"}, {"c8", "textures/ui/crumple_sequence/sequence5/crumple08"}};

    static synchronized boolean ready(Context c) { dir = new File(c.getFilesDir(), "ui"); return new File(dir, MARK).isFile(); }

    static synchronized void prepare(Context c, File app0) {
        if (ready(c)) return;
        long t0 = System.currentTimeMillis(); dir.mkdirs();
        try (GamePack p = new GamePack(new File(app0, "custom.psarc"))) {
            for (String n : new String[] {"bold", "regular"}) try (FileOutputStream o = new FileOutputStream(new File(dir, n + ".ttf"))) { o.write(GamePack.ttf(p.get("fonts/mmpaper-" + n + ".fnt_outline"))); }
        } catch (Exception e) { Log.e("Thor", "the game's lettering", e); }
        try (GamePack p = new GamePack(new File(app0, "assets.psarc"))) {
            for (String[] n : PICTURES) try {
                GamePack.Image g = GamePack.gxt(p.get(n[1] + ".gxt")); if (n[0].equals("iota")) g = GamePack.cutout(g);
                if (n[0].equals("drum")) g = GamePack.crop(g, 497, 509);   /* (so that it meets itself) */
                Bitmap b = Bitmap.createBitmap(g.px, g.w, g.h, Bitmap.Config.ARGB_8888);
                try (FileOutputStream o = new FileOutputStream(new File(dir, n[0] + ".png"))) { b.compress(Bitmap.CompressFormat.PNG, 100, o); }
                b.recycle();
            } catch (Exception e) { Log.e("Thor", "the game's picture " + n[1], e); }
            new FileOutputStream(new File(dir, MARK)).close();
        } catch (Exception e) { Log.e("Thor", "the game's pictures", e); }
        held.clear();
        Log.i("Thor", "the game's pictures: " + (System.currentTimeMillis() - t0) + " ms");
    }

    static synchronized Bitmap get(String name) {
        if (dir == null) return null;
        if (held.containsKey(name)) return held.get(name);
        Bitmap b = null; File f = new File(dir, name + ".png");
        if (new File(dir, MARK).isFile() && f.isFile()) b = BitmapFactory.decodeFile(f.getPath()); else if (!new File(dir, MARK).isFile()) return null;
        held.put(name, b); return b;
    }
    static synchronized Typeface font(boolean heavy) {
        if (heavy ? bold != null : regular != null) return heavy ? bold : regular;
        if (dir == null) return null;
        File f = new File(dir, (heavy ? "bold" : "regular") + ".ttf"); if (!f.isFile()) return null;
        try { Typeface t = Typeface.createFromFile(f); if (heavy) bold = t; else regular = t; return t; } catch (Exception e) { return null; }
    }
}
