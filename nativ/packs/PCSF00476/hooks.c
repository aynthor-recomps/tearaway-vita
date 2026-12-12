/* Tearaway (PCSF00476): its hooks, built into this game alone. The bottom screen's "Skip the game's intro" (thor_skip_intro,
 * on by default) and "Skip the talking" (thor_skip). The addresses are the 1.00 build's (pack.toml's HOOKS and IHOOKS). */
#include "hooks.h"

#ifdef RECOMP_GAMEPACK   /* (the game's code is a library of its own: by address) */
#define GAME_FN(a) static void fn_##a(Cpu *c) { GuestFn f = recomp_lookup(0x##a##u); if (f) f(c); }
GAME_FN(812b3f32) GAME_FN(812b3fd6) GAME_FN(810045ca)
#else
void fn_812b3f32(Cpu *c);   /* a cutscene's "Skip" input: it and the cutscenes it sits in marked skipped (+0x2b1) */
void fn_812b3fd6(Cpu *c);   /* its "Start" input */
void fn_810045ca(Cpu *c);   /* a sound's stop (r0 its handle, r1 at once) */
#endif

static int skip_on(void) { return settings_int("thor_skip", 0); }
static int intro_on(void) { return settings_int("thor_skip_intro", 1); }
/* a guest function from inside a hook: the caller's registers come back as they were */
static void call_guest(Cpu *c, void (*f)(Cpu *), uint32_t r0) {
	Cpu k = *c; c->r[0] = r0; f(c);
	uint32_t stop = c->stop; *c = k; c->stop = stop;
}

/* The boot's slides (custom/legal/notices.json: "SCE presents", XDEV, Media Molecule, the autosave notice; 15 s in all) are
 * shown by main (fn_81000054) while the first load runs on its own thread: once the notices are in, at 0x81000208, the
 * slideshow on main's stack is given the slides [r1, r2) (fn_811ba55a). Given none, main's loop goes on until the load is
 * done, and the game starts at once. */
void recomp_ihook_tw_slides(Cpu *c, int reg) {
	(void)reg;
	if (!intro_on()) return;
	fprintf(stderr, "    tearaway: the boot's %u slides skipped\n", (c->r[2] - c->r[1]) / 20);
	c->r[2] = c->r[1];
}

/* Cutscenes (the logic object with the outputs IsIota and Skipped; fn_812b3956 its update, r0 the object): +0x260 1 while it
 * plays, +0x264 its frame (30 a second, below 0 while it fades in). The game's own skip (fn_812b3f32, its "Skip" input) marks
 * it skipped (+0x2b1, and the cutscenes it sits in); the update then fades the screen to black over 14 frames (+0x268, the
 * world's fader), jumps to the end and stops a skipped one's sound (fn_812b33dc). Here each one is skipped that way a third of
 * a second in, so a level has set itself up. (Jumping to the end without the fade crashed the game: tested 2026-12-12.) */
void recomp_hook_tw_cutscene(Cpu *c) {
	const uint32_t o = c->r[0];
	{	/* RECOMP_TW_CUTLOG=1: each cutscene's update seen (its state and frame), once a second */
		static int log = -1; if (log < 0) log = getenv("RECOMP_TW_CUTLOG") != NULL;
		static uint64_t at; if (log && o && display_frames() >= at) { at = display_frames() + 30; fprintf(stderr, "    tearaway: cutscene %#x state %u frame %d skipped %u\n", o, RD32(o + 0x260), (int)RD32(o + 0x264), RD8(o + 0x2b1)); }
		/* RECOMP_TW_CUTTEST=<frame>: the first cutscene updated from that presented frame on is started, once (a test of the skip) */
		static long test = -2; if (test == -2) { const char *e = getenv("RECOMP_TW_CUTTEST"); test = e ? atol(e) : -1; }
		if (test >= 0 && o && display_frames() >= (uint64_t)test) { test = -1; fprintf(stderr, "    tearaway: cutscene %#x started (test)\n", o); call_guest(c, fn_812b3fd6, o); }
	}
	if (!o || !skip_on() || RD32(o + 0x260) != 1 || (int32_t)RD32(o + 0x264) < 10 || RD8(o + 0x2b1)) return;
	fprintf(stderr, "    tearaway: cutscene %#x skipped (frame %d)\n", o, (int)RD32(o + 0x264));
	call_guest(c, fn_812b3f32, o);
}

