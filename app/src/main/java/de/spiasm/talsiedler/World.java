package de.spiasm.talsiedler;

import java.io.Serializable;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.PriorityQueue;
import java.util.Random;

/**
 * Die ganze Spielwelt: Karte, Fahnen, Wege, Gebäude, Waren und Siedler.
 * Reines Java ohne Android, damit es auch am Computer getestet werden kann.
 *
 * Karte: Knotengitter, ungerade Zeilen sind um einen halben Knoten nach rechts versetzt.
 * Jeder Knoten hat 6 Nachbarn: 0=O, 1=SO, 2=SW, 3=W, 4=NW, 5=NO.
 */
public class World implements Serializable {
    private static final long serialVersionUID = 1L;

    /** Kartengröße – gilt für die gerade aktive Welt (wird beim Erzeugen und Laden gesetzt) */
    public static int W = 72, H = 72, N = W * H;
    public static final int[] MAP_SIZES = {72, 128, 192, 256};
    public static final String[] SIZE_NAMES = {"Klein", "Mittel", "Groß", "Riesig"};
    public static final int MT_RANDOM = 0, MT_ALLGAEU = 1, MT_ALPS = 2, MT_NORTHSEA = 3, MT_SAHARA = 4, MT_DOLOMITES = 5, MT_ETNA = 6, MT_CARIB = 7, MT_SAGA = 8;
    public static final String[] MAP_NAMES = {"Zufall", "Allgäu", "Alpen", "Nordsee", "Sahara", "Dolomiten", "Ätna", "Karibik", "Sagenland"};
    public static final String[] MAP_INFO = {
            "Gemischt, wie bisher.",
            "Flachland: viel Wiese und Wald, kaum Berge – gut zum Lernen.",
            "Gebirge: große Bergketten voller Bodenschätze, wenig Bauplatz in den Tälern.",
            "Inseln: viel Wasser und Fisch, die Inseln sind mit Sandbänken verbunden.",
            "Wüste: viel Sand (dort nur Wege und Fahnen), gebaut wird in den grünen Oasen.",
            "Felsig: viele Steine und Felsen, Holz ist knapp.",
            "Vulkan: glühende Lava (nicht betretbar), dafür viel Kohle und Gold.",
            "Inselwelt ohne Sandbänke: die anderen Inseln erreichst du nur mit dem Schiff (Hafen, Werft, Expedition).",
            "Fantasy: im Westen grüne Hügelwiesen, in der Mitte ein finsterer Wald, dahinter Berge mit Pässen und im Osten ein Aschefeld mit großem Vulkan."};

    public static void setSize(int w, int h) {
        W = w;
        H = h;
        N = w * h;
    }

    private static int prep(int size) {
        setSize(size, size);
        return size;
    }

    /** Kartengröße und -typ dieser Welt */
    public int mapW, mapH, mapType;

    public static final byte T_WATER = 0, T_GRASS = 1, T_MOUNTAIN = 2, T_SAND = 3, T_LAVA = 4;
    public static final byte O_NONE = 0, O_TREE = 1, O_STONE = 2, O_BUILDING = 3, O_FLAG = 4, O_BLOCK = 5, O_FIELD = 6;

    public static final int WARE_LOG = 0, WARE_BOARD = 1, WARE_STONE = 2, WARE_FISH = 3, WARE_MEAT = 4, WARE_BREAD = 5,
            WARE_GRAIN = 6, WARE_FLOUR = 7, WARE_WATER = 8, WARE_PIG = 9, WARE_COAL = 10, WARE_IRONORE = 11, WARE_GOLD = 12,
            WARE_IRON = 13, T_AXE = 14, T_SAW = 15, T_PICK = 16, T_HAMMER = 17, T_SHOVEL = 18, T_ROD = 19, T_SCYTHE = 20,
            T_BOW = 21, T_CLEAVER = 22, T_ROLLER = 23, WARE_SWORD = 24, WARE_SHIELD = 25, WARE_BOAT = 26, WARE_BEER = 27, WARE_COIN = 28, WARE_EGG = 29, NWARES = 30, FIRST_TOOL = 14, NTOOLS = 10;
    public static final String[] WARE_NAMES = {"Baumstamm", "Brett", "Stein", "Fisch", "Fleisch", "Brot", "Getreide", "Mehl",
            "Wasser", "Schwein", "Kohle", "Eisenerz", "Gold", "Eisen", "Axt", "Säge", "Spitzhacke", "Hammer", "Schaufel", "Angel",
            "Sense", "Bogen", "Beil", "Nudelholz", "Schwert", "Schild", "Boot", "Bier", "Münze", "Ei"};
    public static final String[] WARE_PLURAL = {"Baumstämme", "Bretter", "Steine", "Fische", "Fleisch", "Brote", "Getreide", "Mehl",
            "Wasser", "Schweine", "Kohle", "Eisenerz", "Gold", "Eisen", "Äxte", "Sägen", "Spitzhacken", "Hämmer", "Schaufeln", "Angeln",
            "Sensen", "Bögen", "Beile", "Nudelhölzer", "Schwerter", "Schilde", "Boote", "Bier", "Münzen", "Eier"};
    /** Bodenschätze: 1 Kohle, 2 Eisen, 3 Gold, 4 Granit */
    public static final String[] RES_NAMES = {"", "Kohle", "Eisenerz", "Gold", "Granit"};

    public static boolean isFood(int t) {
        return t == WARE_FISH || t == WARE_MEAT || t == WARE_BREAD || t == WARE_EGG;
    }

    public static boolean isTool(int t) {
        return t >= FIRST_TOOL && t < FIRST_TOOL + NTOOLS;
    }

    /** Waren, die immer ins Hauptquartier gehören (Werkzeug, Waffen) */
    public static boolean toHq(int t) {
        return isTool(t) || t == WARE_SWORD || t == WARE_SHIELD;
    }

    public static final int B_HQ = 0, B_WOOD = 1, B_FOREST = 2, B_QUARRY = 3, B_SAW = 4, B_GUARD = 5, B_TOWER = 6,
            B_FISH = 7, B_HUNT = 8, B_WELL = 9, B_FARM = 10, B_MILL = 11, B_BAKERY = 12, B_PIGS = 13, B_BUTCHER = 14,
            B_COAL = 15, B_IRON = 16, B_GOLD = 17, B_GRANITE = 18, B_SMELTER = 19, B_TOOLS = 20, B_STORE = 21, B_SCOUT = 22, B_ARMORY = 23, B_FORT = 24, B_HARBOR = 25, B_SHIPYARD = 26,
            B_CATAPULT = 27, B_BREWERY = 28, B_INN = 29, B_DONKEY = 30, B_MINT = 31, B_MARKET = 32, B_CHAPEL = 33, B_HENS = 34, NB = 35;
    public static final String[] B_NAMES = {"Hauptquartier", "Holzfäller", "Förster", "Steinbruch", "Sägewerk", "Wachstube", "Wachturm",
            "Fischer", "Jäger", "Brunnen", "Bauernhof", "Mühle", "Bäckerei", "Schweinezucht", "Metzgerei",
            "Kohlemine", "Eisenmine", "Goldmine", "Granitmine", "Eisenschmelze", "Werkzeugmacher", "Lagerhaus", "Späherhütte", "Waffenschmied", "Festung", "Hafen", "Werft",
            "Katapult", "Brauerei", "Wirtshaus", "Eselzucht", "Münzprägerei", "Markt", "Kapelle", "Hühnerfarm"};
    /** 1 klein, 2 mittel, 3 groß, 4 Mine (auf dem Berg) */
    public static final int[] B_SIZE = {3, 1, 1, 1, 2, 1, 2, 1, 1, 1, 2, 2, 2, 2, 2, 4, 4, 4, 4, 2, 2, 2, 1, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 1, 2};
    public static final int[][] B_COST = {{0, 0, 0}, {0, 2, 0}, {0, 2, 0}, {0, 2, 0}, {0, 2, 2}, {0, 2, 1}, {0, 4, 3},
            {0, 2, 0}, {0, 2, 0}, {0, 2, 0}, {0, 3, 3}, {0, 2, 2}, {0, 2, 2}, {0, 3, 2}, {0, 2, 2},
            {0, 4, 0}, {0, 4, 0}, {0, 4, 0}, {0, 4, 0}, {0, 2, 3}, {0, 2, 2}, {0, 4, 3}, {0, 2, 1}, {0, 2, 3}, {0, 6, 7}, {0, 5, 5}, {0, 4, 2},
            {0, 4, 2}, {0, 2, 2}, {0, 3, 2}, {0, 3, 2}, {0, 2, 3}, {0, 3, 2}, {0, 2, 3}, {0, 2, 2}};
    public static final int[] B_RADIUS = {9, 0, 0, 0, 0, 6, 9, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 11, 6, 0, 0, 0, 0, 0, 0, 0, 0, 0};
    /** Platz für Soldaten */
    public static final int[] B_CAP = {0, 0, 0, 0, 0, 2, 4, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 8, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0};
    public static final int[] B_WORK_RADIUS = {0, 6, 5, 7, 0, 0, 0, 6, 10, 0, 3, 0, 0, 0, 0, 4, 4, 4, 4, 0, 0, 0, 17, 0, 0, 0, 0, 16, 0, 8, 0, 0, 0, 0, 0};
    /** was ein Gebäude verarbeitet (Minen: eins der drei Nahrungsmittel) */
    public static final int[][] RECIPE_IN = {{}, {}, {}, {}, {WARE_LOG}, {}, {}, {}, {}, {}, {}, {WARE_GRAIN},
            {WARE_FLOUR, WARE_WATER}, {WARE_GRAIN, WARE_WATER}, {WARE_PIG}, {WARE_FISH, WARE_MEAT, WARE_BREAD, WARE_EGG},
            {WARE_FISH, WARE_MEAT, WARE_BREAD, WARE_EGG}, {WARE_FISH, WARE_MEAT, WARE_BREAD, WARE_EGG}, {WARE_FISH, WARE_MEAT, WARE_BREAD, WARE_EGG},
            {WARE_IRONORE, WARE_COAL}, {WARE_IRON, WARE_BOARD}, {}, {}, {WARE_IRON, WARE_COAL}, {}, {}, {WARE_BOARD},
            {WARE_STONE}, {WARE_GRAIN, WARE_WATER}, {WARE_BEER, WARE_BREAD, WARE_MEAT}, {WARE_GRAIN, WARE_WATER}, {WARE_GOLD, WARE_COAL}, {}, {}, {WARE_GRAIN, WARE_WATER}};
    /** was drinnen hergestellt wird (-1 = draußen gearbeitet, -2 = Werkzeug nach Wahl) */
    public static final int[] RECIPE_OUT = {-1, -1, -1, -1, WARE_BOARD, -1, -1, -1, -1, WARE_WATER, -1, WARE_FLOUR, WARE_BREAD,
            WARE_PIG, WARE_MEAT, WARE_COAL, WARE_IRONORE, WARE_GOLD, WARE_STONE, WARE_IRON, -2, -1, -1, -3, -1, -1, -4,
            -5, WARE_BEER, -6, -7, WARE_COIN, -8, -1, WARE_EGG};
    public static final float[] RECIPE_TIME = {0, 0, 0, 0, 6, 0, 0, 0, 0, 9, 0, 8, 8, 14, 7, 9, 9, 9, 9, 9, 11, 0, 0, 12, 0, 0, 10, 8, 9, 10, 14, 10, 10, 0, 8};
    public static final String[] WORK_TEXT = {"", "", "", "", "Sägt Bretter", "", "", "", "", "Holt Wasser", "", "Mahlt Getreide",
            "Backt Brot", "Füttert die Schweine", "Schlachtet ein Schwein", "Baut Kohle ab", "Baut Eisenerz ab", "Baut Gold ab",
            "Haut Granit", "Schmilzt Eisen", "Macht Werkzeug", "", "", "Schmiedet Waffen", "", "", "Baut ein Schiff",
            "Zielt und wirft", "Braut Bier", "Schenkt aus – die Leute feiern", "Füttert die Esel", "Prägt Münzen", "Handelt", "", "Füttert die Hühner und sammelt Eier"};

    public static boolean isMilitary(int type) {
        return type == B_GUARD || type == B_TOWER || type == B_FORT;
    }

    /** Gebäude mit Arbeiter, dessen Auslastung zählt */
    public static boolean hasUtil(int type) {
        return type != B_HQ && type != B_STORE && type != B_HARBOR && type != B_CHAPEL && !isMilitary(type);
    }

    public static final String[] TOOL_ART = {"eine", "eine", "eine", "einen", "eine", "eine", "eine", "einen", "ein", "ein"};

    public static boolean isMine(int type) {
        return type >= B_COAL && type <= B_GRANITE;
    }

    public static boolean isProducer(int type) {
        return RECIPE_OUT[type] != -1;
    }

    public static final int J_CARRIER = 0, J_BUILDER = 1, J_WOODCUTTER = 2, J_FORESTER = 3, J_MASON = 4, J_SAWYER = 5, J_SOLDIER = 6,
            J_FISHER = 7, J_HUNTER = 8, J_WELL = 9, J_FARMER = 10, J_MILLER = 11, J_BAKER = 12, J_PIGGER = 13, J_BUTCHER = 14,
            J_MINER = 15, J_SMELTER = 16, J_SMITH = 17, J_SCOUT = 18, J_GEOLOGIST = 19, J_ARMORER = 20,
            J_CATAPULT = 21, J_BREWER = 22, J_INNKEEPER = 23, J_BREEDER = 24, J_MINTER = 25, J_TRADER = 26, J_HENS = 27, NJ = 28;
    public static final String[] J_NAMES = {"Träger", "Bauarbeiter", "Holzfäller", "Förster", "Steinmetz", "Schreiner", "Soldat",
            "Fischer", "Jäger", "Brunnenbauer", "Bauer", "Müller", "Bäcker", "Schweinezüchter", "Metzger", "Bergmann", "Schmelzer",
            "Werkzeugmacher", "Späher", "Geologe", "Waffenschmied",
            "Katapultmann", "Brauer", "Wirt", "Eselzüchter", "Münzpräger", "Händler", "Hühnerbäuerin"};
    /** Werkzeug, das ein Beruf braucht (-1 = keins) */
    public static final int[] J_TOOL = {-1, T_HAMMER, T_AXE, T_SHOVEL, T_PICK, T_SAW, -1, T_ROD, T_BOW, -1, T_SCYTHE, -1, T_ROLLER,
            -1, T_CLEAVER, T_PICK, -1, -1, -1, T_HAMMER, T_HAMMER, -1, -1, -1, -1, -1, -1, -1};
    /** Beruf je Gebäude */
    public static final int[] B_JOB = {-1, J_WOODCUTTER, J_FORESTER, J_MASON, J_SAWYER, J_SOLDIER, J_SOLDIER, J_FISHER, J_HUNTER,
            J_WELL, J_FARMER, J_MILLER, J_BAKER, J_PIGGER, J_BUTCHER, J_MINER, J_MINER, J_MINER, J_MINER, J_SMELTER, J_SMITH, -1, J_SCOUT, J_ARMORER, J_SOLDIER, -1, J_SAWYER,
            J_CATAPULT, J_BREWER, J_INNKEEPER, J_BREEDER, J_MINTER, J_TRADER, -1, J_HENS};

    // Siedler-Zustände
    static final int S_TO_SITE = 1, S_INSIDE = 2, S_OUT_GO = 3, S_WORK = 4, S_OUT_BACK = 5, S_DELIVER = 6,
            S_BUILD = 7, S_RETURN = 8, S_SAW = 9, S_BOAT_OUT = 10, S_BOAT_BACK = 11;
    // Soldaten im Kampf
    public static final int A_MARCH = 30, A_WAIT = 31, A_DEFEND = 32, A_FIGHT = 33, A_BACKIN = 34, A_HOME = 35, A_DEAD = 36;
    public static final String[] RANK_NAMES = {"Gefreiter", "Obergefreiter", "Feldwebel", "Offizier", "General"};
    public static final int ATTACK_RANGE = 18;
    static final int C_GO = 20, C_IDLE = 21, C_FETCH = 22, C_CARRY = 23, C_DROPWAIT = 24, C_TOMID = 25;

    public static final int FLAG_CAP = 8;

    // Ereignisse für Töne
    public static final int E_CHOP = 1, E_CLINK = 2, E_DIG = 3, E_HAMMER = 4, E_SAW = 5, E_TREEFALL = 6, E_DONE = 7,
            E_LAND = 8, E_DROP = 9, E_PAVE = 10, E_SPLASH = 20, E_BOW = 21, E_SWISH = 22, E_OINK = 23, E_SOB = 24, E_CLASH = 25, E_DIE = 26, E_HORN = 27, E_FIRE = 28;
    static final float BUILD_PER_MAT = 3f;
    static final float TREE_GROW = 35f;
    static final float FIELD_GROW = 30f;
    static final float SIGN_TIME = 1200f;
    static final int GEO_PROBES = 16, SCOUT_TRIPS = 12;

    // ---------------- Klassen ----------------

    public static class Ware implements Serializable {
        private static final long serialVersionUID = 1L;
        public int type;
        int dest = -1, flag = -1, next = -1, res = -1;
    }

    public static class Flag implements Serializable {
        private static final long serialVersionUID = 1L;
        public int id, node, player;
        public final int[] road = {-1, -1, -1, -1, -1, -1};
        public final ArrayList<Ware> wares = new ArrayList<>();
    }

    public static class Road implements Serializable {
        private static final long serialVersionUID = 1L;
        public int id, a, b, player;
        public int[] path;
        public int carrier = -1;
        /** 0 = Trampelpfad, 1 = gepflastert, 2 = gepflastert mit zweitem Träger */
        public int level;
        public float traffic;
        /** Id des zweiten Trägers, 0 = keiner */
        public int helper;
        /** Stau: wartende Waren für diesen Weg (alle 4 Sekunden neu gezählt) */
        public int load;
    }

    public static class Animal implements Serializable {
        private static final long serialVersionUID = 1L;
        public int id, node, next = -1, kind;
        public float prog, timer, stepTime = 1.4f;
        public boolean reserved;
    }

    /** Überraschung auf der Karte: Nessie, Yeti, Ufo, Mumie (bei allen Spielern gleich) */
    public static class Critter implements Serializable {
        private static final long serialVersionUID = 1L;
        public int id, kind, node, next = -1;
        public float prog, timer, age, life, stepTime = 2f;
        /** angetippt: verschwindet gleich */
        public boolean caught;
    }

    public static final int K_NESSIE = 1, K_YETI = 2, K_UFO = 3, K_MUMMY = 4, NK = 5;
    public static final String[] K_NAMES = {"", "Nessie", "Yeti", "Ufo", "Mumie"};

    /** Fischerboot: bleibt für immer in seinem Gewässer */
    /** Seeschiff: bringt Waren zwischen Häfen und fährt auf Expedition */
    public static class Ship implements Serializable {
        private static final long serialVersionUID = 1L;
        public int id, player, node, next = -1, state, at, dest, expoNode = -1, face = 1;
        /** Expedition: möglicher Hafenplatz an der aktuellen Anlegestelle (+1, 0 = keiner) */
        public int expoSiteP1;
        public float prog;
        public int[] path;
        public int pi;
        public int[] cargo = new int[NWARES];
        public int load() {
            int n = 0;
            for (int c : cargo) n += c;
            return n;
        }
    }

    public static final int SH_IDLE = 0, SH_SAIL = 1, SH_EXPO_WAIT = 2, SH_EXPO = 3, SH_YARD = 4, SH_EXPO_MOVE = 5;
    public static final int SHIP_CAP = 15, SHIP_BOARDS = 6;
    public ArrayList<Ship> ships;
    float shipT;
    /** Mission (0 = freies Spiel, sonst Nummer + 1) und ob sie geschafft ist */
    public int mission;
    /** Liegeplätze wurden mit der Regel „größtes Gewässer“ neu gesucht */
    boolean docksFixed = true;
    /** Esel im Stall (je Spieler) */
    public int donkeys0, donkeys1;
    /** fliegende Steine (nur fürs Bild): von, nach, Startzeit, Treffer */
    public transient ArrayList<float[]> shots;
    int lastSeason = -1;
    public boolean missionWon;
    /** Überraschungen */
    public ArrayList<Critter> critters;
    float critterT;
    long critterRng;
    /** Pyramiden in der Wüste (Felder) */
    public int[] pyramids;
    /** Schatzfunde zählen (für Abwechslung, gleich bei allen) */
    int chopCount;
    float missionT;
    /** Spielzeit (s), als die Mission geschafft war */
    public float missionWonT;
    /** Vorsprung des Computergegners (Mission), 0 = keiner */
    public int aiBonus;

    public static class Boat implements Serializable {
        private static final long serialVersionUID = 1L;
        public int id, node, dock, player, lake;
        /** Fischer, der gerade damit fährt (0 = frei) */
        public int user;
    }

    public static class Msg implements Serializable {
        private static final long serialVersionUID = 1L;
        public String text;
        public int node;
        public float time;
        /** -1 = für alle */
        public int player;
        /** Angriff auf diesen Spieler: Alarmglocke */
        public boolean alarm;
    }

    public static class Building implements Serializable {
        private static final long serialVersionUID = 1L;
        public int id, type, node, flag, player;
        public boolean done, occupied;
        public int[] got = new int[NWARES], incoming = new int[NWARES], stock = new int[NWARES];
        /** Baustelle wird bevorzugt beliefert */
        public boolean prio;
        /** Militär: gewünschte Soldatenzahl (0 = voll besetzen) und Wahl 0 = gemischt, 1 = starke, 2 = schwache */
        public int solWant, solPref;
        /** Militär: Bereich 0 = Landesinneres, 1 = zur Grenze, 2 = neben Feind; Späherhütte: Zeit bis zum nächsten Pfeil */
        public int zone;
        public float arrowT;
        /** Hafen/Werft: Liegeplatz im Wasser (+1, 0 = noch nicht gesucht); Werft: Fortschritt am Schiff */
        public int dockP1, shipProg;
        /** Hafen: per Expedition gegründet; was die Insel braucht / was der Heimathafen bestellt */
        public boolean expo;
        public int[] hNeed, hPull;
        /** Gebäude wird übers Wasser aus diesem Hafen beliefert (Hafen-Id + 1, 0 = zu Fuß) */
        public int portP1;

        /** Hafen: Expedition wird vorbereitet (bestellt Bretter, Steine und ein Schiff) */
        public boolean expoOrder;
        /** Wirtshaus: feiert bis zu dieser Spielzeit; Markt: Tausch (Ware + 1, 0 = aus) */
        public float innUntil;
        /** Lager wird geräumt: nimmt nichts an und trägt alles (außer Soldaten) in andere Lager */
        public boolean clearing, clearMsg;
        public int tradeGiveP1, tradeTakeP1;
        /** Werkzeug, das gerade gemacht wird; Werkzeug, auf das das Gebäude wartet */
        public int making = -1, toolWait = -1;
        public int used;
        public float buildT;
        public int builder = -1, worker = -1;
        public String status = "";
        public int produced;
        public boolean stopped, problem;
        /** Auslastung 0..1 (gleitender Mittelwert) */
        public float util;
        /** Soldaten, die hierher gehören (Ids) */
        public ArrayList<Integer> sol;
        /** Fischer: Gewässer + 1 (0 = noch nicht bestimmt, -1 = keins) */
        int lakeP1;
        float trainT;
        int noticed;
        float noticeT;

        public int totalCost() {
            int s = 0;
            for (int c : B_COST[type]) s += c;
            return s;
        }

        void grow() {
            if (got.length < NWARES) got = java.util.Arrays.copyOf(got, NWARES);
            if (incoming.length < NWARES) incoming = java.util.Arrays.copyOf(incoming, NWARES);
            if (stock.length < NWARES) stock = java.util.Arrays.copyOf(stock, NWARES);
        }

        public float progress() {
            int t = totalCost();
            if (done || t == 0) return 1f;
            return Math.min(1f, (used + buildT / BUILD_PER_MAT) / t);
        }
    }

    public static class Settler implements Serializable {
        private static final long serialVersionUID = 1L;
        public int id, job, node, next = -1, player;
        public float prog;
        int[] path;
        int pi;
        public int state;
        public float timer;
        int home = -1;
        int ridx, target = -1, endIdx;
        public Ware carry;
        public int carryType = -1;
        public boolean visible = true;
        int[] tripBack;
        float stepTime = 1f;
        public float pause, idle, workPhase;
        float tempo, speedF;
        public boolean helper;
        /** Esel statt Träger */
        public boolean donkey;
        int probes, found;
        /** arbeitslos und traurig auf dem Heimweg */
        public boolean sad;
        /** Späher, der von einer Fahne aus die Gegend erkundet */
        boolean roam;
        /** Soldat: Rang 0..4, Lebenspunkte, Gegner (Id, 0 = keiner), Angriffsziel (Gebäude-Id, 0 = keins) */
        public int rank, hp, foe, atk;
        boolean turn;
        public float swingT, hitT;
        /** Fischer: Boot-Id (0 = keins), sitzt im Boot, Zusatzfang */
        public int boat, bonus;
        public boolean inBoat;
        /** Fischer: Wasserfeld, Jäger: Tier, Bauer: 1 = ernten */
        int aux;

        public float tempo() {
            return tempo <= 0 ? 1f : tempo;
        }

        public boolean walking() {
            return next >= 0;
        }

        public boolean working() {
            return state == S_WORK || state == S_BUILD;
        }

        public int carried() {
            if (carry != null) return carry.type;
            return carryType;
        }
    }

    // ---------------- Daten ----------------

    public final byte[] terrain = new byte[N];
    public final byte[] height = new byte[N];
    public final byte[] obj = new byte[N];
    public final byte[] objVal = new byte[N];
    public final int[] objId = new int[N];
    public final byte[] roadDirs = new byte[N];
    /** Land irgendeines Spielers */
    public final boolean[] owned = new boolean[N];
    /** Besitzer je Feld: 0 = niemand, 1 = Spieler 1 (blau), 2 = Spieler 2 (rot) */
    public byte[] owner = new byte[N];
    public boolean[] explored1;
    public ArrayList<int[]> stats1;
    float noPoolT1, sixT0, sixT1, goalT;
    public int hq1, pool1, soldiers1;
    public int players = 1;
    /** 0 = allein, 1 = miteinander, 2 = wettbauen */
    public int mode;
    /** Wettbauen: 1 = Land, 2 = Bretter */
    public int goalType, goalValue;
    /** 0 = noch keiner, sonst Spieler+1 */
    public int winner;
    public long steps;
    public int[] landCount = new int[2];
    public static final int POOL_MAX = 67;

    /** so viele Siedler kommen alle 20 Sekunden dazu: je Hauptquartier, Lagerhaus, Hafen und Kapelle einer */
    public int newSettlers(int pl) {
        int n = 0;
        for (Building b : buildings.values())
            if (b.player == pl && (isStorage(b) || b.type == B_CHAPEL && b.done)) n++;
        n = Math.max(1, n);
        // Schwer und Albtraum: der Computer bekommt schneller Leute
        if (pl == 1 && ai >= 3) n = (ai >= 4 ? n * 2 + 1 : n + 1) + aiBonus;
        return n;
    }

    /** höchstens so viele freie Siedler: jede Kapelle erlaubt 10 mehr */
    public int poolMax(int pl) {
        int n = 0;
        for (Building b : buildings.values()) if (b.player == pl && b.type == B_CHAPEL && b.done) n++;
        return POOL_MAX + 10 * n;
    }

    public int donkeys(int pl) {
        return pl == 0 ? donkeys0 : donkeys1;
    }

    void addDonkeys(int pl, int d) {
        if (pl == 0) donkeys0 += d;
        else donkeys1 += d;
    }

    /** Waren dieser Art in allen Lagern eines Spielers */
    public int storeStock(int pl, int t) {
        int n = 0;
        for (Building b : buildings.values()) if (b.player == pl && isStorage(b)) n += b.stock[t];
        return n;
    }

    /** Markt tauscht nur, solange genug abzugeben ist und noch nicht zu viel eingetauscht wurde */
    public boolean marketOk(Building b) {
        if (b.tradeGiveP1 <= 0 || b.tradeTakeP1 <= 0) return false;
        return storeStock(b.player, b.tradeGiveP1 - 1) + b.stock[b.tradeGiveP1 - 1] >= 12 && storeStock(b.player, b.tradeTakeP1 - 1) < 30;
    }

    /** Jahreszeit: 0 Frühling, 1 Sommer, 2 Herbst, 3 Winter (je 8 Minuten) */
    public static final String[] SEASONS = {"Frühling", "Sommer", "Herbst", "Winter"};
    public static final float SEASON_LEN = 480f;

    public int season() {
        return (int) (time / SEASON_LEN) % 4;
    }

    public boolean winter() {
        return season() == 3;
    }

