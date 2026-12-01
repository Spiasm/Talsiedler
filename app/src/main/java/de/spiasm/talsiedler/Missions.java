package de.spiasm.talsiedler;

/** Missionen: feste Karten mit Aufträgen. Wird von der Welt alle paar Sekunden geprüft. */
public final class Missions {
    private Missions() {
    }

    /** Arten von Zielen: {Art, a, b} */
    public static final int G_BUILD = 1, G_LAND = 2, G_MADE = 3, G_ISLAND = 4, G_WIN = 5, G_SURVIVE = 6, G_RANK = 7;

    public static final class M {
        public final String name, story;
        public final int type, size, ai;
        public final long seed;
        public final int[][] goals;
        /** Richtzeit in Minuten für 3 Sterne; Vorsprung für den Gegner */
        public int par = 60, bonus;

        M par(int min) {
            par = min;
            return this;
        }

        M bonus(int b) {
            bonus = b;
            return this;
        }

        M(String name, String story, int type, int size, int ai, long seed, int[]... goals) {
            this.name = name;
            this.story = story;
            this.type = type;
            this.size = size;
            this.ai = ai;
            this.seed = seed;
            this.goals = goals;
        }
    }

    public static final M[] LIST = {
            new M("Das erste Dorf",
                    "Ein kleines Tal im Allgäu. Fang klein an: Holz schlagen, Steine hauen, Bretter sägen.",
                    World.MT_ALLGAEU, 72, 0, 101,
                    new int[]{G_BUILD, World.B_WOOD, 2}, new int[]{G_BUILD, World.B_QUARRY, 1},
                    new int[]{G_BUILD, World.B_SAW, 1}, new int[]{G_MADE, World.WARE_BOARD, 50}, new int[]{G_LAND, 250}),
            new M("Volle Bäuche",
                    "Die Siedler haben Hunger. Bau Felder, eine Mühle und eine Bäckerei und hol Fische aus dem See.",
                    World.MT_ALLGAEU, 128, 0, 202,
                    new int[]{G_BUILD, World.B_FARM, 2}, new int[]{G_BUILD, World.B_BAKERY, 1},
                    new int[]{G_BUILD, World.B_FISH, 2}, new int[]{G_MADE, World.WARE_BREAD, 60}, new int[]{G_LAND, 600}),
            new M("Schätze im Berg",
                    "In den Alpen liegen Kohle, Eisen und Gold. Schick Geologen los, bau Minen und schmilz Eisen.",
                    World.MT_ALPS, 128, 0, 303,
                    new int[]{G_BUILD, World.B_COAL, 1}, new int[]{G_BUILD, World.B_IRON, 1},
                    new int[]{G_BUILD, World.B_SMELTER, 1}, new int[]{G_BUILD, World.B_TOOLS, 1}, new int[]{G_MADE, World.WARE_IRON, 40},
                    new int[]{G_MADE, World.WARE_GOLD, 10}, new int[]{G_LAND, 700}),
            new M("Über das Meer",
                    "Karibik: Deine Insel ist klein. Bau Hafen und Werft und gründe mit einer Expedition einen Hafen auf einer anderen Insel.",
                    World.MT_CARIB, 128, 0, 404,
                    new int[]{G_BUILD, World.B_SHIPYARD, 1}, new int[]{G_ISLAND, 1}, new int[]{G_LAND, 900}),
            new M("Grenzland",
                    "In den Dolomiten wohnt ein Nachbar, der nicht teilen will. Bilde Soldaten aus und erobere sein Hauptquartier.",
                    World.MT_DOLOMITES, 128, 2, 505,
                    new int[]{G_BUILD, World.B_ARMORY, 1}, new int[]{G_WIN}),
            new M("Sand und Säbel",
                    "Mitten in der Sahara: Wasser ist knapp, der Gegner ist stark. Wer zuerst das andere Hauptquartier erobert, gewinnt.",
                    World.MT_SAHARA, 192, 3, 606,
                    new int[]{G_LAND, 1500}, new int[]{G_WIN}),
            new M("Feuer und Eisen",
                    "Am Ätna wartet der härteste Gegner. Viel Kohle und Gold – aber die Lava versperrt den Weg.",
                    World.MT_ETNA, 128, 3, 707,
                    new int[]{G_BUILD, World.B_FORT, 2}, new int[]{G_WIN}).par(90).bonus(1),

            // ---------- Kapitel 2: Krieg ----------
            new M("Der Wachposten",
                    "Kaum angekommen, rüstet der Nachbar schon zum Krieg. Bau Wachtürme an der Grenze und halte 20 Minuten durch.",
                    World.MT_ALLGAEU, 128, 3, 808,
                    new int[]{G_BUILD, World.B_TOWER, 3}, new int[]{G_SURVIVE, 20}).par(25),
            new M("Bergfestung",
                    "Der Gegner sitzt hinter den Alpen. Bilde mit Gold und Münzen starke Soldaten aus, bevor du angreifst.",
                    World.MT_ALPS, 128, 3, 909,
                    new int[]{G_RANK, 2, 10}, new int[]{G_WIN}).par(80),
            new M("Inselkrieg",
                    "Karibik: Gründe einen Hafen auf einer anderen Insel – und dann hol dir das Hauptquartier des Gegners.",
                    World.MT_CARIB, 192, 3, 1010,
                    new int[]{G_ISLAND, 1}, new int[]{G_WIN}).par(90),
            new M("Nebel im Norden",
                    "Nordsee: Der Gegner hat einen Vorsprung. Erobere schnell Land über die Sandbänke.",
                    World.MT_NORTHSEA, 192, 3, 1111,
                    new int[]{G_LAND, 1200}, new int[]{G_WIN}).par(90).bonus(1),
            new M("Steinschleuder",
                    "In den Dolomiten verschanzt sich der Gegner in Festungen. Bau Katapulte und mach ihn mürbe.",
                    World.MT_DOLOMITES, 128, 3, 1212,
                    new int[]{G_BUILD, World.B_CATAPULT, 2}, new int[]{G_WIN}).par(80),
            new M("Der lange Marsch",
                    "Eine riesige Karte und ein Gegner mit Vorsprung am anderen Ende. Plane deinen Nachschub gut.",
                    World.MT_ALLGAEU, 256, 3, 1313,
                    new int[]{G_LAND, 2000}, new int[]{G_WIN}).par(120).bonus(1),

            // ---------- Kapitel 3: Wirtschaft unter Druck ----------
            new M("Holznot",
                    "In der Sahara wachsen kaum Bäume. Pflanze Palmen und säge trotzdem genug Bretter.",
                    World.MT_SAHARA, 128, 0, 1414,
                    new int[]{G_BUILD, World.B_FOREST, 4}, new int[]{G_MADE, World.WARE_BOARD, 150}).par(50),
            new M("Gold für den König",
                    "Der König will Gold sehen – und zwar als Münzen. Kohle, Gold und eine Münzprägerei müssen her.",
                    World.MT_ALPS, 192, 0, 1515,
                    new int[]{G_BUILD, World.B_MINT, 1}, new int[]{G_MADE, World.WARE_GOLD, 60}, new int[]{G_MADE, World.WARE_COIN, 30}).par(70),
            new M("Bier und Brot",
                    "Feiernde Siedler arbeiten schneller. Bau Brauerei und Wirtshäuser – der Nachbar schläft aber nicht.",
                    World.MT_ALLGAEU, 128, 2, 1616,
                    new int[]{G_BUILD, World.B_INN, 2}, new int[]{G_MADE, World.WARE_BEER, 60}, new int[]{G_WIN}).par(80),
            new M("Lavafluss",
                    "Am Ätna ist wenig Platz. Schmiede Schwerter und Schilde und schlag dich zum Gegner durch.",
                    World.MT_ETNA, 192, 3, 1717,
                    new int[]{G_MADE, World.WARE_SWORD, 30}, new int[]{G_LAND, 1000}, new int[]{G_WIN}).par(100),
            new M("Händler der Wüste",
                    "Mitten in der Sahara: Tausch auf dem Markt, was dir fehlt, und präge Münzen für deine Soldaten.",
                    World.MT_SAHARA, 192, 3, 1818,
                    new int[]{G_BUILD, World.B_MARKET, 1}, new int[]{G_MADE, World.WARE_COIN, 20}, new int[]{G_WIN}).par(100).bonus(1),
            new M("Elite",
                    "Nur die Besten kommen durch. Bilde 5 Soldaten bis zum höchsten Rang aus und erobere das Hauptquartier.",
                    World.MT_DOLOMITES, 192, 3, 1919,
                    new int[]{G_RANK, 4, 5}, new int[]{G_WIN}).par(110).bonus(1),

            // ---------- Kapitel 4: Meister ----------
            new M("Albtraum im Allgäu",
                    "Grüne Wiesen, aber ein Gegner, der keinen Fehler verzeiht. Er greift früh an und oft.",
                    World.MT_ALLGAEU, 192, 4, 2020,
                    new int[]{G_WIN}).par(90),
            new M("Gipfelsturm",
                    "Die Alpen gegen den stärksten Gegner. Wer die Minen hat, gewinnt.",
                    World.MT_ALPS, 192, 4, 2121,
                    new int[]{G_WIN}).par(100),
            new M("Sturmflut",
                    "Nordsee, riesige Karte. Halte 30 Minuten Angriffe aus – und schlag dann zurück.",
                    World.MT_NORTHSEA, 256, 4, 2222,
                    new int[]{G_SURVIVE, 30}, new int[]{G_WIN}).par(120),
            new M("Glut und Asche",
                    "Der Gegner am Ätna hat einen großen Vorsprung und viel Gold.",
                    World.MT_ETNA, 192, 4, 2323,
                    new int[]{G_WIN}).par(110).bonus(2),
            new M("Der Thron",
                    "Die letzte Schlacht: riesige Dolomiten, ein Albtraum-Gegner mit Vorsprung. Wer hier gewinnt, ist Siedler-Meister.",
                    World.MT_DOLOMITES, 256, 4, 2424,
                    new int[]{G_LAND, 3000}, new int[]{G_WIN}).par(150).bonus(3),

            // ---------- Kapitel 5: Sagenland ----------
            new M("Die Hügelwiesen",
                    "Willkommen im Sagenland! Auf den grünen Hügelwiesen im Westen wächst alles prächtig. Leg Felder an und back Brot.",
                    World.MT_SAGA, 128, 0, 2525,
                    new int[]{G_BUILD, World.B_FARM, 4}, new int[]{G_BUILD, World.B_HENS, 1}, new int[]{G_MADE, World.WARE_BREAD, 40}).par(45),
            new M("Durch den finsteren Wald",
                    "Hinter den Wiesen liegt ein dichter, finsterer Wald. Holz dich durch und sichere dir das Land bis zu den Bergen.",
                    World.MT_SAGA, 192, 2, 2626,
                    new int[]{G_MADE, World.WARE_BOARD, 200}, new int[]{G_LAND, 1600}).par(70),
            new M("Der Feuerberg",
                    "Im Osten, am Fuß des Vulkans, herrscht ein Gegner ohne Gnade. Er hat die reichsten Minen – du die besten Felder. Hol dir sein Hauptquartier.",
                    World.MT_SAGA, 192, 4, 2727,
                    new int[]{G_WIN}).par(120).bonus(1),
    };

