package de.spiasm.talsiedler;

/** Missionen: feste Karten mit Aufträgen. Wird von der Welt alle paar Sekunden geprüft. */
public final class Missions {
    private Missions() {
    }

    /** Arten von Zielen: {Art, a, b} */
    public static final int G_BUILD = 1, G_LAND = 2, G_MADE = 3, G_ISLAND = 4, G_WIN = 5;

    public static final class M {
        public final String name, story;
        public final int type, size, ai;
        public final long seed;
        public final int[][] goals;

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
                    World.MT_DOLOMITES, 128, 1, 505,
                    new int[]{G_BUILD, World.B_ARMORY, 1}, new int[]{G_WIN}),
            new M("Sand und Säbel",
                    "Mitten in der Sahara: Wasser ist knapp, der Gegner ist stark. Wer zuerst das andere Hauptquartier erobert, gewinnt.",
                    World.MT_SAHARA, 192, 2, 606,
                    new int[]{G_LAND, 1500}, new int[]{G_WIN}),
            new M("Feuer und Eisen",
                    "Am Ätna wartet der härteste Gegner. Viel Kohle und Gold – aber die Lava versperrt den Weg.",
                    World.MT_ETNA, 128, 3, 707,
                    new int[]{G_BUILD, World.B_FORT, 2}, new int[]{G_WIN}),
    };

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
        return ai == 1 ? "gegen Computer (leicht)" : ai == 2 ? "gegen Computer (mittel)" : ai == 3 ? "gegen Computer (schwer)" : "allein";
    }
}
