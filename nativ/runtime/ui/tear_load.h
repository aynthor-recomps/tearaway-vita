/* Tearaway's loading picture, where craft_load.h's would be: Iota running over torn paper hills under a paper sun, moved
 * at stop-motion's twelve pictures a second, with the game's own band of dark paper and lettering below. Iota and the
 * letters are the player's own copy's (RECOMP_GAME_UI: packs/PCSF00476/thor/GameArt.java put them there); without them
 * craft_load.h's is drawn. It slides up over the picture as a sheet torn along its top, and away down again. */
#pragma once
#include <cstdlib>
#include <string>
namespace tearload {
using craftload::col; using craftload::noise; using craftload::ease; using craftload::spring; using craftload::clamp01;
struct Pic { ImFontAtlasRectId id = ImFontAtlasRectId_Invalid; int w = 0, h = 0; };
static Pic g_iota, g_paper; static ImFont *g_font, *g_bold;
static const char *dir(void) { static const char *d = (const char *)-1; if (d == (const char *)-1) { d = getenv("RECOMP_GAME_UI"); if (d && !*d) d = nullptr; } return d; }
static void fonts(ImGuiIO &io) {   /* at the overlay's start */
	if (!dir()) return;
	struct stat st; const std::string r = std::string(dir()) + "/regular.ttf", b = std::string(dir()) + "/bold.ttf";
	if (stat(r.c_str(), &st) == 0) g_font = io.Fonts->AddFontFromFileTTF(r.c_str());
	if (stat(b.c_str(), &st) == 0) g_bold = io.Fonts->AddFontFromFileTTF(b.c_str());
}
static void load(Pic &p, const char *name) {
	const std::string f = std::string(dir()) + "/" + name + ".png"; FILE *fp = fopen(f.c_str(), "rb"); if (!fp) return;
	std::string all; char buf[65536]; for (size_t n; (n = fread(buf, 1, sizeof buf, fp)) > 0; ) all.append(buf, n); fclose(fp);
	int w, h, n; unsigned char *px = stbi_load_from_memory((const unsigned char *)all.data(), (int)all.size(), &w, &h, &n, 4); if (!px) return;
	ImFontAtlas *atlas = ImGui::GetIO().Fonts; ImFontAtlasRect r;
	if (atlas->TexData->Format == ImTextureFormat_RGBA32 && (p.id = atlas->AddCustomRect(w, h, &r)) != ImFontAtlasRectId_Invalid) {
		ImTextureData *tex = atlas->TexData; p.w = w; p.h = h;
		for (int y = 0; y < h; y++) memcpy(tex->GetPixelsAt(r.x, r.y + y), px + (size_t)y * w * 4, (size_t)w * 4);
	}
	stbi_image_free(px);
}
static bool ready(void) { static int v = -1; if (v < 0) { v = 0; if (dir() && g_font && g_bold) { load(g_iota, "iota"); v = g_iota.w > 0; } } return v == 1; }
/* a picture turned about its middle, with its shadow on the paper behind */
static void image(ImDrawList *dl, const Pic &p, ImVec2 c, float h, float turn, ImU32 tint, ImVec2 off) {
	ImFontAtlas *atlas = ImGui::GetIO().Fonts; ImFontAtlasRect r; if (!atlas->GetCustomRect(p.id, &r)) return;
	const float hh = h * 0.5f, hw = hh * p.w / p.h, cs = cosf(turn), sn = sinf(turn); ImVec2 q[4]; const float px[4] = {-hw, hw, hw, -hw}, py[4] = {-hh, -hh, hh, hh};
	for (int i = 0; i < 4; i++) q[i] = ImVec2(c.x + px[i] * cs - py[i] * sn + off.x, c.y + px[i] * sn + py[i] * cs + off.y);
	dl->AddImageQuad(atlas->TexRef, q[0], q[1], q[2], q[3], r.uv0, ImVec2(r.uv1.x, r.uv0.y), r.uv1, ImVec2(r.uv0.x, r.uv1.y), tint);
}
struct Hill { float base, amp, len, speed; unsigned face, dark; };
static float hill_y(const Hill &h, float x) { const float u = x / h.len; return h.base - h.amp * (0.66f * sinf(u) + 0.3f * sinf(u * 2.3f + 1.1f)); }
static void hill(ImDrawList *dl, float s, const Hill &h, float W, float travel, int seed) {   /* a strip of card: its white torn rim, its face */
	const float st = 16; const int first = (int)floorf(travel / st); ImVec2 e[160], f[160]; int n = 0;
	for (int i = -1; i * st < W + st * 2 && n < 160; i++) {
		const int k = first + i; const float wx = k * st, x = (wx - travel) * s, y = hill_y(h, wx);
		e[n] = ImVec2(x, (y + (noise(k * 2 + seed) - 0.5f) * 9) * s); f[n] = ImVec2(x, (y + 9 + (noise(k * 2 + 1 + seed) - 0.5f) * 11) * s); n++;
	}
	const float bot = 1200 * s;
	for (int i = 0; i + 1 < n; i++) {
		craftload::slab(dl, ImVec2(e[i].x, e[i].y - 22 * s), ImVec2(e[i + 1].x, e[i + 1].y - 22 * s), e[i + 1], e[i], IM_COL32(16, 32, 40, 0), IM_COL32(16, 32, 40, 60));
		craftload::slab(dl, e[i], e[i + 1], ImVec2(f[i + 1].x, f[i + 1].y + 3 * s), ImVec2(f[i].x, f[i].y + 3 * s), col(0xF6F3EC), col(0xF6F3EC));
		craftload::slab(dl, f[i], f[i + 1], ImVec2(f[i + 1].x, bot), ImVec2(f[i].x, bot), col(h.face), col(h.dark));
	}
}
/* a pine, folded from two sheets */
static void pine(ImDrawList *dl, float s, float x, float y, float k, unsigned lit, unsigned dark, float sway) {
	dl->AddQuadFilled(ImVec2((x - 8 * k) * s, (y - 30 * k) * s), ImVec2((x + 8 * k) * s, (y - 30 * k) * s), ImVec2((x + 8 * k) * s, (y + 30 * k) * s), ImVec2((x - 8 * k) * s, (y + 30 * k) * s), col(0x7A4B2E));
	for (int i = 0; i < 3; i++) {
		const float w = (74 - i * 16) * k, b = y - (24 + i * 52) * k, t = b - 92 * k, tx = x + sway * (i + 1) * 6 * k;
		dl->AddTriangleFilled(ImVec2((x - w + 7 * k) * s, (b + 10 * k) * s), ImVec2((x + w + 7 * k) * s, (b + 10 * k) * s), ImVec2((tx + 7 * k) * s, (t + 10 * k) * s), IM_COL32(16, 32, 40, 50));
		dl->AddTriangleFilled(ImVec2((x - w) * s, b * s), ImVec2(x * s, (b + 8 * k) * s), ImVec2(tx * s, t * s), col(lit));
		dl->AddTriangleFilled(ImVec2(x * s, (b + 8 * k) * s), ImVec2((x + w) * s, b * s), ImVec2(tx * s, t * s), col(dark));
	}
}
static void cloud(ImDrawList *dl, float s, float x, float y, float k) {   /* cut from white card */
	static const float p[5][3] = {{-110, 10, 48}, {-48, -22, 66}, {30, -34, 74}, {104, 2, 54}, {0, 18, 60}};
	for (int pass = 0; pass < 2; pass++) for (auto &q : p) { const ImVec2 c((x + q[0] * k + (pass ? 0 : 8)) * s, (y + q[1] * k + (pass ? 0 : 16)) * s); dl->AddNgonFilled(c, q[2] * k * s, pass ? col(0xF6F8FA) : IM_COL32(16, 50, 80, 40), 11); }
}
static const char *says(int i) {   /* what is being made: thor_lang.h's order of languages */
	static const char *const T[13][6] = {
		{"Unfolding the world", "Posting the letter", "Cutting out the hills", "Gluing down the trees", "Throwing the confetti", "Crumpling up the Scraps"},
		{"On déplie le monde", "On poste la lettre", "On découpe les collines", "On colle les arbres", "On lance les confettis", "On froisse les Scraps"},
		{"Desplegando el mundo", "Enviando la carta", "Recortando las colinas", "Pegando los árboles", "Lanzando el confeti", "Arrugando a los Scraps"},
		{"Die Welt wird entfaltet", "Der Brief wird aufgegeben", "Hügel werden ausgeschnitten", "Bäume werden aufgeklebt", "Konfetti wird geworfen", "Scraps werden zerknüllt"},
		{"Dispieghiamo il mondo", "Spediamo la lettera", "Ritagliamo le colline", "Incolliamo gli alberi", "Lanciamo i coriandoli", "Accartocciamo gli Scrap"},
		{"De wereld openvouwen", "De brief posten", "Heuvels uitknippen", "Bomen vastlijmen", "Confetti strooien", "Scraps verfrommelen"},
		{"Desdobrando o mundo", "Enviando a carta", "Recortando os morros", "Colando as árvores", "Jogando confete", "Amassando os Scraps"},
		{"Разворачиваем мир", "Отправляем письмо", "Вырезаем холмы", "Приклеиваем деревья", "Бросаем конфетти", "Мнём бумагу"},
		{"Taitellaan maailma auki", "Postitetaan kirje", "Leikataan kukkuloita", "Liimataan puita", "Heitetään konfettia", "Rypistetään paperia"},
		{"Vecklar ut världen", "Postar brevet", "Klipper ut kullarna", "Limmar fast träden", "Kastar konfetti", "Skrynklar ihop papper"},
		{"Folder verden ud", "Poster brevet", "Klipper bakkerne ud", "Limer træerne fast", "Kaster konfetti", "Krøller papir sammen"},
		{"Bretter ut verden", "Poster brevet", "Klipper ut åsene", "Limer fast trærne", "Kaster konfetti", "Krøller sammen papir"},
		{"Rozkładamy świat", "Wysyłamy list", "Wycinamy wzgórza", "Przyklejamy drzewa", "Rzucamy konfetti", "Gnieciemy papier"}};
	return T[thorlang::index()][i % 6];
}
static void draw(ImDrawList *dl, float w, float h, float now, float a, float done) {
	if (a <= 0) return;
	const float s = h / 1080, W = w / s, t = floorf(now * 12) / 12;   /* twelve pictures a second, as paper is filmed */
	const int v0 = dl->VtxBuffer.Size;
	dl->AddRectFilledMultiColor(ImVec2(0, 0), ImVec2(w, h), col(0x4F8FC4), col(0x4F8FC4), col(0xA5CFEA), col(0xA5CFEA));
	{	/* the sun: a ring of torn rays, turning */
		const ImVec2 c(W * 0.72f * s, 330 * s);
		for (int ring = 0; ring < 2; ring++) for (int i = 0; i < 22; i++) {
			const float an = (ring ? -0.16f : 0.12f) * t + i * 0.28560f, r1 = (ring ? 222 : 286) * (0.94f + 0.12f * noise(i + ring * 40)) * s, hw = 0.15f;
			const ImVec2 A(c.x + cosf(an - hw) * 120 * s, c.y + sinf(an - hw) * 120 * s), B(c.x + cosf(an + hw) * 120 * s, c.y + sinf(an + hw) * 120 * s), C(c.x + cosf(an) * r1, c.y + sinf(an) * r1);
			dl->AddTriangleFilled(ImVec2(A.x + 5 * s, A.y + 10 * s), ImVec2(B.x + 5 * s, B.y + 10 * s), ImVec2(C.x + 5 * s, C.y + 10 * s), IM_COL32(60, 30, 0, 40));
			dl->AddTriangleFilled(A, B, C, col(ring ? 0xFFD24A : 0xF59A2E));
		}
		dl->AddNgonFilled(c, 158 * s, col(0xFFFDF2), 26); dl->AddNgonFilled(c, 148 * s, col(0xFFDD62), 26); dl->AddNgonFilled(c, 112 * s, col(0xFFF1B0), 22);
	}
	for (int i = 0; i < 4; i++) { const float span = W + 640; cloud(dl, s, fmodf(noise(i + 12) * span + i * span * 0.25f - t * (18 + 8 * i) + 40000 * span, span) - 320, 130 + 110 * (i % 3) + 6 * sinf(t + i), 0.7f + 0.2f * i); }
	const Hill L[3] = {{640, 60, 420, 60, 0x4FA08C, 0x2F7467}, {745, 46, 330, 140, 0x86BC63, 0x4F8B46}, {862, 20, 460, 330, 0xE9B04A, 0xC98732}};
	for (int l = 0; l < 2; l++) {
		const float travel = t * L[l].speed + l * 900, pitch = l ? 310 : 230; const int k0 = (int)floorf(travel / pitch);
		for (int k = k0 - 1; k * pitch < travel + W + 200; k++) { if (noise(k * 7 + l) < 0.3f) continue; const float wx = k * pitch + noise(k * 3 + l) * 120; pine(dl, s, wx - travel, hill_y(L[l], wx) + 26, (l ? 1.25f : 0.85f) * (0.85f + 0.35f * noise(k + 5)), l ? 0xEE8A3C : 0x3B8F86, l ? 0xC9602A : 0x2A6F6A, sinf(t * 1.4f + k)); }
		hill(dl, s, L[l], W, travel, l * 77);
	}
	{	/* Iota */
		const float stride = t * 7.5f, hop = fabsf(sinf(stride)), x = W * 0.40f + 26 * sinf(t * 0.8f), y = 560 - 46 * hop, turn = 0.055f * sinf(stride * 2 + 0.6f) + 0.03f;
		const ImVec2 c(x * s, y * s);
		dl->AddEllipseFilled(ImVec2((x - 10) * s, 872 * s), ImVec2((200 - 46 * hop) * s, 26 * s), IM_COL32(16, 32, 40, 60), 0, 32);
		hill(dl, s, L[2], W, t * L[2].speed, 300);
		dl->AddEllipseFilled(ImVec2((x - 10) * s, 878 * s), ImVec2((190 - 46 * hop) * s, 20 * s), IM_COL32(60, 36, 0, 70), 0, 32);
		const float H = 690 * s, cs = cosf(turn), sn = sinf(turn);   /* (the picture cuts the feather off: the rest of it) */
		auto at = [&](float u, float v) { const float px = (u / g_iota.w - 0.5f) * H * g_iota.w / g_iota.h, py = (v / g_iota.h - 0.5f) * H; return ImVec2(c.x + px * cs - py * sn, c.y + px * sn + py * cs); };
		dl->AddTriangleFilled(at(238, 5), at(359, 5), at(282, -44), col(0xB4BC1C));
		image(dl, g_iota, c, H, turn, IM_COL32(16, 32, 40, 60), ImVec2(-14 * s, 22 * s)); image(dl, g_iota, c, H, turn, IM_COL32_WHITE, ImVec2(0, 0));
	}
	for (int i = 0; i < 26; i++) {   /* confetti on the wind */
		static const unsigned cs[6] = {0xF39A2B, 0x2E5BD6, 0x1B9E3E, 0xE63E9B, 0xFFFFFF, 0x6EC6F0}; const float span = W + 200, sp = 150 + 190 * noise(i * 3 + 1);
		const float x = span - fmodf(noise(i) * span + t * sp, span) - 100, y = 90 + 720 * noise(i * 5 + 2) + 40 * sinf(t * 1.6f + i), r = 10 + 12 * noise(i * 7), an = t * (1.2f + 2 * noise(i + 9)) + i, sq = 0.35f + 0.65f * fabsf(sinf(t * 2.2f + i));
		const float ux = cosf(an) * r, uy = sinf(an) * r, vx = -uy * sq * 0.8f, vy = ux * sq * 0.8f;
		dl->AddQuadFilled(ImVec2((x - ux - vx) * s, (y - uy - vy) * s), ImVec2((x + ux - vx * 0.8f) * s, (y + uy - vy) * s), ImVec2((x + ux + vx) * s, (y + uy + vy) * s), ImVec2((x - ux * 0.7f + vx) * s, (y - uy + vy) * s), col(cs[i % 6]));
	}
	{	/* the dark band the game's own words go on, torn along its top, and how far along it is: a strip of yellow paper, an envelope at its end */
		const float y = 958; const float st = 14;
		for (int i = 0; i * st < W; i++) {
			const ImVec2 A(i * st * s, (y + noise(i + 900) * 9) * s), B((i + 1) * st * s, (y + noise(i + 901) * 9) * s);
			craftload::slab(dl, ImVec2(A.x, A.y - 20 * s), ImVec2(B.x, B.y - 20 * s), B, A, IM_COL32(0, 0, 0, 0), IM_COL32(0, 0, 0, 80));
			craftload::slab(dl, ImVec2(A.x, A.y - 4 * s), ImVec2(B.x, B.y - 4 * s), ImVec2(B.x, B.y + 2 * s), ImVec2(A.x, A.y + 2 * s), col(0xB9B4A8), col(0xB9B4A8));
			craftload::slab(dl, A, B, ImVec2(B.x, 1090 * s), ImVec2(A.x, 1090 * s), col(0x262422), col(0x1B1A19));
		}
		const float end = W * clamp01(done);
		for (int i = 0; i * st < end; i++) {
			const float x0 = i * st, x1 = fminf(x0 + st, end);
			craftload::slab(dl, ImVec2(x0 * s, (y - 8 + noise(i + 500) * 6) * s), ImVec2(x1 * s, (y - 8 + noise(i + 501) * 6) * s), ImVec2(x1 * s, (y + 12 + noise(i + 701) * 5) * s), ImVec2(x0 * s, (y + 12 + noise(i + 700) * 5) * s), col(0xFFE07C), col(0xF0B93C));
		}
		const float ex = fminf(W - 60, fmaxf(60, end)), ey = y - 6 + 5 * sinf(t * 6), k = 0.1f * sinf(t * 5); auto p = [&](float u, float v) { return ImVec2((ex + u - v * k) * s, (ey + v + u * k) * s); };
		dl->AddQuadFilled(p(-46, -26), p(58, -26), p(58, 44), p(-46, 44), IM_COL32(0, 0, 0, 70));
		dl->AddQuadFilled(p(-52, -36), p(52, -36), p(52, 34), p(-52, 34), col(0xF3C79A)); dl->AddTriangleFilled(p(-52, -36), p(52, -36), p(0, 10), col(0xE0AB77)); dl->AddTriangleFilled(p(-44, -36), p(44, -36), p(0, 4), col(0xFAD9B3));
		dl->AddQuadFilled(p(-9, -5), p(9, -5), p(9, 13), p(-9, 13), col(0xC8352B));
		const float every = 3.0f, u = fmodf(now, every), show = ease(u / 0.25f) * ease((every - u) / 0.25f), fs = 58 * s; const char *line = says((int)(now / every));
		ImFont *f = g_font; const ImVec2 z = f->CalcTextSizeA(fs, FLT_MAX, 0, line);
		dl->AddText(f, fs, ImVec2(w * 0.5f - z.x * 0.5f, 1022 * s - z.y * 0.5f), col(0xFFFFFF, show), line);
	}
	/* the whole of it as a sheet, its torn top edge first, risen as far as it is */
	const float dy = (1 - ease(a)) * 1130 * s;
	for (int i = 0; i * 14 < W; i++) { const float x0 = i * 14 * s, x1 = x0 + 14 * s; craftload::slab(dl, ImVec2(x0, (-14 - noise(i + 60) * 16) * s), ImVec2(x1, (-14 - noise(i + 61) * 16) * s), ImVec2(x1, 1 * s), ImVec2(x0, 1 * s), col(0xF6F3EC), col(0xF6F3EC)); craftload::slab(dl, ImVec2(x0, -64 * s), ImVec2(x1, -64 * s), ImVec2(x1, -14 * s), ImVec2(x0, -14 * s), IM_COL32(0, 0, 0, 0), IM_COL32(0, 0, 0, 70)); }
	if (dy > 0) for (int i = v0; i < dl->VtxBuffer.Size; i++) dl->VtxBuffer[i].pos.y += dy;
}
/* the game held, the settings open below: a slip of the menu's blue card with the menu's lettering */
static bool paused(ImDrawList *dl, float w, float h, const char *l1, const char *l2) {
	if (!dir() || !g_bold || !g_font) return false;
	const float s = h / 1080, f1 = 84 * s, f2 = 38 * s; const ImVec2 z1 = g_bold->CalcTextSizeA(f1, FLT_MAX, 0, l1), z2 = g_font->CalcTextSizeA(f2, FLT_MAX, 0, l2);
	const float hw = fmaxf(z1.x, z2.x) * 0.5f + 70 * s, x0 = w * 0.5f - hw, x1 = w * 0.5f + hw, y0 = h * 0.5f - 112 * s, y1 = h * 0.5f + 112 * s, st = 14 * s;
	dl->AddRectFilled(ImVec2(0, 0), ImVec2(w, h), IM_COL32(16, 32, 40, 120));
	for (int k = 3; k > 0; k--) dl->AddRectFilled(ImVec2(x0 + k * 3 * s, y0 + k * 6 * s), ImVec2(x1 + k * 3 * s, y1 + k * 6 * s), IM_COL32(16, 32, 40, 40));
	for (int pass = 0; pass < 2; pass++) { const float o = pass ? 0 : 7 * s; int i = 0; const ImU32 c = pass ? col(0x78BABF) : col(0xF6F3EC);
		for (float x = x0 - o; x < x1 + o; x += st, i++) { const float e = fminf(x + st, x1 + o); craftload::slab(dl, ImVec2(x, y0 - o + noise(i + pass * 99) * 5 * s), ImVec2(e, y0 - o + noise(i + 1 + pass * 99) * 5 * s), ImVec2(e, y1 + o - noise(i + 301 + pass * 99) * 5 * s), ImVec2(x, y1 + o - noise(i + 300 + pass * 99) * 5 * s), c, c); } }
	dl->AddText(g_bold, f1, ImVec2(w * 0.5f - z1.x * 0.5f, y0 + 34 * s), col(0x2E4D55), l1);
	dl->AddText(g_font, f2, ImVec2(w * 0.5f - z2.x * 0.5f, y1 - 34 * s - z2.y + 3 * s), IM_COL32(32, 64, 72, 110), l2); dl->AddText(g_font, f2, ImVec2(w * 0.5f - z2.x * 0.5f, y1 - 34 * s - z2.y), IM_COL32_WHITE, l2);
	return true;
}
}
