package org.projectnativ.thor;

/* What Tearaway adds to the bottom screen's standard (android/thor/GameUi.java): its photo -- the face the game puts in the
 * sun, taken by the Vita's camera -- and a Shake! button, for the times it asks for the handheld to be shaken; no level
 * unlock. And the lines that are its own: what its skip does, its files, and R2 tilting the Vita. */
final class GameUi {
    private GameUi() {}
    static final boolean UNLOCK = false, PHOTO = true, SHAKE = true;
    static String text(int lang, int what) {
        final String[] w = row(what); return w == null ? null : w[lang < w.length ? lang : 0];
    }
    private static String[] row(int what) {
        switch (what) {
            case Lang.SKIP_NOTE: return W[0];
            case Lang.CHOOSE: return W[1];
            case Lang.CHOOSE_NOTE: return W[2];
            case Lang.H_TILT_A: return W[3];
            case Lang.H_TILT_B: return W[4];
            default: return null;
        }
    }
    private static final String[][] W = {
        /* SKIP_NOTE */ {"The narrators and cutscenes are skipped", "Narrateurs et scènes passés", "Erzähler und Szenen übersprungen", "Narratori e scene saltati", "Se saltan narradores y escenas", "Pula os narradores e as cenas", "Vertellers en scènes overgeslagen", "Рассказчики и сцены пропускаются", "Narratorzy i scenki pomijane", "Berättarna och scenerna hoppas över", "Fortællerne og scenerne springes over", "Fortellerne og scenene hoppes over", "Kertojat ja kohtaukset ohitetaan"},
        /* CHOOSE */ {"Choose the folder you copied the game to.", "Choisissez le dossier où vous avez copié le jeu.", "Wähle den Ordner, in den du das Spiel kopiert hast.", "Scegli la cartella in cui hai copiato il gioco.", "Elige la carpeta donde copiaste el juego.", "Escolha a pasta para onde você copiou o jogo.", "Kies de map waar je het spel hebt neergezet.", "Выберите папку, куда вы скопировали игру.", "Wybierz folder, do którego skopiowano grę.", "Välj mappen du kopierade spelet till.", "Vælg den mappe, du kopierede spillet til.", "Velg mappen du kopierte spillet til.", "Valitse kansio, johon kopioit pelin."},
        /* CHOOSE_NOTE */ {"It's the folder with cache.psarc and assets.psarc in it.", "C'est celui qui contient cache.psarc et assets.psarc.", "Es ist der mit cache.psarc und assets.psarc.", "È quella con cache.psarc e assets.psarc.", "Es la que tiene cache.psarc y assets.psarc.", "É a que tem cache.psarc e assets.psarc.", "Het is de map met cache.psarc en assets.psarc.", "В ней лежат cache.psarc и assets.psarc.", "To ten z plikami cache.psarc i assets.psarc.", "Det är den med cache.psarc och assets.psarc.", "Det er den med cache.psarc og assets.psarc.", "Det er den med cache.psarc og assets.psarc.", "Siinä ovat cache.psarc ja assets.psarc."},
        /* H_TILT_A */ {"Hold R2 and push a stick: the Vita tilts that way.", "Maintenez R2 et poussez un stick : la Vita penche par là.", "Halte R2 und drück einen Stick: die Vita neigt sich dorthin.", "Tieni R2 e spingi una levetta: la Vita si inclina di là.", "Mantén R2 y mueve un stick: la Vita se inclina hacia allí.", "Segure R2 e empurre um analógico: o Vita inclina para lá.", "Houd R2 vast en duw een stick: de Vita kantelt die kant op.", "Держите R2 и двигайте стик: Vita наклонится туда.", "Trzymaj R2 i pchnij gałkę: Vita przechyli się w tę stronę.", "Håll R2 och tryck en spak: Vitan lutar åt det hållet.", "Hold R2 og skub en stick: Vitaen hælder den vej.", "Hold R2 og skyv en stikke: Vitaen heller den veien.", "Pidä R2 ja työnnä sauvaa: Vita kallistuu sinne."},
        /* H_TILT_B */ {"Let go of R2: the Thor's own tilt again.", "Lâchez R2 : l'inclinaison de la Thor revient.", "R2 loslassen: wieder die Neigung des Thor.", "Rilascia R2: torna l'inclinazione del Thor.", "Suelta R2: vuelve la inclinación de la Thor.", "Solte R2: volta a inclinação do próprio Thor.", "Laat R2 los: weer de kanteling van de Thor.", "Отпустите R2: снова наклон самого Thor.", "Puść R2: znów liczy się przechył Thora.", "Släpp R2: Thorns egen lutning igen.", "Slip R2: Thorens egen hældning igen.", "Slipp R2: Thorens egen helning igjen.", "Päästä R2: taas Thorin oma kallistus."}
    };
}