    /** arbeitet dieses Gebäude schneller, weil ein feierndes Wirtshaus in der Nähe ist? */
    public boolean innBoost(Building b) {
        for (Building i : buildings.values())
            if (i.player == b.player && i.type == B_INN && i.done && i.innUntil > time && dist(i.node, b.node) <= B_WORK_RADIUS[B_INN]) return true;
        return false;
    }

    /** feindliches Militärgebäude in Reichweite eines Katapults */
    Building catapultTarget(Building c) {
        Building best = null;
        int bd = 99;
        for (Building t : buildings.values()) {
            if (t.player == c.player || !t.done || !(isMilitary(t.type) || isHq(t)) || !t.occupied && !isHq(t)) continue;
            int d = dist(t.node, c.node);
            if (d > B_WORK_RADIUS[B_CATAPULT] || (isHq(t) ? soldiers(t.player) <= 0 : inside(t) == 0)) continue;
            if (d < bd || d == bd && t.id < best.id) {
                bd = d;
                best = t;
            }
        }
        return best;
    }
    public static final String[] P_NAMES = {"Blau", "Rot"};
    public static final int[] P_COLORS = {0xFF1E5BC6, 0xFFC62828};
    final float[] growT = new float[N];
    final boolean[] reserved = new boolean[N];
    public boolean[] explored = new boolean[N];
    public int exploredVer;
    public ArrayList<Msg> msgs = new ArrayList<>();
    public int msgCount;
    /** fallende Bäume: {Knoten, Startzeit, Richtung} */
    public ArrayList<float[]> falls = new ArrayList<>();
    /** Statistik alle 30 s: {Zeit, Stämme, Bretter, Steine, Land, Leute} */
    public ArrayList<int[]> stats = new ArrayList<>();
    float statT, noPoolT;
    public transient ArrayList<int[]> events;
    /** versteckte Bodenschätze im Berg (Art und Menge), Fische im Wasser */
    public byte[] res, resAmt, fish;
    /** Geologen-Schilder: 0 keins, 1..4 gefunden, 9 nichts */
    public byte[] sign;
    public float[] signT;
    public ArrayList<Animal> animals;
    public ArrayList<Boat> boats;
    private transient int[] lakeId;
    /** ausgebildete Arbeiter, die gerade im Hauptquartier warten (je Beruf) */
    public int[] profs0, profs1;
    /** Werkzeug-Vorrang 0..10 */
    public int[] toolPrio0, toolPrio1;
    int[] toolAcc0, toolAcc1;
    boolean toolsGiven;
    float animalT;

    public final LinkedHashMap<Integer, Flag> flags = new LinkedHashMap<>();
    public final LinkedHashMap<Integer, Road> roads = new LinkedHashMap<>();
    public final LinkedHashMap<Integer, Building> buildings = new LinkedHashMap<>();
    public final LinkedHashMap<Integer, Settler> settlers = new LinkedHashMap<>();

    int nextId = 1;
    public int hq;
    public int pool = 30;
    public int soldiers = 8;
    /** Soldaten im Hauptquartier je Rang */
    int[] ranks0, ranks1;
    /** Computergegner: 0 = keiner, 1 leicht, 2 mittel, 3 schwer */
    public int ai;
    Ai brain;
    /** abgebrannte Gebäude: {Knoten, Zeit, Größe} */
    public ArrayList<float[]> ruins;
    /** Bit je Spieler: Hauptquartier gefallen */
    public int fallen;
    float recruitT, trainTick;
    public float time;
    float poolT, demandT, requestT, rerouteT, growTick;
    /** Stau-Erkennung und gerechte Verteilung aus dem Lager */
    float congT;
    int congVer, demandPos, demandRR;
    int roadVer;
    final Random rng;
    public final long seed;
    public int producedTotal[] = new int[NWARES];

    // ---------------- Hilfsfunktionen Gitter ----------------

    public static int nb(int n, int d) {
        if (n < 0) return -1;
        int x = n % W, y = n / W;
        boolean odd = (y & 1) == 1;
        int nx, ny;
        switch (d) {
            case 0: nx = x + 1; ny = y; break;
            case 3: nx = x - 1; ny = y; break;
            case 1: ny = y + 1; nx = odd ? x + 1 : x; break;
            case 2: ny = y + 1; nx = odd ? x : x - 1; break;
            case 4: ny = y - 1; nx = odd ? x : x - 1; break;
            default: ny = y - 1; nx = odd ? x + 1 : x; break;
        }
        if (nx < 0 || ny < 0 || nx >= W || ny >= H) return -1;
        return ny * W + nx;
    }

    public static int dirTo(int a, int b) {
        for (int d = 0; d < 6; d++) if (nb(a, d) == b) return d;
        return -1;
    }

    public static int dist(int a, int b) {
        int ax = a % W, ay = a / W, bx = b % W, by = b / W;
        int aq = ax - (ay - (ay & 1)) / 2, bq = bx - (by - (by & 1)) / 2;
        int dq = aq - bq, dr = ay - by;
        return (Math.abs(dq) + Math.abs(dr) + Math.abs(dq + dr)) / 2;
    }

    /** Alle Knoten im Umkreis r (inklusive Mitte). */
    public static ArrayList<Integer> around(int n, int r) {
        ArrayList<Integer> out = new ArrayList<>();
        int cx = n % W, cy = n / W;
        for (int y = Math.max(0, cy - r); y <= Math.min(H - 1, cy + r); y++)
            for (int x = Math.max(0, cx - r - 1); x <= Math.min(W - 1, cx + r + 1); x++) {
                int m = y * W + x;
                if (dist(n, m) <= r) out.add(m);
            }
        return out;
    }

    int newId() {
        return nextId++;
    }

    // ---------------- Kartenerzeugung ----------------

    public World(long seed) {
        this(seed, 1, 0);
    }

    public World(long seed, int players, int mode) {
        this(seed, players, mode, MT_RANDOM, 72);
    }

    public World(long seed, int players, int mode, int type, int size) {
        this(prep(size), type, seed, players, mode);
    }

    private World(int size, int type, long seed, int players, int mode) {
        this.mapW = size;
        this.mapH = size;
        this.mapType = type;
        this.seed = seed;
        this.players = players;
        this.mode = mode;
        rng = new Random(seed);
        if (players > 1) {
            explored1 = new boolean[N];
            stats1 = new ArrayList<>();
            pool1 = pool;
            soldiers1 = soldiers;
        }
        generate();
    }

    // ---------------- Spieler-Hilfen ----------------

    public int hqId(int pl) {
        return pl == 0 ? hq : hq1;
    }

    public Building hqB(int pl) {
        return buildings.get(hqId(pl));
    }

    public int pool(int pl) {
        return pl == 0 ? pool : pool1;
    }

    void addPool(int pl, int d) {
        if (pl == 0) pool += d;
        else pool1 += d;
    }

    public int soldiers(int pl) {
        return pl == 0 ? soldiers : soldiers1;
    }

    void addSoldiers(int pl, int d) {
        if (pl == 0) soldiers += d;
        else soldiers1 += d;
    }

    /** Soldaten im Hauptquartier, aufgeteilt nach Rang */
    public int[] ranks(int pl) {
        if (pl == 0) {
            if (ranks0 == null) {
                ranks0 = new int[5];
                ranks0[0] = soldiers;
            }
            return ranks0;
        }
        if (ranks1 == null) {
            ranks1 = new int[5];
            ranks1[0] = soldiers1;
        }
        return ranks1;
    }

    public void putSoldier(int pl, int rank) {
        ranks(pl)[Math.max(0, Math.min(4, rank))]++;
        addSoldiers(pl, 1);
    }

    /** Soldat aus dem Hauptquartier nehmen: stark = der beste, sonst der schwächste. -1 = keiner da. */
    int takeSoldier(int pl, boolean strong) {
        int[] r = ranks(pl);
        for (int i = 0; i < 5; i++) {
            int k = strong ? 4 - i : i;
            if (r[k] > 0) {
                r[k]--;
                addSoldiers(pl, -1);
                return k;
            }
        }
        return -1;
    }

    /** wie viele Soldaten in dieses Militärgebäude sollen */
    public static final String[] ZONE_NAMES = {"Landesinneres", "Zur Grenze", "Neben Feind"};
    public static final String[] FILL_NAMES = {"min", "25 %", "50 %", "75 %", "100 %"};
    public static final String[] PREF_NAMES = {"gemischt", "stark", "schwach"};
    /** Militär-Einstellungen je Spieler: Füllung (0 = min … 4 = 100 %) und Wahl (0 gemischt, 1 stark, 2 schwach) je Bereich */
    public int[] milFill0, milPref0, milFill1, milPref1;
    /** Einlagern: false = ins nächste Lager, true = gleichmäßig auf alle Lager verteilen */
    public boolean storeEven0, storeEven1;
    float clearT;

    public boolean storeEven(int pl) {
        return pl == 0 ? storeEven0 : storeEven1;
    }

    public int storeTotal(Building b) {
        int n = 0;
        for (int t = 0; t < NWARES; t++) n += b.stock[t];
        return n;
    }

    /** Lager für eine Ware, die gerade niemand braucht: nächstes oder (gleichmäßig) das leerste */
    int storageFor(Flag f) {
        Route rt = dijkstra(f.id);
        boolean even = storeEven(f.player);
        int best = -1;
        long bd = Long.MAX_VALUE;
        for (Building b : buildings.values()) {
            if (b.player != f.player || !isStorage(b) || b.clearing) continue;
            Integer d = rt.dist.get(b.flag);
            if (d == null) continue;
            long key = even ? (long) storeTotal(b) * 100000L + d : d;
            if (key < bd) {
                bd = key;
                best = b.id;
            }
        }
        return best;
    }

    /** geräumte Lager: jede Sekunde ein paar Waren auf die Fahne legen, Ziel: anderes Lager */
    private void clearStores(float dt) {
        clearT += dt;
        if (clearT < 1f) return;
        clearT = 0;
        for (Building b : new ArrayList<>(buildings.values())) {
            if (!b.clearing || !isStorage(b)) continue;
            Flag sf = flags.get(b.flag);
            if (sf == null) continue;
            int left = storeTotal(b);
            if (left == 0) continue;
            int dest = storageFor(sf);
            if (dest < 0) {
                b.clearing = false;
                msg("Räumen geht nicht: Es gibt kein anderes erreichbares Lager.", b.node, b.player);
                continue;
            }
            for (int k = 0, t = 0; k < 4 && sf.wares.size() < FLAG_CAP && t < NWARES; t++) {
                if (b.stock[t] <= 0) continue;
                b.stock[t]--;
                Ware w = new Ware();
                w.type = t;
                w.dest = dest;
                w.flag = sf.id;
                sf.wares.add(w);
                route(w, sf);
                k++;
                t--;
            }
            if (storeTotal(b) == 0 && !b.clearMsg) {
                b.clearMsg = true;
                msg((isHq(b) ? "Das Hauptquartier" : b.type == B_HARBOR ? "Der Hafen" : "Das " + B_NAMES[b.type]) + " ist leer geräumt.", b.node, b.player);
            }
        }
    }

    /** Tafeln „hier ist nichts mehr“ rund um eine leere Mine */
    void markEmpty(Building b) {
        for (int m : around(b.node, B_WORK_RADIUS[b.type]))
            if (terrain[m] == T_MOUNTAIN && (res[m] == 0 || resAmt[m] <= 0) && (obj[m] == O_NONE || obj[m] == O_FIELD)) {
                sign[m] = 10;
                signT[m] = time;
            }
    }

    /** alle Minen abreißen, in denen nichts mehr zu holen ist */
    public int emptyMines(int pl) {
        int n = 0;
        for (Building b : buildings.values()) if (b.player == pl && isMine(b.type) && b.done && findOre(b) < 0) n++;
        return n;
    }
    float zoneT;

    public int[] milFill(int pl) {
        if (pl == 0) {
            if (milFill0 == null) milFill0 = new int[]{2, 4, 4};
            return milFill0;
        }
        if (milFill1 == null) milFill1 = new int[]{4, 4, 4};
        return milFill1;
    }

    public int[] milPref(int pl) {
        if (pl == 0) {
            if (milPref0 == null) milPref0 = new int[]{0, 0, 1};
            return milPref0;
        }
        if (milPref1 == null) milPref1 = new int[]{0, 0, 0};
        return milPref1;
    }

    public int wantSol(Building b) {
        int cap = B_CAP[b.type];
        int f = milFill(b.player)[Math.max(0, Math.min(2, b.zone))];
        if (f <= 0) return 1;
        return Math.max(1, Math.min(cap, (int) Math.ceil(cap * f / 4.0)));
    }

    public int prefOf(Building b) {
        return milPref(b.player)[Math.max(0, Math.min(2, b.zone))];
    }

    /** Bereich eines Militärgebäudes: Feind in der Nähe? Grenze in der Nähe? */
    int zoneFor(Building b) {
        int r = B_RADIUS[b.type];
        boolean edge = false;
        for (int m : around(b.node, r + 4)) {
            int o = owner[m];
            if (o != 0 && o != b.player + 1) return 2;
            if (o == 0 && dist(m, b.node) <= r + 2) edge = true;
        }
        for (Building t : buildings.values())
            if (t.player != b.player && (isMilitary(t.type) || isHq(t)) && dist(t.node, b.node) <= r + 9) return 2;
        return edge ? 1 : 0;
    }

    /** greift gerade ein feindlicher Soldat dieses Gebäude an? */
    boolean beingAttacked(Building b) {
        for (Settler x : settlers.values()) if (x.job == J_SOLDIER && x.atk == b.id && x.player != b.player && x.state != A_DEAD) return true;
        return false;
    }

    /** Soldaten nach Bereichs-Einstellung austauschen: alle auf einmal */
    private void swapSoldiers(Building b, int pl, ArrayList<Settler> inside, int pref) {
        if (pref == 0 || inside.isEmpty()) return;
        int[] r = ranks(pl).clone();
        inside.sort((x, y) -> pref == 1 ? x.rank - y.rank : y.rank - x.rank);
        int keep = combat() ? 2 : 0, avail = soldiers(pl) - keep;
        for (Settler x : inside) {
            if (avail <= 0) break;
            int best = -1;
            if (pref == 1) {
                for (int k = 4; k > x.rank; k--) if (r[k] > 0) { best = k; break; }
            } else {
                for (int k = 0; k < x.rank; k++) if (r[k] > 0) { best = k; break; }
            }
            if (best < 0) break;
            r[best]--;
            avail--;
            sendSoldierHome(b, x);
        }
    }

    /** bester (strong) bzw. schwächster Rang im Hauptquartier, -1 = keiner */
    int hqRank(int pl, boolean strong) {
        int[] r = ranks(pl);
        for (int i = 0; i < 5; i++) {
            int k = strong ? 4 - i : i;
            if (r[k] > 0) return k;
        }
        return -1;
    }

    /** Soldat aus einem Militärgebäude ins Hauptquartier zurückschicken */
    private void sendSoldierHome(Building b, Settler x) {
        sol(b).remove((Integer) x.id);
        x.node = b.node;
        walkHome(x, false);
    }

    public static int maxHp(int rank) {
        return 3 + 2 * rank;
    }

    public boolean combat() {
        return mode == 3 || mode == 4;
    }

    public ArrayList<Integer> sol(Building b) {
        if (b.sol == null) b.sol = new ArrayList<>();
        return b.sol;
    }

    /** Soldaten, die gerade im Gebäude sind */
    public int inside(Building b) {
        if (isHq(b)) return soldiers(b.player);
        int n = 0;
        for (int id : sol(b)) {
            Settler x = settlers.get(id);
            if (x != null && x.state == S_INSIDE && x.home == b.id) n++;
        }
        return n;
    }

    /** Ränge der Soldaten im Gebäude (Anzahl je Rang) */
    public int[] insideRanks(Building b) {
        if (isHq(b)) return ranks(b.player).clone();
        int[] r = new int[5];
        for (int id : sol(b)) {
            Settler x = settlers.get(id);
            if (x != null && x.state == S_INSIDE && x.home == b.id) r[Math.max(0, Math.min(4, x.rank))]++;
        }
        return r;
    }

    public boolean[] exploredOf(int pl) {
        return pl == 0 || explored1 == null ? explored : explored1;
    }

    public ArrayList<int[]> statsOf(int pl) {
        return pl == 0 || stats1 == null ? stats : stats1;
    }

    public boolean own(int n, int pl) {
        return owner[n] == pl + 1;
    }

    public static boolean isHq(Building b) {
        return b.type == B_HQ;
    }

    // ---------------- Befehle (für Bedienung und 2-Spieler) ----------------

    public static final int C_BUILD = 1, C_FLAG = 2, C_ROAD = 3, C_REMOVE = 4, C_STOP = 5, C_GEO = 6, C_PRIO = 7, C_TOOLPRIO = 8, C_SCOUT = 9, C_ATTACK = 10, C_MILSET = 11, C_MILPREF = 12, C_EXPO = 13, C_EXPOGO = 14, C_EXPOSTOP = 15, C_EXPOCANCEL = 16, C_EXPODIR = 17, C_EXPOHOME = 18, C_TRADE = 19, C_MILZONE = 20, C_STOREMODE = 21, C_CLEARSTORE = 22, C_CLEARMINES = 23, C_CRITTER = 24;

    /** Befehl ausführen: {Art, Spieler, a, b} */
    public boolean apply(int[] c) {
        int pl = c[1];
        if (pl < 0 || pl >= players) return false;
        switch (c[0]) {
            case C_BUILD:
                return placeBuilding(c[2], c[3], pl) >= 0;
            case C_FLAG:
                return placeFlag(c[3], pl) != null;
            case C_ROAD: {
                Flag f = flags.get(c[2]);
                if (f == null || f.player != pl) return false;
                return buildRoad(planRoad(c[2], c[3]));
            }
            case C_REMOVE:
                return removeAt(c[3], pl);
            case C_STOP: {
                Building b = buildings.get(c[2]);
                if (b == null || b.player != pl) return false;
                setStopped(b, c[3] != 0);
                return true;
            }
            case C_GEO:
                return sendGeologist(c[2], pl);
            case C_SCOUT:
                return sendScout(c[2], pl);
            case C_ATTACK:
                return attack(c[2], pl, c[3]);
            case C_EXPO: {
                Building h = buildings.get(c[2]);
                if (h == null || h.player != pl || h.type != B_HARBOR || !h.done) return false;
                if (startExpedition(pl, c[2])) return true;
                // noch nicht alles da: der Hafen bestellt Material und holt ein Schiff
                h.expoOrder = true;
                return true;
            }
            case C_TRADE: {
                Building b = buildings.get(c[2]);
                if (b == null || b.player != pl || b.type != B_MARKET) return false;
                int g = c[3] & 0xFF, t = (c[3] >> 8) & 0xFF;
                if (g > NWARES || t > NWARES) return false;
                b.tradeGiveP1 = g;
                b.tradeTakeP1 = t;
                return true;
            }
            case C_EXPODIR:
                return expoDirection(pl, c[2], c[3]);
            case C_EXPOHOME: {
                Ship sh = shipById(c[2]);
                if (sh == null || sh.player != pl || sh.state != SH_EXPO_WAIT) return false;
                Building main = portForShip(sh);
                if (main == null) return false;
                sh.expoSiteP1 = 0;
                goTo(sh, main);
                return true;
            }
            case C_EXPOCANCEL: {
                Building h = buildings.get(c[2]);
                if (h == null || h.player != pl) return false;
                h.expoOrder = false;
                return true;
            }
            case C_EXPOGO:
                return sendExpedition(pl, c[2], c[3]);
            case C_EXPOSTOP: {
                Ship sh = shipById(c[2]);
                if (sh == null || sh.player != pl || sh.state != SH_EXPO_WAIT) return false;
                Building h = buildings.get(sh.at);
                if (h != null) for (int t = 0; t < NWARES; t++) h.stock[t] += sh.cargo[t];
                java.util.Arrays.fill(sh.cargo, 0);
                sh.state = SH_IDLE;
                return true;
            }
            case C_STOREMODE:
                if (pl == 0) storeEven0 = c[3] != 0;
                else storeEven1 = c[3] != 0;
                return true;
            case C_CLEARSTORE: {
                Building b = buildings.get(c[2]);
                if (b == null || b.player != pl || !isStorage(b)) return false;
                b.clearing = c[3] != 0;
                b.clearMsg = false;
                return true;
            }
            case C_CRITTER: {
                if (critters == null) return false;
                for (Critter k : critters)
                    if (k.id == c[2] && !k.caught) {
                        k.caught = true;
                        k.life = Math.min(k.life, k.age + 2.5f);
                        Building h = nearestStore(pl, k.node);
                        String txt;
                        switch (k.kind) {
                            case K_NESSIE:
                                txt = "Du hast Nessie gesehen! Sie schenkt dir 5 Fische.";
                                if (h != null) h.stock[WARE_FISH] += 5;
                                ev(E_SPLASH, k.node);
                                break;
                            case K_YETI:
                                txt = "Der Yeti winkt dir zu und rollt 5 Steine ins Tal.";
                                if (h != null) h.stock[WARE_STONE] += 5;
                                break;
                            case K_UFO:
                                txt = "Das Ufo wirft ein Geschenk ab: 5 Münzen!";
                                if (h != null) h.stock[WARE_COIN] += 5;
                                break;
                            default:
                                txt = "Die Mumie ist zu Staub zerfallen! Übrig bleiben 3 Gold.";
                                if (h != null) h.stock[WARE_GOLD] += 3;
                                break;
                        }
                        msg(txt, k.node, pl);
                        return true;
                    }
                return false;
            }
            case C_CLEARMINES: {
                int n = 0;
                for (Building b : new ArrayList<>(buildings.values()))
                    if (b.player == pl && isMine(b.type) && b.done && findOre(b) < 0) {
                        removeAt(b.node, pl);
                        n++;
                    }
                msg(n == 0 ? "Keine leeren Minen gefunden." : n + (n == 1 ? " leere Mine abgerissen." : " leere Minen abgerissen."), hqB(pl).node, pl);
                return true;
            }
            case C_MILZONE: {
                int z = c[2], v = c[3];
                if (z < 0 || z > 2) return false;
                int f = v & 0xF, pr = (v >> 4) & 0xF;
                if (f > 4 || pr > 2) return false;
                milFill(pl)[z] = f;
                milPref(pl)[z] = pr;
                return true;
            }
            case C_MILSET: {
                Building b = buildings.get(c[2]);
                if (b == null || b.player != pl || !isMilitary(b.type)) return false;
                b.solWant = Math.max(1, Math.min(B_CAP[b.type], c[3]));
                return true;
            }
            case C_MILPREF: {
                Building b = buildings.get(c[2]);
                if (b == null || b.player != pl || !isMilitary(b.type)) return false;
                b.solPref = Math.max(0, Math.min(2, c[3]));
                return true;
            }
            case C_PRIO: {
                Building b = buildings.get(c[2]);
                if (b == null || b.player != pl || b.done) return false;
                b.prio = c[3] != 0;
                return true;
            }
            case C_TOOLPRIO: {
                int i = c[2];
                if (i < 0 || i >= NTOOLS) return false;
                toolPrio(pl)[i] = Math.max(0, Math.min(TOOL_MAX, c[3]));
                return true;
            }
        }
        return false;
    }

    /** Prüfsumme des Spielstands (für den Gleichlauf zweier Tablets). */
    public long hash() {
        long h = steps * 31 + nextId;
        h = h * 31 + pool * 7 + pool1 * 13 + soldiers * 17 + soldiers1 * 19;
        h = h * 31 + fallen * 5 + winner;
        for (Settler s : settlers.values()) h = h * 31 + s.id * 7 + s.node * 3 + s.state + (s.next + 1) * 11 + s.hp * 13 + s.rank * 17 + s.foe;
        for (Building b : buildings.values()) h = h * 31 + b.id + b.used * 5 + b.stock[0] * 7 + b.stock[1] * 11 + b.stock[2] * 13 + b.player * 19;
        for (Flag f : flags.values()) h = h * 31 + f.id + f.wares.size();
        for (int n = 0; n < N; n += 7) h = h * 31 + obj[n] * 3 + objVal[n];
        if (animals != null) for (Animal a : animals) h = h * 31 + a.id + a.node * 5 + (a.next + 1);
        if (critters != null) for (Critter k : critters) h = h * 31 + k.id * 3 + k.node * 7 + k.kind + (k.caught ? 5 : 0);
        if (boats != null) for (Boat bt : boats) h = h * 31 + bt.id + bt.node * 3 + bt.user;
        if (ships != null) for (Ship sh : ships) h = h * 31 + sh.id + sh.node * 3 + sh.state * 7 + sh.load() * 11;
        h = h * 31 + donkeys0 * 7 + donkeys1 + (storeEven0 ? 3 : 0);
        for (int z = 0; z < 3; z++) h = h * 31 + milFill(0)[z] * 3 + milPref(0)[z];
        return h;
    }

    private float[] noiseGrid(int cell, Random r) {
        int gw = W / cell + 3, gh = H / cell + 3;
        float[] g = new float[gw * gh];
        for (int i = 0; i < g.length; i++) g[i] = r.nextFloat();
        float[] out = new float[N];
        for (int y = 0; y < H; y++)
            for (int x = 0; x < W; x++) {
                float fx = (x + ((y & 1) * 0.5f)) / cell, fy = y / (float) cell;
                int ix = (int) fx, iy = (int) fy;
                float tx = fx - ix, ty = fy - iy;
                tx = tx * tx * (3 - 2 * tx);
                ty = ty * ty * (3 - 2 * ty);
                float a = g[iy * gw + ix], b = g[iy * gw + ix + 1], c = g[(iy + 1) * gw + ix], d = g[(iy + 1) * gw + ix + 1];
                out[y * W + x] = (a * (1 - tx) + b * tx) * (1 - ty) + (c * (1 - tx) + d * tx) * ty;
            }
        return out;
    }

    private float[] fbm(Random r) {
        float[] a = noiseGrid(14, r), b = noiseGrid(7, r), c = noiseGrid(3, r);
        float[] o = new float[N];
        for (int i = 0; i < N; i++) o[i] = a[i] * 0.6f + b[i] * 0.28f + c[i] * 0.12f;
        return o;
    }