    /** Kapitel: {erste Mission, Anzahl} */
    public static final String[] CHAPTER_NAMES = {"1: Anfänge", "2: Krieg", "3: Wirtschaft", "4: Meister", "5: Sagen"};
    public static final int[][] CHAPTERS = {{0, 7}, {7, 6}, {13, 6}, {19, 5}, {24, 3}};

    public static int chapterOf(int i) {
        for (int k = CHAPTERS.length - 1; k >= 0; k--) if (i >= CHAPTERS[k][0]) return k;
        return 0;
    }

    /** Sterne für eine geschaffte Mission: 3 = in der Richtzeit, 2 = bis 1,5-mal, sonst 1 */
    public static int stars(int idx, float seconds) {
        if (idx < 0 || idx >= LIST.length) return 0;
        float min = seconds / 60f, par = LIST[idx].par;
        return min <= par ? 3 : min <= par * 1.5f ? 2 : 1;
    }

    /** wie weit ist Ziel g? {erreicht, nötig} */
    public static int[] progress(World w, int[] g) {
        int pl = 0;
        switch (g[0]) {
            case G_BUILD: {
                int n = 0;
                for (World.Building b : w.buildings.values()) if (b.player == pl && b.type == g[1] && b.done) n++;
                return new int[]{n, g[2]};
            }
            case G_LAND:
                return new int[]{w.landCount == null ? 0 : w.landCount[pl], g[1]};
            case G_MADE:
                return new int[]{w.producedTotal == null ? 0 : w.producedTotal[g[1]], g[2]};
            case G_ISLAND: {
                int n = 0;
                for (World.Building b : w.buildings.values())
                    if (b.player == pl && b.type == World.B_HARBOR && b.done && !w.homePort(b)) n++;
                return new int[]{n, g[1]};
            }
            case G_WIN:
                return new int[]{w.winner == pl + 1 ? 1 : 0, 1};
            case G_SURVIVE:
                return new int[]{w.winner != 0 && w.winner != pl + 1 ? 0 : (int) (w.time / 60), g[1]};
            case G_RANK: {
                int n = 0;
                int[] hr = w.ranks(pl);
                for (int k = g[1]; k < 5; k++) n += hr[k];
                for (World.Building b : w.buildings.values())
                    if (b.player == pl && World.isMilitary(b.type)) {
                        int[] rk = w.insideRanks(b);
                        for (int k = g[1]; k < 5; k++) n += rk[k];
                    }
                return new int[]{n, g[2]};
            }
        }
        return new int[]{0, 1};
    }

