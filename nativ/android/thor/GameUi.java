package org.projectnativ.thor;

/* What a game adds to the bottom screen's standard (FeltPadView, Craft, Lang: the same look, tabs and three themes for
 * every Vita game), and what it says in its own words. This one is LittleBigPlanet's, the default; a game's own
 * packs/<title>/thor/GameUi.java takes its place. */
final class GameUi {
    private GameUi() {}
    static final boolean UNLOCK = true;   /* Tweaks: "Unlock every level" (thor_unlock_all) */
    static final boolean PHOTO = false;   /* Tweaks: the player's photo, which the game's camera sees (ThorBottom.pickPhoto) */
    static final boolean SHAKE = false;   /* a Shake! button beside the settings' (ThorBridge.shake): for a game that asks to be shaken */
    /* a row of Lang in the game's own words, or null for the standard's */
    static String text(int lang, int what) { return null; }
}