    private void generate() {
        int t = mapType;
        float water = 0.3f, mount = 0.64f, forestThr = 0.58f, forestDens = 0.75f, rockThr = 0.66f, rockP = 0.5f, center = 0.48f;
        switch (t) {
            case MT_ALLGAEU: water = 0.25f; mount = 0.76f; forestThr = 0.55f; rockThr = 0.7f; break;
            case MT_ALPS: water = 0.27f; mount = 0.53f; forestThr = 0.56f; rockThr = 0.64f; center = 0.44f; break;
            case MT_NORTHSEA: water = 0.53f; mount = 0.74f; forestThr = 0.6f; center = 0.62f; break;
            case MT_SAHARA: water = 0.22f; mount = 0.7f; forestThr = 0.56f; rockThr = 0.64f; break;
            case MT_DOLOMITES: water = 0.27f; mount = 0.6f; forestThr = 0.66f; forestDens = 0.55f; rockThr = 0.55f; rockP = 0.65f; break;
            case MT_ETNA: water = 0.25f; mount = 0.58f; forestThr = 0.6f; break;
            case MT_CARIB: water = 0.55f; mount = 0.71f; forestThr = 0.58f; center = 0.62f; break;
            case MT_SAGA: water = 0.2f; mount = 0.86f; forestThr = 0.6f; break;
        }
        float[] land = fbm(rng), forest = fbm(rng), rocks = fbm(rng), bumps = noiseGrid(4, rng);
        float[] extra = t == MT_SAHARA || t == MT_ETNA ? fbm(rng) : null;
        int cy = H / 2;
        if ((cy & 1) == 1) cy++;
        int off = Math.max(17, W / 4);
        int[] centers = players > 1 ? new int[]{cy * W + off, cy * W + W - 1 - off} : new int[]{cy * W + (t == MT_SAGA ? off : W / 2)};
        for (int n = 0; n < N; n++) {
            int x = n % W, y = n / W;
            float v = land[n];
            // Rand der Karte wird Wasser
            int edge = Math.min(Math.min(x, W - 1 - x), Math.min(y, H - 1 - y));
            if (edge < 4) v -= (4 - edge) * 0.12f;
            int dc = 999;
            for (int c : centers) dc = Math.min(dc, dist(n, c));
            if (dc < 12) v = v * (dc / 12f) + center * (1 - dc / 12f);
            // zwei Spieler: immer ein Landweg zwischen den Hauptquartieren
            if (players > 1 && Math.abs(y - cy) <= 2 && x >= off && x <= W - 1 - off)
                v = Math.max(water + 0.1f, Math.min(mount - 0.04f, v));
            if (v < water) {
                terrain[n] = T_WATER;
                height[n] = 0;
            } else if (v > mount) {
                terrain[n] = T_MOUNTAIN;
                height[n] = (byte) Math.min(9, 3 + (int) ((v - mount) * 40));
            } else {
                terrain[n] = T_GRASS;
                height[n] = (byte) (1 + (int) (bumps[n] * 2.6f));
            }
        }
        if (t == MT_NORTHSEA) connectIslands(centers);
        float[] sagaN = t == MT_SAGA ? sagaShape(centers, cy) : null;
        // Sand am Ufer
        for (int n = 0; n < N; n++) {
            if (terrain[n] != T_GRASS) continue;
            for (int d = 0; d < 6; d++) {
                int m = nb(n, d);
                if (m >= 0 && terrain[m] == T_WATER) {
                    terrain[n] = T_SAND;
                    height[n] = 1;
                    break;
                }
            }
        }
        if (t == MT_SAHARA) {
            // Wüste: alles Gras wird Sand, außer in Oasen und rund um den Start
            for (int n = 0; n < N; n++) {
                if (terrain[n] != T_GRASS) continue;
                int dc = 999;
                for (int c : centers) dc = Math.min(dc, dist(n, c));
                boolean nearWater = false;
                for (int d = 0; d < 6 && !nearWater; d++) {
                    int m = nb(n, d);
                    if (m >= 0 && (terrain[m] == T_WATER || terrain[m] == T_SAND && extra[m] > 0.6f)) nearWater = true;
                }
                if (dc > 9 && extra[n] < 0.62f && !nearWater) {
                    terrain[n] = T_SAND;
                    height[n] = (byte) (1 + (int) (bumps[n] * 2f));
                }
            }
        }
        if (t == MT_ETNA) {
            for (int n = 0; n < N; n++) {
                int dc = 999;
                for (int c : centers) dc = Math.min(dc, dist(n, c));
                if (dc < 13) continue;
                if (terrain[n] == T_MOUNTAIN && extra[n] > 0.6f && height[n] >= 4) terrain[n] = T_LAVA;
                else if (terrain[n] == T_GRASS && extra[n] > 0.7f && rocks[n] > 0.45f) {
                    terrain[n] = T_LAVA;
                    height[n] = 1;
                }
            }
        }
        // Startgebiet ebnen
        for (int c0 : centers)
            for (int m : around(c0, 4)) {
                terrain[m] = T_GRASS;
                height[m] = 2;
            }
        for (int n = 0; n < N; n++) {
            int dc = 999;
            for (int c : centers) dc = Math.min(dc, dist(n, c));
            if (terrain[n] == T_GRASS && dc > 3) {
                float dens = dc < 10 ? 0.35f : forestDens, thr = forestThr;
                if (sagaN != null) {
                    int x = n % W, y = n / W;
                    if (x >= W * 36 / 100 && x < W * 58 / 100) {
                        // der finstere Wald: dicht, nur Lichtungen und der Weg bleiben frei
                        boolean free = Math.abs(y - cy) <= 1 || sagaN[n] > 0.72f;
                        thr = free ? 2f : 0.25f;
                        dens = free ? 0 : 0.93f;
                    } else if (x < W * 36 / 100) thr = 0.7f;
                }
                if (forest[n] > thr && rng.nextFloat() < dens) {
                    obj[n] = O_TREE;
                    objVal[n] = (byte) (rng.nextFloat() < 0.85f ? 3 : rng.nextInt(3));
                } else if (rocks[n] > rockThr && rng.nextFloat() < rockP) {
                    obj[n] = O_STONE;
                    objVal[n] = (byte) (3 + rng.nextInt(4));
                }
            } else if (t == MT_SAHARA && terrain[n] == T_SAND && dc > 6 && rocks[n] > 0.72f && rng.nextFloat() < 0.3f) {
                obj[n] = O_STONE;
                objVal[n] = (byte) (2 + rng.nextInt(3));
            }
        }
        if (t == MT_SAHARA) placePyramids(centers);
        res = new byte[N];
        resAmt = new byte[N];
        fish = new byte[N];
        sign = new byte[N];
        signT = new float[N];
        animals = new ArrayList<>();
        critters = new ArrayList<>();
        critterRng = seed * 2862933555777941757L + 3037000493L;
        boats = new ArrayList<>();
        ships = new ArrayList<>();
        profs0 = new int[NJ];
        profs1 = new int[NJ];
        startHelpers();
        toolPrio0 = defaultPrio();
        toolPrio1 = defaultPrio();
        toolAcc0 = new int[NTOOLS];
        toolAcc1 = new int[NTOOLS];
        for (int pl = 0; pl < centers.length; pl++) startTerrain(centers[pl]);
        genResources(rng);
        genFish();
        for (int pl = 0; pl < centers.length; pl++) startArea(centers[pl], pl);
        int na = animalCap(40);
        for (int i = 0; i < na; i++) spawnAnimal(centers);
        toolsGiven = true;
        recomputeTerritory();
    }

    /** Sagenland formen: Gebirgszug mit Pässen, Aschefeld, Vulkan, Fluss, Teiche. Liefert ein Rauschen für Lichtungen. */
    private float[] sagaShape(int[] centers, int cy) {
        Random sr = new Random(seed * 31 + 7);
        float[] nz = fbm(sr), nz2 = noiseGrid(5, sr);
        int ridge0 = W * 58 / 100, ridge1 = W * 64 / 100;
        int vy = Math.max(6, H * 28 / 100), vx = W * 85 / 100, vnode = vy * W + vx, R = Math.max(5, W / 11);
        int riverY = cy + Math.max(10, H / 5);
        for (int n = 0; n < N; n++) {
            int x = n % W, y = n / W;
            int dc = 999;
            for (int c : centers) dc = Math.min(dc, dist(n, c));
            if (dc < 7) continue;
            int edge = Math.min(Math.min(x, W - 1 - x), Math.min(y, H - 1 - y));
            if (edge < 3) continue;
            // Gebirgszug mit drei Pässen
            int wave = (int) Math.round(Math.sin(y * 0.11) * 3 + Math.sin(y * 0.29 + 1) * 1.5);
            int rr = ridge1 + wave + (int) ((nz2[n] - 0.5f) * 5);
            if (x >= ridge0 + wave && x <= rr && terrain[n] != T_WATER) {
                boolean pass = Math.abs(y - cy) <= 2 || Math.abs(y - (cy - H / 4)) <= 1 || Math.abs(y - (cy + H / 4)) <= 1;
                if (!pass) {
                    terrain[n] = T_MOUNTAIN;
                    height[n] = (byte) Math.min(9, 4 + (int) (nz[n] * 5));
                }
                continue;
            }
            // Osten: Aschefeld
            if (x > rr && terrain[n] == T_GRASS && nz[n] < 0.64f) {
                terrain[n] = T_SAND;
                height[n] = (byte) (1 + (int) (nz2[n] * 2f));
            }
            // Vulkan
            int dv = dist(n, vnode);
            float rv = R + (nz2[n] - 0.5f) * 9 + (nz[n] - 0.5f) * 4;
            if (dv <= rv && dc > 9) {
                terrain[n] = dv <= Math.max(1, R / 4) ? T_LAVA : T_MOUNTAIN;
                height[n] = (byte) Math.max(3, Math.min(9, 9 - dv * 5 / R));
            }
            // Westen: kleine Teiche
            if (x < ridge0 * 6 / 10 && nz[n] > 0.7f && nz2[n] > 0.6f && dc > 9 && terrain[n] == T_GRASS) {
                terrain[n] = T_WATER;
                height[n] = 0;
            }
        }
        // Lavaströme vom Krater nach unten
        for (int k = 0; k < 3; k++) {
            int n = vnode;
            int[] dirs = {2, 3, 1};
            for (int step = 0; step < R + 3; step++) {
                int m = nb(n, step % 3 == 0 ? dirs[k] : (k == 0 ? 3 : k == 1 ? 2 : 4));
                if (m < 0) break;
                n = m;
                if (terrain[n] == T_MOUNTAIN || terrain[n] == T_SAND) {
                    terrain[n] = T_LAVA;
                    if (height[n] < 2) height[n] = 2;
                }
            }
        }
        // Fluss von den Bergen nach Westen, mit Furten
        if (riverY < H - 5)
            for (int x = W * 12 / 100; x < ridge0; x++) {
                if (x % 13 < 2) continue;
                int y = riverY + (int) Math.round(Math.sin(x * 0.23) * 2.5);
                for (int dy = 0; dy <= (x % 3 == 0 ? 1 : 0); dy++) {
                    int yy = y + dy;
                    if (yy < 3 || yy >= H - 3) continue;
                    int n = yy * W + x;
                    int dc = 999;
                    for (int c : centers) dc = Math.min(dc, dist(n, c));
                    if (dc < 7) continue;
                    terrain[n] = T_WATER;
                    height[n] = 0;
                }
            }
        return nz2;
    }

    /** Sahara: ein paar Pyramiden als Deko (dort taucht gern die Mumie auf) */
    private void placePyramids(int[] centers) {
        Random pr = new Random(seed * 17 + 3);
        int want = 1 + N / 9000;
        ArrayList<Integer> got = new ArrayList<>();
        for (int tries = 0; tries < 3000 && got.size() < want; tries++) {
            int n = pr.nextInt(N);
            int dc = 999;
            for (int c : centers) dc = Math.min(dc, dist(n, c));
            if (dc < 15) continue;
            boolean ok = true;
            for (int m : around(n, 2)) if (terrain[m] != T_SAND || obj[m] != O_NONE) ok = false;
            for (int g : got) if (dist(g, n) < 20) ok = false;
            if (!ok) continue;
            got.add(n);
            for (int m : around(n, 1)) {
                obj[m] = O_BLOCK;
                objId[m] = -1;
            }
        }
        pyramids = new int[got.size()];
        for (int i = 0; i < pyramids.length; i++) pyramids[i] = got.get(i);
    }

    /** Tierzahl passend zur Kartengröße und -art */
    int animalCap(int base) {
        float f = N / 5184f;
        if (mapType == MT_SAHARA) f *= 0.5f;
        if (mapType == MT_NORTHSEA) f *= 0.7f;
        return Math.max(8, Math.min(400, (int) (base * f)));
    }

    /** Nordsee: Inseln mit Sandbänken an das Land der Hauptquartiere anbinden */
    private void connectIslands(int[] centers) {
        int[] comp = new int[N];
        java.util.Arrays.fill(comp, -1);
        ArrayList<Integer> size = new ArrayList<>();
        ArrayDeque<Integer> q = new ArrayDeque<>();
        for (int n = 0; n < N; n++) {
            if (terrain[n] == T_WATER || comp[n] >= 0) continue;
            int id = size.size(), cnt = 0;
            comp[n] = id;
            q.add(n);
            while (!q.isEmpty()) {
                int c = q.poll();
                cnt++;
                for (int d = 0; d < 6; d++) {
                    int m = nb(c, d);
                    if (m >= 0 && comp[m] < 0 && terrain[m] != T_WATER) {
                        comp[m] = id;
                        q.add(m);
                    }
                }
            }
            size.add(cnt);
        }
        boolean[] joined = new boolean[size.size()];
        for (int c : centers) if (comp[c] >= 0) joined[comp[c]] = true;
        int[] prev = new int[N];
        for (int iter = 0; iter < 400; iter++) {
            java.util.Arrays.fill(prev, -2);
            q.clear();
            for (int n = 0; n < N; n++)
                if (comp[n] >= 0 && joined[comp[n]]) {
                    prev[n] = -1;
                    q.add(n);
                }
            int hit = -1, from = -1;
            while (!q.isEmpty() && hit < 0) {
                int c = q.poll();
                for (int d = 0; d < 6; d++) {
                    int m = nb(c, d);
                    if (m < 0 || prev[m] != -2) continue;
                    if (terrain[m] != T_WATER) {
                        if (comp[m] >= 0 && !joined[comp[m]] && size.get(comp[m]) >= 15 && terrain[c] == T_WATER) {
                            hit = m;
                            from = c;
                            break;
                        }
                        continue;
                    }
                    int x = m % W, y = m / W;
                    if (x < 3 || y < 3 || x > W - 4 || y > H - 4) continue;
                    prev[m] = c;
                    q.add(m);
                }
            }
            if (hit < 0) break;
            joined[comp[hit]] = true;
            for (int c = from; c >= 0 && terrain[c] == T_WATER; c = prev[c]) {
                terrain[c] = T_SAND;
                height[c] = 1;
                int side = nb(c, 1);
                if (side >= 0 && terrain[side] == T_WATER && (iter & 1) == 0) {
                    terrain[side] = T_SAND;
                    height[side] = 1;
                }
            }
            // die neue Insel gehört jetzt dazu
            for (int n = 0; n < N; n++) if (terrain[n] != T_WATER && comp[n] < 0) comp[n] = comp[hit];
        }
    }

    /** Werkzeug-Vorrat: so viele von jedem Werkzeug sollen im Lager liegen */
    public static final int TOOL_MAX = 20;

    static int[] defaultPrio() {
        int[] p = new int[NTOOLS];
        java.util.Arrays.fill(p, 2);
        return p;
    }

    /** Knoten k Schritte in Richtung d, oder -1 */
    static int walkDir(int n, int d, int k) {
        for (int i = 0; i < k && n >= 0; i++) n = nb(n, d);
        return n;
    }

    /** Kleiner Berg und Teich in der Nähe des Hauptquartiers. */
    private void startTerrain(int center) {
        int d1 = rng.nextInt(6);
        int mc = walkDir(center, d1, 7);
        if (mc >= 0) {
            for (int m : around(mc, 2)) {
                if (dist(m, center) < 5) continue;
                terrain[m] = T_MOUNTAIN;
                height[m] = (byte) (3 + rng.nextInt(3) + (m == mc ? 1 : 0));
                obj[m] = O_NONE;
            }
        }
        int pc = walkDir(center, (d1 + 2 + rng.nextInt(3)) % 6, 8);
        if (pc >= 0) {
            for (int m : around(pc, 2)) {
                if (dist(m, center) < 6 || terrain[m] == T_MOUNTAIN) continue;
                if (dist(m, pc) <= 1) {
                    terrain[m] = T_WATER;
                    height[m] = 0;
                } else if (terrain[m] != T_WATER) {
                    terrain[m] = T_SAND;
                    height[m] = 1;
                }
                obj[m] = O_NONE;
            }
        }
    }

    /** Bodenschätze in den Bergen verteilen. */
    void genResources(Random r) {
        if (res == null) res = new byte[N];
        if (resAmt == null) resAmt = new byte[N];
        float[] a = noiseGrid(5, r), b = noiseGrid(5, r), c = noiseGrid(4, r), d = noiseGrid(6, r);
        for (int n = 0; n < N; n++) {
            if (terrain[n] != T_MOUNTAIN) continue;
            float coal = a[n] * 1.0f, iron = b[n] * 0.92f, gold = c[n] * (mapType == MT_ETNA ? 0.85f : 0.62f), gran = d[n] * 0.8f;
            if (mapType == MT_ETNA) coal *= 1.12f;
            if (mapType == MT_SAGA && n % W > W * 62 / 100) {
                gold *= 1.35f;
                iron *= 1.15f;
            }
            float max = Math.max(Math.max(coal, iron), Math.max(gold, gran));
            int t = max == coal ? 1 : max == iron ? 2 : max == gold ? 3 : 4;
            if (max < 0.35f) t = r.nextFloat() < 0.5f ? 4 : 0;
            res[n] = (byte) t;
            resAmt[n] = (byte) (t == 0 ? 0 : 6 + r.nextInt(7));
        }
    }

    void genFish() {
        if (fish == null) fish = new byte[N];
        for (int n = 0; n < N; n++) {
            if (terrain[n] != T_WATER) continue;
            boolean shore = false;
            for (int d = 0; d < 6; d++) {
                int m = nb(n, d);
                if (m >= 0 && terrain[m] != T_WATER) shore = true;
            }
            fish[n] = (byte) (shore ? 8 + (n * 7 % 5) : 3);
        }
    }

    private boolean animalOk(int m) {
        if (m < 0) return false;
        int x = m % W, y = m / W;
        if (x < 2 || y < 2 || x > W - 3 || y > H - 3) return false;
        return (terrain[m] == T_GRASS || terrain[m] == T_SAND) && (obj[m] == O_NONE || obj[m] == O_TREE || obj[m] == O_FIELD);
    }

    void spawnAnimal(int[] avoid) {
        for (int tries = 0; tries < 80; tries++) {
            int n = rng.nextInt(N);
            if (!animalOk(n) || obj[n] != O_NONE) continue;
            boolean far = true;
            if (avoid != null) for (int c : avoid) if (dist(n, c) < 7) far = false;
            for (Building b : buildings.values()) if (dist(n, b.node) < 4) far = false;
            if (!far) continue;
            int trees = 0;
            for (int d = 0; d < 6; d++) {
                int m = nb(n, d);
                if (m >= 0 && obj[m] == O_TREE) trees++;
            }
            if (trees < 1 && tries < 60) continue;
            Animal a = new Animal();
            a.id = newId();
            a.node = n;
            a.kind = rng.nextInt(3) == 0 ? 1 : 0;
            a.timer = rng.nextFloat() * 4;
            animals.add(a);
            return;
        }
    }

    private void startArea(int center, int pl) {
        int cx = center % W, cy = center / W;
        // Start-Berg: sicher Kohle, Eisen, Granit und ein bisschen Gold
        ArrayList<Integer> mnt = new ArrayList<>();
        for (int m : around(center, 10)) if (terrain[m] == T_MOUNTAIN && dist(m, center) >= 5) mnt.add(m);
        for (int i = 0; i < mnt.size(); i++) {
            int m = mnt.get(i);
            int t = i % 5 == 0 ? 2 : i % 5 == 1 ? 1 : i % 5 == 2 ? 4 : i % 5 == 3 ? 1 : (i == 4 ? 3 : 2);
            res[m] = (byte) t;
            resAmt[m] = (byte) (10 + rng.nextInt(6));
        }
        // Rund ums Hauptquartier sicher Bäume und Steine
        int trees = 0, stones = 0;
        for (int m : around(center, 8)) {
            if (obj[m] == O_TREE) trees++;
            if (obj[m] == O_STONE) stones++;
        }
        int tries = 0;
        while ((trees < 14 || stones < 8) && tries++ < 6000) {
            int m = (cy + rng.nextInt(15) - 7) * W + cx + rng.nextInt(15) - 7;
            int d = dist(m, center);
            if (d < 4 || d > 8 || terrain[m] != T_GRASS || obj[m] != O_NONE) continue;
            if (stones < 8 && (d >= 5 && rng.nextBoolean())) {
                obj[m] = O_STONE;
                objVal[m] = (byte) (5 + rng.nextInt(3));
                stones++;
            } else if (trees < 14) {
                obj[m] = O_TREE;
                objVal[m] = 3;
                trees++;
            }
        }
        // Hauptquartier
        Building b = new Building();
        b.id = newId();
        b.type = B_HQ;
        b.node = center;
        b.done = true;
        b.occupied = true;
        b.player = pl;
        buildings.put(b.id, b);
        if (pl == 0) hq = b.id;
        else hq1 = b.id;
        obj[center] = O_BUILDING;
        objId[center] = b.id;
        for (int d : new int[]{3, 4, 5}) {
            int m = nb(center, d);
            obj[m] = O_BLOCK;
            objId[m] = b.id;
        }
        Flag f = makeFlag(nb(center, 1), pl);
        b.flag = f.id;
        b.stock[WARE_LOG] = 8;
        b.stock[WARE_BOARD] = 30;
        b.stock[WARE_STONE] = 20;
        giveStartGoods(b);
    }

    /** Start-Werkzeug und etwas Nahrung ins Hauptquartier. */
    static void giveStartGoods(Building b) {
        b.grow();
        int[] tools = {3, 2, 3, 6, 2, 2, 2, 1, 1, 1};
        for (int i = 0; i < NTOOLS; i++) b.stock[FIRST_TOOL + i] += tools[i];
        b.stock[WARE_FISH] += 4;
        b.stock[WARE_BREAD] += 4;
    }

    // ---------------- Spieler-Vorräte ----------------

    /** wurden Start-Geologe und Start-Späher schon vergeben? (alte Spielstände bekommen sie einmal nachgeliefert) */
    boolean helpersGiven;

    /** Zu Beginn: je Spieler mindestens 1 Geologe und 1 Späher (zusätzlich, ohne Werkzeug) */
    private void startHelpers() {
        helpersGiven = true;
        for (int pl = 0; pl < 2; pl++)
            for (int job : new int[]{J_GEOLOGIST, J_SCOUT}) {
                int have = profs(pl)[job];
                if (settlers != null)
                    for (Settler x : settlers.values()) if (x.player == pl && x.job == job) have++;
                if (have == 0) profs(pl)[job]++;
            }
    }

    public int[] profs(int pl) {
        return pl == 0 ? profs0 : profs1;
    }

    public int[] toolPrio(int pl) {
        return pl == 0 ? toolPrio0 : toolPrio1;
    }

    int[] toolAcc(int pl) {
        return pl == 0 ? toolAcc0 : toolAcc1;
    }

    public static boolean isStorage(Building b) {
        return b.type == B_HQ || ((b.type == B_STORE || b.type == B_HARBOR) && b.done);
    }

    /** Ware in allen Lagern eines Spielers zusammen */
    public int stockTotal(int pl, int t) {
        int c = 0;
        for (Building b : buildings.values()) if (b.player == pl && isStorage(b) && t < b.stock.length) c += b.stock[t];
        return c;
    }

    /** Darf hier eine Mine hin? */
    public boolean mineOk(int n, int pl) {
        if (n < 0 || !own(n, pl) || terrain[n] != T_MOUNTAIN || obj[n] != O_NONE || roadDirs[n] != 0) return false;
        int f = nb(n, 1);
        if (f < 0 || !own(f, pl) || !passableTerrain(f)) return false;
        if (obj[f] == O_FLAG) {
            Flag fl = flagAt(f);
            if (fl.road[4] != -1 || fl.player != pl) return false;
        } else if (!canFlag(f, pl)) return false;
        if (Math.abs(height[n] - height[f]) > 2) return false;
        for (int d = 0; d < 6; d++) {
            int m = nb(n, d);
            if (m < 0) return false;
            if (d != 1 && obj[m] == O_FLAG) return false;
            if (obj[m] == O_BUILDING) return false;
        }
        return true;
    }

    // ---------------- Abfragen für die Bedienung ----------------

    public Building hqB() {
        return buildings.get(hq);
    }

    public boolean canFlag(int n) {
        return canFlag(n, 0);
    }

    public int buildSize(int n) {
        return buildSize(n, 0);
    }

    public Building buildingAt(int n) {
        if (n < 0) return null;
        if (obj[n] == O_BUILDING || obj[n] == O_BLOCK) return buildings.get(objId[n]);
        return null;
    }

    public Flag flagAt(int n) {
        if (n < 0 || obj[n] != O_FLAG) return null;
        return flags.get(objId[n]);
    }

    public Road roadAt(int n) {
        if (n < 0 || roadDirs[n] == 0 || obj[n] == O_FLAG) return null;
        for (Road r : roads.values())
            for (int i = 1; i < r.path.length - 1; i++) if (r.path[i] == n) return r;
        return null;
    }

    boolean passableTerrain(int n) {
        return terrain[n] != T_WATER && terrain[n] != T_LAVA;
    }

    private boolean neighbourFlag(int n) {
        for (int d = 0; d < 6; d++) {
            int m = nb(n, d);
            if (m >= 0 && obj[m] == O_FLAG) return true;
        }
        return false;
    }

    /** Darf hier eine Fahne hin? (auch mitten auf einem Weg) */
    public boolean canFlag(int n, int pl) {
        if (n < 0 || !own(n, pl) || !passableTerrain(n)) return false;
        if (obj[n] != O_NONE) return false;
        if (neighbourFlag(n)) return false;
        int x = n % W, y = n / W;
        return x > 0 && y > 0 && x < W - 1 && y < H - 1;
    }

    /** Größte Gebäudegröße, die hier gebaut werden kann (0 = nichts). */
    /** Baugrund: Gras, in der Wüste auch Sand */
    boolean buildGround(int n) {
        return terrain[n] == T_GRASS || (mapType == MT_SAHARA || mapType == MT_SAGA) && terrain[n] == T_SAND;
    }

    public int buildSize(int n, int pl) {
        if (n < 0 || !own(n, pl) || !buildGround(n) || obj[n] != O_NONE || roadDirs[n] != 0) return 0;
        int f = nb(n, 1);
        if (f < 0 || !own(f, pl)) return 0;
        if (obj[f] == O_FLAG) {
            Flag fl = flagAt(f);
            if (fl.road[4] != -1) return 0;
        } else if (!canFlag(f, pl)) return 0;
        if (Math.abs(height[n] - height[f]) > 1) return 0;
        for (int d = 0; d < 6; d++) {
            int m = nb(n, d);
            if (m < 0) return 0;
            if (d != 1 && obj[m] == O_FLAG) return 0;
            if (obj[m] == O_BUILDING) return 0;
        }
        int size = 1;
        boolean medium = true;
        for (int d : new int[]{3, 4, 5}) {
            int m = nb(n, d);
            if (m < 0 || !buildGround(m) || obj[m] != O_NONE || roadDirs[m] != 0 || !own(m, pl)
                    || Math.abs(height[m] - height[n]) > 1) {
                medium = false;
                break;
            }
            for (int e = 0; e < 6; e++) {
                int k = nb(m, e);
                if (k >= 0 && (obj[k] == O_BUILDING || obj[k] == O_BLOCK)) medium = false;
            }
        }
        if (medium) size = 2;
        return size;
    }

    // ---------------- Bauen ----------------

    Flag makeFlag(int n, int pl) {
        Flag f = new Flag();
        f.id = newId();
        f.node = n;
        f.player = pl;
        flags.put(f.id, f);
        obj[n] = O_FLAG;
        objId[n] = f.id;
        return f;
    }

    /** Fahne setzen, teilt einen Weg falls nötig. */
    public Flag placeFlag(int n) {
        return placeFlag(n, 0);
    }

    public Flag placeFlag(int n, int pl) {
        if (!canFlag(n, pl)) return null;
        Road r = roadAt(n);
        if (r != null && r.player != pl) return null;
        Flag f = makeFlag(n, pl);
        if (r != null) splitRoad(r, f);
        return f;
    }

    public int placeBuilding(int type, int n) {
        return placeBuilding(type, n, 0);
    }

    public int placeBuilding(int type, int n, int pl) {
        if (type <= B_HQ || type >= NB) return -1;
        if (needsCoast(type) && !coastOk(n)) return -1;
        if (B_SIZE[type] == 4) {
            if (!mineOk(n, pl)) return -1;
        } else if (buildSize(n, pl) < B_SIZE[type]) return -1;
        int fn = nb(n, 1);
        Flag f = flagAt(fn);
        if (f != null && f.player != pl) return -1;
        if (f == null) f = placeFlag(fn, pl);
        if (f == null) return -1;
        Building b = new Building();
        b.id = newId();
        b.type = type;
        b.player = pl;
        b.node = n;
        b.flag = f.id;
        buildings.put(b.id, b);
        obj[n] = O_BUILDING;
        objId[n] = b.id;
        if (B_SIZE[type] == 2 || B_SIZE[type] == 3) {
            for (int d : new int[]{3, 4, 5}) {
                int m = nb(n, d);
                obj[m] = O_BLOCK;
                objId[m] = b.id;
            }
        }
        b.status = "Wartet auf Bauarbeiter";
        return b.id;
    }

    /** Plant einen Weg von einer Fahne zu einem Ziel-Knoten. Liefert die Knotenliste oder null. */
    public int[] planRoad(int fromFlag, int target) {
        Flag f = flags.get(fromFlag);
        if (f == null || target < 0) return null;
        int pl = f.player;
        Building tb = buildingAt(target);
        if (tb != null) {
            if (tb.player != pl) return null;
            target = flags.get(tb.flag).node;
        }
        if (target == f.node) return null;
        Flag tf0 = flagAt(target);
        if (tf0 != null && tf0.player != pl) return null;
        boolean ok = tf0 != null || canFlag(target, pl);
        if (!ok) return null;
        int[] prev = bfsBegin();
        int[] mk = bfMark;
        int gen = bfGen;
        ArrayDeque<Integer> q = new ArrayDeque<>();
        q.add(f.node);
        prev[f.node] = -1;
        mk[f.node] = gen;
        boolean found = false;
        while (!q.isEmpty() && !found) {
            int c = q.poll();
            for (int d = 0; d < 6; d++) {
                int m = nb(c, d);
                if (m < 0 || mk[m] == gen) continue;
                if (c == f.node && f.road[d] != -1) continue;
                if (m == target) {
                    if (obj[m] == O_FLAG) {
                        Flag tf = flagAt(m);
                        if (tf.road[(d + 3) % 6] != -1) continue;
                    }
                    prev[m] = c;
                    mk[m] = gen;
                    found = true;
                    break;
                }
                if (!own(m, pl) || !passableTerrain(m) || obj[m] != O_NONE || roadDirs[m] != 0) continue;
                if (dist(m, f.node) > 30) continue;
                prev[m] = c;
                mk[m] = gen;
                q.add(m);
            }
        }
        if (!found) return null;
        ArrayList<Integer> p = new ArrayList<>();
        for (int c = target; c != -1; c = prev[c]) p.add(0, c);
        int[] out = new int[p.size()];
        for (int i = 0; i < out.length; i++) out[i] = p.get(i);
        return out;
    }

