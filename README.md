<div align="center">

<img src="docs/images/icon-256.png" width="80">

# Tearaway for the AYN Thor

**Native on the AYN Thor, with both screens. No emulator.**

**English** · [Português](README.pt-BR.md)

<img src="docs/images/hero.jpg" alt="The game on the Thor: Iota on the paper path on top, the rear touch pad on the bottom screen, lit where a finger touches it" width="60%">

</div>

## Contents

- [Download](#download)
- [What's better than an emulator](#whats-better-than-an-emulator)
- [AYN Thor models](#ayn-thor-models)
- [How to install](#how-to-install)
- [Controls](#controls)
- [Credits and license](#credits-and-license)

## Download

| Where | Converter | It makes |
|:--|:--|:--|
| **Mac** (Apple silicon) | [Tearaway-Converter.zip](https://github.com/aynthor-recomps/tearaway-vita/releases/latest/download/Tearaway-Converter.zip) | The `.apk` for the Thor |

You need your own copy of the game, **European version** (PCSF00476). The converter makes the game from it, on your own computer. **No game files are included**, and there is no ready-made `.apk`: it would hold the game's code.

## What's better than an emulator

- 🎮 **Native code**: the Vita game translated to ARM ([Nativ](https://github.com/TheLostPantheon/nativ)). 30 fps, the game's own rate, or 60 fps with in-between frames (**60 fps** in the settings).
- 🖥️ **Twice the Vita's resolution** on the top screen, filling all of it.
- 📱 **The rear touch pad is the bottom screen**: touch it to reach into Iota's world from behind, and a soft light follows your fingers. Or hold **L2** and touch the top screen.
- ⏳ **No long freezes**: effects are prepared while the game loads, and kept, so each place does it once. If something must wait, an animated paper scene shows instead of a frozen picture.
- ✋ **Shake it, tilt it**: a **Shake!** button where the game asks you to shake it, the Thor's own gyro, and **your photo** as the face in the sun.
- 🌍 **13 languages, text and voices**, changed in the settings, which follow them too: English, French, German, Italian, Spanish, Portuguese, Dutch, Russian, Polish, Swedish, Danish, Norwegian and Finnish.
- ⏩ **Straight in**: the boot's logo cards are skipped (one loading), and **Skip the talking** skips the narrators and the cutscenes.
- 🎨 **Themes** for the bottom screen: Automatic (it takes the colours of the game on top), Black Piano or White.
- ⚙️ **Settings** on the bottom screen, in tabs: language, volume, theme, buzz, motion, resolution, sharpness, 60 fps, FPS, the skips, your photo, and a **Help** tab with the controls.
- 📮 **Straight to playing**: no sign-in, no online.

<img src="docs/images/themes.jpg" alt="The bottom screen's settings in its three themes: Automatic, Black Piano and White" width="90%">

## AYN Thor models

| Model | Chip | RAM | Status |
|:--|:--|:--|:--|
| **Thor Max** / **Pro** / **Thor** | Snapdragon 8 Gen 2 | 16 / 12 / 8 GB | 🟢 Tested on a Thor Pro: 30 fps at 2× |
| **Thor Lite** | Snapdragon 865 | 8 GB | 🟡 Not tested on one yet. If it runs slowly, lower **Resolution** in the settings |

Tested on the opening and the first level so far. The first visit to a place can have short pauses. The Thor has no camera: where the game wants one it shows your photo, or a paper scene. The parts with the microphone aren't tested.

## How to install

**1. Put your files in one folder:**

| File | What it is |
|:--|:--|
| The game, `.pkg` | Your own copy, European version |
| `work.bin` or `.rif` | Your copy's licence, from your own Vita |
| `PSVUPDAT.PUP` | The Vita's system software, from PlayStation's site (3.74) |

**2. Prepare the Mac** (once), with [Homebrew](https://brew.sh). The second line asks you to accept Google's licence:

```sh
brew install python@3.12 openjdk@21 && brew install --cask android-commandlinetools
```

```sh
sdkmanager "ndk;27.2.12479018" "build-tools;35.0.0" "platforms;android-35"
```

**3. Convert:** unzip, open **converter**, double-click **Tearaway Converter** and choose your folder. It takes 15 to 40 minutes and 20 GB of free space.

**4. On the Thor:** install `Tearaway.apk`, copy the `PCSF00476` folder into **Download**, open the game and pick that folder. Once it is copied in, you can delete it from Download.

<details>
<summary>My Mac blocks the converter</summary>

It has no paid certificate: System Settings → Privacy & Security → **Open Anyway**.

</details>

> [!WARNING]
> The converted game holds code from your copy: keep it to yourself.

## Controls

| Thor | In the game |
|:--|:--|
| Buttons, sticks, D-pad | As on the Vita (the lower face button is ✕) |
| L1 / R1 | L / R |
| Top screen | The Vita's touch screen |
| Bottom screen, or **L2** + top screen | The rear touch pad |
| The cog on the bottom screen, or **Select + Start** | Settings (the game pauses) |
| **Shake!**, bottom screen, or **L2 + R2** | Shakes the Vita |
| **R2** + a stick | Tilts the Vita that way |

## Credits and license

Made with [Nativ](https://github.com/TheLostPantheon/nativ) by TheLostPantheon; its Android side comes from [doa5-v-arm](https://github.com/hjcoggan/doa5-v-arm) by hjcoggan. This port adds the Thor's side ([nativ/](nativ), [patches/](patches)) and the [converter](converter). Also everyone in [THIRD_PARTY.md](THIRD_PARTY.md).

License: [GPL-2.0 or later](LICENSE). Build it yourself: [docs/BUILD.md](docs/BUILD.md).

Tearaway, by Media Molecule, belongs to Sony Interactive Entertainment. Part of [AYN Thor Dual-Screen Games](https://github.com/aynthor-recomps/aynthor-dualscreen-recomps). Not affiliated with Sony or AYN.
