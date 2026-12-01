package de.spiasm.talsiedler;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Random;

/**
 * Computergegner (Spieler Rot). Benutzt dieselben Befehle wie ein Mensch:
 * Gebäude setzen, Wege bauen, Land erweitern und angreifen.
 */
final class Ai implements Serializable {
    private static final long serialVersionUID = 1L;
    final int pl;

    Ai(int pl) {
        this.pl = pl;
    }

    private float t, attackT;
    private int step;
    /** Albtraum/Mission: Startvorsprung schon gegeben? */
    private boolean boosted;
    private final Random r = new Random(4711);
    private final HashSet<Integer> bad = new HashSet<>();

    /** Wirtschaft: {Gebäude, gewünschte Anzahl}, der Reihe nach */
    private static final int[][] PLAN = {
            {World.B_WOOD, 1}, {World.B_QUARRY, 1}, {World.B_WOOD, 2}, {World.B_SAW, 1}, {World.B_FOREST, 1},
            {World.B_FISH, 1}, {World.B_HUNT, 1}, {World.B_FOREST, 2}, {World.B_WELL, 1}, {World.B_FARM, 1},
            {World.B_FARM, 2}, {World.B_COAL, 1}, {World.B_IRON, 1}, {World.B_SMELTER, 1}, {World.B_TOOLS, 1}, {World.B_MILL, 1},
            {World.B_BAKERY, 1}, {World.B_ARMORY, 1}, {World.B_WOOD, 3}, {World.B_FARM, 2}, {World.B_PIGS, 1},
            {World.B_BUTCHER, 1}, {World.B_QUARRY, 2}, {World.B_WELL, 2}, {World.B_GOLD, 1}, {World.B_COAL, 2},
            {World.B_SAW, 2}, {World.B_FISH, 2}, {World.B_HUNT, 2}, {World.B_FOREST, 3}, {World.B_WOOD, 4},
            {World.B_IRON, 2}, {World.B_SMELTER, 2}, {World.B_ARMORY, 2}, {World.B_FARM, 3}, {World.B_MILL, 2},
            {World.B_BAKERY, 2}, {World.B_STORE, 1}, {World.B_COAL, 3}, {World.B_GRANITE, 1}, {World.B_FARM, 4},
    };

    /** Härtere Gegner bauen nach diesem Plan: früher Waffen, Gold und Münzen */
    private static final int[][] PLAN_HARD = {
            {World.B_WOOD, 2}, {World.B_QUARRY, 1}, {World.B_SAW, 1}, {World.B_ARMORY, 1}, {World.B_FOREST, 1}, {World.B_FISH, 1},
            {World.B_HUNT, 1}, {World.B_WOOD, 3}, {World.B_STORE, 1}, {World.B_WELL, 1}, {World.B_FARM, 2}, {World.B_FISH, 2},
            {World.B_MILL, 1}, {World.B_BAKERY, 1}, {World.B_PIGS, 1}, {World.B_BUTCHER, 1}, {World.B_HENS, 1}, {World.B_SAW, 2}, {World.B_COAL, 1},
            {World.B_IRON, 1}, {World.B_SMELTER, 1}, {World.B_CHAPEL, 1}, {World.B_TOOLS, 1}, {World.B_FOREST, 2}, {World.B_FARM, 4},
            {World.B_WELL, 2}, {World.B_HUNT, 2}, {World.B_QUARRY, 2}, {World.B_COAL, 2}, {World.B_GOLD, 1}, {World.B_MINT, 1},
            {World.B_BAKERY, 2}, {World.B_MILL, 2}, {World.B_IRON, 2}, {World.B_ARMORY, 2}, {World.B_SMELTER, 2}, {World.B_STORE, 2},
            {World.B_BREWERY, 1}, {World.B_INN, 1}, {World.B_FISH, 3}, {World.B_FARM, 6}, {World.B_PIGS, 2}, {World.B_BUTCHER, 2},
            {World.B_WELL, 3}, {World.B_COAL, 3}, {World.B_WOOD, 4}, {World.B_FOREST, 3}, {World.B_CHAPEL, 2}, {World.B_DONKEY, 1},
            {World.B_COAL, 4}, {World.B_IRON, 3}, {World.B_SMELTER, 3}, {World.B_ARMORY, 3}, {World.B_GOLD, 2}, {World.B_GRANITE, 1},
            {World.B_STORE, 3}, {World.B_WOOD, 5}, {World.B_FOREST, 4},
    };



