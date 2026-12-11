package org.projectnativ.thor;

import android.content.Context;
import java.io.File;

/* The game's own pictures for this layer, read out of the player's copy of it once (packs/<title>/thor/GameArt.java, for a
 * game that has any). Here: none. */
final class GameArt {
    private GameArt() {}
    static boolean ready(Context c) { return true; }
    static void prepare(Context c, File app0) {}
}