    /** Baut einen geplanten Weg, setzt dabei automatisch Fahnen alle 2 Felder. */
    public boolean buildRoad(int[] path) {
        if (path == null || path.length < 2) return false;
        if (obj[path[0]] != O_FLAG) return false;
        int pl = flagAt(path[0]).player;
        int end = path[path.length - 1];
        // Weg darf noch immer frei sein
        for (int i = 1; i < path.length - 1; i++)
            if (obj[path[i]] != O_NONE || roadDirs[path[i]] != 0 || !own(path[i], pl)) return false;
        if (obj[end] != O_FLAG && placeFlag(end, pl) == null) return false;
        ArrayList<Integer> cut = new ArrayList<>();
        cut.add(0);
        int last = 0;
        for (int i = 2; i <= path.length - 3; i++) {
            if (i - last >= 2 && canFlag(path[i], pl)) {
                makeFlag(path[i], pl);
                cut.add(i);
                last = i;
            }
        }
        cut.add(path.length - 1);
        for (int k = 0; k + 1 < cut.size(); k++) {
            int[] sub = java.util.Arrays.copyOfRange(path, cut.get(k), cut.get(k + 1) + 1);
            createRoad(sub);
        }
        return true;
    }

    Road createRoad(int[] path) {
        Road r = new Road();
        r.id = newId();
        r.path = path;
        Flag fa = flagAt(path[0]), fb = flagAt(path[path.length - 1]);
        r.a = fa.id;
        r.b = fb.id;
        r.player = fa.player;
        fa.road[dirTo(path[0], path[1])] = r.id;
        fb.road[dirTo(path[path.length - 1], path[path.length - 2])] = r.id;
        for (int i = 0; i + 1 < path.length; i++) {
            int d = dirTo(path[i], path[i + 1]);
            roadDirs[path[i]] |= (byte) (1 << d);
            roadDirs[path[i + 1]] |= (byte) (1 << ((d + 3) % 6));
        }
        roads.put(r.id, r);
        roadVer++;
        return r;
    }

    private void detachRoad(Road r) {
        Flag fa = flags.get(r.a), fb = flags.get(r.b);
        if (fa != null) for (int d = 0; d < 6; d++) if (fa.road[d] == r.id) fa.road[d] = -1;
        if (fb != null) for (int d = 0; d < 6; d++) if (fb.road[d] == r.id) fb.road[d] = -1;
        roads.remove(r.id);
        roadVer++;
        lostCarried.clear();
        for (int cid : new int[]{r.carrier, r.helper}) {
            Settler c = settlers.get(cid);
            if (c == null || c.job != J_CARRIER) continue;
            if (c.carry != null) {
                Ware carried = c.carry;
                carried.res = -1;
                carried.next = -1;
                carried.flag = -1;
                lostCarried.add(carried);
            }
            settlers.remove(c.id);
            addPool(r.player, 1);
            for (Flag f : new Flag[]{fa, fb}) {
                if (f == null) continue;
                for (Ware w : f.wares) if (w.res == c.id) w.res = -1;
            }
        }
        for (Flag f : new Flag[]{fa, fb}) {
            if (f == null) continue;
            for (Ware w : f.wares) if (w.next == r.id) w.next = -1;
        }
    }

    private transient ArrayList<Ware> lostCarried = new ArrayList<>();

    private void splitRoad(Road r, Flag f) {
        int k = -1;
        for (int i = 1; i < r.path.length - 1; i++) if (r.path[i] == f.node) k = i;
        if (k < 0) return;
        if (lostCarried == null) lostCarried = new ArrayList<>();
        detachRoad(r);
        Road r1 = createRoad(java.util.Arrays.copyOfRange(r.path, 0, k + 1));
        Road r2 = createRoad(java.util.Arrays.copyOfRange(r.path, k, r.path.length));
        for (Road nr : new Road[]{r1, r2}) {
            nr.level = r.level;
            nr.traffic = r.traffic / 2;
        }
        for (Ware w : new ArrayList<>(lostCarried)) {
            w.flag = f.id;
            f.wares.add(w);
            route(w, f);
        }
        lostCarried.clear();
    }

    public void removeRoad(Road r) {
        if (lostCarried == null) lostCarried = new ArrayList<>();
        detachRoad(r);
        for (Ware w : lostCarried) loseWare(w);
        lostCarried.clear();
        for (int i = 0; i + 1 < r.path.length; i++) {
            int d = dirTo(r.path[i], r.path[i + 1]);
            roadDirs[r.path[i]] &= (byte) ~(1 << d);
            roadDirs[r.path[i + 1]] &= (byte) ~(1 << ((d + 3) % 6));
        }
    }

    private void loseWare(Ware w) {
        Building d = buildings.get(w.dest);
        if (d != null && !isHq(d) && d.incoming[w.type] > 0) d.incoming[w.type]--;
    }

    public void removeFlag(Flag f) {
        Building fh = hqB(f.player);
        if (fh != null && f.id == fh.flag) return;
        for (int d = 0; d < 6; d++) {
            Road r = roads.get(f.road[d]);
            if (r != null) removeRoad(r);
        }
        Building b = buildingAt(nb(f.node, 4));
        if (b != null && b.flag == f.id) removeBuilding(b);
        Building home = hqB(f.player);
        for (Ware w : f.wares) {
            loseWare(w);
            if (home != null) home.stock[w.type]++;
        }
        f.wares.clear();
        flags.remove(f.id);
        obj[f.node] = O_NONE;
        roadVer++;
    }

    public void removeBuilding(Building b) {
        removeBuilding(b, true);
    }

    public void removeBuilding(Building b, boolean giveBack) {
        if (isMine(b.type) && b.done && findOre(b) < 0) markEmpty(b);
        if (isHq(b)) return;
        buildings.remove(b.id);
        if (giveBack) returnWares(b);
        if (b.sol != null) for (int id : new ArrayList<>(b.sol)) {
            Settler x = settlers.get(id);
            if (x != null && x.home == b.id && (x.state == S_INSIDE || x.state == S_TO_SITE)) walkHome(x, false);
        }
        obj[b.node] = O_NONE;
        for (int d = 0; d < 6; d++) {
            int m = nb(b.node, d);
            if (m >= 0 && obj[m] == O_BLOCK && objId[m] == b.id) obj[m] = O_NONE;
        }
        for (int id : new int[]{b.builder, b.worker}) {
            Settler s = settlers.get(id);
            if (s != null) dismiss(s);
        }
        if (B_RADIUS[b.type] > 0) recomputeTerritory();
    }

    private void dismiss(Settler s) {
        if (s.target >= 0 && s.job != J_CARRIER) reserved[s.target] = false;
        if (s.job == J_HUNTER) releaseAnimal(s.aux);
        s.target = -1;
        walkHome(s, s.job != J_SOLDIER);
    }

    /** Siedler läuft quer übers Land zurück ins Hauptquartier (arbeitslos: weinend). */
    void walkHome(Settler s, boolean sad) {
        releaseBoat(s);
        Building h = hqB(s.player);
        if (s.walking()) s.node = s.next;
        s.next = -1;
        s.prog = 0;
        s.path = null;
        s.visible = true;
        s.home = -1;
        s.carry = null;
        s.carryType = -1;
        s.roam = false;
        s.pause = 0;
        s.timer = 0;
        s.state = S_RETURN;
        s.sad = sad;
        int[] p = h == null ? null : walkPath(s.node, h.node, 70);
        if (p == null || p.length == 0) {
            backHome(s);
            return;
        }
        setPath(s, p);
        if (sad) ev(E_SOB, s.node);
    }

    /** Eingelagerte Waren eines abgerissenen Gebäudes zurück ins Lager bringen. */
    private void returnWares(Building b) {
        b.grow();
        int[] back = new int[NWARES];
        int total = 0;
        if (b.done) {
            for (int t = 0; t < NWARES; t++) back[t] = Math.max(0, b.stock[t]);
        } else {
            int u = b.used;
            for (int t = 0; t < NWARES; t++) {
                int k = Math.min(u, b.got[t]);
                back[t] = Math.max(0, b.got[t] - k);
                u -= k;
            }
        }
        for (int v : back) total += v;
        if (total == 0) return;
        Flag f = flags.get(b.flag);
        int st = f == null ? -1 : storageFor(f);
        if (st < 0 && f != null) st = nearestStorage(f, -1);
        Building direct = st >= 0 ? buildings.get(st) : hqB(b.player);
        Building hq = hqB(b.player);
        for (int t = 0; t < NWARES; t++) {
            for (int k = 0; k < back[t]; k++) {
                if (st >= 0 && f.wares.size() < FLAG_CAP) {
                    Ware w = new Ware();
                    w.type = t;
                    w.dest = toHq(t) ? hq.id : st;
                    w.flag = f.id;
                    f.wares.add(w);
                    route(w, f);
                } else {
                    Building d = toHq(t) || direct == null ? hq : direct;
                    if (d != null) d.stock[t]++;
                }
            }
        }
        msg(B_NAMES[b.type] + " abgerissen: " + total + (total == 1 ? " Ware geht" : " Waren gehen") + " zurück ins Lager", b.node, b.player);
    }

    void releaseAnimal(int id) {
        if (animals == null) return;
        for (Animal a : animals) if (a.id == id) a.reserved = false;
    }

    /** Abreißen, was auf dem Knoten steht. */
    public boolean removeAt(int n) {
        return removeAt(n, 0);
    }

    public boolean removeAt(int n, int pl) {
        Building b = buildingAt(n);
        if (b != null) {
            if (isHq(b) || b.player != pl) return false;
            removeBuilding(b);
            return true;
        }
        Flag f = flagAt(n);
        if (f != null) {
            if (f.player != pl || f.id == hqB(pl).flag) return false;
            removeFlag(f);
            return true;
        }
        Road r = roadAt(n);
        if (r != null && r.player == pl) {
            removeRoad(r);
            return true;
        }
        return false;
    }

    /** bei einer Eroberung: umstrittenes Land bekommt, wessen Gebäude näher ist (gerade Grenzen) */
    private transient boolean nearestRule;

    public void recomputeTerritory() {
        java.util.Arrays.fill(owned, false);
        if (owner == null) owner = new byte[N];
        byte[] prev = owner.clone();
        java.util.Arrays.fill(owner, (byte) 0);
        if (explored == null) explored = new boolean[N];
        if (players > 1 && explored1 == null) explored1 = new boolean[N];
        if (landCount == null) landCount = new int[2];
        int[][] bd = new int[players][N];
        for (int[] row : bd) java.util.Arrays.fill(row, 999);
        for (Building b : buildings.values()) {
            int r = B_RADIUS[b.type];
            if (r <= 0 || !b.occupied || b.player >= players) continue;
            boolean[] ex = exploredOf(b.player);
            int[] row = bd[b.player];
            for (int m : around(b.node, r)) {
                int d = dist(m, b.node);
                if (d < row[m]) row[m] = d;
            }
            for (int m : around(b.node, r + 3)) ex[m] = true;
        }
        for (int n = 0; n < N; n++) {
            int best = -1;
            if (players == 1) {
                if (bd[0][n] < 999) best = 0;
            } else {
                boolean c0 = bd[0][n] < 999, c1 = bd[1][n] < 999;
                if (c0 && c1) {
                    if (bd[0][n] <= 1) best = 0;
                    else if (bd[1][n] <= 1) best = 1;
                    else if (nearestRule && bd[0][n] != bd[1][n]) best = bd[0][n] < bd[1][n] ? 0 : 1;
                    else if (prev[n] == 1) best = 0;
                    else if (prev[n] == 2) best = 1;
                    else best = bd[0][n] <= bd[1][n] ? 0 : 1;
                } else if (c0) best = 0;
                else if (c1) best = 1;
            }
            if (best >= 0) {
                owner[n] = (byte) (best + 1);
                owned[n] = true;
            }
        }
        landCount[0] = landCount[1] = 0;
        for (int n = 0; n < N; n++) if (owner[n] > 0) landCount[owner[n] - 1]++;
        if (mode == 1 && explored1 != null) {
            // miteinander: beide sehen alles, was einer entdeckt hat
            for (int n = 0; n < N; n++) explored[n] |= explored1[n];
        }
        exploredVer++;
    }

    /** Nach einer Eroberung: alles, was jetzt auf fremdem Land steht, brennt ab. */
    void enforceBorders() {
        if (players < 2) return;
        for (Road r : new ArrayList<>(roads.values())) {
            boolean bad = false;
            for (int n : r.path) if (owner[n] != r.player + 1) bad = true;
            if (bad) removeRoad(r);
        }
        for (Building b : new ArrayList<>(buildings.values())) {
            if (isHq(b) || !buildings.containsKey(b.id)) continue;
            if (owner[b.node] != b.player + 1) burn(b);
        }
        for (Flag f : new ArrayList<>(flags.values())) {
            if (!flags.containsKey(f.id)) continue;
            Building h = hqB(f.player);
            if (h != null && f.id == h.flag) continue;
            if (owner[f.node] != f.player + 1) removeFlag(f);
        }
    }

    /** Gebäude brennt ab (Waren sind verloren, die Leute laufen traurig heim). */
    void burn(Building b) {
        if (ruins == null) ruins = new ArrayList<>();
        ruins.add(new float[]{b.node, time, B_SIZE[b.type]});
        msg(B_NAMES[b.type] + " ist abgebrannt – das Land gehört jetzt dem Gegner", b.node, b.player);
        ev(E_FIRE, b.node);
        removeBuilding(b, false);
    }

    /** Nach dem Laden eines älteren Spielstands fehlende Teile ergänzen. */
    public void fixup() {
        if (critters == null) critters = new ArrayList<>();
        if (critterRng == 0) critterRng = seed * 2862933555777941757L + 3037000493L;
        if (mapW <= 0 || mapH <= 0 || mapW * mapH != terrain.length) {
            mapW = mapH = (int) Math.round(Math.sqrt(terrain.length));
        }
        setSize(mapW, mapH);
        if (boats == null) boats = new ArrayList<>();
        if (ships == null) ships = new ArrayList<>();
        if (msgs == null) msgs = new ArrayList<>();
        if (falls == null) falls = new ArrayList<>();
        if (stats == null) stats = new ArrayList<>();
        if (explored == null) explored = new boolean[N];
        if (players < 1) players = 1;
        if (players > 1 && stats1 == null) stats1 = new ArrayList<>();
        if (owner == null || landCount == null) recomputeTerritory();
        // Stufe 2 nachrüsten
        Random r2 = new Random(seed ^ 0x5EEDL);
        if (res == null) genResources(r2);
        if (fish == null) genFish();
        if (sign == null || signT == null) {
            sign = new byte[N];
            signT = new float[N];
        }
        if (animals == null) {
            animals = new ArrayList<>();
            int[] hqs = players > 1 ? new int[]{hqB(0).node, hqB(1).node} : new int[]{hqB(0).node};
            for (int i = 0; i < 20; i++) spawnAnimal(hqs);
        }
        if (profs0 == null) profs0 = new int[NJ];
        if (profs1 == null) profs1 = new int[NJ];
        if (toolPrio0 == null) toolPrio0 = defaultPrio();
        if (toolPrio1 == null) toolPrio1 = defaultPrio();
        if (toolAcc0 == null) toolAcc0 = new int[NTOOLS];
        if (toolAcc1 == null) toolAcc1 = new int[NTOOLS];
        for (Building b : buildings.values()) {
            b.grow();
            if (b.hNeed != null && b.hNeed.length < NWARES) b.hNeed = java.util.Arrays.copyOf(b.hNeed, NWARES);
            if (b.hPull != null && b.hPull.length < NWARES) b.hPull = java.util.Arrays.copyOf(b.hPull, NWARES);
        }
        if (ships != null) for (Ship sh : ships) if (sh.cargo.length < NWARES) sh.cargo = java.util.Arrays.copyOf(sh.cargo, NWARES);
        if (!docksFixed) {
            docksFixed = true;
            for (Building b : buildings.values()) if (b.type == B_HARBOR || b.type == B_SHIPYARD) b.dockP1 = 0;
        }
        if (producedTotal.length < NWARES) producedTotal = java.util.Arrays.copyOf(producedTotal, NWARES);
        if (!toolsGiven) {
            // alter Spielstand: neue Felder stehen auf 0 statt -1
            for (Building b : buildings.values()) {
                b.making = -1;
                b.toolWait = -1;
            }
            for (int pl = 0; pl < players; pl++) giveStartGoods(hqB(pl));
            toolsGiven = true;
        }
        if (producedTotal == null) producedTotal = new int[NWARES];
        // Stufe 3 nachrüsten
        if (profs0.length < NJ) profs0 = java.util.Arrays.copyOf(profs0, NJ);
        if (profs1.length < NJ) profs1 = java.util.Arrays.copyOf(profs1, NJ);
        if (!helpersGiven) startHelpers();
        if (producedTotal.length < NWARES) producedTotal = java.util.Arrays.copyOf(producedTotal, NWARES);
        for (Building b : buildings.values()) {
            b.grow();
            if (isMilitary(b.type) && b.worker >= 0) {
                Settler x = settlers.get(b.worker);
                if (x != null && x.job == J_SOLDIER) {
                    sol(b).add(x.id);
                    if (x.hp <= 0) x.hp = maxHp(x.rank);
                }
                b.worker = -1;
            }
        }
        for (Settler x : settlers.values()) if (x.job == J_SOLDIER && x.hp <= 0) x.hp = maxHp(x.rank);
        if (ai > 0 && brain == null) brain = new Ai(1);
    }

    void ev(int type, int node) {
        if (events == null) events = new ArrayList<>();
        if (events.size() < 64) events.add(new int[]{type, node});
    }

    public void msg(String text, int node, int pl) {
        Msg m = new Msg();
        m.text = text;
        m.node = node;
        m.time = time;
        m.player = pl;
        msgs.add(m);
        msgCount++;
        while (msgs.size() > 40) msgs.remove(0);
    }

    /** Wie viele Leute gibt es insgesamt (frei + unterwegs + in Gebäuden). */
    public int people(int pl) {
        int c = pool(pl);
        for (Settler s : settlers.values()) if (s.player == pl) c++;
        return c;
    }

    // ---------------- Wegenetz ----------------

    static class Route {
        final HashMap<Integer, Integer> dist = new HashMap<>();
        final HashMap<Integer, Integer> prev = new HashMap<>();
    }

    private transient HashMap<Integer, Route> cache;
    private transient int cacheVer = -1, cacheCong = -1;

    Route dijkstra(int src) {
        if (cache == null || cacheVer != roadVer || cacheCong != congVer) {
            cache = new HashMap<>();
            cacheVer = roadVer;
            cacheCong = congVer;
        }
        Route rt = cache.get(src);
        if (rt != null) return rt;
        rt = new Route();
        PriorityQueue<int[]> pq = new PriorityQueue<>((p, q) -> Integer.compare(p[0], q[0]));
        rt.dist.put(src, 0);
        pq.add(new int[]{0, src});
        while (!pq.isEmpty()) {
            int[] cur = pq.poll();
            Integer known = rt.dist.get(cur[1]);
            if (known != null && known < cur[0]) continue;
            Flag f = flags.get(cur[1]);
            if (f == null) continue;
            for (int d = 0; d < 6; d++) {
                Road r = roads.get(f.road[d]);
                if (r == null) continue;
                int other = r.a == f.id ? r.b : r.a;
                int nd = cur[0] + (r.path.length - 1) * (r.level >= 1 ? 7 : 10) + (r.carrier < 0 ? 40 : 0)
                        + r.load * (r.level >= 2 ? 6 : 12);
                Integer od = rt.dist.get(other);
                if (od == null || nd < od) {
                    rt.dist.put(other, nd);
                    rt.prev.put(other, r.id);
                    pq.add(new int[]{nd, other});
                }
            }
        }
        cache.put(src, rt);
        return rt;
    }

    int firstRoad(int src, int dst) {
        Route rt = dijkstra(src);
        if (!rt.dist.containsKey(dst) || src == dst) return -1;
        int cur = dst, road = -1;
        while (cur != src) {
            road = rt.prev.get(cur);
            Road r = roads.get(road);
            cur = r.a == cur ? r.b : r.a;
        }
        return road;
    }

    public boolean connected(int srcFlag, int dstFlag) {
        return dijkstra(srcFlag).dist.containsKey(dstFlag);
    }

    /** Knotenpfad über Wege von Fahne zu Fahne (beide Fahnen-Knoten enthalten). */
    int[] netPath(int src, int dst) {
        Route rt = dijkstra(src);
        if (!rt.dist.containsKey(dst)) return null;
        ArrayList<Integer> roadsRev = new ArrayList<>();
        int cur = dst;
        while (cur != src) {
            int rid = rt.prev.get(cur);
            roadsRev.add(rid);
            Road r = roads.get(rid);
            cur = r.a == cur ? r.b : r.a;
        }
        ArrayList<Integer> nodes = new ArrayList<>();
        nodes.add(flags.get(src).node);
        cur = src;
        for (int i = roadsRev.size() - 1; i >= 0; i--) {
            Road r = roads.get(roadsRev.get(i));
            if (r.a == cur) {
                for (int k = 1; k < r.path.length; k++) nodes.add(r.path[k]);
                cur = r.b;
            } else {
                for (int k = r.path.length - 2; k >= 0; k--) nodes.add(r.path[k]);
                cur = r.a;
            }
        }
        return toArr(nodes);
    }

    static int[] toArr(ArrayList<Integer> l) {
        int[] o = new int[l.size()];
        for (int i = 0; i < o.length; i++) o[i] = l.get(i);
        return o;
    }

    static int[] concat(int[] a, int... b) {
        int[] o = java.util.Arrays.copyOf(a, a.length + b.length);
        System.arraycopy(b, 0, o, a.length, b.length);
        return o;
    }

    private transient int[] bfPrev, bfMark;
    private transient int bfGen;

    /** Wiederverwendbarer Speicher für Wegsuchen (spart Speicher auf großen Karten) */
    private int[] bfsBegin() {
        if (bfPrev == null || bfPrev.length != N) {
            bfPrev = new int[N];
            bfMark = new int[N];
            bfGen = 0;
        }
        bfGen++;
        if (bfGen == Integer.MAX_VALUE) {
            java.util.Arrays.fill(bfMark, 0);
            bfGen = 1;
        }
        return bfPrev;
    }

    /** Weg nur über Wasser (für Boote). Pfad ohne Startknoten. */
    int[] waterPath(int from, int to, int maxR) {
        if (from == to) return new int[0];
        int[] prev = bfsBegin();
        int[] mk = bfMark;
        int gen = bfGen;
        ArrayDeque<Integer> q = new ArrayDeque<>();
        q.add(from);
        prev[from] = -1;
        mk[from] = gen;
        while (!q.isEmpty()) {
            int c = q.poll();
            for (int d = 0; d < 6; d++) {
                int m = nb(c, d);
                if (m < 0 || mk[m] == gen || terrain[m] != T_WATER || dist(m, from) > maxR) continue;
                prev[m] = c;
                mk[m] = gen;
                if (m == to) {
                    ArrayList<Integer> p = new ArrayList<>();
                    for (int k = to; k != from; k = prev[k]) p.add(0, k);
                    return toArr(p);
                }
                q.add(m);
            }
        }
        return null;
    }

    /** Freies Laufen (z.B. Holzfäller zum Baum). Pfad ohne Startknoten. */
    int[] walkPath(int from, int to, int maxR) {
        if (from == to) return new int[0];
        int[] prev = bfsBegin();
        int[] mk = bfMark;
        int gen = bfGen;
        ArrayDeque<Integer> q = new ArrayDeque<>();
        q.add(from);
        prev[from] = -1;
        mk[from] = gen;
        while (!q.isEmpty()) {
            int c = q.poll();
            for (int d = 0; d < 6; d++) {
                int m = nb(c, d);
                if (m < 0 || mk[m] == gen) continue;
                if (m != to) {
                    if (!passableTerrain(m) || obj[m] == O_BUILDING || obj[m] == O_BLOCK) continue;
                    if (dist(m, from) > maxR) continue;
                }
                prev[m] = c;
                mk[m] = gen;
                if (m == to) {
                    ArrayList<Integer> p = new ArrayList<>();
                    for (int k = to; k != from; k = prev[k]) p.add(0, k);
                    return toArr(p);
                }
                q.add(m);
            }
        }
        return null;
    }

    // ---------------- Waren ----------------

    static int cost(int type, int t) {
        return t < 3 ? B_COST[type][t] : 0;
    }

    int deficit(Building b, int t) {
        if (b.type == B_HQ || b.type == B_STORE && b.done) return 0;
        if (b.type == B_HARBOR && b.done) {
            int need = (b.hPull == null ? 0 : b.hPull[t]) + (b.expoOrder && t < B_COST[B_HARBOR].length ? B_COST[B_HARBOR][t] : 0);
            return Math.max(0, need - b.stock[t] - b.incoming[t]);
        }
        if (!b.done) return cost(b.type, t) - b.got[t] - b.incoming[t];
        if (b.stopped) return 0;
        if (isMilitary(b.type)) {
            if (t != WARE_GOLD && t != WARE_COIN) return 0;
            boolean trainable = false;
            for (int id : sol(b)) {
                Settler x = settlers.get(id);
                if (x != null && x.rank < 4) trainable = true;
            }
            return trainable ? Math.max(0, 2 - b.stock[t] - b.incoming[t]) : 0;
        }
        if (t == WARE_BOAT) return b.type == B_FISH && wantsBoat(b) ? 1 : 0;
        if (b.type == B_INN) {
            if (t == WARE_BEER) return Math.max(0, 4 - b.stock[t] - b.incoming[t]);
            if (t != WARE_BREAD && t != WARE_MEAT) return 0;
            int have = b.stock[WARE_BREAD] + b.incoming[WARE_BREAD] + b.stock[WARE_MEAT] + b.incoming[WARE_MEAT];
            return Math.max(0, 4 - have);
        }
        if (b.type == B_MARKET)
            return b.tradeGiveP1 - 1 == t && b.tradeTakeP1 > 0 && marketOk(b) ? Math.max(0, 6 - b.stock[t] - b.incoming[t]) : 0;
        int[] in = RECIPE_IN[b.type];
        if (in.length == 0) return 0;
        if (isMine(b.type)) {
            if (!isFood(t)) return 0;
            int have = 0;
            for (int f : in) have += b.stock[f] + b.incoming[f];
            return Math.max(0, 4 - have);
        }
        for (int x : in) if (x == t) return Math.max(0, 4 - b.stock[t] - b.incoming[t]);
        return 0;
    }

    /** nächstes Lager (Hauptquartier oder Lagerhaus); mit type >= 0 nur eins, das diese Ware hat */
    int nearestStorage(Flag f, int type) {
        Route rt = dijkstra(f.id);
        int best = -1, bd = Integer.MAX_VALUE;
        for (Building b : buildings.values()) {
            if (b.player != f.player || !isStorage(b)) continue;
            if (type >= 0 && b.stock[type] <= 0) continue;
            Integer d = rt.dist.get(b.flag);
            if (d == null) continue;
            if (d < bd) {
                bd = d;
                best = b.id;
            }
        }
        return best;
    }

    int chooseDest(int type, Flag f) {
        Route rt = dijkstra(f.id);
        if (toHq(type)) {
            Building hq = hqB(f.player);
            if (hq != null && !hq.clearing && rt.dist.containsKey(hq.flag)) return hq.id;
        }
        int best = -1, bd = Integer.MAX_VALUE;
        for (Building b : buildings.values()) {
            if (b.player != f.player || deficit(b, type) <= 0) continue;
            Integer d = rt.dist.get(b.flag);
            if (d == null) continue;
            int dd = d - (b.prio && !b.done ? 100000 : 0);
            if (dd < bd) {
                bd = dd;
                best = b.id;
            }
        }
        if (best >= 0) return best;
        int st = storageFor(f);
        if (st < 0) st = nearestStorage(f, -1);
        return st >= 0 ? st : hqId(f.player);
    }