    /** Stufe: 1 leicht, 2 mittel, 3 schwer, 4 Albtraum */
    private static int lv(World w) {
        return Math.max(1, Math.min(4, w.ai));
    }

    /** Startvorsprung: Albtraum immer, dazu was die Mission verlangt */
    private void boost(World w, World.Building h) {
        boosted = true;
        int extra = w.aiBonus + (lv(w) >= 4 ? 2 : 0);
        if (extra <= 0) return;
        h.stock[World.WARE_BOARD] += 20 * extra;
        h.stock[World.WARE_STONE] += 20 * extra;
        h.stock[World.WARE_FISH] += 20 * extra;
        h.stock[World.WARE_BREAD] += 20 * extra;
        h.stock[World.WARE_MEAT] += 10 * extra;
        h.stock[World.WARE_COAL] += 6 * extra;
        h.stock[World.WARE_IRON] += 4 * extra;
        h.stock[World.WARE_GOLD] += 3 * extra;
        h.stock[World.T_PICK] += extra;
        h.stock[World.T_AXE] += extra;
        h.stock[World.T_HAMMER] += extra;
        for (int i = 0; i < 4 * extra; i++) w.putSoldier(pl, i % 3 == 2 ? 2 : i % 3);
    }

    void tick(World w, float dt) {
        t += dt;
        int lv = lv(w);
        float iv = lv == 1 ? 4f : lv == 2 ? 2.5f : lv == 3 ? 1.2f : 0.8f;
        if (t < iv) return;
        t = 0;
        step++;
        World.Building h = w.hqB(pl);
        if (h == null) return;
        if (!boosted) boost(w, h);
        if (lv >= 3 && step % 20 == 5) milSettings(w);
        if (step % 4 == 0) connectLoose(w);
        if (step % 15 == 7) cleanup(w);
        if (step % 10 == 3) toolPlan(w);
        if (w.combat()) {
            attackT += iv;
            float first = lv == 1 ? 2400 : lv == 2 ? 1500 : lv == 3 ? 600 : 420;
            float every = lv == 1 ? 150 : lv == 2 ? 90 : lv == 3 ? 35 : 22;
            if (w.time > first && attackT >= every) {
                attackT = 0;
                World.Building first1 = tryAttack(w, null);
                if (lv >= 3 && first1 != null) tryAttack(w, first1);
            }
        }
        build(w);
        if (lv >= 4) build(w);
    }

    /** Schwer/Albtraum: innen wenige Soldaten, an der Grenze halb, am Feind voll und die Starken */
    private void milSettings(World w) {
        int[][] want = {{0, 2}, {2, 0}, {4, 1}};
        for (int z = 0; z < 3; z++)
            if (w.milFill(pl)[z] != want[z][0] || w.milPref(pl)[z] != want[z][1])
                w.apply(new int[]{World.C_MILZONE, pl, z, want[z][0] | (want[z][1] << 4)});
    }

    // ---------------- Bauen ----------------

