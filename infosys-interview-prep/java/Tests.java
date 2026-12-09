import java.util.*;

/**
 * Checks every template: published or reported samples first, then random inputs
 * against a brute force. Exits with status 1 on the first mismatch.
 */
public class Tests {
    static long checks = 0;
    static final Random R = new Random(20261211L);

    static void eq(Object want, Object got, String what) {
        checks++;
        if (!Objects.equals(want, got)) {
            System.out.println("FAIL " + what + ": want " + want + " got " + got);
            System.exit(1);
        }
    }

    static int[] rnd(int n, int lo, int hi) {
        int[] a = new int[n];
        for (int i = 0; i < n; i++) a[i] = lo + R.nextInt(hi - lo + 1);
        return a;
    }

    static int[][] rndIntervals(int n, int maxT) {
        int[][] iv = new int[n][];
        for (int i = 0; i < n; i++) {
            int s = R.nextInt(maxT), e = s + R.nextInt(maxT / 2 + 1);
            iv[i] = new int[]{s, e};
        }
        return iv;
    }

    public static void main(String[] args) throws Exception {
        greedySamples();
        greedyBrute();
        wingspan();
        paper();
        java8();
        System.out.println("OK " + checks + " checks");
    }

    // ------------------------------------------------------------------ samples
    static void greedySamples() {
        eq(2, Greedy.maxNonOverlapping(new int[][]{{1, 3}, {1, 2}, {3, 4}}), "G01 6-Dec sample");
        eq(3, Greedy.maxNonOverlapping(new int[][]{{1, 2}, {2, 3}, {3, 4}, {1, 3}}), "G01 LC435 (4-1 kept)");
        eq(2, Greedy.minArrows(new int[][]{{10, 16}, {2, 8}, {1, 6}, {7, 12}}), "G02 LC452");
        eq(4, Greedy.minArrows(new int[][]{{1, 2}, {3, 4}, {5, 6}, {7, 8}}), "G02 LC452 b");
        eq(2, Greedy.minArrows(new int[][]{{1, 2}, {2, 3}, {3, 4}, {4, 5}}), "G02 LC452 c");
        eq("[[1, 6], [8, 10], [15, 18]]", Arrays.deepToString(Greedy.merge(new int[][]{{1, 3}, {2, 6}, {8, 10}, {15, 18}})), "G03");
        eq("[[1, 5]]", Arrays.deepToString(Greedy.merge(new int[][]{{1, 4}, {4, 5}})), "G03 touch");
        eq(2, Greedy.minRooms(new int[]{0, 5, 15}, new int[]{30, 10, 20}), "G04 LC253");
        eq(240.0, Greedy.fractionalKnapsack(new int[]{60, 100, 120}, new int[]{10, 20, 30}, 50), "G05 GfG");
        eq(60L, Greedy.jobSequencing(new int[]{4, 1, 1, 1}, new int[]{20, 10, 40, 30}), "G06 GfG 1");
        eq(142L, Greedy.jobSequencing(new int[]{2, 1, 2, 1, 3}, new int[]{100, 19, 27, 25, 15}), "G06 GfG 2");
        eq(3, Greedy.tasksWithBreaks(new int[]{2, 2, 4, 4}, 2), "G07 reported sample");
        eq(1, Greedy.assignCookies(new int[]{1, 2, 3}, new int[]{1, 1}), "G08 LC455 a");
        eq(2, Greedy.assignCookies(new int[]{1, 2}, new int[]{1, 2, 3}), "G08 LC455 b");
        eq(true, Greedy.canJump(new int[]{2, 3, 1, 1, 4}), "G09 a");
        eq(false, Greedy.canJump(new int[]{3, 2, 1, 0, 4}), "G09 b");
        eq(2, Greedy.minJumps(new int[]{2, 3, 1, 1, 4}), "G09 c");
        eq(3, Greedy.canCompleteCircuit(new int[]{1, 2, 3, 4, 5}, new int[]{3, 4, 5, 1, 2}), "G10 a");
        eq(-1, Greedy.canCompleteCircuit(new int[]{2, 3, 4}, new int[]{3, 4, 3}), "G10 b");
        eq(5, Greedy.candy(new int[]{1, 0, 2}), "G11 a");
        eq(4, Greedy.candy(new int[]{1, 2, 2}), "G11 b");
        eq(3, Greedy.numBoats(new int[]{3, 2, 2, 1}, 3), "G12 a");
        eq(4, Greedy.numBoats(new int[]{3, 5, 3, 4}, 5), "G12 b");
        eq(110, Greedy.twoCitySchedCost(new int[][]{{10, 20}, {30, 200}, {400, 50}, {30, 20}}), "G13");
        eq(Arrays.asList(9, 7, 8), Greedy.partitionLabels("ababcbacadefegdehijhklij"), "G14");
        eq(5, Greedy.maxProfitOne(new int[]{7, 1, 5, 3, 6, 4}), "G15 I");
        eq(7, Greedy.maxProfitMany(new int[]{7, 1, 5, 3, 6, 4}), "G15 II");
        eq(true, Greedy.lemonadeChange(new int[]{5, 5, 5, 10, 20}), "G16 a");
        eq(false, Greedy.lemonadeChange(new int[]{5, 5, 10, 10, 20}), "G16 b");
        eq(3, Greedy.coinsGreedy(new int[]{4, 3, 1}, 6), "G17 greedy fails");
        eq(2, Greedy.coinsDp(new int[]{1, 3, 4}, 6), "G17 dp");
        eq("1219", Greedy.removeKdigits("1432219", 3), "G18 a");
        eq("200", Greedy.removeKdigits("10200", 1), "G18 b");
        eq("0", Greedy.removeKdigits("10", 2), "G18 c");
        eq("9534330", Greedy.largestNumber(new int[]{3, 30, 34, 5, 9}), "G19");
        eq("0", Greedy.largestNumber(new int[]{0, 0}), "G19 zeros");
        eq(8, Greedy.leastInterval("AAABBB".toCharArray(), 2), "G20 a");
        eq(6, Greedy.leastInterval("AAABBB".toCharArray(), 0), "G20 b");
        eq(16, Greedy.leastInterval("AAAAAABCDEFG".toCharArray(), 2), "G20 c");
        eq(29L, Greedy.connectRopes(new int[]{4, 3, 2, 6}), "G21");
        eq(4, Greedy.longestFromEnds(new int[]{2, 1, 5, 4, 3}), "G22 CF1157 a");
        eq(6, Greedy.longestFromEnds(new int[]{1, 3, 5, 6, 5, 4, 2}), "G22 b");
        eq(1, Greedy.longestFromEnds(new int[]{2, 2, 2}), "G22 c");
        eq(4, Greedy.longestFromEnds(new int[]{1, 2, 4, 3}), "G22 d");
        // 6 Dec reported samples
        eq(1L, Greedy.minChangeCoins(new int[]{24, 19, 11}, 4), "G23 s1");
        eq(4L, Greedy.minChangeCoins(new int[]{1}, 0), "G23 s2");
        eq(1L, Greedy.minChangeCoins(new int[]{9, 21, 6, 11, 16}, 4), "G23 s3");
        eq(3L, Greedy.minChangeCoins(new int[]{12, 7, 20}, 0), "G23 s4");
        eq(1L, Greedy.minPulses(new int[]{1, 2, 3, 4, 5, 6}, 3), "G24 s1");
        eq(0L, Greedy.minPulses(new int[]{0, 100, 1000}, 1), "G24 s2");
        eq(4L, Greedy.minPulses(new int[]{1, 3, 6, 9}, 3), "G24 s3");
        eq(4L, Greedy.minPulses(new int[]{5, 1, 10}, 2), "G24 s4");
        eq(2, Greedy.minRefuelStops(100, 10, new int[][]{{10, 60}, {20, 30}, {30, 30}, {60, 40}}), "G27 LC871");
        eq(-1, Greedy.minRefuelStops(100, 1, new int[][]{{10, 100}}), "G27 b");
        eq(0, Greedy.minRefuelStops(1, 1, new int[][]{}), "G27 c");
    }