    void addProduct(Flag f, int type) {
        Ware w = new Ware();
        w.type = type;
        w.dest = chooseDest(type, f);
        Building d = buildings.get(w.dest);
        if (d != null && !isHq(d)) d.incoming[type]++;
        w.flag = f.id;
        f.wares.add(w);
        if (f.player == 0) producedTotal[type]++;
        route(w, f);
    }

    /** Ware liegt an Fahne f: abliefern oder nächsten Weg wählen. */
    void route(Ware w, Flag f) {
        Building d = buildings.get(w.dest);
        if (d == null) {
            int st = toHq(w.type) ? -1 : storageFor(f);
            w.dest = st >= 0 ? st : hqId(f.player);
            d = buildings.get(w.dest);
            if (d == null) return;
        }
        if (d.flag == f.id) {
            f.wares.remove(w);
            deliver(w, d);
            return;
        }
        w.next = firstRoad(f.id, d.flag);
    }

    void deliver(Ware w, Building d) {
        w.flag = -1;
        if (isHq(d) || d.type == B_STORE && d.done) {
            d.stock[w.type]++;
            return;
        }
        if (d.type == B_HARBOR && d.done) {
            if (d.incoming[w.type] > 0) d.incoming[w.type]--;
            d.stock[w.type]++;
            return;
        }
        if (d.incoming[w.type] > 0) d.incoming[w.type]--;
        if (!d.done) d.got[w.type]++;
        else d.stock[w.type]++;
    }

    // ---------------- Siedler losschicken ----------------

    Settler spawn(int job, int[] path, int pl) {
        Settler s = new Settler();
        s.id = newId();
        s.job = job;
        s.player = pl;
        s.node = hqB(pl).node;
        s.tempo = 0.85f + rng.nextFloat() * 0.3f;
        settlers.put(s.id, s);
        if (path != null && path.length > 1 && dist(s.node, path[0]) > 3) {
            // Start im Hafen einer Insel
            s.node = path[0];
            path = java.util.Arrays.copyOfRange(path, 1, path.length);
        }
        setPath(s, path);
        return s;
    }

    void setPath(Settler s, int[] path) {
        s.path = path;
        s.pi = 0;
        s.prog = 0;
        s.next = (path != null && path.length > 0) ? path[0] : -1;
        if (s.next >= 0) s.stepTime = stepTime(s, s.node, s.next);
    }

    float stepTime(Settler s, int a, int b) {
        float t = stepTime(a, b);
        if (s.speedF > 0) t *= s.speedF;
        if (s.carry != null || s.carryType >= 0) t *= 1.12f;
        return t;
    }

    float stepTime(int a, int b) {
        float t = 0.8f;
        int dh = height[b] - height[a];
        if (dh > 0) t += dh * 0.3f;
        return t;
    }

    int[] pathFromHq(Building b) {
        int[] p = netPath(hqB(b.player).flag, b.flag);
        if (p == null) {
            // auf einer Insel: Siedler kommen mit dem Schiff und gehen im Hafen an Land
            if (!hasShip(b.player)) return null;
            for (Building h : buildings.values()) {
                if (h.player != b.player || h.type != B_HARBOR || !h.done || h == b) continue;
                int[] q = netPath(h.flag, b.flag);
                if (q != null) return concat(concat(new int[]{h.node}, q), b.node);
            }
            return null;
        }
        return concat(p, b.node);
    }

    /** Weg vom Hauptquartier zu einer Fahne – auf Inseln: mit dem Schiff zum Inselhafen, dann zu Fuß */
    int[] pathToFlag(int pl, int flagId) {
        int[] p = netPath(hqB(pl).flag, flagId);
        if (p != null || !hasShip(pl)) return p;
        for (Building h : buildings.values()) {
            if (h.player != pl || h.type != B_HARBOR || !h.done) continue;
            int[] q = netPath(h.flag, flagId);
            if (q != null) return concat(new int[]{h.node}, q);
        }
        return null;
    }

    boolean hasShip(int pl) {
        if (ships != null) for (Ship sh : ships) if (sh.player == pl) return true;
        return false;
    }

    int jobFor(int type) {
        return B_JOB[type];
    }

    /** Lager, in dem dieses Werkzeug liegt: zuerst das Hauptquartier, sonst Lagerhaus oder Hafen */
    Building toolStore(int pl, int tool) {
        Building h = hqB(pl);
        if (h != null && h.stock[tool] > 0) return h;
        Building best = null;
        for (Building b : buildings.values())
            if (b.player == pl && isStorage(b) && b.stock[tool] > 0 && (best == null || b.id < best.id)) best = b;
        return best;
    }

    /** Gibt es einen Arbeiter für diesen Beruf (fertig ausgebildet oder Siedler + Werkzeug)? */
    boolean canStaff(int pl, int job, Building b) {
        if (profs(pl)[job] > 0) return true;
        if (pool(pl) <= 0) {
            if (b != null) b.status = "Keine Siedler frei";
            noPool(pl);
            return false;
        }
        int tool = J_TOOL[job];
        if (tool >= 0 && toolStore(pl, tool) == null) {
            if (b != null) {
                b.status = "Wartet auf einen " + J_NAMES[job] + " – es fehlt: " + WARE_NAMES[tool];
                b.toolWait = tool;
                if ((b.noticed & 2) == 0) {
                    b.noticed |= 2;
                    msg(B_NAMES[b.type] + ": " + WARE_NAMES[tool] + " fehlt – der Werkzeugmacher muss eine machen", b.node, pl);
                }
            }
            return false;
        }
        if (b != null) {
            b.toolWait = -1;
            b.noticed &= ~2;
        }
        return true;
    }

    /** Arbeiter aus dem Hauptquartier nehmen (vorher canStaff prüfen). */
    void takeWorker(int pl, int job) {
        if (profs(pl)[job] > 0) {
            profs(pl)[job]--;
            return;
        }
        addPool(pl, -1);
        int tool = J_TOOL[job];
        if (tool >= 0) {
            Building st = toolStore(pl, tool);
            if (st != null) st.stock[tool]--;
        }
    }

    /** Siedler ist zurück im Hauptquartier. */
    void backHome(Settler s) {
        settlers.remove(s.id);
        if (s.job == J_SOLDIER) putSoldier(s.player, s.rank);
        else if (s.job == J_CARRIER && s.donkey) addDonkeys(s.player, 1);
        else if (s.job == J_CARRIER) addPool(s.player, 1);
        else profs(s.player)[s.job]++;
    }

    /** Geologen zu einer Fahne schicken. */
    public boolean sendGeologist(int flagId, int pl) {
        Flag f = flags.get(flagId);
        if (f == null || f.player != pl) return false;
        Building h = hqB(pl);
        if (!canStaff(pl, J_GEOLOGIST, null)) {
            msg("Kein Geologe: es fehlt ein Hammer oder freie Siedler", f.node, pl);
            return false;
        }
        int[] p = pathToFlag(pl, f.id);
        if (p == null) {
            msg("Der Geologe findet keinen Weg zu dieser Fahne" + (hasShip(pl) ? "" : " (auf eine Insel nur mit Schiff und Hafen)"), f.node, pl);
            return false;
        }
        takeWorker(pl, J_GEOLOGIST);
        Settler s = spawn(J_GEOLOGIST, p, pl);
        s.state = S_TO_SITE;
        s.aux = f.id;
        s.probes = 0;
        s.found = 0;
        return true;
    }

    // ---------------- Boote ----------------

    /** Nummer des Gewässers an diesem Knoten (-1 = kein Wasser) */
    public int lakeOf(int n) {
        if (n < 0 || n >= N || terrain[n] != T_WATER) return -1;
        if (lakeId == null || lakeId.length != N) {
            lakeId = new int[N];
            java.util.Arrays.fill(lakeId, -1);
            int id = 0;
            ArrayDeque<Integer> q = new ArrayDeque<>();
            for (int k = 0; k < N; k++) {
                if (terrain[k] != T_WATER || lakeId[k] >= 0) continue;
                lakeId[k] = id;
                q.add(k);
                while (!q.isEmpty()) {
                    int c = q.poll();
                    for (int d = 0; d < 6; d++) {
                        int m = nb(c, d);
                        if (m >= 0 && lakeId[m] < 0 && terrain[m] == T_WATER) {
                            lakeId[m] = id;
                            q.add(m);
                        }
                    }
                }
                id++;
            }
        }
        return lakeId[n];
    }

    // ---------------- Seefahrt ----------------

    public static boolean needsCoast(int type) {
        return type == B_HARBOR || type == B_SHIPYARD;
    }

    private transient int[] lakeSz;

    /** Anzahl Wasserpunkte des Gewässers */
    int lakeSize(int lake) {
        if (lake < 0) return 0;
        if (lakeSz == null || lakeId == null || lakeId.length != N) {
            lakeOf(0);
            int mx = -1;
            for (int v : lakeId) mx = Math.max(mx, v);
            lakeSz = new int[mx + 1];
            for (int v : lakeId) if (v >= 0) lakeSz[v]++;
        }
        return lake < lakeSz.length ? lakeSz[lake] : 0;
    }

    /** Wasserpunkt für einen Hafen an Knoten n: nahe, an einem großen Gewässer (Meer). -1 = keiner */
    int dockFor(int n) {
        // mehrere Gewässer in der Nähe: immer das größte (das Meer), nicht den kleinen See
        int best = -1, bd = 99, bs = 0;
        for (int m : around(n, 4)) {
            if (terrain[m] != T_WATER) continue;
            int sz = lakeSize(lakeOf(m));
            if (sz < 60) continue;
            int d = dist(m, n);
            if (sz > bs || sz == bs && (d < bd || d == bd && m < best)) {
                bs = sz;
                bd = d;
                best = m;
            }
        }
        return best;
    }

    /** Hafen und Werft nur direkt an der Küste eines Meeres */
    public boolean coastOk(int n) {
        if (n < 0) return false;
        int d = dockFor(n);
        return d >= 0 && dist(d, n) <= 4;
    }

    public int dockOf(Building b) {
        if (b.dockP1 == 0) b.dockP1 = dockFor(b.node) + 1;
        return b.dockP1 - 1;
    }

    Ship shipById(int id) {
        if (ships == null) return null;
        for (Ship sh : ships) if (sh.id == id) return sh;
        return null;
    }

    public int shipCount(int pl) {
        int n = 0;
        if (ships != null) for (Ship sh : ships) if (sh.player == pl) n++;
        return n;
    }

    public int harborCount(int pl) {
        int n = 0;
        for (Building b : buildings.values()) if (b.player == pl && b.type == B_HARBOR && b.done) n++;
        return n;
    }

    /** Werft: genug Schiffe auf ihrem Gewässer? (je Hafen dort eins, plus eins) */
    boolean shipsEnough(Building yard) {
        int d = dockOf(yard);
        if (d < 0) return true;
        int lake = lakeOf(d), n = 0, h = 0;
        for (Ship sh : ships) if (sh.player == yard.player && lakeOf(sh.node) == lake) n++;
        ArrayList<Building> hl = portsByLake(yard.player).get(lake);
        if (hl != null) h = hl.size();
        return n >= (h == 0 ? 1 : Math.min(6, 1 + h));
    }

    /** Hafen, der mit dem Hauptquartier über Wege verbunden ist */
    public boolean homePort(Building h) {
        Building hq = hqB(h.player);
        return hq != null && connected(hq.flag, h.flag);
    }

    Building mainPort(int pl) {
        Building best = null;
        for (Building b : buildings.values())
            if (b.player == pl && b.type == B_HARBOR && b.done && homePort(b) && (best == null || b.id < best.id)) best = b;
        return best;
    }

    /** neues Schiff an der Werft ins Wasser lassen */
    private boolean launchShip(Building yard) {
        int d = dockOf(yard);
        if (d < 0) return false;
        Ship sh = new Ship();
        sh.id = newId();
        sh.player = yard.player;
        sh.node = d;
        sh.state = SH_YARD;
        sh.at = -1;
        ships.add(sh);
        msg("Werft: Ein neues Schiff ist fertig!", yard.node, yard.player);
        ev(E_SPLASH, d);
        return true;
    }

    /** was diese Ware auf einer Insel immer auf Vorrat liegen soll */
    static int islandBase(int t) {
        switch (t) {
            case WARE_BOARD: return 8;
            case WARE_STONE: return 8;
            case WARE_FISH: case WARE_BREAD: return 3;
            case WARE_MEAT: return 2;
            case WARE_EGG: return 2;
            default: return 0;
        }
    }

    /** Alle 2 Sekunden: was brauchen die Inseln, wohin fahren die Schiffe? */
    /** Starthafen eines Gewässers: mit dem Hauptquartier verbunden und ihm am nächsten */
    Building sourcePort(int pl, ArrayList<Building> hl) {
        Building hq = hqB(pl);
        if (hq == null) return null;
        Route rh = dijkstra(hq.flag);
        Building best = null;
        int bd = Integer.MAX_VALUE;
        for (Building h : hl) {
            Integer d = rh.dist.get(h.flag);
            if (d == null) continue;
            if (d < bd || d == bd && h.id < best.id) {
                bd = d;
                best = h;
            }
        }
        return best;
    }

    /** fertige Häfen eines Spielers, nach Gewässer sortiert */
    java.util.TreeMap<Integer, ArrayList<Building>> portsByLake(int pl) {
        java.util.TreeMap<Integer, ArrayList<Building>> m = new java.util.TreeMap<>();
        ArrayList<Building> all = new ArrayList<>();
        for (Building b : buildings.values()) if (b.player == pl && b.type == B_HARBOR && b.done && dockOf(b) >= 0) all.add(b);
        all.sort((x, y) -> x.id - y.id);
        for (Building h : all) m.computeIfAbsent(lakeOf(dockOf(h)), k -> new ArrayList<>()).add(h);
        return m;
    }

    /** lohnt sich das Schiff von S nach T? (Insel, oder übers Wasser deutlich kürzer als zu Fuß) */
    boolean shipRoute(Building s, Building t) {
        Integer road = dijkstra(s.flag).dist.get(t.flag);
        if (road == null) return true;
        int sea = dist(dockOf(s), dockOf(t));
        return road > 10 * (sea * 3 / 2 + 10);
    }

    /** fährt auf dem Gewässer des liefernden Hafens ein eigenes Schiff? */
    boolean viaShip(Building b) {
        Building pt = buildings.get(b.portP1 - 1);
        if (pt == null || !pt.done || pt.type != B_HARBOR) return false;
        int lake = lakeOf(dockOf(pt));
        for (Ship sh : ships) if (sh.player == b.player && lakeOf(sh.node) == lake) return true;
        return false;
    }

    /** Hafen, zu dem ein Schiff auf seinem Gewässer gehört */
    Building portForShip(Ship sh) {
        ArrayList<Building> hl = portsByLake(sh.player).get(lakeOf(sh.node));
        if (hl == null || hl.isEmpty()) return null;
        Building s = sourcePort(sh.player, hl);
        return s != null ? s : hl.get(0);
    }

    /** Alle 2 Sekunden: was brauchen die Häfen, wohin fahren die Schiffe? (je Gewässer getrennt) */
    void shipPlan() {
        if (ships == null) return;
        for (int pl = 0; pl < players; pl++) {
            java.util.TreeMap<Integer, ArrayList<Building>> byLake = portsByLake(pl);
            java.util.HashMap<Integer, Building> src = new java.util.HashMap<>();
            java.util.HashMap<Integer, ArrayList<Building>> tgts = new java.util.HashMap<>();
            ArrayList<Building> stores = new ArrayList<>();
            for (Building b : buildings.values()) {
                if (b.player != pl) continue;
                if (b.type == B_HARBOR) b.hPull = null;
                if (isStorage(b)) stores.add(b);
                if (!isStorage(b)) b.portP1 = 0;
            }
            stores.sort((x, y) -> x.id - y.id);
            for (java.util.Map.Entry<Integer, ArrayList<Building>> e : byLake.entrySet()) {
                ArrayList<Building> hl = e.getValue();
                Building S = sourcePort(pl, hl);
                src.put(e.getKey(), S);
                ArrayList<Building> tl = new ArrayList<>();
                tgts.put(e.getKey(), tl);
                if (S == null) continue;
                int[] pull = new int[NWARES];
                for (Building T : hl) {
                    if (T == S || !shipRoute(S, T)) continue;
                    tl.add(T);
                    boolean island = !connected(S.flag, T.flag);
                    if (T.hNeed == null) T.hNeed = new int[NWARES];
                    Route rt = dijkstra(T.flag);
                    int[] def = new int[NWARES];
                    for (Building b : buildings.values()) {
                        if (b.player != pl || isStorage(b)) continue;
                        Integer dT = rt.dist.get(b.flag);
                        if (dT == null) continue;
                        // nur Gebäude, für die dieser Hafen das nächste Lager ist
                        boolean nearest = true;
                        for (Building o : stores) {
                            if (o == T) continue;
                            Integer dO = dijkstra(o.flag).dist.get(b.flag);
                            if (dO != null && dO < dT) {
                                nearest = false;
                                break;
                            }
                        }
                        if (!nearest) continue;
                        if (!island) b.portP1 = T.id + 1;
                        for (int t = 0; t < NWARES; t++) if (t != WARE_BOAT) def[t] += Math.max(0, deficit(b, t));
                    }
                    for (int t = 0; t < NWARES; t++) {
                        int inbound = 0;
                        for (Ship sh : ships) if (sh.player == pl && sh.dest == T.id && sh.state == SH_SAIL) inbound += sh.cargo[t];
                        T.hNeed[t] = Math.max(0, Math.min(20, def[t] + (island ? islandBase(t) : 0) - T.stock[t] - inbound));
                        pull[t] += T.hNeed[t];
                    }
                }
                if (!tl.isEmpty()) {
                    S.hPull = new int[NWARES];
                    for (int t = 0; t < NWARES; t++) S.hPull[t] = Math.min(30, pull[t]);
                }
            }
            // Expedition vorbereiten: Schiff herholen, und sobald alles da ist, beladen
            for (Building h : buildings.values()) {
                if (h.player != pl || h.type != B_HARBOR || !h.done || !h.expoOrder) continue;
                if (startExpedition(pl, h.id)) {
                    h.expoOrder = false;
                    msg("Expedition bereit! Hafen antippen → „Expedition losschicken“.", h.node, pl);
                    continue;
                }
                boolean coming = false;
                for (Ship sh : ships)
                    if (sh.player == pl && (sh.at == h.id && sh.state == SH_IDLE || sh.dest == h.id && sh.state == SH_SAIL && sh.load() == 0)) coming = true;
                if (coming) continue;
                for (Ship sh : ships)
                    if (sh.player == pl && sh.load() == 0 && (sh.state == SH_IDLE || sh.state == SH_YARD) && lakeOf(sh.node) == lakeOf(dockOf(h))) {
                        goTo(sh, h);
                        if (sh.state == SH_SAIL) break;
                    }
            }
            // Schiff ohne Hafen auf seinem Gewässer (nicht an der Werft): in einen Hafen am Meer bringen
            Building rescue = null;
            for (ArrayList<Building> hl : byLake.values()) for (Building h : hl) if (rescue == null || h.id < rescue.id) rescue = h;
            if (rescue != null)
                for (Ship sh : ships) {
                    if (sh.player != pl || sh.state != SH_IDLE || byLake.containsKey(lakeOf(sh.node))) continue;
                    sh.node = dockOf(rescue);
                    sh.at = rescue.id;
                    sh.path = null;
                    sh.next = -1;
                    msg("Ein Schiff war im falschen Gewässer – es liegt jetzt im Hafen.", rescue.node, pl);
                }
            for (Ship sh : ships) {
                if (sh.player != pl) continue;
                if (sh.state == SH_SAIL && sh.load() == 0) {
                    Building d = buildings.get(sh.dest);
                    if (d != null && d.expoOrder) continue;
                }
                if (sh.state != SH_IDLE && sh.state != SH_YARD) continue;
                int lake = lakeOf(sh.node);
                ArrayList<Building> hl = byLake.get(lake);
                if (hl == null || hl.isEmpty()) continue; // wartet an der Werft auf einen Hafen
                Building S = src.get(lake);
                ArrayList<Building> tl = tgts.get(lake);
                Building home = S != null ? S : hl.get(0);
                if (sh.state == SH_YARD) {
                    goTo(sh, home);
                    continue;
                }
                Building at = buildings.get(sh.at);
                if (at != null && at.expoOrder && sh.load() == 0) continue;
                if (at == null || at.type != B_HARBOR || !hl.contains(at)) {
                    goTo(sh, home);
                    continue;
                }
                if (S == null) continue;
                if (at != S) {
                    // Zielhafen: auf Inseln den Überschuss mitnehmen, dann zurück zum Starthafen
                    if (!connected(S.flag, at.flag)) {
                        int room = SHIP_CAP;
                        for (int t = 0; t < NWARES && room > 0; t++) {
                            int keep = islandBase(t) + localNeed(at, t);
                            int k = Math.min(room, at.stock[t] - keep);
                            if (k <= 0) continue;
                            at.stock[t] -= k;
                            sh.cargo[t] += k;
                            room -= k;
                        }
                    }
                    goTo(sh, S);
                    continue;
                }
                // Starthafen: den Hafen mit dem größten Bedarf beliefern
                Building best = null;
                int bestN = 0;
                for (Building h : tl) {
                    int n = 0;
                    for (int t = 0; t < NWARES; t++) n += Math.min(h.hNeed[t], at.stock[t]);
                    if (n > bestN) {
                        bestN = n;
                        best = h;
                    }
                }
                if (best != null) {
                    int room = SHIP_CAP;
                    for (int t = 0; t < NWARES && room > 0; t++) {
                        int k = Math.min(room, Math.min(best.hNeed[t], at.stock[t]));
                        if (k <= 0) continue;
                        at.stock[t] -= k;
                        sh.cargo[t] += k;
                        best.hNeed[t] -= k;
                        room -= k;
                    }
                    goTo(sh, best);
                    continue;
                }
                // nichts zu bringen: Überschuss einer Insel abholen
                for (Building h : tl) {
                    if (connected(S.flag, h.flag)) continue;
                    int extra = 0;
                    for (int t = 0; t < NWARES; t++) extra += Math.max(0, h.stock[t] - islandBase(t) - localNeed(h, t));
                    boolean taken = false;
                    for (Ship o : ships) if (o != sh && o.dest == h.id && o.state == SH_SAIL) taken = true;
                    if (extra >= 6 && !taken) {
                        goTo(sh, h);
                        break;
                    }
                }
            }
        }
    }

    /** was die Gebäude rund um einen Inselhafen gerade von dieser Ware brauchen */
    private int localNeed(Building h, int t) {
        Route rt = dijkstra(h.flag);
        int n = 0;
        for (Building b : buildings.values())
            if (b.player == h.player && !isStorage(b) && rt.dist.containsKey(b.flag)) n += Math.max(0, deficit(b, t));
        return n;
    }

    private void goTo(Ship sh, Building h) {
        int d = dockOf(h);
        if (d < 0) return;
        if (sh.node == d) {
            arrive(sh, h);
            return;
        }
        int[] p = waterPath(sh.node, d, W + H);
        if (p == null) {
            if (sh.state != SH_YARD) sh.state = SH_IDLE;
            return;
        }
        sh.path = p;
        sh.pi = 0;
        sh.next = -1;
        sh.prog = 0;
        sh.dest = h.id;
        sh.state = SH_SAIL;
    }

    private void arrive(Ship sh, Building h) {
        sh.at = h.id;
        sh.state = SH_IDLE;
        sh.path = null;
        sh.next = -1;
        if (sh.load() > 0) {
            for (int t = 0; t < NWARES; t++) h.stock[t] += sh.cargo[t];
            java.util.Arrays.fill(sh.cargo, 0);
            ev(E_DROP, h.node);
        }
    }

    /** Schiff ein Stück weiterfahren */
    private void sail(Ship sh, float dt) {
        if (sh.path == null || (sh.state != SH_SAIL && sh.state != SH_EXPO && sh.state != SH_EXPO_MOVE)) return;
        if (sh.next < 0) {
            if (sh.pi >= sh.path.length) {
                sh.path = null;
                if (sh.state == SH_EXPO_MOVE) {
                    sh.state = SH_EXPO_WAIT;
                    sh.at = -1;
                    msg("Expedition: Anlegestelle erreicht – Hafen bauen oder weiterfahren?", sh.node, sh.player);
                } else if (sh.state == SH_EXPO) expoArrive(sh);
                else {
                    Building h = buildings.get(sh.dest);
                    if (h != null) arrive(sh, h);
                    else sh.state = SH_IDLE;
                }
                return;
            }
            sh.next = sh.path[sh.pi++];
            sh.prog = 0;
            int dx = (sh.next % W) * 2 + ((sh.next / W) & 1) - (sh.node % W) * 2 - ((sh.node / W) & 1);
            if (dx > 0) sh.face = 1;
            else if (dx < 0) sh.face = -1;
        }
        sh.prog += dt * 2.4f;
        if (sh.prog >= 1f) {
            sh.node = sh.next;
            sh.next = -1;
            sh.prog = 0;
            explore(sh.player, sh.node, sh.state == SH_EXPO_MOVE ? 5 : 3);
        }
    }

    /** Nebel um einen Punkt aufdecken */
    private void explore(int pl, int n, int r) {
        boolean[] ex = exploredOf(pl);
        boolean any = false;
        for (int m : around(n, r))
            if (!ex[m]) {
                ex[m] = true;
                any = true;
            }
        if (any) exploredVer++;
    }

    /** Expedition vorbereiten: Schiff im Hafen lädt Baumaterial für einen neuen Hafen */
    boolean startExpedition(int pl, int harborId) {
        Building h = buildings.get(harborId);
        if (h == null || h.player != pl || h.type != B_HARBOR || !h.done) return false;
        Ship sh = null;
        for (Ship x : ships) if (x.player == pl && x.state == SH_IDLE && x.at == h.id && x.load() == 0) sh = x;
        if (sh == null) return false;
        int[] cost = B_COST[B_HARBOR];
        for (int t = 0; t < cost.length; t++) if (h.stock[t] < cost[t]) return false;
        for (int t = 0; t < cost.length; t++) {
            h.stock[t] -= cost[t];
            sh.cargo[t] += cost[t];
        }
        sh.state = SH_EXPO_WAIT;
        return true;
    }

    /** freier Platz für einen Expeditions-Hafen (auch außerhalb des eigenen Landes) */
    public boolean expoSiteOk(int n, int pl) {
        if (n < 0 || !buildGround(n) || obj[n] != O_NONE || roadDirs[n] != 0) return false;
        if (owner[n] != 0 && owner[n] != pl + 1) return false;
        int f = nb(n, 1);
        if (f < 0 || terrain[f] == T_WATER || terrain[f] == T_LAVA || obj[f] != O_NONE || roadDirs[f] != 0) return false;
        if (owner[f] != 0 && owner[f] != pl + 1) return false;
        for (int d = 0; d < 6; d++) {
            int m = nb(n, d);
            if (m < 0 || !passableTerrain(m)) return false;
            if (d >= 3 && d <= 5 && (obj[m] != O_NONE || terrain[m] == T_MOUNTAIN)) return false;
            if (obj[m] == O_BUILDING || obj[m] == O_BLOCK || d != 1 && obj[m] == O_FLAG) return false;
        }
        return coastOk(n);
    }

    /** Expedition losschicken: Ziel ist ein Küstenplatz */
    boolean sendExpedition(int pl, int shipId, int n) {
        Ship sh = shipById(shipId);
        if (sh == null || sh.player != pl || sh.state != SH_EXPO_WAIT || !expoSiteOk(n, pl)) return false;
        int d = dockFor(n);
        if (d < 0 || lakeOf(d) != lakeOf(sh.node)) return false;
        sh.expoSiteP1 = 0;
        int[] p = sh.node == d ? new int[0] : waterPath(sh.node, d, W + H);
        if (p == null) return false;
        sh.path = p;
        sh.pi = 0;
        sh.next = -1;
        sh.expoNode = n;
        sh.state = SH_EXPO;
        return true;
    }

    /** Bildschirm-Raster: x in halben Feldern, y in Reihen (gleich große Schritte) */
    static int gx(int n) {
        return (n % W) * 2 + ((n / W) & 1);
    }

    static int gy(int n) {
        return n / W;
    }