    private void build(World w) {
        int[] cnt = new int[World.NB];
        int sites = 0, milSites = 0, milDone = 0;
        for (World.Building b : w.buildings.values()) {
            if (b.player != pl) continue;
            cnt[b.type]++;
            if (World.isMilitary(b.type)) {
                if (b.done) milDone++;
                else milSites++;
            } else if (!b.done) sites++;
        }
        World.Building h = w.hqB(pl);
        int boards = h.stock[World.WARE_BOARD];
        // Land erweitern
        int lv = lv(w);
        int wantMil = 1 + (int) (w.time / (lv == 1 ? 420 : lv == 2 ? 300 : lv == 3 ? 140 : 100));
        wantMil = Math.min(wantMil, lv <= 2 ? 16 : lv == 3 ? 34 : 48);
        int maxMilSites = lv == 1 ? 1 : lv == 2 ? 2 : lv == 3 ? 3 : 4;
        boolean soldiersLeft = w.soldiers(pl) > milSites || milDone + milSites < 3;
        if (soldiersLeft && milSites < maxMilSites && milDone + milSites < wantMil) {
            int type = World.B_GUARD;
            boolean nearEnemy = enemyNear(w);
            if (boards >= 14 && (nearEnemy || cnt[World.B_FORT] == 0 && w.time > 1500)) type = World.B_FORT;
            else if (boards >= 8 && (nearEnemy || (milDone + milSites) % 3 == 2)) type = World.B_TOWER;
            if (place(w, type) || type != World.B_GUARD && place(w, World.B_GUARD)) return;
        }
        // Schwer/Albtraum: Katapulte an der Front
        if (lv >= 3 && w.combat() && boards >= 10 && cnt[World.B_CATAPULT] < (lv >= 4 ? 3 : 2) && w.time > 900
                && step % 6 == 1 && enemyNear(w) && place(w, World.B_CATAPULT)) return;
        int maxSites = lv == 1 ? 2 : lv == 2 ? 3 : lv == 3 ? 4 : 5;
        if (sites >= maxSites) return;
        // hungrige Minen: mehr Essen
        // Holz knapp (z. B. auf Asche oder in der Wüste): mehr Holzfäller und Förster
        if (lv >= 3 && boards < 6 && w.time > 300) {
            if (cnt[World.B_FOREST] < 5 && cnt[World.B_FOREST] <= cnt[World.B_WOOD] && place(w, World.B_FOREST)) return;
            if (cnt[World.B_WOOD] < 7 && place(w, World.B_WOOD)) return;
        }
        boolean hungry = false;
        for (World.Building b : w.buildings.values())
            if (b.player == pl && b.done && World.isMine(b.type) && b.status != null && b.status.startsWith("Wartet auf Nahrung")) hungry = true;
        if (hungry && w.time > (lv >= 3 ? 240 : 900)) {
            if (cnt[World.B_FARM] < 6 && place(w, World.B_FARM)) return;
            if (cnt[World.B_FARM] >= 3 && cnt[World.B_MILL] < 2 && place(w, World.B_MILL)) return;
            if (cnt[World.B_FARM] >= 3 && cnt[World.B_BAKERY] < 2 && place(w, World.B_BAKERY)) return;
            if (cnt[World.B_FARM] >= 3 && cnt[World.B_WELL] < 3 && place(w, World.B_WELL)) return;
            if (cnt[World.B_FISH] < 4 && toolOk(w, World.B_FISH, cnt) && place(w, World.B_FISH)) return;
            if (cnt[World.B_HUNT] < 3 && toolOk(w, World.B_HUNT, cnt) && place(w, World.B_HUNT)) return;
        }
        for (int[] it : lv >= 3 ? PLAN_HARD : PLAN) {
            if (cnt[it[0]] >= it[1]) continue;
            if (!toolOk(w, it[0], cnt)) continue;
            if (place(w, it[0])) return;
        }
    }

    /** Nur bauen, wenn es für den Beruf ein Werkzeug gibt (eine Spitzhacke bleibt für die Eisenmine übrig). */
    private boolean toolOk(World w, int type, int[] cnt) {
        int job = World.B_JOB[type];
        if (job < 0 || job == World.J_SOLDIER) return true;
        if (w.profs(pl)[job] > 0) return true;
        int tool = World.J_TOOL[job];
        if (tool < 0) return true;
        int have = w.hqB(pl).stock[tool];
        for (World.Building b : w.buildings.values())
            if (b.player == pl && !b.done && World.B_JOB[b.type] == job) have--;
        if (tool == World.T_PICK && type != World.B_IRON && cnt[World.B_IRON] == 0) return have > 1;
        return have > 0;
    }

    /** Werkzeug nur machen, wenn es knapp ist (sonst bleibt Eisen für Waffen) */
    private void toolPlan(World w) {
        int[] pr = w.toolPrio(pl);
        for (int i = 0; i < World.NTOOLS; i++) {
            // Vorrat: von jedem Werkzeug eins auf Lager, Spitzhacke und Hammer zwei
            int t = World.FIRST_TOOL + i;
            int want = t == World.T_PICK || t == World.T_HAMMER ? 2 : 1;
            if (lv(w) >= 3) want++;
            if (pr[i] != want) w.apply(new int[]{World.C_TOOLPRIO, pl, i, want});
        }
    }

    /** Gebäude ohne Arbeit abreißen (der Arbeiter kommt mit Werkzeug zurück). */
    private void cleanup(World w) {
        for (World.Building b : new ArrayList<>(w.buildings.values())) {
            if (b.player != pl || !b.done) continue;
            String st = b.status == null ? "" : b.status;
            boolean useless = st.startsWith("Keine Steine mehr") || st.startsWith("Mine erschöpft") || st.startsWith("Keine Fische");
            if (useless && r.nextInt(3) == 0) {
                w.apply(new int[]{World.C_REMOVE, pl, 0, b.node});
                return;
            }
        }
    }