/* The narrators (the fortune teller and the green man: the opening's talking, and theirs through the game). A narration is an
 * AudioObject's sound (fn_81329a48 its update) given the subtitle callback fn_81327f7c (fn_81005a3c, at 0x8132b0a6): the
 * subtitles are markers in the voice track ("_FT_"/"_GM_" names, the fortune teller's or the green man's colours). The
 * AudioObject asks each frame whether its sound still plays (fn_8100598c, the event's state & 8), and the level's logic goes
 * on once it ends. Here a narration that has played a third of a second is stopped there (fn_810045ca, the game's stop, at
 * once): the answer is no, as when it ends by itself, with no subtitle left behind. */
static void call_guest2(Cpu *c, void (*f)(Cpu *), uint32_t r0, uint32_t r1) {
	Cpu k = *c; c->r[0] = r0; c->r[1] = r1; f(c);
	uint32_t stop = c->stop; *c = k; c->stop = stop;
}
static uint64_t narration_cut;   /* (a narration stopped: tw_delays sends what waits on it until this frame) */
void recomp_hook_tw_narration(Cpu *c) {
	const uint32_t h = c->r[0];
	if (!h || !skip_on()) return;
	const uint32_t s = RD32(h);
	if (!s || RD32(s + 8) || RD32(s + 0x40) != 0x81327f7du) return;   /* (loaded, and a narration) */
	enum { N = 8 }; static uint32_t seen[N]; static uint64_t since[N]; static int next;
	const uint64_t now = display_frames(); int i = 0;
	while (i < N && seen[i] != s) i++;
	if (i == N) { i = next; next = (next + 1) % N; seen[i] = s; since[i] = now; }
	if (now < since[i] + 10) return;
	seen[i] = 0;
	fprintf(stderr, "    tearaway: narration %#x stopped (frame %llu)\n", s, (unsigned long long)now);
	call_guest2(c, fn_810045ca, h, 1);
	narration_cut = now + 30;
}

/* What the level timed to the narration: logic events sent with a delay (a LegacyLogicOutput's Delay, +0x58) wait in the
 * world's list (fn_81498dca: new ones at +0x6b0, their count +0x6b4; fn_81498fec, its update each frame, moves them to
 * +0x6bc/+0x6c0), 0x90 bytes each, the seconds left at +0x30 (less 1/30 a frame, sent at 0 or below). Once a narration is
 * stopped they're sent on the next frame, and for a second the ones the level adds (the next steps of the same chain: the
 * opening's first narration queued 12.5 s more after its 7 s were sent). */
void recomp_hook_tw_delays(Cpu *c) {
	if (!narration_cut) return;
	if (display_frames() > narration_cut) { narration_cut = 0; return; }
	const uint32_t w = c->r[0]; int n = 0; float most = 0;
	for (int l = 0; l < 2; l++) {
		const uint32_t base = RD32(w + (l ? 0x6bc : 0x6b0)), count = RD32(w + (l ? 0x6c0 : 0x6b4));
		for (uint32_t i = 0; i < count && i < 4096; i++) {
			const uint32_t m = base + i * 0x90, v = RD32(m + 0x30); float d; memcpy(&d, &v, 4);
			if (d > 0) { if (d > most) most = d; n++; WR32(m + 0x30, 0); }
		}
	}
	if (n) fprintf(stderr, "    tearaway: %d of the level's waits sent at once (the longest %.1f s)\n", n, most);
}