    /** Expedition in eine Richtung schicken (0 = Osten, dann im Uhrzeigersinn je 60°) bis zur nächsten Anlegestelle */
    boolean expoDirection(int pl, int shipId, int dir) {
        Ship sh = shipById(shipId);
        if (sh == null || sh.player != pl || sh.state != SH_EXPO_WAIT || dir < 0 || dir > 5) return false;
        int lake = lakeOf(sh.node);
        double ang = Math.toRadians(dir * 60);
        double ux = Math.cos(ang), uy = Math.sin(ang);
        int bestSite = -1, bestDock = -1;
        double bestD = 1e9;
        int sx = gx(sh.node), sy = gy(sh.node);
        for (int n = 0; n < N; n++) {
            if (owner[n] != 0 || !buildGround(n) || obj[n] != O_NONE) continue;
            if (!expoSiteOk(n, pl)) continue;
            int d = dockFor(n);
            if (d < 0 || lakeOf(d) != lake) continue;
            double dx = gx(d) - sx, dy = (gy(d) - sy) * 1.0;
            double len = Math.sqrt(dx * dx + dy * dy);
            if (len < 8) continue;
            double along = (dx * ux + dy * uy) / len;
            if (along < 0.75) continue; // höchstens etwa 40° neben der Richtung
            if (len < bestD || len == bestD && n < bestSite) {
                bestD = len;
                bestSite = n;
                bestDock = d;
            }
        }
        if (bestSite < 0) {
            msg("Expedition: In diese Richtung gibt es keine Anlegestelle.", sh.node, pl);
            return true;
        }
        int[] p = waterPath(sh.node, bestDock, W + H);
        if (p == null) {
            msg("Expedition: Dort kommt das Schiff nicht hin.", sh.node, pl);
            return true;
        }
        sh.path = p;
        sh.pi = 0;
        sh.next = -1;
        sh.prog = 0;
        sh.at = -1;
        sh.expoSiteP1 = bestSite + 1;
        sh.state = SH_EXPO_MOVE;
        return true;
    }

    /** Expedition ist angekommen: Hafen-Baustelle gründen */
    private void expoArrive(Ship sh) {
        int n = sh.expoNode, pl = sh.player;
        sh.expoNode = -1;
        if (!expoSiteOk(n, pl)) {
            msg("Expedition: Der Platz ist nicht mehr frei – das Schiff kehrt um", sh.node, pl);
            expoBack(sh);
            return;
        }
        Building b = new Building();
        b.id = newId();
        b.type = B_HARBOR;
        b.player = pl;
        b.node = n;
        b.expo = true;
        b.occupied = true;
        buildings.put(b.id, b);
        obj[n] = O_BUILDING;
        objId[n] = b.id;
        for (int d : new int[]{3, 4, 5}) {
            int m = nb(n, d);
            obj[m] = O_BLOCK;
            objId[m] = b.id;
        }
        recomputeTerritory();
        int fn = nb(n, 1);
        Flag f = flagAt(fn);
        if (f == null) f = placeFlag(fn, pl);
        if (f == null) {
            // geht doch nicht: alles zurück
            buildings.remove(b.id);
            obj[n] = O_NONE;
            for (int d : new int[]{3, 4, 5}) obj[nb(n, d)] = O_NONE;
            recomputeTerritory();
            expoBack(sh);
            return;
        }
        b.flag = f.id;
        int[] cost = B_COST[B_HARBOR];
        for (int t = 0; t < cost.length; t++) {
            b.got[t] = cost[t];
            sh.cargo[t] -= Math.min(sh.cargo[t], cost[t]);
        }
        b.status = "Wartet auf Bauarbeiter (kommt mit dem Schiff)";
        sh.at = b.id;
        msg("Expedition gelandet! Hier entsteht ein neuer Hafen.", n, pl);
        ev(E_DONE, n);
        Building main = portForShip(sh);
        if (main != null && main != b) goTo(sh, main);
        else sh.state = SH_IDLE;
    }

    private void expoBack(Ship sh) {
        Building main = portForShip(sh);
        if (main != null) goTo(sh, main);
        else sh.state = SH_IDLE;
    }

    /** Gewässer, an dem ein Fischer arbeitet (-1 = keins) */
    public int hutLake(Building b) {
        if (b.lakeP1 == 0) {
            int best = -1, bd = 999;
            for (int m : around(b.node, B_WORK_RADIUS[B_FISH])) {
                if (terrain[m] != T_WATER) continue;
                int d = dist(m, b.node);
                if (d < bd) {
                    bd = d;
                    best = m;
                }
            }
            b.lakeP1 = best < 0 ? -1 : lakeOf(best) + 1;
        }
        return b.lakeP1 <= 0 ? -1 : b.lakeP1 - 1;
    }

    public Boat boatOn(int pl, int lake, boolean freeOnly) {
        if (boats == null || lake < 0) return null;
        for (Boat bt : boats) if (bt.player == pl && bt.lake == lake && (!freeOnly || bt.user == 0)) return bt;
        return null;
    }

    Boat boatById(int id) {
        if (boats == null) return null;
        for (Boat bt : boats) if (bt.id == id) return bt;
        return null;
    }

    /** Braucht dieses Fischerhaus ein Boot? (eins je Gewässer, das Haus mit der kleinsten Nummer bestellt) */
    boolean wantsBoat(Building b) {
        if (b.type != B_FISH || !b.done || b.stopped) return false;
        int lake = hutLake(b);
        if (lake < 0 || boatOn(b.player, lake, false) != null) return false;
        for (Building h : buildings.values()) {
            if (h.type != B_FISH || h.player != b.player || !h.done || hutLake(h) != lake) continue;
            if (h.stock.length > WARE_BOAT && h.stock[WARE_BOAT] + h.incoming[WARE_BOAT] > 0) return false;
            if (h.id < b.id && !h.stopped) return false;
        }
        return true;
    }

    int boatsWanted(int pl) {
        int n = 0;
        for (Building b : buildings.values()) if (b.player == pl && b.type == B_FISH && wantsBoat(b)) n++;
        return n;
    }

    int boatsMaking(int pl) {
        int n = 0;
        for (Building b : buildings.values()) if (b.player == pl && b.type == B_SAW && b.making == WARE_BOAT) n++;
        return n;
    }

    /** Angekommenes Boot ins Wasser lassen */
    private void launchBoat(Building b) {
        int lake = hutLake(b);
        if (lake < 0) return;
        int best = -1, bd = 999;
        for (int m : around(b.node, B_WORK_RADIUS[B_FISH] + 1)) {
            if (lakeOf(m) != lake) continue;
            boolean shore = false;
            for (int d = 0; d < 6; d++) {
                int k = nb(m, d);
                if (k >= 0 && passableTerrain(k) && obj[k] != O_BUILDING && obj[k] != O_BLOCK) shore = true;
            }
            int dd = dist(m, b.node);
            if (shore && dd < bd) {
                bd = dd;
                best = m;
            }
        }
        if (best < 0) return;
        Boat bt = new Boat();
        bt.id = newId();
        bt.node = bt.dock = best;
        bt.player = b.player;
        bt.lake = lake;
        boats.add(bt);
        b.stock[WARE_BOAT]--;
        msg("Fischer: Das Boot liegt im Wasser – jetzt kann er auch weiter draußen fischen", b.node, b.player);
        ev(E_SPLASH, best);
    }

    /** Fischfang mit dem Boot: liefert den Uferpunkt zum Einsteigen */
    private int boatTarget(Settler s, Building b) {
        int lake = hutLake(b);
        Boat bt = boatOn(b.player, lake, true);
        if (bt == null) return -1;
        int fishAt = -1, bd = 999;
        for (int m : around(bt.dock, 11)) {
            if (lakeOf(m) != lake || fish[m] <= 0 || reserved[m]) continue;
            int d = dist(m, bt.dock);
            if (d >= 2 && d < bd) {
                bd = d;
                fishAt = m;
            }
        }
        if (fishAt < 0) return -1;
        int shore = -1;
        for (int d = 0; d < 6; d++) {
            int k = nb(bt.dock, d);
            if (k >= 0 && passableTerrain(k) && obj[k] != O_BUILDING && obj[k] != O_BLOCK && obj[k] != O_FLAG) {
                shore = k;
                break;
            }
        }
        if (shore < 0) return -1;
        s.aux = fishAt;
        s.boat = bt.id;
        bt.user = s.id;
        return shore;
    }

    private void boardBoat(Settler s, Building b, Flag bf) {
        Boat bt = boatById(s.boat);
        if (bt == null) {
            s.boat = 0;
            disembark(s, b, bf);
            return;
        }
        int[] p = waterPath(bt.dock, s.aux, 16);
        if (p == null) {
            disembark(s, b, bf);
            return;
        }
        s.inBoat = true;
        s.node = bt.dock;
        setPath(s, p);
        s.state = S_BOAT_OUT;
        b.status = "Rudert hinaus";
        ev(E_SPLASH, bt.dock);
    }

    private void disembark(Settler s, Building b, Flag bf) {
        int shore = s.target;
        releaseBoat(s);
        if (shore < 0 || !passableTerrain(shore)) {
            shore = bf.node;
        } else reserved[shore] = false;
        s.node = shore;
        s.target = -1;
        int[] back = walkPath(shore, bf.node, 24);
        if (back == null) back = new int[]{bf.node};
        setPath(s, concat(back, b.node));
        s.state = S_OUT_BACK;
        b.status = "Kommt zurück";
    }

    void releaseBoat(Settler s) {
        if (s.boat != 0) {
            Boat bt = boatById(s.boat);
            if (bt != null) {
                bt.user = 0;
                bt.node = bt.dock;
            }
        }
        s.boat = 0;
        if (s.inBoat) {
            s.inBoat = false;
            if (terrain[s.node] == T_WATER) {
                for (int d = 0; d < 6; d++) {
                    int k = nb(s.node, d);
                    if (k >= 0 && passableTerrain(k)) {
                        s.node = k;
                        break;
                    }
                }
            }
        }
    }

    // ---------------- Militär ----------------

    /** Anwerben im Hauptquartier und Ausbildung mit Gold */
    private void military(float dt) {
        recruitT += dt;
        if (recruitT >= 6f) {
            recruitT = 0;
            for (int pl = 0; pl < players; pl++) {
                Building h = hqB(pl);
                if (h == null || pool(pl) <= 0) continue;
                if (h.stock[WARE_SWORD] > 0 && h.stock[WARE_SHIELD] > 0) {
                    h.stock[WARE_SWORD]--;
                    h.stock[WARE_SHIELD]--;
                    addPool(pl, -1);
                    putSoldier(pl, 0);
                    msg("Ein neuer Soldat ist ausgebildet (Schwert + Schild)", h.node, pl);
                }
            }
        }
        trainTick += dt;
        if (trainTick < 1f) return;
        float step = trainTick;
        trainTick = 0;
        for (Building b : buildings.values()) {
            if (!b.done || !isMilitary(b.type) || b.stopped || b.stock[WARE_GOLD] <= 0 && b.stock[WARE_COIN] <= 0) continue;
            Settler low = null;
            for (int id : sol(b)) {
                Settler x = settlers.get(id);
                if (x != null && x.state == S_INSIDE && x.home == b.id && x.rank < 4 && (low == null || x.rank < low.rank)) low = x;
            }
            if (low == null) continue;
            b.trainT += step;
            boolean coin = b.stock[WARE_COIN] > 0;
            if (b.trainT < (coin ? 10f : 20f)) continue;
            b.trainT = 0;
            if (coin) b.stock[WARE_COIN]--;
            else b.stock[WARE_GOLD]--;
            low.rank++;
            low.hp = maxHp(low.rank);
            ev(E_CLINK, b.node);
            if (low.rank == 4) msg("Ein Soldat in der " + B_NAMES[b.type] + " ist jetzt General!", b.node, b.player);
        }
    }

    /** Gebäude, aus denen Spieler pl gegen das Ziel angreifen kann */
    public ArrayList<Building> attackSources(Building t, int pl) {
        ArrayList<Building> out = new ArrayList<>();
        for (Building b : buildings.values()) {
            if (b.player != pl || !b.done) continue;
            if (!(isHq(b) || isMilitary(b.type) && b.occupied)) continue;
            if (dist(b.node, t.node) > ATTACK_RANGE) continue;
            out.add(b);
        }
        out.sort((x, y) -> dist(x.node, t.node) - dist(y.node, t.node));
        return out;
    }

    /** Wie viele Soldaten könnten angreifen? (jedes Gebäude behält einen) */
    public int attackersFor(Building t, int pl) {
        if (!canAttack(t, pl)) return 0;
        int n = 0;
        for (Building b : attackSources(t, pl)) n += Math.max(0, inside(b) - 1);
        return n;
    }

    public boolean canAttack(Building t, int pl) {
        if (t == null || !combat() || t.player == pl || !t.done) return false;
        if ((fallen & (1 << t.player)) != 0 || (fallen & (1 << pl)) != 0) return false;
        if (!(isHq(t) || isMilitary(t.type) && t.occupied)) return false;
        return exploredOf(pl)[t.node];
    }

    public boolean attack(int tid, int pl, int count) {
        Building t = buildings.get(tid);
        if (!canAttack(t, pl) || count <= 0) return false;
        Flag tf = flags.get(t.flag);
        int sent = 0;
        for (Building src : attackSources(t, pl)) {
            int spare = inside(src) - 1;
            while (spare > 0 && sent < count) {
                Settler a = null;
                if (isHq(src)) {
                    int rk = takeSoldier(pl, true);
                    if (rk < 0) break;
                    a = spawn(J_SOLDIER, null, pl);
                    a.rank = rk;
                    a.hp = maxHp(rk);
                    a.home = src.id;
                } else {
                    for (int id : sol(src)) {
                        Settler x = settlers.get(id);
                        if (x != null && x.state == S_INSIDE && x.home == src.id && (a == null || x.rank > a.rank)) a = x;
                    }
                    if (a == null) break;
                }
                a.node = src.node;
                int[] path = walkPath(src.node, tf.node, 45);
                if (path == null) {
                    if (isHq(src)) {
                        settlers.remove(a.id);
                        putSoldier(pl, a.rank);
                    }
                    spare = 0;
                    break;
                }
                a.visible = true;
                a.state = A_MARCH;
                a.atk = t.id;
                a.foe = 0;
                a.timer = 0;
                setPath(a, path);
                spare--;
                sent++;
            }
            if (sent >= count) break;
        }
        if (sent == 0) return false;
        msg("Angriff! " + sent + (sent == 1 ? " Soldat zieht" : " Soldaten ziehen") + " gegen " + (isHq(t) ? "das Hauptquartier" : "die " + B_NAMES[t.type]) + " von " + P_NAMES[t.player], t.node, pl);
        msg("Achtung! Spieler " + P_NAMES[pl] + " greift dein" + (isHq(t) ? " Hauptquartier" : "e " + B_NAMES[t.type]) + " an!", t.node, t.player);
        if (!msgs.isEmpty()) msgs.get(msgs.size() - 1).alarm = true;
        ev(E_HORN, t.node);
        return true;
    }

    private void soldierThink(Settler s, float dt) {
        switch (s.state) {
            case A_MARCH:
                s.state = A_WAIT;
                s.timer = 0;
                break;
            case A_WAIT:
                attackerWait(s, dt);
                break;
            case A_DEFEND: {
                Settler f = settlers.get(s.foe);
                if (f == null || f.state == A_DEAD) {
                    defenderBack(s);
                    break;
                }
                s.state = A_FIGHT;
                f.state = A_FIGHT;
                f.timer = 0.5f;
                break;
            }
            case A_FIGHT:
                if (s.atk != 0) duel(s, dt);
                else {
                    Settler f = settlers.get(s.foe);
                    if (f == null || f.state == A_DEAD) defenderBack(s);
                }
                break;
            case A_BACKIN: {
                Building h = buildings.get(s.home);
                if (h != null && h.player == s.player) {
                    if (isHq(h)) backHome(s);
                    else {
                        s.state = S_INSIDE;
                        s.visible = false;
                        s.node = h.node;
                    }
                } else walkHome(s, false);
                break;
            }
            case A_HOME: {
                Building h = buildings.get(s.home);
                s.atk = 0;
                s.foe = 0;
                if (h != null && h.player == s.player && h.done) {
                    if (isHq(h)) backHome(s);
                    else {
                        if (!sol(h).contains(s.id)) sol(h).add(s.id);
                        s.state = S_INSIDE;
                        s.visible = false;
                        s.node = h.node;
                    }
                } else walkHome(s, false);
                break;
            }
            case A_DEAD:
                s.timer -= dt;
                if (s.timer <= 0) settlers.remove(s.id);
                break;
            default:
                walkHome(s, false);
        }
    }

    private void attackerWait(Settler s, float dt) {
        Building t = buildings.get(s.atk);
        if (t == null || t.player == s.player || (fallen & (1 << t.player)) != 0) {
            if (t != null && t.player == s.player && isMilitary(t.type) && sol(t).size() < wantSol(t)) joinGarrison(s, t);
            else goBack(s);
            return;
        }
        if (s.foe != 0) {
            Settler f = settlers.get(s.foe);
            if (f != null && f.state != A_DEAD) return;
            s.foe = 0;
        }
        s.timer -= dt;
        if (s.timer > 0) return;
        s.timer = 0.4f;
        // kämpft schon ein Kamerad hier?
        for (Settler o : settlers.values())
            if (o != s && o.job == J_SOLDIER && o.atk == t.id && o.player == s.player && o.foe != 0 && o.state != A_DEAD) return;
        Flag tf = flags.get(t.flag);
        Settler d = null;
        if (isHq(t)) {
            int rk = takeSoldier(t.player, true);
            if (rk >= 0) {
                d = spawn(J_SOLDIER, null, t.player);
                d.rank = rk;
                d.hp = maxHp(rk);
            }
        } else {
            for (int id : sol(t)) {
                Settler x = settlers.get(id);
                if (x != null && x.state == S_INSIDE && x.home == t.id && (d == null || x.rank > d.rank)) d = x;
            }
        }
        if (d != null) {
            d.home = t.id;
            d.node = t.node;
            d.visible = true;
            d.atk = 0;
            d.foe = s.id;
            d.state = A_DEFEND;
            setPath(d, new int[]{tf.node});
            s.foe = d.id;
            return;
        }
        // ist noch ein Verteidiger draußen?
        for (Settler o : settlers.values())
            if (o.job == J_SOLDIER && o.player == t.player && o.home == t.id && o.atk == 0
                    && (o.state == A_DEFEND || o.state == A_FIGHT || o.state == A_BACKIN)) return;
        conquer(t, s);
    }

    private void duel(Settler s, float dt) {
        Settler d = settlers.get(s.foe);
        if (d == null || d.state == A_DEAD) {
            s.foe = 0;
            s.state = A_WAIT;
            s.timer = 0.8f;
            return;
        }
        s.timer -= dt;
        if (s.timer > 0) return;
        s.timer = 0.85f;
        Settler att = s.turn ? d : s, def = s.turn ? s : d;
        s.turn = !s.turn;
        att.swingT = time;
        float chance = Math.max(0.15f, Math.min(0.85f, 0.5f + 0.09f * (att.rank - def.rank)));
        ev(E_CLASH, s.node);
        if (rng.nextFloat() < chance) {
            def.hp--;
            def.hitT = time;
            if (def.hp <= 0) {
                kill(def);
                if (def == s) return;
                s.foe = 0;
                s.state = A_WAIT;
                s.timer = 1f;
            }
        }
    }

    private void kill(Settler x) {
        x.state = A_DEAD;
        x.timer = 3f;
        x.next = -1;
        x.path = null;
        x.foe = 0;
        x.visible = true;
        Building h = buildings.get(x.home);
        if (h != null && h.sol != null) h.sol.remove((Integer) x.id);
        ev(E_DIE, x.node);
    }

    private void defenderBack(Settler d) {
        d.foe = 0;
        Building h = buildings.get(d.home);
        if (h == null || h.player != d.player) {
            walkHome(d, false);
            return;
        }
        d.state = A_BACKIN;
        if (d.node == h.node) setPath(d, new int[0]);
        else setPath(d, new int[]{h.node});
    }

    private void goBack(Settler s) {
        s.foe = 0;
        s.atk = 0;
        Building h = buildings.get(s.home);
        if (h == null || h.player != s.player) {
            walkHome(s, false);
            return;
        }
        int[] p = walkPath(s.node, h.node, 50);
        if (p == null) {
            walkHome(s, false);
            return;
        }
        s.state = A_HOME;
        setPath(s, p);
    }

    private void joinGarrison(Settler s, Building t) {
        Building oh = buildings.get(s.home);
        if (oh != null && oh.sol != null) oh.sol.remove((Integer) s.id);
        s.home = t.id;
        sol(t).add(s.id);
        s.atk = 0;
        s.foe = 0;
        int[] p = walkPath(s.node, t.node, 8);
        s.state = A_HOME;
        setPath(s, p == null ? new int[0] : p);
    }

    private void conquer(Building t, Settler s) {
        int old = t.player;
        if (isHq(t)) {
            fallen |= 1 << old;
            if (winner == 0) winner = s.player + 1;
            if (ruins == null) ruins = new ArrayList<>();
            ruins.add(new float[]{t.node, time, 3});
            msg("Das Hauptquartier von " + P_NAMES[old] + " ist gefallen! " + P_NAMES[s.player] + " gewinnt.", t.node, -1);
            ev(E_FIRE, t.node);
            ev(E_DONE, -1);
            goBack(s);
            return;
        }
        Flag tf = flags.get(t.flag);
        if (tf != null) {
            for (int d = 0; d < 6; d++) {
                Road r = roads.get(tf.road[d]);
                if (r != null) removeRoad(r);
            }
            for (Ware w2 : tf.wares) loseWare(w2);
            tf.wares.clear();
            tf.player = s.player;
        }
        for (int id : new ArrayList<>(sol(t))) {
            Settler x = settlers.get(id);
            if (x != null && x.player != s.player && x.state != A_DEAD) walkHome(x, false);
        }
        sol(t).clear();
        java.util.Arrays.fill(t.stock, 0);
        java.util.Arrays.fill(t.incoming, 0);
        t.player = s.player;
        t.solWant = 0;
        t.solPref = 0;
        t.occupied = true;
        t.stopped = false;
        t.trainT = 0;
        t.prio = false;
        Building oh = buildings.get(s.home);
        if (oh != null && oh.sol != null) oh.sol.remove((Integer) s.id);
        s.home = t.id;
        s.atk = 0;
        s.foe = 0;
        s.state = S_INSIDE;
        s.visible = false;
        s.node = t.node;
        s.next = -1;
        sol(t).add(s.id);
        for (Settler o : new ArrayList<>(settlers.values())) {
            if (o == s || o.job != J_SOLDIER || o.player != s.player || o.atk != t.id || o.state != A_WAIT) continue;
            if (sol(t).size() < wantSol(t)) joinGarrison(o, t);
            else goBack(o);
        }
        t.status = "Erobert";
        msg("Du hast die " + B_NAMES[t.type] + " von " + P_NAMES[old] + " erobert!", t.node, s.player);
        msg("Deine " + B_NAMES[t.type] + " wurde von " + P_NAMES[s.player] + " erobert!", t.node, old);
        ev(E_LAND, t.node);
        nearestRule = true;
        recomputeTerritory();
        nearestRule = false;
        enforceBorders();
    }

    /** Späher zu einer Fahne schicken: er erkundet von dort aus die Gegend. */
    public boolean sendScout(int flagId, int pl) {
        Flag f = flags.get(flagId);
        if (f == null || f.player != pl) return false;
        Building h = hqB(pl);
        if (!canStaff(pl, J_SCOUT, null)) {
            msg("Kein Späher: es fehlen freie Siedler", f.node, pl);
            return false;
        }
        int[] p = pathToFlag(pl, f.id);
        if (p == null) {
            msg("Der Späher findet keinen Weg zu dieser Fahne" + (hasShip(pl) ? "" : " (auf eine Insel nur mit Schiff und Hafen)"), f.node, pl);
            return false;
        }
        takeWorker(pl, J_SCOUT);
        Settler s = spawn(J_SCOUT, p, pl);
        s.state = S_TO_SITE;
        s.aux = f.id;
        s.probes = 0;
        s.roam = true;
        return true;
    }

    private void roamScout(Settler s, float dt) {
        Flag f = flags.get(s.aux);
        if (f == null) {
            walkHome(s, false);
            return;
        }
        switch (s.state) {
            case S_TO_SITE:
            case S_WORK: {
                if (s.state == S_WORK) {
                    s.timer -= dt;
                    s.workPhase += dt;
                    if (s.timer > 0) return;
                }
                if (s.probes >= SCOUT_TRIPS) {
                    int[] back = walkPath(s.node, f.node, 24);
                    if (back == null) {
                        walkHome(s, false);
                        return;
                    }
                    setPath(s, back);
                    s.state = S_OUT_BACK;
                    return;
                }
                boolean[] ex = exploredOf(s.player);
                int best = -1, bestScore = -1;
                for (int k = 0; k < 30; k++) {
                    int m = walkDir(f.node, rng.nextInt(6), 5 + rng.nextInt(10));
                    if (m < 0 || m == s.node || !passableTerrain(m) || obj[m] == O_BUILDING || obj[m] == O_BLOCK) continue;
                    int sc = 0;
                    for (int q : around(m, 3)) if (!ex[q]) sc++;
                    if (sc > bestScore) {
                        bestScore = sc;
                        best = m;
                    }
                }
                s.probes++;
                int[] p = best < 0 ? null : walkPath(s.node, best, 26);
                if (p == null || p.length == 0) {
                    s.state = S_WORK;
                    s.timer = 0.5f;
                    return;
                }
                s.target = best;
                setPath(s, p);
                s.state = S_OUT_GO;
                return;
            }
            case S_OUT_GO:
                reveal(s.node, 4, s.player);
                s.state = S_WORK;
                s.timer = 2.5f;
                s.workPhase = 0;
                return;
            case S_OUT_BACK: {
                Building h = hqB(s.player);
                int[] p = netPath(f.id, h.flag);
                if (p == null) {
                    walkHome(s, false);
                    return;
                }
                s.roam = false;
                s.state = S_RETURN;
                setPath(s, concat(p, h.node));
                return;
            }
            default:
                walkHome(s, false);
        }
    }

    private void requests() {
        for (Building b : buildings.values()) {
            if (isHq(b)) continue;
            int pl = b.player;
            if (!b.done && b.builder < 0) {
                int[] p = pathFromHq(b);
                if (p == null && b.expo) p = new int[]{b.node, b.node};
                if (p == null) { b.status = "Kein Weg zum Hauptquartier"; continue; }
                if (!canStaff(pl, J_BUILDER, b)) continue;
                takeWorker(pl, J_BUILDER);
                Settler s = spawn(J_BUILDER, p, pl);
                s.state = S_TO_SITE;
                s.home = b.id;
                b.builder = s.id;
                b.status = "Bauarbeiter kommt";
            } else if (b.done && isMilitary(b.type)) {
                ArrayList<Integer> sl = sol(b);
                for (int i = sl.size() - 1; i >= 0; i--) {
                    Settler x = settlers.get(sl.get(i));
                    if (x == null || x.player != pl || x.state == A_DEAD) sl.remove(i);
                }
                int want = wantSol(b), pref = prefOf(b);
                // wer drin ist (nicht unterwegs oder beim Angriff)
                ArrayList<Settler> inside = new ArrayList<>();
                for (int id : sl) {
                    Settler x = settlers.get(id);
                    if (x != null && x.state == S_INSIDE && x.home == b.id) inside.add(x);
                }
                if (sl.size() > want) {
                    // zu viele: alle überzähligen auf einmal zurück (mindestens einer bleibt)
                    inside.sort((x, y) -> pref == 2 ? y.rank - x.rank : x.rank - y.rank);
                    int extra = sl.size() - want;
                    for (Settler x : inside) {
                        if (extra <= 0 || sol(b).size() <= 1) break;
                        sendSoldierHome(b, x);
                        extra--;
                    }
                    continue;
                }
                if (!beingAttacked(b)) swapSoldiers(b, pl, inside, pref);
                if (sl.size() >= want) continue;
                int keep = combat() && !sl.isEmpty() ? 2 : 0;
                if (soldiers(pl) <= keep) {
                    if (sl.isEmpty()) b.status = "Keine Soldaten frei";
                    else if (keep > 0) b.status = "Besetzt – 2 Soldaten bleiben als Wache im Hauptquartier";
                    continue;
                }
                int[] p = pathFromHq(b);
                if (p == null) { b.status = "Kein Weg zum Hauptquartier"; continue; }
                // alle fehlenden auf einmal losschicken
                while (sl.size() < want && soldiers(pl) > keep) {
                    int rk = takeSoldier(pl, pref == 1);
                    Settler s = spawn(J_SOLDIER, p, pl);
                    s.rank = rk;
                    s.hp = maxHp(rk);
                    s.state = S_TO_SITE;
                    s.home = b.id;
                    sl.add(s.id);
                }
                if (!b.occupied) b.status = "Soldaten sind unterwegs";
            } else if (b.done && b.worker < 0) {
                int job = jobFor(b.type);
                if (job < 0) continue;
                int[] p = pathFromHq(b);
                if (p == null) { b.status = "Kein Weg zum Hauptquartier"; continue; }
                if (job == J_SOLDIER) {
                    if (soldiers(pl) <= 0) {
                        b.status = "Keine Soldaten frei";
                        continue;
                    }
                    addSoldiers(pl, -1);
                } else {
                    if (!canStaff(pl, job, b)) continue;
                    takeWorker(pl, job);
                }
                Settler s = spawn(job, p, pl);
                s.state = S_TO_SITE;
                s.home = b.id;
                b.worker = s.id;
                b.status = J_NAMES[job] + " ist unterwegs";
            }
        }
        for (Road r : roads.values()) {
            int pl = r.player;
            boolean needHelper = (r.level >= 2 || r.level >= 1 && donkeys(pl) > 0) && (r.helper == 0 || !settlers.containsKey(r.helper)) && r.carrier >= 0;
            boolean useDonkey = needHelper && donkeys(pl) > 0;
            Building h = hqB(pl);
            if ((r.carrier >= 0 && !needHelper) || !useDonkey && (pool(pl) <= 0 || needHelper && r.level < 2) || h == null) continue;
            int mid = r.path.length / 2;
            if (needHelper && mid > 1) mid--;
            int[] p = null;
            ArrayList<Building> from = new ArrayList<>();
            from.add(h);
            if (hasShip(pl))
                for (Building hb : buildings.values()) if (hb.player == pl && hb.type == B_HARBOR && hb.done) from.add(hb);
            for (Building o : from) {
                int[] pa = netPath(o.flag, r.a);
                if (pa != null) {
                    p = pa;
                    for (int k = 1; k <= mid; k++) p = concat(p, r.path[k]);
                } else {
                    int[] pb = netPath(o.flag, r.b);
                    if (pb != null) {
                        p = pb;
                        for (int k = r.path.length - 2; k >= mid; k--) p = concat(p, r.path[k]);
                    }
                }
                if (p != null) {
                    // Träger für eine Insel: geht im Hafen an Land
                    if (o != h) p = concat(new int[]{o.node}, p);
                    break;
                }
            }
            if (p == null) continue;
            Settler s = spawn(J_CARRIER, p, pl);
            s.state = C_GO;
            s.home = r.id;
            s.ridx = mid;
            if (needHelper) {
                r.helper = s.id;
                s.helper = true;
            } else r.carrier = s.id;
            if (useDonkey) {
                s.donkey = true;
                addDonkeys(pl, -1);
            } else addPool(pl, -1);
            roadVer++; // Wege mit Träger werden bevorzugt
        }
    }