    private boolean enemyNear(World w) {
        for (int n = 0; n < World.N; n++) {
            if (w.owner[n] != pl + 1) continue;
            for (int d = 0; d < 6; d++) {
                int m = World.nb(n, d);
                if (m >= 0 && w.owner[m] != 0 && w.owner[m] != pl + 1) return true;
            }
        }
        return false;
    }

    private boolean place(World w, int type) {
        World.Building h = w.hqB(pl);
        int best = -1;
        float bs = -1e9f;
        boolean mine = World.B_SIZE[type] == 4;
        boolean mil = World.isMilitary(type);
        for (int n = 0; n < World.N; n++) {
            if (w.owner[n] != pl + 1 || bad.contains(n * 32 + type)) continue;
            int size;
            if (mine) {
                if (!w.mineOk(n, pl)) continue;
                size = 4;
            } else {
                size = w.buildSize(n, pl);
                if (size < World.B_SIZE[type]) continue;
            }
            float sc = score(w, type, n, h.node);
            if (sc <= -1e8f) continue;
            if (!mine && World.B_SIZE[type] == 1 && size == 2) sc -= 4;
            sc += r.nextFloat() * 0.5f;
            if (sc > bs) {
                bs = sc;
                best = n;
            }
        }
        if (best < 0) return false;
        if (!w.apply(new int[]{World.C_BUILD, pl, type, best})) {
            bad.add(best * 32 + type);
            return false;
        }
        World.Building b = w.buildingAt(best);
        if (b == null) return false;
        if (!connect(w, b.flag)) {
            w.apply(new int[]{World.C_REMOVE, pl, 0, best});
            bad.add(best * 32 + type);
            return false;
        }
        if (mil) b.prio = true;
        return true;
    }

    private float score(World w, int type, int n, int hq) {
        int dh = World.dist(n, hq);
        switch (type) {
            case World.B_WOOD: {
                int trees = 0;
                for (int m : World.around(n, 4)) if (w.obj[m] == World.O_TREE) trees++;
                if (trees < 4) return -1e9f;
                return trees * 2 - dh * 0.5f + front(w, n, 0.6f);
            }
            case World.B_FOREST: {
                int free = 0, nearWood = 0;
                for (int m : World.around(n, 4)) if (w.obj[m] == World.O_NONE && w.terrain[m] == World.T_GRASS) free++;
                for (World.Building b : w.buildings.values())
                    if (b.player == pl && b.type == World.B_WOOD && World.dist(b.node, n) <= 5) nearWood = 12;
                return free + nearWood - dh * 0.5f - front(w, n, 0.6f);
            }
            case World.B_QUARRY: {
                int st = 0;
                for (int m : World.around(n, 5)) if (w.obj[m] == World.O_STONE) st++;
                if (st < 2) return -1e9f;
                return st * 3 - dh * 0.5f;
            }
            case World.B_FISH: {
                int f = 0;
                for (int m : World.around(n, 4)) if (w.terrain[m] == World.T_WATER && w.fish[m] > 0) f++;
                if (f < 3) return -1e9f;
                return f - dh * 0.3f;
            }
            case World.B_HUNT: {
                int trees = 0;
                for (int m : World.around(n, 6)) if (w.obj[m] == World.O_TREE) trees++;
                return trees - dh * 0.4f;
            }
            case World.B_FARM: {
                int free = 0;
                for (int m : World.around(n, 3))
                    if (w.obj[m] == World.O_NONE && w.terrain[m] == World.T_GRASS && w.roadDirs[m] == 0) free++;
                if (free < 8) return -1e9f;
                return free * 2 - dh * 0.4f;
            }
            case World.B_COAL:
            case World.B_IRON:
            case World.B_GOLD:
            case World.B_GRANITE: {
                int res = type - World.B_COAL + 1, amt = 0;
                for (int m : World.around(n, 2)) if (w.res[m] == res) amt += w.resAmt[m];
                if (amt <= 0) return -1e9f;
                return amt - dh * 0.5f;
            }
            case World.B_GUARD:
            case World.B_TOWER:
            case World.B_FORT: {
                int outside = 0, enemy = 0;
                for (int m : World.around(n, 7)) {
                    if (w.owner[m] != pl + 1 && w.terrain[m] != World.T_WATER) outside++;
                    if (w.owner[m] != 0 && w.owner[m] != pl + 1) enemy++;
                }
                if (outside < 6) return -1e9f;
                for (World.Building b : w.buildings.values())
                    if (b.player == pl && World.isMilitary(b.type) && World.dist(b.node, n) < 5) return -1e9f;
                float toward = 0;
                if (w.combat()) {
                    World.Building eh = w.hqB(1 - pl);
                    if (eh != null) toward = -World.dist(n, eh.node) * (w.ai == 1 ? 0.6f : 1.2f);
                }
                float extra = 0;
                if (lv(w) >= 3) {
                    int mnt = 0;
                    for (int m : World.around(n, 7)) if (w.owner[m] != pl + 1 && w.terrain[m] == World.T_MOUNTAIN) mnt++;
                    extra = enemy * 2 + Math.min(mnt, 12) * 0.5f + toward * 0.5f;
                }
                return outside + enemy * 2 - dh * 0.1f + toward + extra;
            }
            case World.B_CATAPULT: {
                int best = 99;
                for (World.Building b : w.buildings.values())
                    if (b.player != pl && World.isMilitary(b.type)) best = Math.min(best, World.dist(b.node, n));
                if (best > World.B_WORK_RADIUS[World.B_CATAPULT] - 2) return -1e9f;
                return -best;
            }
            case World.B_CHAPEL:
            case World.B_STORE: {
                for (World.Building b : w.buildings.values())
                    if (b.player == pl && w.isStorage(b) && World.dist(b.node, n) < 10) return -1e9f;
                return -Math.abs(dh - 12);
            }
            default:
                return -dh;
        }
    }