    public static String text(int[] g) {
        switch (g[0]) {
            case G_BUILD:
                return g[2] + "× " + World.B_NAMES[g[1]] + " bauen";
            case G_LAND:
                return "Land: " + g[1] + " Felder";
            case G_MADE:
                return g[2] + " " + World.WARE_PLURAL[g[1]] + " herstellen";
            case G_ISLAND:
                return g[1] == 1 ? "Einen Hafen auf einer anderen Insel gründen" : g[1] + " Häfen auf anderen Inseln";
            case G_WIN:
                return "Das Hauptquartier des Gegners erobern";
            case G_SURVIVE:
                return g[1] + " Minuten durchhalten";
            case G_RANK:
                return g[2] + " Soldaten mit Rang " + (g[1] + 1) + " oder besser";
        }
        return "";
    }

    public static boolean done(World w, int idx) {
        if (idx < 0 || idx >= LIST.length) return false;
        for (int[] g : LIST[idx].goals) {
            int[] pr = progress(w, g);
            if (pr[0] < pr[1]) return false;
        }
        return true;
    }

    public static String aiName(int ai) {
        return ai == 1 ? "gegen Computer (leicht)" : ai == 2 ? "gegen Computer (mittel)" : ai == 3 ? "gegen Computer (schwer)" : ai == 4 ? "gegen Computer (Albtraum)" : "allein";
    }
}