    private void noPool(int pl) {
        float last = pl == 0 ? noPoolT : noPoolT1;
        if (time - last > 120f || last == 0) {
            if (pl == 0) noPoolT = time;
            else noPoolT1 = time;
            msg("Keine freien Siedler mehr – es kommen alle 20 Sekunden neue dazu", hqB(pl).node, pl);
        }
    }

    private void demand() {
        for (int pl = 0; pl < players; pl++) demand(pl);
    }

    private void demand(int pl) {
        ArrayList<Building> stores = new ArrayList<>(), cons = new ArrayList<>();
        for (Building b : buildings.values()) {
            if (b.player != pl) continue;
            if (isStorage(b)) {
                stores.add(b);
                if (b.type == B_HARBOR && (b.hPull != null || b.expoOrder)) cons.add(b);
            } else cons.add(b);
        }
        if (cons.isEmpty()) return;
        for (Building st : stores) {
            Flag sf = flags.get(st.flag);
            if (sf == null) continue;
            Route rt = dijkstra(sf.id);
            // bis zu 3 Waren je Runde; abwechselnd zuerst Baustellen, dann Betriebe
            for (int k = 0; k < 3 && sf.wares.size() < FLAG_CAP; k++) {
                boolean sitesFirst = ((demandRR + k) & 1) == 0;
                int[] order = {0, sitesFirst ? 1 : 2, sitesFirst ? 2 : 1};
                boolean sent = false;
                for (int cls : order) {
                    if (sendOne(st, sf, rt, cons, cls, stores.size() > 1)) {
                        sent = true;
                        break;
                    }
                }
                if (!sent) break;
            }
        }
        demandRR++;
    }

    /** Eine Ware an das nächste Gebäude der Klasse schicken (0 = „zuerst bauen“, 1 = Baustelle, 2 = Betrieb), reihum */
    private boolean sendOne(Building st, Flag sf, Route rt, ArrayList<Building> cons, int cls, boolean manyStores) {
        int n = cons.size();
        for (int i = 0; i < n; i++) {
            int idx = (demandPos + i) % n;
            Building b = cons.get(idx);
            if (b == st) continue;
            // wird übers Wasser aus einem Hafen beliefert: nicht den langen Fußweg schicken
            if (b.portP1 > 0 && st.id != b.portP1 - 1 && viaShip(b)) continue;
            boolean port = b.type == B_HARBOR;
            int c = port ? 1 : !b.done ? (b.prio ? 0 : 1) : 2;
            if (c != cls || !rt.dist.containsKey(b.flag)) continue;
            for (int t = 0; t < NWARES; t++) {
                if (st.stock[t] <= 0 || deficit(b, t) <= 0) continue;
                // für die Expedition zurückgelegt
                if (st.type == B_HARBOR && st.expoOrder && t < B_COST[B_HARBOR].length && st.stock[t] <= B_COST[B_HARBOR][t]) continue;
                Flag bf = flags.get(b.flag);
                if (port ? st.type == B_HARBOR : manyStores && nearestStorage(bf, t) != st.id) continue;
                st.stock[t]--;
                Ware w = new Ware();
                w.type = t;
                w.dest = b.id;
                b.incoming[t]++;
                w.flag = sf.id;
                sf.wares.add(w);
                route(w, sf);
                demandPos = (idx + 1) % n;
                return true;
            }
        }
        return false;
    }

    /** Alle 4 Sekunden: Stau zählen und wartende Waren neu schicken (Umwege) */
    private void congestion() {
        for (Road r : roads.values()) r.load = 0;
        for (Flag f : flags.values())
            for (Ware w : f.wares) {
                Road r = roads.get(w.next);
                if (r != null && w.res < 0) r.load++;
            }
        for (Settler s : settlers.values())
            if (s.job == J_CARRIER && s.state == C_DROPWAIT) {
                Road r = roads.get(s.home);
                if (r != null) r.load += 4;
            }
        congVer++;
        for (Flag f : flags.values())
            for (Ware w : f.wares) {
                if (w.res >= 0) continue;
                Building d = buildings.get(w.dest);
                if (d == null || d.flag == f.id) continue;
                int nr = firstRoad(f.id, d.flag);
                if (nr >= 0) w.next = nr;
            }
    }

    // ---------------- Simulation ----------------

    public void update(float dt) {
        time += dt;
        steps++;
        poolT += dt;
        if (poolT >= 20f) {
            poolT = 0;
            for (int pl = 0; pl < players; pl++) {
                int max = poolMax(pl);
                if (pool(pl) < max) {
                    addPool(pl, Math.min(max - pool(pl), newSettlers(pl)));
                    if (pool(pl) >= max) {
                        float last = pl == 0 ? sixT0 : sixT1;
                        if (time - last > 300f || last == 0) {
                            if (pl == 0) sixT0 = time;
                            else sixT1 = time;
                            msg(max == POOL_MAX ? "Six-seven! Das Lager ist voll – 67 freie Siedler" : "Das Lager ist voll – " + max + " freie Siedler", hqB(pl).node, pl);
                        }
                    }
                }
            }
        }
        if (mode == 2 && winner == 0) {
            goalT += dt;
            if (goalT >= 1f) {
                goalT = 0;
                for (int pl = 0; pl < players; pl++) {
                    if (goalProgress(pl) >= goalValue) {
                        winner = pl + 1;
                        msg("Spieler " + P_NAMES[pl] + " hat das Ziel erreicht und gewinnt!", hqB(pl).node, -1);
                        ev(E_DONE, -1);
                        break;
                    }
                }
            }
        }
        requestT += dt;
        if (requestT >= 1f) {
            requestT = 0;
            requests();
        }
        military(dt);
        if (ai > 0 && players > 1 && (fallen & 2) == 0) {
            if (brain == null) brain = new Ai(1);
            brain.tick(this, dt);
        }
        if (mission > 0 && !missionWon) {
            missionT += dt;
            if (missionT >= 3f) {
                missionT = 0;
                if (Missions.done(this, mission - 1)) {
                    missionWon = true;
                    missionWonT = time;
                    msg("Mission geschafft: " + Missions.LIST[mission - 1].name + "!", hqB(0).node, 0);
                }
            }
        }
        zoneT += dt;
        if (zoneT >= 3f) {
            zoneT = 0;
            for (Building b : buildings.values()) if (isMilitary(b.type) && b.done) b.zone = zoneFor(b);
        }
        if (players > 1) archers(dt);
        clearStores(dt);
        shipT += dt;
        if (shipT >= 2f) {
            shipT = 0;
            shipPlan();
        }
        if (ships != null) for (Ship sh : new ArrayList<>(ships)) sail(sh, dt);
        congT += dt;
        if (congT >= 4f) {
            congT = 0;
            congestion();
        }
        demandT += dt;
        if (demandT >= 0.5f) {
            demandT = 0;
            demand();
        }
        rerouteT += dt;
        if (rerouteT >= 2f) {
            rerouteT = 0;
            for (Flag f : flags.values())
                for (Ware w : new ArrayList<>(f.wares))
                    if (w.next < 0 || !roads.containsKey(w.next)) {
                        if (w.res < 0) route(w, f);
                    }
        }
        int sea = season();
        if (sea != lastSeason) {
            if (lastSeason >= 0)
                for (int pl = 0; pl < players; pl++)
                    msg(sea == 3 ? "Der Winter kommt: Felder und Bäume wachsen nicht, Fischer fangen langsamer. Leg Vorräte an!"
                            : "Jetzt ist " + SEASONS[sea] + ".", hqB(pl).node, pl);
            lastSeason = sea;
        }
        growTick += dt;
        if (growTick >= 1f && winter()) growTick = 0;
        if (growTick >= 1f) {
            for (int n = 0; n < N; n++) {
                if (obj[n] == O_TREE && objVal[n] < 3) {
                    growT[n] += growTick;
                    if (growT[n] >= TREE_GROW) {
                        growT[n] = 0;
                        objVal[n]++;
                    }
                } else if (obj[n] == O_FIELD && objVal[n] < 3) {
                    growT[n] += growTick;
                    if (growT[n] >= FIELD_GROW) {
                        growT[n] = 0;
                        objVal[n]++;
                    }
                }
                if (sign[n] != 0 && sign[n] != 10 && time - signT[n] > SIGN_TIME) sign[n] = 0;
            }
            growTick = 0;
        }
        statT += dt;
        if (statT >= 30f || stats.isEmpty()) {
            statT = 0;
            for (int pl = 0; pl < players; pl++) {
                Building h = hqB(pl);
                ArrayList<int[]> st = statsOf(pl);
                st.add(new int[]{(int) time, h.stock[0], h.stock[1], h.stock[2], landCount[pl], people(pl)});
                if (st.size() > 480) {
                    // ältere Hälfte ausdünnen
                    ArrayList<int[]> n = new ArrayList<>();
                    for (int i = 0; i < st.size(); i++) if (i % 2 == 0 || i >= st.size() / 2) n.add(st.get(i));
                    if (pl == 0) stats = n;
                    else stats1 = n;
                }
            }
        }
        for (Building b : buildings.values()) {
            if (!b.done || !hasUtil(b.type)) continue;
            Settler wk = settlers.get(b.worker);
            if (wk == null || wk.state == S_TO_SITE || b.stopped) continue;
            float target = b.problem ? 0f : 1f;
            b.util += (target - b.util) * dt / 90f;
        }
        for (Road r : roads.values()) {
            r.traffic *= (1f - dt / 300f);
        }
        for (int i = falls.size() - 1; i >= 0; i--) if (time - falls.get(i)[1] > 3f) falls.remove(i);
        animalsTick(dt);
        crittersTick(dt);
        for (Settler s : new ArrayList<>(settlers.values())) {
            if (!settlers.containsKey(s.id)) continue;
            if (s.pause > 0) {
                s.pause -= dt;
                continue;
            }
            if (s.walking()) {
                s.prog += dt / s.stepTime;
                if (s.prog >= 1f) {
                    s.node = s.next;
                    s.pi++;
                    s.prog = 0;
                    if (s.job == J_SCOUT && s.visible) reveal(s.node, 2, s.player);
                    if (s.sad && s.pi % 3 == 1) ev(E_SOB, s.node);
                    if (s.pi < s.path.length) {
                        s.next = s.path[s.pi];
                        s.stepTime = stepTime(s, s.node, s.next);
                    } else s.next = -1;
                }
                if (s.walking()) continue;
            }
            think(s, dt);
        }
    }

    /** nächstes eigenes Lager (für Geschenke) */
    Building nearestStore(int pl, int n) {
        Building best = null;
        int bd = Integer.MAX_VALUE;
        for (Building b : buildings.values())
            if (b.player == pl && b.done && isStorage(b)) {
                int d = dist(b.node, n);
                if (d < bd || d == bd && best != null && b.id < best.id) {
                    bd = d;
                    best = b;
                }
            }
        return best;
    }

    private int crand(int bound) {
        critterRng = critterRng * 6364136223846793005L + 1442695040888963407L;
        return (int) ((critterRng >>> 33) % bound);
    }

    private boolean critterOk(int kind, int n) {
        if (n < 0) return false;
        switch (kind) {
            case K_NESSIE: {
                if (terrain[n] != T_WATER) return false;
                for (int d = 0; d < 6; d++) {
                    int m = nb(n, d);
                    if (m < 0 || terrain[m] != T_WATER) return false;
                }
                return true;
            }
            case K_YETI:
                return terrain[n] == T_MOUNTAIN;
            case K_UFO:
                return true;
            default:
                return terrain[n] == T_SAND && obj[n] == O_NONE;
        }
    }

    /** Ab und zu taucht etwas Seltsames auf */
    private void crittersTick(float dt) {
        if (critters == null) return;
        critterT += dt;
        if (critterT >= 30f) {
            critterT = 0;
            for (int kind = 1; kind < NK; kind++) {
                boolean have = false;
                for (Critter k : critters) if (k.kind == kind) have = true;
                if (have) continue;
                int chance = kind == K_NESSIE ? 40 : kind == K_YETI ? 24 : kind == K_UFO ? 50 : 30;
                if (kind == K_YETI && !winter()) continue;
                if ((kind == K_UFO || kind == K_MUMMY) && mapType != MT_SAHARA) continue;
                if (crand(chance) != 0) continue;
                spawnCritter(kind);
            }
        }
        for (java.util.Iterator<Critter> it = critters.iterator(); it.hasNext(); ) {
            Critter k = it.next();
            k.age += dt;
            if (k.age >= k.life) {
                it.remove();
                continue;
            }
            if (k.caught) continue;
            if (k.next >= 0) {
                k.prog += dt / k.stepTime;
                if (k.prog >= 1f) {
                    k.node = k.next;
                    k.next = -1;
                    k.prog = 0;
                    k.timer = k.kind == K_UFO ? 0 : 1f + crand(30) / 10f;
                }
                continue;
            }
            k.timer -= dt;
            if (k.timer > 0) continue;
            int m = k.kind == K_UFO ? nb(k.node, (k.id & 1) == 0 ? 0 : 3) : nb(k.node, crand(6));
            if (critterOk(k.kind, m)) k.next = m;
            else if (k.kind == K_UFO) k.life = Math.min(k.life, k.age + 2f);
            else k.timer = 0.6f;
        }
    }

    /** Gewässer berührt den Kartenrand? (dann ist es Meer, kein See) */
    private boolean lakeAtEdge(int lk) {
        for (int x = 0; x < W; x++) if (lakeOf(x) == lk || lakeOf((H - 1) * W + x) == lk) return true;
        for (int y = 0; y < H; y++) if (lakeOf(y * W) == lk || lakeOf(y * W + W - 1) == lk) return true;
        return false;
    }

    private void spawnCritter(int kind) {
        int n = -1;
        if (kind == K_MUMMY && pyramids != null && pyramids.length > 0) {
            int py = pyramids[crand(pyramids.length)];
            for (int m : around(py, 3)) if (n < 0 && dist(m, py) >= 2 && critterOk(kind, m)) n = m;
        }
        if (kind == K_UFO) n = (H / 4 + crand(H / 2)) * W + ((critterRng & 1) == 0 ? 2 : W - 3);
        for (int tries = 0; n < 0 && tries < 400; tries++) {
            int m = crand(N);
            if (!critterOk(kind, m)) continue;
            if (kind == K_NESSIE) {
                int lk = lakeOf(m);
                if (lk < 0 || lakeSize(lk) < 25 || lakeSize(lk) > N / 6 || lakeAtEdge(lk)) continue;
            }
            n = m;
        }
        if (n < 0) return;
        Critter k = new Critter();
        k.id = nextId++;
        k.kind = kind;
        k.node = n;
        k.life = kind == K_NESSIE ? 25f : kind == K_UFO ? 9999f : 40f;
        k.stepTime = kind == K_NESSIE ? 2.4f : kind == K_YETI ? 1.8f : kind == K_UFO ? 0.35f : 2.6f;
        k.timer = 1.5f;
        critters.add(k);
        if (kind == K_NESSIE) ev(E_SPLASH, n);
    }

    private void animalsTick(float dt) {
        if (animals == null) return;
        animalT += dt;
        if (animalT >= 12f) {
            animalT = 0;
            int cap = animalCap(45);
            if (animals.size() < cap) spawnAnimal(null);
            if (animals.size() < cap / 2) spawnAnimal(null);
            if (animals.size() < cap / 2 && N > 10000) spawnAnimal(null);
        }
        for (Animal a : animals) {
            if (a.next >= 0) {
                a.prog += dt / a.stepTime;
                if (a.prog >= 1f) {
                    a.node = a.next;
                    a.next = -1;
                    a.prog = 0;
                    a.timer = 1.5f + rng.nextFloat() * 5f;
                }
                continue;
            }
            if (a.reserved) continue;
            a.timer -= dt;
            if (a.timer <= 0) {
                int m = nb(a.node, rng.nextInt(6));
                if (animalOk(m)) {
                    a.next = m;
                    a.stepTime = 1.1f + rng.nextFloat() * 0.7f;
                } else a.timer = 1f;
            }
        }
    }

    private void think(Settler s, float dt) {
        if (s.job == J_CARRIER) {
            Road r = roads.get(s.home);
            if (r == null) {
                settlers.remove(s.id);
                addPool(s.player, 1);
                return;
            }
            carrier(s, r);
            return;
        }
        if (s.state == S_RETURN) {
            backHome(s);
            return;
        }
        if (s.job == J_GEOLOGIST) {
            geologist(s, dt);
            return;
        }
        if (s.job == J_SCOUT && s.roam) {
            roamScout(s, dt);
            return;
        }
        if (s.job == J_SOLDIER && s.state >= A_MARCH) {
            soldierThink(s, dt);
            return;
        }
        Building b = buildings.get(s.home);
        if (b == null || b.player != s.player) {
            dismiss(s);
            return;
        }
        Flag bf = flags.get(b.flag);
        switch (s.state) {
            case S_TO_SITE:
                if (s.job == J_BUILDER) {
                    s.state = S_BUILD;
                    b.status = "Wird gebaut";
                } else {
                    s.visible = false;
                    s.state = S_INSIDE;
                    s.timer = 2f;
                    if (s.job == J_SOLDIER) {
                        if (!b.occupied) {
                            b.occupied = true;
                            b.status = "Besetzt – das Land wächst";
                            recomputeTerritory();
                            if (combat()) enforceBorders();
                            msg(B_NAMES[b.type] + " besetzt – dein Land ist gewachsen", b.node, b.player);
                            ev(E_LAND, b.node);
                        } else b.status = "Besetzt";
                    } else b.status = "Arbeitet";
                }
                break;
            case S_BUILD: {
                int total = b.totalCost();
                int have = 0;
                for (int g : b.got) have += g;
                if (b.used < have) {
                    b.buildT += dt;
                    b.status = "Wird gebaut";
                    float ph = s.workPhase;
                    s.workPhase += dt * s.tempo();
                    if ((int) (ph / 0.5f) != (int) (s.workPhase / 0.5f)) ev(E_HAMMER, b.node);
                    if (b.buildT >= BUILD_PER_MAT) {
                        b.buildT = 0;
                        b.used++;
                    }
                } else b.status = "Wartet auf Baumaterial";
                if (b.used >= total) {
                    b.done = true;
                    b.builder = -1;
                    if (b.type == B_HARBOR) {
                        b.occupied = true;
                        recomputeTerritory();
                    }
                    b.status = "Fertig";
                    msg(B_NAMES[b.type] + " ist fertig gebaut", b.node, b.player);
                    ev(E_DONE, b.node);
                    sendHome(s, b);
                }
                break;
            }
            case S_INSIDE: {
                if (s.job == J_SOLDIER) {
                    if (s.hp < maxHp(s.rank)) {
                        s.workPhase += dt;
                        if (s.workPhase >= 5f) {
                            s.workPhase = 0;
                            s.hp++;
                        }
                    }
                    break;
                }
                s.timer -= dt;
                if (s.timer > 0) break;
                if (b.stopped) {
                    b.status = "Angehalten";
                    s.timer = 1f;
                    break;
                }
                if (isProducer(b.type)) {
                    startProduce(s, b);
                    break;
                }
                if (b.type == B_FISH && b.stock[WARE_BOAT] > 0) launchBoat(b);
                int tgt = findTarget(s, b);
                if (tgt == -2) {
                    b.status = "Wartet, bis das Getreide reif ist";
                    b.problem = false;
                    s.timer = 3f;
                    break;
                }
                if (tgt < 0) {
                    b.status = noTargetText(s.job);
                    b.problem = true;
                    if ((b.noticed & 1) == 0 && (b.noticeT == 0 || time - b.noticeT > 300f)) {
                        b.noticed |= 1;
                        b.noticeT = time;
                        msg(B_NAMES[b.type] + ": " + b.status, b.node, b.player);
                    }
                    s.timer = 4f;
                    break;
                }
                b.problem = false;
                b.noticed &= ~1;
                int[] p = walkPath(bf.node, tgt, B_WORK_RADIUS[b.type] + 4);
                if (p == null) {
                    if (s.job == J_HUNTER) releaseAnimal(s.aux);
                    else reserved[tgt] = true; // unerreichbar, nicht wieder probieren
                    releaseBoat(s);
                    s.timer = 1f;
                    break;
                }
                if (s.job != J_HUNTER && s.job != J_SCOUT) reserved[tgt] = true;
                s.target = tgt;
                s.visible = true;
                s.node = b.node;
                s.tripBack = null;
                setPath(s, concat(new int[]{bf.node}, p));
                s.state = S_OUT_GO;
                b.status = goText(s);
                break;
            }
            case S_OUT_GO:
                if (s.boat != 0) {
                    boardBoat(s, b, bf);
                    break;
                }
                s.state = S_WORK;
                s.timer = workTime(s) / s.tempo();
                s.workPhase = 0;
                b.status = workText(s);
                if (s.job == J_FISHER) ev(E_SPLASH, s.node);
                if (s.job == J_SCOUT) reveal(s.node, 4, s.player);
                break;
            case S_WORK: {
                s.timer -= dt;
                float ph = s.workPhase;
                s.workPhase += dt * s.tempo();
                int evt = s.job == J_WOODCUTTER ? E_CHOP : s.job == J_MASON ? E_CLINK : s.job == J_FORESTER ? E_DIG
                        : s.job == J_FARMER ? E_SWISH : -1;
                float iv = s.job == J_WOODCUTTER ? 0.75f : s.job == J_MASON ? 0.85f : s.job == J_FARMER ? 0.9f : 1.1f;
                if (evt > 0 && s.timer > 0.3f && (int) (ph / iv) != (int) (s.workPhase / iv)) ev(evt, s.target);
                if (s.job == J_HUNTER && ph < 1.3f && s.workPhase >= 1.3f) ev(E_BOW, s.node);
                if (s.timer > 0) break;
                finishWork(s, b);
                if (s.boat != 0) {
                    // zweiter Fisch aus dem Netz, dann zurückrudern
                    if (s.aux >= 0 && s.aux < N && fish[s.aux] > 0 && s.carryType == WARE_FISH) {
                        fish[s.aux]--;
                        s.bonus = 1;
                    }
                    Boat bt = boatById(s.boat);
                    int[] wp = bt == null ? null : waterPath(s.node, bt.dock, 20);
                    if (wp == null) {
                        disembark(s, b, bf);
                        break;
                    }
                    setPath(s, wp);
                    s.state = S_BOAT_BACK;
                    b.status = "Rudert zurück";
                    break;
                }
                reserved[s.target] = false;
                s.target = -1;
                int[] back = walkPath(s.node, bf.node, 24);
                if (back == null) back = new int[]{bf.node};
                setPath(s, concat(back, b.node));
                s.state = S_OUT_BACK;
                b.status = "Kommt zurück";
                break;
            }
            case S_BOAT_OUT:
                s.state = S_WORK;
                s.timer = 10f / s.tempo();
                s.workPhase = 0;
                b.status = "Wirft das Netz aus";
                ev(E_SPLASH, s.node);
                break;
            case S_BOAT_BACK:
                disembark(s, b, bf);
                break;
            case S_OUT_BACK:
                s.visible = false;
                if (s.carryType >= 0) s.state = S_DELIVER;
                else {
                    s.state = S_INSIDE;
                    s.timer = (s.job == J_SCOUT ? 6f : 5f) / s.tempo();
                }
                break;
            case S_SAW: {
                s.timer -= dt;
                float ph = s.workPhase;
                s.workPhase += dt;
                if (s.timer > 0.5f) {
                    if (b.type == B_SAW && (int) (ph / 2f) != (int) (s.workPhase / 2f)) ev(E_SAW, b.node);
                    if (isMine(b.type) && (int) (ph / 0.9f) != (int) (s.workPhase / 0.9f)) ev(E_CLINK, b.node);
                    if ((b.type == B_TOOLS || b.type == B_ARMORY) && (int) (ph / 0.6f) != (int) (s.workPhase / 0.6f)) ev(E_HAMMER, b.node);
                    if (b.type == B_PIGS && (int) (ph / 5f) != (int) (s.workPhase / 5f)) ev(E_OINK, b.node);
                }
                if (s.timer > 0) break;
                int out = RECIPE_OUT[b.type];
                if (out == -2) out = b.making;
                if (out == -3) out = b.produced % 2 == 0 ? WARE_SWORD : WARE_SHIELD;
                if (out == -5) {
                    // Katapult: Stein auf das nächste feindliche Militärgebäude
                    b.produced++;
                    Building tg = catapultTarget(b);
                    if (tg != null) {
                        boolean hit = rng.nextFloat() < 0.7f;
                        if (shots == null) shots = new ArrayList<>();
                        shots.add(new float[]{b.node, tg.node, time, hit ? 1 : 0});
                        ev(E_CLINK, b.node);
                        if (hit) catapultHit(b, tg);
                    }
                    out = -1;
                }
                if (out == -6) {
                    // Wirtshaus: die Leute feiern – Betriebe im Umkreis arbeiten schneller
                    b.produced++;
                    b.innUntil = Math.max(b.innUntil, time) + 60f;
                    if (b.innUntil > time + 180f) b.innUntil = time + 180f;
                    out = -1;
                }
                if (out == -7) {
                    b.produced++;
                    addDonkeys(b.player, 1);
                    if (donkeys(b.player) == 1) msg("Der erste Esel ist da! Er hilft auf vollen Wegen beim Tragen.", b.node, b.player);
                    out = -1;
                }
                if (out == -8) {
                    b.produced++;
                    out = b.making >= 0 && b.making < NWARES ? b.making : -1;
                }
                if (out == -4) {
                    // Werft: ein Stück Schiff mehr
                    b.produced++;
                    b.shipProg++;
                    if (b.shipProg >= SHIP_BOARDS) {
                        if (launchShip(b)) b.shipProg = 0;
                        else b.shipProg = SHIP_BOARDS - 1;
                    }
                    out = -1;
                }
                if (b.type == B_SAW && b.making == WARE_BOAT) {
                    out = WARE_BOAT;
                    b.making = -1;
                }
                if (isMine(b.type) && s.target >= 0 && resAmt[s.target] > 0) resAmt[s.target]--;
                s.target = -1;
                if (out >= 0) {
                    s.carryType = out;
                    s.state = S_DELIVER;
                } else s.state = S_INSIDE;
                break;
            }
            case S_DELIVER:
                if (bf.wares.size() < FLAG_CAP) {
                    addProduct(bf, s.carryType);
                    b.produced++;
                    s.carryType = -1;
                    if (s.bonus > 0) {
                        s.bonus--;
                        s.carryType = WARE_FISH;
                        ev(E_DROP, bf.node);
                        break;
                    }
                    s.state = S_INSIDE;
                    s.timer = (isProducer(b.type) ? 1f : 5f) / s.tempo();
                    b.status = "Ruht sich aus";
                    b.problem = false;
                    ev(E_DROP, bf.node);
                } else {
                    b.status = "Fahne ist voll – es fehlen Träger oder Wege";
                    b.problem = true;
                }
                break;
        }
    }