    // ------------------------------------------------------------------ brute forces
    static void greedyBrute() {
        for (int t = 0; t < 3000; t++) {
            int n = R.nextInt(8);
            int[][] iv = rndIntervals(n, 12);
            eq(bruteNonOverlap(iv), Greedy.maxNonOverlapping(iv), "G01 brute");
            eq(bruteArrows(iv), Greedy.minArrows(iv), "G02 brute");
            eq(bruteMerge(iv), Arrays.deepToString(Greedy.merge(iv)), "G03 brute");
            int[] s = new int[n], e = new int[n];
            for (int i = 0; i < n; i++) { s[i] = iv[i][0]; e[i] = iv[i][1] + 1; }
            eq(bruteRooms(s, e), Greedy.minRooms(s, e), "G04 brute");
        }
        for (int t = 0; t < 2000; t++) {
            int n = R.nextInt(9);
            int[] d = rnd(n, 1, 5), p = rnd(n, 1, 50);
            eq(bruteJobs(d, p), Greedy.jobSequencing(d, p), "G06 brute");
            if (t < 700) {
                int k = 1 + R.nextInt(3);
                int[] dl = rnd(Math.min(n, 6), 1, 9);
                eq(bruteBreaks(dl, k), Greedy.tasksWithBreaks(dl, k), "G07 brute");
            }
            int[] g = rnd(R.nextInt(7), 1, 9), sz = rnd(R.nextInt(7), 1, 9);
            eq(bruteMatch(g, sz, false), Greedy.assignCookies(g, sz), "G08 brute");
            eq(bruteMatch(g, sz, true), Greedy.assignCookiesSameParity(g, sz), "G08 parity brute");
        }
        for (int t = 0; t < 3000; t++) {
            int n = 1 + R.nextInt(9);
            int[] a = rnd(n, 0, 4);
            eq(bruteReach(a) >= 0, Greedy.canJump(a), "G09 brute reach");
            if (bruteReach(a) >= 0) eq(bruteReach(a), Greedy.minJumps(a), "G09 brute jumps");
            int[] gas = rnd(n, 0, 6), cost = rnd(n, 0, 6);
            int gs = Greedy.canCompleteCircuit(gas, cost);
            int bs = bruteGas(gas, cost);
            eq(bs == -1, gs == -1, "G10 brute exists");
            if (gs != -1) eq(true, circuitOk(gas, cost, gs), "G10 brute start works");
            int[] rt = rnd(n, 0, 4);
            eq(bruteCandy(rt), Greedy.candy(rt), "G11 brute");
            int[] pw = rnd(n, 1, 6);
            int lim = 6 + R.nextInt(4);
            eq(bruteBoats(pw, lim), Greedy.numBoats(pw, lim), "G12 brute");
            int[] pr = rnd(n, 1, 12);
            eq(bruteOne(pr), Greedy.maxProfitOne(pr), "G15 I brute");
            eq(bruteMany(pr), Greedy.maxProfitMany(pr), "G15 II brute");
            eq(bruteParity(pr), Greedy.maxProfitParity(pr), "G15 parity brute");
            int[] bills = new int[n];
            for (int i = 0; i < n; i++) bills[i] = new int[]{5, 5, 10, 20}[R.nextInt(4)];
            eq(bruteLemon(bills, 0, 0, 0), Greedy.lemonadeChange(bills), "G16 brute");
        }
        for (int t = 0; t < 400; t++) {
            int half = 1 + R.nextInt(4);
            int[][] c = new int[2 * half][];
            for (int i = 0; i < c.length; i++) c[i] = new int[]{R.nextInt(50), R.nextInt(50)};
            eq(bruteTwoCity(c), Greedy.twoCitySchedCost(c), "G13 brute");
        }
        for (int t = 0; t < 2000; t++) {
            int n = 1 + R.nextInt(9);
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < n; i++) sb.append((char) ('a' + R.nextInt(3)));
            eq(brutePartition(sb.toString()), Greedy.partitionLabels(sb.toString()), "G14 brute");
        }
        int[] indian = {2000, 500, 200, 100, 50, 20, 10, 5, 2, 1};
        for (int amt = 0; amt <= 3000; amt++) eq(Greedy.coinsDp(indian, amt), Greedy.coinsGreedy(indian, amt), "G17 canonical");
        for (int t = 0; t < 2000; t++) {
            int n = 1 + R.nextInt(8), k = R.nextInt(n + 1);
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < n; i++) sb.append((char) ('0' + R.nextInt(10)));
            eq(bruteRemoveK(sb.toString(), k), Greedy.removeKdigits(sb.toString(), k), "G18 brute");
        }
        for (int t = 0; t < 1500; t++) {
            int[] a = rnd(1 + R.nextInt(5), 0, 120);
            eq(bruteLargest(a), Greedy.largestNumber(a), "G19 brute");
            int[] ropes = rnd(1 + R.nextInt(6), 1, 20);
            eq(bruteRopes(ropes), Greedy.connectRopes(ropes), "G21 brute");
        }
        for (int t = 0; t < 600; t++) {
            int n = 1 + R.nextInt(8);
            char[] tasks = new char[n];
            for (int i = 0; i < n; i++) tasks[i] = (char) ('A' + R.nextInt(3));
            int gap = R.nextInt(3);
            eq(bruteSchedule(tasks, gap), Greedy.leastInterval(tasks, gap), "G20 brute");
        }
        for (int t = 0; t < 4000; t++) {
            int[] a = rnd(1 + R.nextInt(9), 1, 6);
            eq(bruteEnds(a, 0, a.length - 1, Long.MIN_VALUE), Greedy.longestFromEnds(a), "G22 brute");
        }
        for (int t = 0; t < 3000; t++) {
            int[] p = rnd(1 + R.nextInt(6), 1, 30);
            int c = R.nextInt(8);
            eq(bruteChange(p, new boolean[p.length], c), Greedy.minChangeCoins(p, c), "G23 brute");
        }
        for (int t = 0; t < 3000; t++) {
            int[] th = rnd(1 + R.nextInt(6), 0, 9);
            int k = 1 + R.nextInt(th.length);
            eq(brutePulses(th, k), Greedy.minPulses(th, k), "G24 brute");
        }
        for (int t = 0; t < 3000; t++) {
            int n = R.nextInt(9);
            int[] pr = rnd(n, 1, 9);
            boolean[] fz = new boolean[n];
            for (int i = 0; i < n; i++) fz[i] = R.nextBoolean();
            long b = R.nextInt(30), bag = R.nextInt(8);
            eq(bruteShop(pr, fz, b, bag), Greedy.maxItems(pr, fz, b, bag), "G25 brute");
        }
        for (int t = 0; t < 1500; t++) {
            int n = 1 + R.nextInt(4);
            int[] a = rnd(n, 0, 20), b = rnd(n, 0, 20), c = rnd(n, 0, 20);
            eq(bruteTriples(a, b, c), Greedy.minTripleSpread(a, b, c), "G26 brute");
        }
        for (int t = 0; t < 2000; t++) {
            int n = R.nextInt(6), target = 1 + R.nextInt(40), start = 1 + R.nextInt(15);
            int[][] st = new int[n][];
            int[] pos = rnd(n, 1, target - 1 < 1 ? 1 : target - 1);
            Arrays.sort(pos);
            for (int i = 0; i < n; i++) st[i] = new int[]{pos[i], 1 + R.nextInt(15)};
            eq(bruteRefuel(target, start, st, 0), Greedy.minRefuelStops(target, start, st), "G27 brute");
        }
        // fractional knapsack: compare with a 1/100-unit discretised DP on small cases
        for (int t = 0; t < 300; t++) {
            int n = 1 + R.nextInt(4);
            int[] v = rnd(n, 1, 30), w = rnd(n, 1, 6);
            int cap = R.nextInt(15);
            double best = bruteFractional(v, w, cap);
            double got = Greedy.fractionalKnapsack(v, w, cap);
            eq(true, Math.abs(best - got) < 1e-6, "G05 brute " + best + " vs " + got);
        }
    }

    static int bruteNonOverlap(int[][] iv) {
        int n = iv.length, best = 0;
        for (int m = 0; m < (1 << n); m++) {
            List<int[]> pick = new ArrayList<>();
            for (int i = 0; i < n; i++) if ((m >> i & 1) == 1) pick.add(iv[i]);
            boolean ok = true;
            for (int i = 0; i < pick.size() && ok; i++)
                for (int j = i + 1; j < pick.size(); j++) {
                    int[] a = pick.get(i), b = pick.get(j);
                    boolean compatible = a[1] <= b[0] || b[1] <= a[0]; // one ends before the other starts
                    if (!compatible) { ok = false; break; }
                }
            if (ok) best = Math.max(best, pick.size());
        }
        return best;
    }

    static int bruteArrows(int[][] iv) {
        if (iv.length == 0) return 0;
        List<Integer> cand = new ArrayList<>();
        for (int[] x : iv) cand.add(x[1]);
        int n = cand.size(), best = Integer.MAX_VALUE;
        for (int m = 1; m < (1 << n); m++) {
            boolean all = true;
            for (int[] x : iv) {
                boolean hit = false;
                for (int i = 0; i < n; i++) if ((m >> i & 1) == 1 && x[0] <= cand.get(i) && cand.get(i) <= x[1]) hit = true;
                if (!hit) { all = false; break; }
            }
            if (all) best = Math.min(best, Integer.bitCount(m));
        }
        return best;
    }

    static String bruteMerge(int[][] iv) {
        boolean[] cov = new boolean[100];
        for (int[] x : iv) for (int p = 2 * x[0]; p <= 2 * x[1]; p++) cov[p] = true;
        List<int[]> out = new ArrayList<>();
        for (int p = 0; p < cov.length; p++) {
            if (cov[p] && (p == 0 || !cov[p - 1])) {
                int q = p;
                while (q + 1 < cov.length && cov[q + 1]) q++;
                out.add(new int[]{p / 2, q / 2});
            }
        }
        return Arrays.deepToString(out.toArray(new int[0][]));
    }

    static int bruteRooms(int[] s, int[] e) {
        int best = 0;
        for (int t = 0; t < 40; t++) {
            int c = 0;
            for (int i = 0; i < s.length; i++) if (s[i] <= t && t < e[i]) c++;
            best = Math.max(best, c);
        }
        return best;
    }

    static long bruteJobs(int[] d, int[] p) {
        int n = d.length;
        long best = 0;
        for (int m = 0; m < (1 << n); m++) {
            List<Integer> ds = new ArrayList<>();
            long sum = 0;
            for (int i = 0; i < n; i++) if ((m >> i & 1) == 1) { ds.add(d[i]); sum += p[i]; }
            Collections.sort(ds);
            boolean ok = true;
            for (int i = 0; i < ds.size(); i++) if (i + 1 > ds.get(i)) ok = false;
            if (ok) best = Math.max(best, sum);
        }
        return best;
    }

    // tries every order of every subset
    static int bruteBreaks(int[] d, int k) {
        int n = d.length, best = 0;
        int[] perm = new int[n];
        for (int i = 0; i < n; i++) perm[i] = i;
        best = permBreaks(d, k, perm, 0);
        return best;
    }

    static int permBreaks(int[] d, int k, int[] perm, int idx) {
        if (idx == perm.length) {
            // do tasks in this order, skipping a task costs nothing; best prefix-greedy over the order
            return bestInOrder(d, k, perm, 0, 0);
        }
        int best = 0;
        for (int i = idx; i < perm.length; i++) {
            int t = perm[idx]; perm[idx] = perm[i]; perm[i] = t;
            best = Math.max(best, permBreaks(d, k, perm, idx + 1));
            t = perm[idx]; perm[idx] = perm[i]; perm[i] = t;
        }
        return best;
    }

    static int bestInOrder(int[] d, int k, int[] perm, int pos, int done) {
        if (pos == perm.length) return done;
        int skip = bestInOrder(d, k, perm, pos + 1, done);
        long j = done + 1, finish = j + (j - 1) / k;
        int take = finish <= d[perm[pos]] ? bestInOrder(d, k, perm, pos + 1, done + 1) : -1;
        return Math.max(skip, take);
    }

    static int bruteMatch(int[] g, int[] s, boolean parity) {
        int[] matchOf = new int[s.length];
        Arrays.fill(matchOf, -1);
        int res = 0;
        for (int i = 0; i < g.length; i++) if (aug(i, g, s, parity, matchOf, new boolean[s.length])) res++;
        return res;
    }

    static boolean aug(int i, int[] g, int[] s, boolean parity, int[] matchOf, boolean[] vis) {
        for (int c = 0; c < s.length; c++) {
            if (vis[c] || s[c] < g[i] || (parity && (s[c] % 2) != (g[i] % 2))) continue;
            vis[c] = true;
            if (matchOf[c] == -1 || aug(matchOf[c], g, s, parity, matchOf, vis)) { matchOf[c] = i; return true; }
        }
        return false;
    }

    static int bruteReach(int[] a) {
        int n = a.length;
        int[] dist = new int[n];
        Arrays.fill(dist, -1);
        dist[0] = 0;
        Deque<Integer> q = new ArrayDeque<>();
        q.add(0);
        while (!q.isEmpty()) {
            int u = q.poll();
            for (int s = 1; s <= a[u] && u + s < n; s++) if (dist[u + s] == -1) { dist[u + s] = dist[u] + 1; q.add(u + s); }
        }
        return dist[n - 1];
    }

    static boolean circuitOk(int[] gas, int[] cost, int st) {
        int n = gas.length;
        long tank = 0;
        for (int k = 0; k < n; k++) {
            int i = (st + k) % n;
            tank += gas[i] - cost[i];
            if (tank < 0) return false;
        }
        return true;
    }

    static int bruteGas(int[] gas, int[] cost) {
        for (int s = 0; s < gas.length; s++) if (circuitOk(gas, cost, s)) return s;
        return -1;
    }

    static int bruteCandy(int[] r) {
        int n = r.length;
        int[] c = new int[n];
        Arrays.fill(c, 1);
        boolean changed = true;
        while (changed) {
            changed = false;
            for (int i = 0; i < n; i++) {
                if (i > 0 && r[i] > r[i - 1] && c[i] <= c[i - 1]) { c[i] = c[i - 1] + 1; changed = true; }
                if (i + 1 < n && r[i] > r[i + 1] && c[i] <= c[i + 1]) { c[i] = c[i + 1] + 1; changed = true; }
            }
        }
        int s = 0;
        for (int x : c) s += x;
        return s;
    }

    static int bruteBoats(int[] w, int limit) {
        int n = w.length;
        int[] dp = new int[1 << n];
        Arrays.fill(dp, Integer.MAX_VALUE);
        dp[0] = 0;
        for (int m = 0; m < (1 << n); m++) {
            if (dp[m] == Integer.MAX_VALUE) continue;
            int i = 0;
            while (i < n && (m >> i & 1) == 1) i++;
            if (i == n) continue;
            int m1 = m | (1 << i);
            dp[m1] = Math.min(dp[m1], dp[m] + 1);
            for (int j = i + 1; j < n; j++)
                if ((m >> j & 1) == 0 && w[i] + w[j] <= limit) {
                    int m2 = m1 | (1 << j);
                    dp[m2] = Math.min(dp[m2], dp[m] + 1);
                }
        }
        return dp[(1 << n) - 1];
    }

    static int bruteTwoCity(int[][] c) {
        int n = c.length, best = Integer.MAX_VALUE;
        for (int m = 0; m < (1 << n); m++) {
            if (Integer.bitCount(m) != n / 2) continue;
            int s = 0;
            for (int i = 0; i < n; i++) s += ((m >> i & 1) == 1) ? c[i][0] : c[i][1];
            best = Math.min(best, s);
        }
        return best;
    }

    static List<Integer> brutePartition(String s) {
        int n = s.length();
        List<Integer> best = null;
        for (int m = 0; m < (1 << (n - 1)); m++) {
            List<String> parts = new ArrayList<>();
            int start = 0;
            for (int i = 0; i < n - 1; i++) if ((m >> i & 1) == 1) { parts.add(s.substring(start, i + 1)); start = i + 1; }
            parts.add(s.substring(start));
            boolean ok = true;
            for (int a = 0; a < parts.size() && ok; a++)
                for (int b = a + 1; b < parts.size() && ok; b++)
                    for (char ch : parts.get(a).toCharArray()) if (parts.get(b).indexOf(ch) >= 0) { ok = false; break; }
            if (ok && (best == null || parts.size() > best.size())) {
                best = new ArrayList<>();
                for (String p : parts) best.add(p.length());
            }
        }
        return best;
    }

    static int bruteOne(int[] p) {
        int best = 0;
        for (int i = 0; i < p.length; i++) for (int j = i + 1; j < p.length; j++) best = Math.max(best, p[j] - p[i]);
        return best;
    }

    static int bruteMany(int[] p) {          // DP: hold or not
        int cash = 0, hold = Integer.MIN_VALUE / 2;
        for (int x : p) { int c2 = Math.max(cash, hold + x); hold = Math.max(hold, cash - x); cash = c2; }
        return cash;
    }

    static long bruteParity(int[] p) {
        long best = 0;
        for (int i = 0; i < p.length; i++)
            for (int j = i + 1; j < p.length; j++)
                if ((p[i] % 2) != (p[j] % 2)) best = Math.max(best, p[j] - p[i]);
        return best;
    }

    static boolean bruteLemon(int[] b, int i, int fives, int tens) {
        if (i == b.length) return true;
        if (b[i] == 5) return bruteLemon(b, i + 1, fives + 1, tens);
        if (b[i] == 10) return fives > 0 && bruteLemon(b, i + 1, fives - 1, tens + 1);
        boolean ok = false;
        if (tens > 0 && fives > 0) ok = bruteLemon(b, i + 1, fives - 1, tens - 1);
        if (!ok && fives >= 3) ok = bruteLemon(b, i + 1, fives - 3, tens);
        return ok;
    }

    static String bruteRemoveK(String num, int k) {
        int n = num.length();
        String best = null;
        for (int m = 0; m < (1 << n); m++) {
            if (Integer.bitCount(m) != k) continue;
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < n; i++) if ((m >> i & 1) == 0) sb.append(num.charAt(i));
            String r = sb.toString().replaceFirst("^0+", "");
            if (r.isEmpty()) r = "0";
            if (best == null || r.length() < best.length() || (r.length() == best.length() && r.compareTo(best) < 0)) best = r;
        }
        return best;
    }

    static String bruteLargest(int[] a) {
        List<String> all = new ArrayList<>();
        permStrings(a, 0, all);
        String best = "";
        for (String s : all) {
            String r = s.replaceFirst("^0+(?=.)", "");
            if (r.length() > best.length() || (r.length() == best.length() && r.compareTo(best) > 0)) best = r;
        }
        return best;
    }

    static void permStrings(int[] a, int idx, List<String> out) {
        if (idx == a.length) {
            StringBuilder sb = new StringBuilder();
            for (int x : a) sb.append(x);
            out.add(sb.toString());
            return;
        }
        for (int i = idx; i < a.length; i++) {
            int t = a[idx]; a[idx] = a[i]; a[i] = t;
            permStrings(a, idx + 1, out);
            t = a[idx]; a[idx] = a[i]; a[i] = t;
        }
    }

    static long bruteRopes(int[] a) {
        List<Long> l = new ArrayList<>();
        for (int x : a) l.add((long) x);
        return ropesRec(l);
    }

    static long ropesRec(List<Long> l) {
        if (l.size() <= 1) return 0;
        long best = Long.MAX_VALUE;
        for (int i = 0; i < l.size(); i++)
            for (int j = i + 1; j < l.size(); j++) {
                List<Long> nl = new ArrayList<>();
                for (int k = 0; k < l.size(); k++) if (k != i && k != j) nl.add(l.get(k));
                long s = l.get(i) + l.get(j);
                nl.add(s);
                best = Math.min(best, s + ropesRec(nl));
            }
        return best;
    }

    // BFS over (remaining counts, last time each task ran) is heavy; simulate every
    // choice of next task or idle with memo on (counts, cooldowns).
    static int bruteSchedule(char[] tasks, int n) {
        int[] cnt = new int[3];
        for (char t : tasks) cnt[t - 'A']++;
        return schedRec(cnt, new int[3], n, new HashMap<>());
    }

    static int schedRec(int[] cnt, int[] cool, int n, Map<String, Integer> memo) {
        if (cnt[0] + cnt[1] + cnt[2] == 0) return 0;
        String key = Arrays.toString(cnt) + Arrays.toString(cool);
        Integer m = memo.get(key);
        if (m != null) return m;
        int best = Integer.MAX_VALUE;
        int[] nc = new int[3];
        for (int i = 0; i < 3; i++) nc[i] = Math.max(0, cool[i] - 1);
        if (cool[0] + cool[1] + cool[2] > 0) best = Math.min(best, 1 + schedRec(cnt, nc, n, memo)); // idle
        for (int t = 0; t < 3; t++) {
            if (cnt[t] == 0 || cool[t] > 0) continue;
            int[] c2 = cnt.clone(); c2[t]--;
            int[] k2 = nc.clone(); k2[t] = n;
            best = Math.min(best, 1 + schedRec(c2, k2, n, memo));
        }
        memo.put(key, best);
        return best;
    }

    static int bruteEnds(int[] a, int i, int j, long last) {
        if (i > j) return 0;
        int best = 0;
        if (a[i] > last) best = Math.max(best, 1 + bruteEnds(a, i + 1, j, a[i]));
        if (a[j] > last) best = Math.max(best, 1 + bruteEnds(a, i, j - 1, a[j]));
        return best;
    }

    // every order and every pay/change choice
    static long bruteChange(int[] p, boolean[] used, long coins) {
        boolean any = false;
        long best = Long.MAX_VALUE;
        for (int i = 0; i < p.length; i++) {
            if (used[i]) continue;
            any = true;
            used[i] = true;
            int r = p[i] % 5;
            if (r == 0) best = Math.min(best, bruteChange(p, used, coins));
            else {
                if (coins >= r) {
                    long sub = bruteChange(p, used, coins - r);
                    if (sub != Long.MAX_VALUE) best = Math.min(best, sub);
                }
                long sub = bruteChange(p, used, coins + (5 - r));
                if (sub != Long.MAX_VALUE) best = Math.min(best, (5 - r) + sub);
            }
            used[i] = false;
        }
        return any ? best : 0;
    }

    // Dijkstra-like BFS over (resonance, activated mask), pulses as the cost
    static long brutePulses(int[] th, int k) {
        int n = th.length;
        long[][] best = new long[20][1 << n];
        for (long[] row : best) Arrays.fill(row, Long.MAX_VALUE);
        Deque<int[]> dq = new ArrayDeque<>();
        best[0][0] = 0;
        dq.add(new int[]{0, 0});
        long ans = Long.MAX_VALUE;
        while (!dq.isEmpty()) {
            int[] s = dq.pollFirst();
            int res = s[0], mask = s[1];
            long c = best[res][mask];
            if (Integer.bitCount(mask) >= k) { ans = Math.min(ans, c); continue; }
            if (res + 1 < 20 && c + 1 < best[res + 1][mask]) { best[res + 1][mask] = c + 1; dq.addLast(new int[]{res + 1, mask}); }
            for (int i = 0; i < n; i++) {
                if ((mask >> i & 1) == 1 || th[i] > res || res + 1 >= 20) continue;
                int nm = mask | (1 << i);
                if (c < best[res + 1][nm]) { best[res + 1][nm] = c; dq.addFirst(new int[]{res + 1, nm}); }
            }
        }
        return ans;
    }

    static int bruteShop(int[] p, boolean[] fz, long b, long bag) {
        int n = p.length, best = 0;
        for (int m = 0; m < (1 << n); m++) {
            long cost = 0;
            boolean anyFrozen = false;
            for (int i = 0; i < n; i++) if ((m >> i & 1) == 1) { cost += p[i]; anyFrozen |= fz[i]; }
            if (anyFrozen) cost += bag;
            if (cost <= b) best = Math.max(best, Integer.bitCount(m));
        }
        return best;
    }

    static long bruteTriples(int[] a, int[] b, int[] c) {
        List<int[]> pb = new ArrayList<>(), pc = new ArrayList<>();
        perms(b, 0, pb);
        perms(c, 0, pc);
        long best = Long.MAX_VALUE;
        for (int[] y : pb)
            for (int[] z : pc) {
                long s = 0;
                for (int i = 0; i < a.length; i++)
                    s += Math.max(a[i], Math.max(y[i], z[i])) - Math.min(a[i], Math.min(y[i], z[i]));
                best = Math.min(best, s);
            }
        return best;
    }

    static void perms(int[] a, int idx, List<int[]> out) {
        if (idx == a.length) { out.add(a.clone()); return; }
        for (int i = idx; i < a.length; i++) {
            int t = a[idx]; a[idx] = a[i]; a[i] = t;
            perms(a, idx + 1, out);
            t = a[idx]; a[idx] = a[i]; a[i] = t;
        }
    }

    static int bruteRefuel(int target, int start, int[][] st, int from) {
        int n = st.length, best = Integer.MAX_VALUE;
        for (int m = 0; m < (1 << n); m++) {
            long fuel = start;
            boolean ok = true;
            for (int i = 0; i < n && ok; i++) {
                if (fuel >= target) break;
                if (st[i][0] > fuel) ok = false;
                else if ((m >> i & 1) == 1) fuel += st[i][1];
            }
            if (ok && fuel >= target) best = Math.min(best, Integer.bitCount(m));
        }
        return best == Integer.MAX_VALUE ? -1 : best;
    }

    static double bruteFractional(int[] v, int[] w, int cap) {
        // try every order of items and fill greedily in that order; the max over orders
        // is the LP optimum for this problem
        List<int[]> orders = new ArrayList<>();
        int[] idx = new int[v.length];
        for (int i = 0; i < idx.length; i++) idx[i] = i;
        perms(idx, 0, orders);
        double best = 0;
        for (int[] o : orders) {
            double total = 0;
            int left = cap;
            for (int i : o) {
                int take = Math.min(left, w[i]);
                total += (double) v[i] * take / w[i];
                left -= take;
            }
            best = Math.max(best, total);
        }
        return best;
    }

    // ------------------------------------------------------------------ Wingspan
    static void wingspan() {
        try {
            String input = "3\n10 20\n30\n[4, 5]\n-6\n";
            long[] v = Wingspan.readAllLongs(new java.io.ByteArrayInputStream(input.getBytes("UTF-8")));
            eq("[3, 10, 20, 30, 4, 5, -6]", Arrays.toString(v), "W00 reader");
        } catch (java.io.IOException e) { throw new RuntimeException(e); }
        eq(3, Wingspan.divisorDigitSumCount(new int[]{12, 15, 9, 18}, 3), "W01 s1");
        eq(4, Wingspan.divisorDigitSumCount(new int[]{10, 20, 12, 24}, 2), "W01 s2");
        for (int t = 0; t < 3000; t++) {
            int pairs = R.nextInt(6), k = R.nextInt(16);
            List<Integer> l = new ArrayList<>();
            for (int i = 0; i < pairs; i++) { int x = R.nextInt(16); l.add(x); l.add(x ^ k); }
            int u = R.nextInt(16);
            // the unpaired value must not be able to pair with another leftover; pick u whose
            // partner count equals its own count so it stays the single odd one out
            l.add(u);
            Collections.shuffle(l, R);
            int[] a = new int[l.size()];
            for (int i = 0; i < a.length; i++) a[i] = l.get(i);
            eq(u, Wingspan.unpairedByXorConstantSpace(a, k), "W02 xor trick");
            if (k != 0) {
                // HashMap version: valid when u's group is unbalanced by exactly one on u's side
                int cu = 0, cp = 0;
                for (int x : a) { if (x == u) cu++; if (x == (u ^ k)) cp++; }
                if (cu == cp + 1) eq(u, Wingspan.unpairedByXor(a, k), "W02 map");
            } else {
                eq(u, Wingspan.unpairedByXor(a, k), "W02 map k=0");
            }
        }
        for (int t = 0; t < 3000; t++) {
            int[] a = rnd(R.nextInt(10), -4, 4);
            long brute = 0;
            for (int i = 0; i < a.length; i++) for (int j = i + 1; j < a.length; j++) if (a[i] + a[j] == 0 && (i + j) % 2 == 1) brute++;
            eq(brute, Wingspan.zeroSumOddIndexPairs(a), "W03 brute");
        }
        eq(2, Wingspan.misplacedCount(new int[]{10, 20, 30}), "W04 reported");
        eq(0, Wingspan.misplacedCount(new int[]{1, 9, 2, 8, 3}), "W04 b");
        eq(1, Wingspan.thirdMax(new int[]{3, 2, 1}), "W05 LC414 a");
        eq(2, Wingspan.thirdMax(new int[]{1, 2}), "W05 LC414 b");
        eq(1, Wingspan.thirdMax(new int[]{2, 2, 3, 1}), "W05 LC414 c");
        eq("[8, 9]", Arrays.toString(Wingspan.maxEvenOdd(new int[]{1, 8, 9, 4})), "W06");
        eq("[-2, -1]", Arrays.toString(Wingspan.maxEvenOdd(new int[]{-3, -2, -1})), "W06 neg");
    }

    // ------------------------------------------------------------------ Java 8 + Singleton
    static void java8() throws Exception {
        List<Java8.Emp> e = Arrays.asList(new Java8.Emp("Asha", "Eng", 90000), new Java8.Emp("Ravi", "Eng", 75000),
                new Java8.Emp("Neha", "Eng", 75000), new Java8.Emp("Meera", "Sales", 82000),
                new Java8.Emp("Sara", "Sales", 95000), new Java8.Emp("Arjun", "HR", 45000));
        eq("{Eng=3, HR=1, Sales=2}", Java8.countByDept(e).toString(), "J8A count");
        eq(Optional.of(90000), Java8.secondHighestSalary(e), "J8A second");
        eq(Optional.empty(), Java8.secondHighestSalary(Arrays.asList(new Java8.Emp("A", "X", 1), new Java8.Emp("B", "X", 1))), "J8A second none");
        Map<String, Optional<Java8.Emp>> top = Java8.topEarnerByDept(e);
        eq("Asha Arjun Sara", top.get("Eng").get().name + " " + top.get("HR").get().name + " " + top.get("Sales").get().name, "J8A top");
        eq("[Sara, Asha, Meera, Neha, Ravi, Arjun]", Java8.namesBySalaryThenName(e).toString(), "J8A sort");
        eq("{b=1, a=3, n=2}", Java8.charFrequency("banana").toString(), "J8A freq");
        eq(56, Java8.sumOfSquaresOfEvens(Arrays.asList(1, 2, 3, 4, 5, 6)), "J8A squares");
        eq("[1, 2, 3, 4]", Java8.flatten(Arrays.asList(Arrays.asList(1, 2), Collections.<Integer>emptyList(), Arrays.asList(3, 4))).toString(), "J8A flat");
        final Set<Object> seen = Collections.synchronizedSet(Collections.newSetFromMap(new IdentityHashMap<Object, Boolean>()));
        Thread[] ts = new Thread[16];
        for (int i = 0; i < ts.length; i++) {
            ts[i] = new Thread(() -> { seen.add(Java8.Config.getInstance()); seen.add(Java8.Registry.getInstance()); Java8.Logger.INSTANCE.log("x"); });
            ts[i].start();
        }
        for (Thread t : ts) t.join();
        eq(2, seen.size(), "J8B one instance each");
        eq(16, Java8.Logger.INSTANCE.lines(), "J8B enum");
    }

    // ------------------------------------------------------------------ Paper
    static Paper.ListNode list(int... v) {
        Paper.ListNode dummy = new Paper.ListNode(0), c = dummy;
        for (int x : v) { c.next = new Paper.ListNode(x); c = c.next; }
        return dummy.next;
    }

    static String str(Paper.ListNode h) {
        StringBuilder sb = new StringBuilder();
        while (h != null) { sb.append(h.val).append(' '); h = h.next; }
        return sb.toString().trim();
    }

    static Paper.TreeNode bstInsert(Paper.TreeNode t, int v) {
        if (t == null) return new Paper.TreeNode(v);
        if (v < t.val) t.left = bstInsert(t.left, v); else t.right = bstInsert(t.right, v);
        return t;
    }

    static int height(Paper.TreeNode t) { return t == null ? 0 : 1 + Math.max(height(t.left), height(t.right)); }

    static void paper() {
        Paper.MyQueue q = new Paper.MyQueue();
        Deque<Integer> ref = new ArrayDeque<>();
        Paper.LinkedStack st = new Paper.LinkedStack();
        Deque<Integer> refSt = new ArrayDeque<>();
        Paper.MinHeap heap = new Paper.MinHeap();
        PriorityQueue<Integer> refHeap = new PriorityQueue<>();
        for (int t = 0; t < 20000; t++) {
            int op = R.nextInt(3), x = R.nextInt(100);
            if (op == 0 || ref.isEmpty()) { q.push(x); ref.addLast(x); } else if (op == 1) eq(ref.pollFirst(), q.pop(), "D01 pop"); else eq(ref.peekFirst(), q.peek(), "D01 peek");
            if (op == 0 || refSt.isEmpty()) { st.push(x); refSt.push(x); } else if (op == 1) eq(refSt.pop(), st.pop(), "D02 pop"); else eq(refSt.peek(), st.peek(), "D02 peek");
            if (op == 0 || refHeap.isEmpty()) { heap.add(x); refHeap.add(x); } else eq(refHeap.poll(), heap.poll(), "D12 poll");
        }
        for (int t = 0; t < 2000; t++) {
            int n = 1 + R.nextInt(12);
            TreeSet<Integer> set = new TreeSet<>();
            while (set.size() < n) set.add(R.nextInt(1000));
            Integer[] s = set.toArray(new Integer[0]);
            int rot = R.nextInt(n);
            int[] a = new int[n];
            for (int i = 0; i < n; i++) a[i] = s[(i + rot) % n];
            eq(s[0], Paper.findMinRotated(a), "D03");
        }
        eq("4", str(Paper.kthFromEnd(list(1, 2, 3, 4, 5), 2)).substring(0, 1), "D04 kth");
        eq(null, Paper.kthFromEnd(list(1, 2), 3), "D04 short");
        eq("5 4 3 2 1", str(Paper.reverse(list(1, 2, 3, 4, 5))), "D04 reverse");
        for (int t = 0; t < 500; t++) {
            int n = 1 + R.nextInt(10);
            Paper.ListNode[] nodes = new Paper.ListNode[n];
            for (int i = 0; i < n; i++) nodes[i] = new Paper.ListNode(i);
            for (int i = 0; i + 1 < n; i++) nodes[i].next = nodes[i + 1];
            int pos = R.nextInt(n + 1) - 1;  // -1 = no cycle
            if (pos >= 0) nodes[n - 1].next = nodes[pos];
            eq(pos >= 0 ? nodes[pos] : null, Paper.cycleStart(nodes[0]), "D05");
        }
        for (int t = 0; t < 1000; t++) {
            Paper.TreeNode a = null, b = null;
            List<Integer> all = new ArrayList<>();
            for (int i = R.nextInt(10); i > 0; i--) { int v = R.nextInt(50); a = bstInsert(a, v); all.add(v); }
            for (int i = R.nextInt(10); i > 0; i--) { int v = R.nextInt(50); b = bstInsert(b, v); all.add(v); }
            Collections.sort(all);
            Paper.TreeNode m = Paper.mergeBsts(a, b);
            List<Integer> got = new ArrayList<>();
            Paper.inorder(m, got);
            eq(all, got, "D06 order");
            int h = height(m), size = all.size();
            eq(true, size == 0 || h <= 32 - Integer.numberOfLeadingZeros(size), "D06 balanced");
        }
        eq(8L, Paper.countProductLessThanK(new int[]{10, 5, 2, 6}, 100), "D07 LC713");
        for (int t = 0; t < 2000; t++) {
            int[] a = rnd(R.nextInt(9), 1, 6);
            long k = R.nextInt(60), brute = 0;
            for (int i = 0; i < a.length; i++) { long p = 1; for (int j = i; j < a.length; j++) { p *= a[j]; if (p < k) brute++; } }
            eq(brute, Paper.countProductLessThanK(a, k), "D07 brute");
        }
        for (int t = 0; t < 500; t++) {
            int n = 1 + R.nextInt(7), m = R.nextInt(12);
            int[][] edges = new int[m][];
            for (int i = 0; i < m; i++) edges[i] = new int[]{R.nextInt(n), R.nextInt(n), R.nextInt(10)};
            long[][] fw = new long[n][n];
            long INF = Long.MAX_VALUE / 4;
            for (long[] row : fw) Arrays.fill(row, INF);
            for (int i = 0; i < n; i++) fw[i][i] = 0;
            for (int[] e : edges) { fw[e[0]][e[1]] = Math.min(fw[e[0]][e[1]], e[2]); fw[e[1]][e[0]] = Math.min(fw[e[1]][e[0]], e[2]); }
            for (int k = 0; k < n; k++) for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) if (fw[i][k] + fw[k][j] < fw[i][j]) fw[i][j] = fw[i][k] + fw[k][j];
            long[] d = Paper.dijkstra(n, edges, 0);
            for (int i = 0; i < n; i++) eq(fw[0][i] >= INF ? Long.MAX_VALUE : fw[0][i], d[i], "D08 vs Floyd");
        }
        Paper.LRUCache lru = new Paper.LRUCache(2);
        lru.putValue(1, 1); lru.putValue(2, 2);
        eq(1, lru.getValue(1), "D09 a");
        lru.putValue(3, 3);
        eq(-1, lru.getValue(2), "D09 evicted");
        lru.putValue(4, 4);
        eq(-1, lru.getValue(1), "D09 evicted 2");
        eq(3, lru.getValue(3), "D09 c");
        eq(4, lru.getValue(4), "D09 d");
        for (int t = 0; t < 2000; t++) {
            int[] a = rnd(1 + R.nextInt(8), 0, 9);
            TreeSet<Integer> ts = new TreeSet<>();
            for (int x : a) ts.add(x);
            eq(ts.size() < 2 ? -1 : ts.lower(ts.last()), Paper.secondLargest(a), "D10 second");
            int[] b = a.clone(), c = a.clone();
            Paper.quickSort(b, 0, b.length - 1);
            Paper.mergeSort(c, 0, c.length - 1, new int[c.length]);
            int[] s = a.clone();
            Arrays.sort(s);
            eq(Arrays.toString(s), Arrays.toString(b), "D11 quick");
            eq(Arrays.toString(s), Arrays.toString(c), "D11 merge");
            long brute = Long.MIN_VALUE;
            int[] signed = rnd(a.length, -4, 4);
            for (int i = 0; i < signed.length; i++) { long p = 1; for (int j = i; j < signed.length; j++) { p *= signed[j]; brute = Math.max(brute, p); } }
            eq(brute, Paper.maxProduct(signed), "D13 brute");
        }
        eq('l', Paper.firstUnique("leetcode"), "D10 unique a");
        eq('v', Paper.firstUnique("loveleetcode"), "D10 unique b");
        eq('_', Paper.firstUnique("aabb"), "D10 unique c");
        eq(4, Paper.singleNumber(new int[]{4, 1, 2, 1, 2}), "D10 single");
        eq(3, Paper.romanToInt("III"), "D14 a");
        eq(58, Paper.romanToInt("LVIII"), "D14 b");
        eq(1994, Paper.romanToInt("MCMXCIV"), "D14 c");
        eq(true, Paper.hasCycleUndirected(3, new int[][]{{0, 1}, {1, 2}, {2, 0}}), "D15 a");
        eq(false, Paper.hasCycleUndirected(4, new int[][]{{0, 1}, {1, 2}, {2, 3}}), "D15 b");
        for (int t = 0; t < 1000; t++) {
            int n = 1 + R.nextInt(6), m = R.nextInt(7);
            int[][] edges = new int[m][];
            boolean selfOrDup = false;
            Set<String> seen = new HashSet<>();
            for (int i = 0; i < m; i++) {
                int u = R.nextInt(n), v = R.nextInt(n);
                edges[i] = new int[]{u, v};
                if (u == v || !seen.add(Math.min(u, v) + "-" + Math.max(u, v))) selfOrDup = true;
            }
            // a forest has exactly n - components edges; any extra edge is a cycle
            int[] p = new int[n];
            for (int i = 0; i < n; i++) p[i] = i;
            int comps = n;
            for (int[] e : edges) { int a = Paper.find(p, e[0]), b = Paper.find(p, e[1]); if (a != b) { p[a] = b; comps--; } }
            boolean cyc = m > n - comps;
            eq(cyc || selfOrDup ? true : false, Paper.hasCycleUndirected(n, edges) , "D15 brute");
        }
        eq(4, Paper.gridBfs(new char[][]{"..#".toCharArray(), "#..".toCharArray(), "#..".toCharArray()}), "D16 a");
        eq(-1, Paper.gridBfs(new char[][]{".#".toCharArray(), "#.".toCharArray()}), "D16 b");
    }
}