    /** im Kampf: je näher am Gegner, desto höher */
    private float front(World w, int n, float k) {
        if (!w.combat()) return 0;
        World.Building eh = w.hqB(1 - pl);
        World.Building h = w.hqB(pl);
        if (eh == null || h == null) return 0;
        return (World.dist(h.node, eh.node) - World.dist(n, eh.node)) * k;
    }

    // ---------------- Wege ----------------

    private boolean connect(World w, int flagId) {
        World.Flag f = w.flags.get(flagId);
        World.Building h = w.hqB(pl);
        if (f == null || h == null) return false;
        if (w.connected(f.id, h.flag)) return true;
        ArrayList<World.Flag> fl = new ArrayList<>();
        for (World.Flag g : w.flags.values())
            if (g.player == pl && g.id != f.id && World.dist(g.node, f.node) <= 12 && w.connected(g.id, h.flag)) fl.add(g);
        fl.sort((x, y) -> World.dist(x.node, f.node) - World.dist(y.node, f.node));
        int tries = 0;
        for (World.Flag g : fl) {
            if (tries++ > 8) break;
            if (w.planRoad(f.id, g.node) != null && w.apply(new int[]{World.C_ROAD, pl, f.id, g.node})) return true;
        }
        return false;
    }

    private void connectLoose(World w) {
        World.Building h = w.hqB(pl);
        for (World.Flag f : new ArrayList<>(w.flags.values())) {
            if (f.player != pl || !w.flags.containsKey(f.id)) continue;
            boolean has = false;
            for (int x : f.road) if (x >= 0) has = true;
            if (has || f.id == h.flag) continue;
            connect(w, f.id);
        }
    }

    // ---------------- Angreifen ----------------

    private World.Building tryAttack(World w, World.Building skip) {
        World.Building target = null;
        int bestMargin = Integer.MIN_VALUE, send = 0;
        int lv = lv(w);
        int need = lv == 4 ? 0 : lv == 3 ? 1 : lv == 2 ? 2 : 3;
        for (World.Building t : w.buildings.values()) {
            if (t.player == pl || t == skip || !w.canAttack(t, pl)) continue;
            int avail = w.attackersFor(t, pl);
            if (avail < 2) continue;
            int[] rk = w.insideRanks(t);
            int def = 0;
            for (int k = 0; k < 5; k++) def += rk[k] * (1 + k);
            int margin = avail - def;
            if (World.isHq(t)) margin += 1;
            if (margin >= need && margin > bestMargin) {
                bestMargin = margin;
                target = t;
                send = Math.min(avail, lv >= 3 ? def * 2 + 4 : def * 2 + 2);
                if (lv >= 3 && World.isHq(t)) send = avail;
            }
        }
        if (target != null) w.apply(new int[]{World.C_ATTACK, pl, target.id, send});
        return target;
    }
}