    // ---------------- Arbeit im Haus ----------------

    private String missingInput(Building b) {
        if (b.type == B_INN) {
            if (b.stock[WARE_BEER] <= 0) return "Bier";
            if (b.stock[WARE_BREAD] <= 0 && b.stock[WARE_MEAT] <= 0) return "Brot oder Fleisch";
            return null;
        }
        if (b.type == B_MARKET) {
            if (b.tradeGiveP1 <= 0 || b.tradeTakeP1 <= 0) return "eine Tausch-Einstellung (Markt antippen)";
            if (b.stock[b.tradeGiveP1 - 1] < 2) return "2 " + WARE_PLURAL[b.tradeGiveP1 - 1];
            return null;
        }
        int[] in = RECIPE_IN[b.type];
        if (in.length == 0) return null;
        if (isMine(b.type)) {
            for (int f : in) if (b.stock[f] > 0) return null;
            return "Nahrung (Fisch, Fleisch, Brot oder Eier)";
        }
        StringBuilder sb = new StringBuilder();
        for (int x : in)
            if (b.stock[x] <= 0) {
                if (sb.length() > 0) sb.append(" und ");
                sb.append(WARE_PLURAL[x]);
            }
        return sb.length() == 0 ? null : sb.toString();
    }

    private void startProduce(Settler s, Building b) {
        String miss = missingInput(b);
        if (miss != null) {
            b.status = "Wartet auf " + miss;
            b.problem = true;
            s.timer = 1f;
            return;
        }
        if (b.type == B_CATAPULT && catapultTarget(b) == null) {
            b.status = "Kein Gegner in Reichweite – wartet";
            b.problem = false;
            s.timer = 3f;
            return;
        }
        if (b.type == B_MARKET && !marketOk(b)) {
            b.status = "Genug getauscht – macht Pause (hält 10 " + WARE_PLURAL[b.tradeGiveP1 - 1] + " zurück, höchstens 30 " + WARE_PLURAL[b.tradeTakeP1 - 1] + ")";
            b.problem = false;
            s.timer = 4f;
            return;
        }
        if (b.type == B_DONKEY && donkeys(b.player) >= 12) {
            b.status = "Genug Esel im Stall (12) – macht Pause";
            b.problem = false;
            s.timer = 4f;
            return;
        }
        if (b.type == B_SHIPYARD && shipsEnough(b)) {
            b.status = "Genug Schiffe auf diesem Gewässer – macht Pause (ein weiterer Hafen hier braucht mehr)";
            b.problem = false;
            s.timer = 4f;
            return;
        }
        if (isMine(b.type)) {
            int ore = findOre(b);
            if (ore < 0) {
                b.status = "Mine erschöpft – hier gibt es kein " + RES_NAMES[b.type - B_COAL + 1] + " mehr";
                b.problem = true;
                if ((b.noticed & 4) == 0) {
                    b.noticed |= 4;
                    msg(B_NAMES[b.type] + ": " + b.status, b.node, b.player);
                }
                s.timer = 5f;
                return;
            }
            s.target = ore;
            // eine Nahrung essen (abwechselnd, was da ist)
            int[] in = RECIPE_IN[b.type];
            for (int k = 0; k < in.length; k++) {
                int f = in[(b.produced + k) % in.length];
                if (b.stock[f] > 0) {
                    b.stock[f]--;
                    break;
                }
            }
        } else {
            if (b.type == B_TOOLS) {
                int t = chooseTool(b.player);
                if (t < 0) {
                    b.status = "Vorrat voll – macht Pause (Vorrat im Werkzeug-Fenster einstellen)";
                    b.problem = false;
                    s.timer = 3f;
                    return;
                }
                b.making = t;
            }
            if (b.type == B_SAW) {
                b.making = -1;
                if (b.stock[WARE_LOG] >= 2 && boatsWanted(b.player) > boatsMaking(b.player)) {
                    b.making = WARE_BOAT;
                    b.stock[WARE_LOG]--;
                }
            }
            if (b.type == B_INN) {
                b.stock[WARE_BEER]--;
                if (b.stock[WARE_BREAD] > 0 && (b.produced % 2 == 0 || b.stock[WARE_MEAT] <= 0)) b.stock[WARE_BREAD]--;
                else b.stock[WARE_MEAT]--;
            } else if (b.type == B_MARKET) {
                b.stock[b.tradeGiveP1 - 1] -= 2;
                b.making = b.tradeTakeP1 - 1;
            } else for (int x : RECIPE_IN[b.type]) b.stock[x]--;
        }
        s.state = S_SAW;
        s.timer = (b.type == B_SAW && b.making == WARE_BOAT ? 14f : RECIPE_TIME[b.type]) / s.tempo() * (innBoost(b) ? 0.8f : 1f);
        s.workPhase = 0;
        b.status = b.type == B_TOOLS ? "Macht " + TOOL_ART[b.making - FIRST_TOOL] + " " + WARE_NAMES[b.making]
                : b.type == B_ARMORY ? (b.produced % 2 == 0 ? "Schmiedet ein Schwert" : "Schmiedet einen Schild")
                : b.type == B_SAW && b.making == WARE_BOAT ? "Baut ein Boot für den Fischer" : WORK_TEXT[b.type];
        b.problem = false;
        if (b.type == B_SAW) ev(E_SAW, b.node);
    }

    /** Werkzeuge dieser Art im Vorrat: in den Lagern, unterwegs dorthin und gerade in Arbeit */
    public int toolHave(int pl, int t) {
        int n = 0;
        for (Building b : buildings.values()) {
            if (b.player != pl) continue;
            if (isStorage(b)) n += b.stock[t];
            else if (b.type == B_TOOLS && b.making == t) {
                Settler x = settlers.get(b.worker);
                if (x != null && x.state == S_SAW) n++;
            }
        }
        for (Flag f : flags.values())
            if (f.player == pl) for (Ware w : f.wares) if (w.type == t) n++;
        for (Settler x : settlers.values())
            if (x.player == pl && x.carry != null && x.carry.type == t) n++;
        return n;
    }

    /** Werkzeugmacher: was als Nächstes? Zuerst, worauf ein Gebäude wartet,
     *  sonst das Werkzeug, bei dem am meisten zum eingestellten Vorrat fehlt. -1 = alles da, Pause. */
    int chooseTool(int pl) {
        int[] pr = toolPrio(pl), acc = toolAcc(pl);
        Building h = hqB(pl);
        for (Building x : buildings.values())
            if (x.player == pl && x.toolWait >= FIRST_TOOL && x.toolWait < FIRST_TOOL + NTOOLS && toolHave(pl, x.toolWait) == 0)
                return x.toolWait;
        int best = -1, bestGap = 0;
        for (int k = 0; k < NTOOLS; k++) {
            int i = Math.floorMod(acc[0] + k, NTOOLS);
            int gap = pr[i] - toolHave(pl, FIRST_TOOL + i);
            if (gap > bestGap) {
                bestGap = gap;
                best = i;
            }
        }
        if (best < 0) return -1;
        acc[0] = (best + 1) % NTOOLS;
        return FIRST_TOOL + best;
    }

    int findOre(Building b) {
        int want = b.type - B_COAL + 1;
        int best = -1, bd = 99;
        for (int m : around(b.node, B_WORK_RADIUS[b.type])) {
            if (terrain[m] != T_MOUNTAIN || res[m] != want || resAmt[m] <= 0) continue;
            int d = dist(m, b.node);
            if (d < bd) {
                bd = d;
                best = m;
            }
        }
        return best;
    }

    // ---------------- Arbeit draußen ----------------

    private String noTargetText(int job) {
        switch (job) {
            case J_WOODCUTTER: return "Keine großen Bäume in der Nähe";
            case J_MASON: return "Keine Steine mehr in der Nähe";
            case J_FORESTER: return "Kein Platz zum Pflanzen";
            case J_FISHER: return "Keine Fische in der Nähe – ein Teich oder See muss nah sein";
            case J_HUNTER: return "Keine Tiere in der Nähe";
            case J_FARMER: return "Kein Platz für Felder";
            case J_SCOUT: return "Alles in der Nähe ist erkundet";
            default: return "Nichts zu tun";
        }
    }

    private String goText(Settler s) {
        switch (s.job) {
            case J_WOODCUTTER: return "Geht zum Baum";
            case J_MASON: return "Geht zum Stein";
            case J_FORESTER: return "Geht pflanzen";
            case J_FISHER: return "Geht zum Wasser";
            case J_HUNTER: return "Pirscht sich an ein Tier";
            case J_FARMER: return s.aux == 1 ? "Geht ernten" : "Geht säen";
            case J_SCOUT: return "Erkundet die Gegend";
            default: return "Unterwegs";
        }
    }

    private String workText(Settler s) {
        switch (s.job) {
            case J_WOODCUTTER: return "Fällt einen Baum";
            case J_MASON: return "Haut Steine";
            case J_FORESTER: return "Pflanzt einen Baum";
            case J_FISHER: return "Angelt";
            case J_HUNTER: return "Zielt …";
            case J_FARMER: return s.aux == 1 ? "Erntet Getreide" : "Sät Getreide";
            case J_SCOUT: return "Schaut sich um";
            default: return "Arbeitet";
        }
    }

    private float workTime(Settler s) {
        switch (s.job) {
            case J_FORESTER: return 3.5f;
            case J_FISHER: return winter() ? 12f : 6f;
            case J_HUNTER: return 2.2f;
            case J_FARMER: return s.aux == 1 ? 4f : 3f;
            case J_SCOUT: return 2f;
            default: return 5f;
        }
    }

    /** Bogenschütze auf der Späherhütte: beschießt feindliche Soldaten in der Nähe */
    private void archers(float dt) {
        for (Building h : buildings.values()) {
            if (h.type != B_SCOUT || !h.done) continue;
            h.arrowT -= dt;
            if (h.arrowT > 0) continue;
            h.arrowT = 0;
            Settler tg = null;
            int bd = 99;
            for (Settler x : settlers.values()) {
                if (x.job != J_SOLDIER || x.player == h.player || x.state == A_DEAD || x.state == S_INSIDE || !x.visible) continue;
                int d = dist(x.node, h.node);
                if (d > 6) continue;
                if (d < bd || d == bd && x.id < tg.id) {
                    bd = d;
                    tg = x;
                }
            }
            if (tg == null) continue;
            h.arrowT = 2.5f;
            boolean hit = rng.nextFloat() < 0.6f;
            if (shots == null) shots = new ArrayList<>();
            shots.add(new float[]{h.node, tg.node, time, hit ? 1 : 0, 1});
            ev(E_BOW, h.node);
            if (hit) {
                tg.hp--;
                if (tg.hp <= 0) {
                    kill(tg);
                    msg("Dein Bogenschütze hat einen Angreifer getroffen – er fällt!", tg.node, h.player);
                }
            }
        }
    }

    /** Katapult trifft: ein Soldat im Ziel fällt */
    private void catapultHit(Building c, Building t) {
        Settler weak = null;
        for (int id : sol(t)) {
            Settler x = settlers.get(id);
            if (x != null && x.state == S_INSIDE && x.home == t.id && (weak == null || x.rank < weak.rank)) weak = x;
        }
        if (weak != null) {
            sol(t).remove((Integer) weak.id);
            settlers.remove(weak.id);
            msg("Katapult-Treffer! In der " + B_NAMES[t.type] + " fällt ein Soldat.", t.node, c.player);
            msg("Ein Stein vom Katapult trifft deine " + B_NAMES[t.type] + " – ein Soldat fällt!", t.node, t.player);
        } else if (isHq(t)) {
            int[] r = ranks(t.player);
            for (int k = 0; k < 5; k++)
                if (r[k] > 0) {
                    r[k]--;
                    msg("Ein Stein vom Katapult trifft dein Hauptquartier – ein Soldat fällt!", t.node, t.player);
                    break;
                }
        }
        ev(E_CLASH, t.node);
    }

    private void finishWork(Settler s, Building b) {
        int t = s.target;
        switch (s.job) {
            case J_WOODCUTTER:
                if (obj[t] == O_TREE && objVal[t] >= 3) {
                    obj[t] = O_NONE;
                    s.carryType = WARE_LOG;
                    falls.add(new float[]{t, time, treeKindOf(t)});
                    ev(E_TREEFALL, t);
                    // ganz selten: eine Schatztruhe unter dem Baum
                    chopCount++;
                    if ((chopCount * 2654435761L + t * 40503L + steps) % 120 == 7) {
                        Building h = nearestStore(b.player, t);
                        if (h != null) {
                            h.stock[WARE_GOLD] += 10;
                            msg("Glück gehabt! Ein Holzfäller hat unter einem Baum eine Schatztruhe gefunden: 10 Gold.", t, b.player);
                            ev(E_DONE, t);
                        }
                    }
                }
                break;
            case J_MASON:
                if (obj[t] == O_STONE) {
                    objVal[t]--;
                    if (objVal[t] <= 0) obj[t] = O_NONE;
                    s.carryType = WARE_STONE;
                }
                break;
            case J_FORESTER:
                if (obj[t] == O_NONE && roadDirs[t] == 0) {
                    obj[t] = O_TREE;
                    objVal[t] = 0;
                    growT[t] = 0;
                    b.produced++;
                }
                break;
            case J_FISHER:
                if (s.aux >= 0 && s.aux < N && fish[s.aux] > 0) {
                    fish[s.aux]--;
                    s.carryType = WARE_FISH;
                }
                break;
            case J_HUNTER: {
                Animal hit = null;
                for (Animal a : animals) if (a.id == s.aux) hit = a;
                if (hit != null) {
                    animals.remove(hit);
                    s.carryType = WARE_MEAT;
                }
                break;
            }
            case J_FARMER:
                if (s.aux == 1) {
                    if (obj[t] == O_FIELD && objVal[t] >= 3) {
                        obj[t] = O_NONE;
                        s.carryType = WARE_GRAIN;
                    }
                } else if (obj[t] == O_NONE && roadDirs[t] == 0) {
                    obj[t] = O_FIELD;
                    objVal[t] = 0;
                    growT[t] = 0;
                }
                break;
            case J_SCOUT:
                reveal(t, 4, s.player);
                b.produced++;
                break;
        }
    }

    /** Land sichtbar machen (Späher) */
    void reveal(int n, int r, int pl) {
        boolean[] ex = exploredOf(pl);
        boolean changed = false;
        for (int m : around(n, r))
            if (!ex[m]) {
                ex[m] = true;
                changed = true;
            }
        if (changed) {
            if (mode == 1 && explored1 != null) {
                boolean[] other = pl == 0 ? explored1 : explored;
                for (int m : around(n, r)) other[m] = true;
            }
            exploredVer++;
        }
    }

    // ---------------- Geologe ----------------

    private void geologist(Settler s, float dt) {
        Flag f = flags.get(s.aux);
        switch (s.state) {
            case S_TO_SITE:
            case S_OUT_BACK: {
                if (f == null || s.probes >= GEO_PROBES) {
                    geoHome(s, f);
                    return;
                }
                ArrayList<Integer> mnt = new ArrayList<>(), any = new ArrayList<>();
                for (int m : around(f.node, 7)) {
                    if (!passableTerrain(m) || obj[m] == O_BUILDING || obj[m] == O_BLOCK || m == s.node) continue;
                    if (sign[m] == 10) continue;
                    if (sign[m] != 0 && time - signT[m] < SIGN_TIME) continue;
                    if (terrain[m] == T_MOUNTAIN) mnt.add(m);
                    any.add(m);
                }
                if (mnt.isEmpty() && (s.found & (1 << 30)) == 0) {
                    boolean berg = false;
                    for (int m : around(f.node, 7)) if (terrain[m] == T_MOUNTAIN && sign[m] == 10) berg = true;
                    if (berg) {
                        s.found |= 1 << 30;
                        msg("Der Geologe: Hier im Berg gibt es nichts mehr zu holen.", f.node, s.player);
                    }
                }
                ArrayList<Integer> pick = !mnt.isEmpty() ? mnt : any;
                if (pick.isEmpty()) {
                    s.probes = GEO_PROBES;
                    geoHome(s, f);
                    return;
                }
                int tgt = pick.get(rng.nextInt(pick.size()));
                int[] p = walkPath(s.node, tgt, 12);
                s.probes++;
                if (p == null) return;
                s.target = tgt;
                setPath(s, p);
                s.state = S_OUT_GO;
                break;
            }
            case S_OUT_GO:
                s.state = S_WORK;
                s.timer = 2.5f / s.tempo();
                s.workPhase = 0;
                break;
            case S_WORK: {
                s.timer -= dt;
                float ph = s.workPhase;
                s.workPhase += dt * s.tempo();
                if ((int) (ph / 0.6f) != (int) (s.workPhase / 0.6f)) ev(E_CLINK, s.node);
                if (s.timer > 0) break;
                int n = s.target;
                int r = terrain[n] == T_MOUNTAIN && res[n] > 0 && resAmt[n] > 0 ? res[n] : 0;
                // nichts im Berg: feste Tafel, die nicht mehr verschwindet
                sign[n] = (byte) (r > 0 ? r : terrain[n] == T_MOUNTAIN && (res[n] == 0 || resAmt[n] <= 0) ? 10 : 9);
                signT[n] = time;
                if (r > 0 && (s.found & (1 << r)) == 0) {
                    s.found |= 1 << r;
                    msg("Der Geologe hat " + RES_NAMES[r] + " gefunden", n, s.player);
                }
                if (f == null) {
                    geoHome(s, null);
                    return;
                }
                int[] back = walkPath(s.node, f.node, 14);
                if (back == null) back = new int[0];
                setPath(s, back);
                s.state = S_OUT_BACK;
                break;
            }
        }
    }

    private void geoHome(Settler s, Flag f) {
        if (s.probes >= GEO_PROBES && s.found == 0 && f != null) msg("Der Geologe hat hier nichts gefunden", f.node, s.player);
        Building h = hqB(s.player);
        int[] p = f == null ? null : netPath(f.id, h.flag);
        if (p == null) {
            backHome(s);
            return;
        }
        s.state = S_RETURN;
        setPath(s, concat(p, h.node));
    }

    private void sendHome(Settler s, Building from) {
        s.state = S_RETURN;
        s.visible = true;
        s.home = -1;
        Building h = hqB(s.player);
        int[] p = netPath(from.flag, h.flag);
        if (p == null) {
            backHome(s);
            return;
        }
        setPath(s, concat(p, h.node));
    }

    public int treeKindOf(int n) {
        if (mapType == MT_SAHARA) return 3;
        int h = n * 73856093 ^ (int) seed * 19349663;
        int k = Math.abs(h) % 7;
        return k < 3 ? 0 : k < 6 ? 1 : 2;
    }

    int findTarget(Settler s, Building b) {
        int job = s.job, center = b.node;
        int r = B_WORK_RADIUS[b.type];
        int best = -1, bd = 999;
        ArrayList<Integer> cand = new ArrayList<>();
        switch (job) {
            case J_HUNTER: {
                Animal ba = null;
                for (Animal a : animals) {
                    if (a.reserved) continue;
                    int d = dist(a.node, center);
                    if (d <= r && d < bd) {
                        bd = d;
                        ba = a;
                    }
                }
                if (ba == null) return -1;
                ba.reserved = true;
                s.aux = ba.id;
                return ba.next >= 0 ? ba.next : ba.node;
            }
            case J_FISHER: {
                for (int m : around(center, r)) {
                    if (terrain[m] != T_WATER || fish[m] <= 0) continue;
                    for (int d = 0; d < 6; d++) {
                        int l = nb(m, d);
                        if (l < 0 || !passableTerrain(l) || reserved[l] || obj[l] == O_BUILDING || obj[l] == O_BLOCK || obj[l] == O_FLAG) continue;
                        int dd = dist(l, center);
                        if (dd < bd) {
                            bd = dd;
                            best = l;
                            s.aux = m;
                        }
                    }
                }
                if (best < 0) return boatTarget(s, b);
                return best;
            }
            case J_SCOUT: {
                boolean[] ex = exploredOf(b.player);
                int bestScore = 0;
                for (int k = 0; k < 40; k++) {
                    int m = walkDir(center, rng.nextInt(6), 8 + rng.nextInt(9));
                    if (m < 0 || !passableTerrain(m) || obj[m] == O_BUILDING || obj[m] == O_BLOCK) continue;
                    int sc = 0;
                    for (int q : around(m, 3)) if (!ex[q]) sc++;
                    if (sc > bestScore) {
                        bestScore = sc;
                        best = m;
                    }
                }
                return best;
            }
            case J_FARMER: {
                for (int m : around(center, r)) {
                    if (reserved[m]) continue;
                    if (obj[m] == O_FIELD && objVal[m] >= 3) {
                        int d = dist(m, center);
                        if (d < bd) {
                            bd = d;
                            best = m;
                        }
                    } else if (obj[m] == O_NONE && terrain[m] == T_GRASS && roadDirs[m] == 0 && dist(m, center) >= 1) {
                        boolean free = true;
                        for (int d = 0; d < 6; d++) {
                            int k = nb(m, d);
                            if (k < 0 || obj[k] == O_FLAG) free = false;
                        }
                        if (free && nb(center, 1) != m) cand.add(m);
                    }
                }
                if (best >= 0) {
                    s.aux = 1;
                    return best;
                }
                int fields = 0;
                for (int m : around(center, r)) if (obj[m] == O_FIELD) fields++;
                if (fields >= 8) return -2;
                if (cand.isEmpty()) return fields > 0 ? -2 : -1;
                s.aux = 0;
                return cand.get(rng.nextInt(cand.size()));
            }
        }
        for (int m : around(center, r)) {
            if (reserved[m]) continue;
            if (job == J_WOODCUTTER) {
                if (obj[m] == O_TREE && objVal[m] >= 3) {
                    int d = dist(m, center);
                    if (d < bd) { bd = d; best = m; }
                }
            } else if (job == J_MASON) {
                if (obj[m] == O_STONE) {
                    int d = dist(m, center);
                    if (d < bd) { bd = d; best = m; }
                }
            } else {
                if (terrain[m] != T_GRASS || obj[m] != O_NONE || roadDirs[m] != 0 || dist(m, center) < 2) continue;
                boolean free = true;
                for (int d = 0; d < 6; d++) {
                    int k = nb(m, d);
                    if (k < 0 || obj[k] == O_BUILDING || obj[k] == O_FLAG || obj[k] == O_BLOCK) free = false;
                }
                if (free) cand.add(m);
            }
        }
        if (job == J_FORESTER) return cand.isEmpty() ? -1 : cand.get(rng.nextInt(cand.size()));
        return best;
    }

    // ---------------- Träger ----------------

    private int endIndex(Road r, int e) {
        return e == 0 ? 0 : r.path.length - 1;
    }

    private Flag endFlag(Road r, int e) {
        return flags.get(e == 0 ? r.a : r.b);
    }

    private void walkRoad(Settler s, Road r, int to) {
        int from = s.ridx;
        ArrayList<Integer> p = new ArrayList<>();
        if (to > from) for (int i = from + 1; i <= to; i++) p.add(r.path[i]);
        else for (int i = from - 1; i >= to; i--) p.add(r.path[i]);
        s.node = r.path[from];
        s.speedF = r.level >= 1 ? 0.7f : 1f;
        s.idle = 0;
        setPath(s, toArr(p));
        s.ridx = to;
    }

    private Ware waiting(Flag f, Road r, Settler s) {
        if (f == null) return null;
        for (Ware w : f.wares) if (w.next == r.id && (w.res < 0 || w.res == s.id)) return w;
        return null;
    }

    private void carrier(Settler s, Road r) {
        switch (s.state) {
            case C_GO:
            case C_TOMID:
                s.state = C_IDLE;
                // fall through
            case C_IDLE: {
                s.idle += 0.05f;
                for (int e = 0; e < 2; e++) {
                    Ware w = waiting(endFlag(r, e), r, s);
                    if (w != null) {
                        w.res = s.id;
                        s.target = e;
                        walkRoad(s, r, endIndex(r, e));
                        s.state = C_FETCH;
                        return;
                    }
                }
                break;
            }
            case C_FETCH: {
                Flag f = endFlag(r, s.target);
                Ware w = null;
                for (Ware x : f.wares) if (x.res == s.id) w = x;
                if (w == null || w.next != r.id) {
                    if (w != null) w.res = -1;
                    afterTrip(s, r, s.target);
                    return;
                }
                pickUp(s, r, f, w, s.target);
                break;
            }
            case C_CARRY:
            case C_DROPWAIT: {
                Flag f = endFlag(r, s.target);
                Ware w = s.carry;
                Building d = buildings.get(w.dest);
                boolean deliverHere = d == null ? hqB(r.player).flag == f.id : d.flag == f.id;
                if (s.state == C_DROPWAIT) s.idle += 0.05f;
                // nach kurzem Warten trotzdem ablegen, damit sich nie alles gegenseitig blockiert
                boolean force = s.state == C_DROPWAIT && (s.idle > 4f && f.wares.size() < FLAG_CAP * 2 || s.idle > 12f);
                if (deliverHere || f.wares.size() < FLAG_CAP || force) {
                    s.carry = null;
                    w.res = -1;
                    w.flag = f.id;
                    f.wares.add(w);
                    route(w, f);
                    traffic(r);
                    afterTrip(s, r, s.target);
                    s.pause = 0.35f;
                } else {
                    // Fahne voll: tauschen, wenn dort etwas für unseren Weg wartet
                    Ware other = waiting(f, r, s);
                    if (other != null) {
                        s.carry = null;
                        w.res = -1;
                        w.flag = f.id;
                        f.wares.add(w);
                        route(w, f);
                        pickUp(s, r, f, other, s.target);
                    } else s.state = C_DROPWAIT;
                }
                break;
            }
        }
    }

    private void pickUp(Settler s, Road r, Flag f, Ware w, int atEnd) {
        f.wares.remove(w);
        w.flag = -1;
        w.res = s.id;
        s.carry = w;
        int other = 1 - atEnd;
        s.target = other;
        walkRoad(s, r, endIndex(r, other));
        s.state = C_CARRY;
        s.pause = 0.4f;
    }

    private void traffic(Road r) {
        r.traffic += 1f;
        if (r.level == 0 && r.traffic >= 20f) {
            r.level = 1;
            roadVer++;
            msg("Ein viel benutzter Weg wurde gepflastert – dort geht es schneller", r.path[r.path.length / 2], r.player);
            ev(E_PAVE, r.path[r.path.length / 2]);
        } else if (r.level == 1 && r.traffic >= 38f) {
            r.level = 2;
            roadVer++;
            msg("Viel Verkehr – ein zweiter Träger hilft auf diesem Weg", r.path[r.path.length / 2], r.player);
            ev(E_PAVE, r.path[r.path.length / 2]);
        }
    }

    /** Arbeit in einem Gebäude anhalten oder fortsetzen. */
    public void setStopped(Building b, boolean stop) {
        b.stopped = stop;
        b.status = stop ? "Angehalten" : "Arbeitet wieder";
    }

    private void afterTrip(Settler s, Road r, int atEnd) {
        Flag here = endFlag(r, atEnd);
        Ware w = waiting(here, r, s);
        if (w != null) {
            w.res = s.id;
            pickUp(s, r, here, w, atEnd);
            return;
        }
        int other = 1 - atEnd;
        w = waiting(endFlag(r, other), r, s);
        if (w != null) {
            w.res = s.id;
            s.target = other;
            walkRoad(s, r, endIndex(r, other));
            s.state = C_FETCH;
            return;
        }
        walkRoad(s, r, r.path.length / 2);
        s.state = C_TOMID;
    }

    // ---------------- für die Anzeige ----------------

    public int wareCount(int t) {
        return hqB().stock[t];
    }

    public int countBuildings(int type, boolean doneOnly) {
        int c = 0;
        for (Building b : buildings.values()) if (b.type == type && (!doneOnly || b.done)) c++;
        return c;
    }

    public int countBuildings(int type, boolean doneOnly, int pl) {
        int c = 0;
        for (Building b : buildings.values()) if (b.player == pl && b.type == type && (!doneOnly || b.done)) c++;
        return c;
    }

    /** Fortschritt beim Wettbauen */
    public int goalProgress(int pl) {
        if (goalType == 1) return landCount[pl];
        Building h = hqB(pl);
        return h == null ? 0 : h.stock[WARE_BOARD];
    }
}
