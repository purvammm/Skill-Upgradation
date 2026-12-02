import java.math.BigInteger;
import java.util.*;

/**
 * Checks every printed template: the samples quoted in the guide, and brute force on random
 * small inputs. Run with ../run_tests.sh. Exits non-zero on the first failure.
 */
public class Tests {
    static final Random R = new Random(20261202L);
    static long checks = 0;
    static final Map<String, Long> perPattern = new TreeMap<>();
    static String current = "";

    static void eq(Object got, Object want, String what) {
        checks++;
        perPattern.merge(current, 1L, Long::sum);
        if (!Objects.equals(got, want)) {
            System.out.println("FAIL [" + current + "] " + what + ": got " + got + ", want " + want);
            System.exit(1);
        }
    }
    static int ri(int lo, int hi) { return lo + R.nextInt(hi - lo + 1); }
    static long rl(long lo, long hi) { return lo + (long) (R.nextDouble() * (hi - lo + 1)); }
    static int[] ia(int n, int lo, int hi) { int[] a = new int[n]; for (int i = 0; i < n; i++) a[i] = ri(lo, hi); return a; }
    static long[] la(int n, long lo, long hi) { long[] a = new long[n]; for (int i = 0; i < n; i++) a[i] = rl(lo, hi); return a; }
    static void pattern(String p) { current = p; }

    public static void main(String[] args) throws Exception {
        long t0 = System.currentTimeMillis();
        day1();
        day2();
        day3();
        performance();
        System.out.println("All checks passed: " + checks + " checks across " + perPattern.size() + " patterns in "
                + (System.currentTimeMillis() - t0) + " ms");
        for (Map.Entry<String, Long> e : perPattern.entrySet()) System.out.print(e.getKey() + "=" + e.getValue() + " ");
        System.out.println();
    }

    // ------------------------------------------------------------------ Day 1
    static void day1() throws Exception {
        pattern("P00");
        String in = "3\n-7\n 12 9999999999\n\nabba x\r\n5";
        Day1.FastReader fr = new Day1.FastReader(new java.io.ByteArrayInputStream(in.getBytes()));
        eq(fr.nextInt(), 3, "int"); eq(fr.nextInt(), -7, "neg"); eq(fr.nextInt(), 12, "same line");
        eq(fr.nextLong(), 9999999999L, "long"); eq(fr.next(), "abba", "word"); eq(fr.next(), "x", "word2");
        eq(fr.nextInt(), 5, "crlf");

        pattern("P01");
        eq(Day1.directionChanges(new long[]{1, 5, 2, 7}, 1), 2, "sample 1");
        eq(Day1.directionChanges(new long[]{1, 2, 4, 3, 1}, 1), 1, "sample 2");
        for (int it = 0; it < 3000; it++) {
            int n = ri(1, 10); long[] p = la(n, 0, 12); long F = ri(0, 3);
            ArrayList<Long> stable = new ArrayList<>(); stable.add(p[0]);
            for (int i = 1; i < n; i++) if (Math.abs(p[i] - stable.get(stable.size() - 1)) > F) stable.add(p[i]);
            int ch = 0;
            for (int i = 2; i < stable.size(); i++)
                if (Long.signum(stable.get(i) - stable.get(i - 1)) != Long.signum(stable.get(i - 1) - stable.get(i - 2))) ch++;
            eq(Day1.directionChanges(p, F), ch, "random");
        }

        pattern("P02");
        eq(Day1.minTravelCost(new int[]{1, 1, 2, 3, 2, 1, 5}, 10, 20), 60L, "sample");
        for (int it = 0; it < 2000; it++) {
            int[] d = ia(ri(1, 12), 1, 5); long f = ri(1, 9), p = ri(1, 30);
            int[] s = d.clone(); Arrays.sort(s); long tot = 0;
            for (int i = 0; i < s.length; ) { int j = i; while (j < s.length && s[j] == s[i]) j++; tot += Math.min((j - i) * f, p); i = j; }
            eq(Day1.minTravelCost(d, f, p), tot, "random");
        }

        pattern("P03");
        eq(Day1.bestPanel(new int[]{10, 20, 30, 43}, new int[]{2, 2, 1, 3}, 1, 3), 93L, "sample");
        for (int it = 0; it < 2000; it++) {
            int n = ri(1, 9); int[] r = ia(n, -5, 30), t = ia(n, 1, 3); int K = ri(1, 3), L = ri(1, n + 1);
            long best = -1; boolean any = false;
            for (int m = 0; m < 1 << n; m++) {
                if (Integer.bitCount(m) != L) continue;
                int[] c = new int[4]; boolean ok = true; long s = 0;
                for (int i = 0; i < n; i++) if ((m >> i & 1) == 1) { if (++c[t[i]] > K) ok = false; s += r[i]; }
                if (ok && (!any || s > best)) { best = s; any = true; }
            }
            eq(Day1.bestPanel(r, t, K, L), any ? best : -1L, "random");
        }
        eq(Day1.fastestHike(new int[][]{{5, 0}}, 1), 5L, "hike 1");
        eq(Day1.fastestHike(new int[][]{{6, 4}, {5, 0}}, 2), 4L, "hike 2");
        eq(Day1.fastestHike(new int[][]{{9, 2}, {7, 0}, {6, 0}}, 2), 6L, "hike 3");
        for (int it = 0; it < 2000; it++) {
            int n = ri(1, 8); int[][] g = new int[n][2]; long M = ri(1, 8);
            for (int i = 0; i < n; i++) { g[i][0] = ri(1, 20); g[i][1] = R.nextBoolean() ? 0 : ri(1, 20); }
            long best = -1;
            for (int m = 1; m < 1 << n; m++) {
                long h = 0, pace = Long.MAX_VALUE;
                for (int i = 0; i < n; i++) if ((m >> i & 1) == 1) {
                    h += g[i][1] == 0 ? 1 : 2; pace = Math.min(pace, g[i][0]); if (g[i][1] != 0) pace = Math.min(pace, g[i][1]);
                }
                if (h >= M) best = Math.max(best, pace);
            }
            eq(Day1.fastestHike(g, M), best, "hike random");
        }

        pattern("P04");
        eq(Day1.maxCardScore(new int[]{2, 2, 9, 4, 4}, new long[]{3, 5, 6, 1, 8}), 64L, "sample");
        for (int it = 0; it < 1500; it++) {
            int n = ri(1, 7); int[] s = ia(n, 1, 3); long[] p = la(n, 1, 20);
            int[] perm = new int[n]; for (int i = 0; i < n; i++) perm[i] = i;
            long best = Long.MIN_VALUE;
            do {
                HashSet<Integer> seen = new HashSet<>(); long sc = 0;
                for (int i : perm) { seen.add(s[i]); sc += p[i] * seen.size(); }
                best = Math.max(best, sc);
            } while (Day1.nextPermutation(perm));
            eq(Day1.maxCardScore(s, p), best, "random");
        }
        eq(Day1.largestNumber(new int[]{54, 546, 548, 60}), "6054854654", "LC sample");
        eq(Day1.largestNumber(new int[]{0, 0}), "0", "zeros");
        for (int it = 0; it < 800; it++) {
            int n = ri(1, 6); int[] a = ia(n, 0, 120); int[] perm = new int[n]; for (int i = 0; i < n; i++) perm[i] = i;
            String best = null;
            do { StringBuilder sb = new StringBuilder(); for (int i : perm) sb.append(a[i]); String x = sb.toString();
                 if (best == null || x.compareTo(best) > 0) best = x; } while (Day1.nextPermutation(perm));
            eq(Day1.largestNumber(a), new BigInteger(best).toString(), "random");
        }

        pattern("P05");
        eq(Day1.minPastryCost(new long[]{10, 20, 30, 40, 50}, 2, 2), 30L, "sample");
        for (int it = 0; it < 1500; it++) {
            int n = ri(1, 8); long[] p = la(n, 1, 15); for (int i = 0; i < n; i++) p[i] *= 2;
            int K = ri(0, n), Rr = ri(0, n - K);
            long best = Long.MAX_VALUE;
            for (int m = 0; m < 1 << n; m++) {                 // any first purchase, then simulate
                int x = Integer.bitCount(m); if (x > K) continue;
                ArrayList<Long> rest = new ArrayList<>(); long cost = 0;
                for (int i = 0; i < n; i++) if ((m >> i & 1) == 1) cost += p[i]; else rest.add(p[i]);
                Collections.sort(rest);
                for (int c = 0; c < Rr; c++) rest.remove(0);
                for (int c = 0; c < K - x; c++) cost += rest.get(c) / 2;
                best = Math.min(best, cost);
            }
            eq(Day1.minPastryCost(p, K, Rr), best, "random");
        }
        eq(Day1.maxEndsSum(new long[]{1, 2, 3, 4, 5}, 3, 1), 8L, "sample");
        for (int it = 0; it < 2000; it++) {
            int n = ri(1, 9); long[] a = la(n, -9, 9); int K = ri(1, n), Rr = ri(0, n);
            eq(Day1.maxEndsSum(a, K, Rr), endsBrute(a, 0, n - 1, K, Rr), "random");
        }

        pattern("P06");
        for (int it = 0; it < 2000; it++) {
            int n = ri(0, 15); int[] a = ia(n, -4, 4); long k = ri(-5, 5); long c = 0;
            for (int i = 0; i < n; i++) { long s = 0; for (int j = i; j < n; j++) { s += a[j]; if (s == k) c++; } }
            eq(Day1.countSubarraysSumK(a, k), c, "sum k");
            int[] b = ia(n, 0, 1); int best = 0;
            for (int i = 0; i < n; i++) { int z = 0; for (int j = i; j < n; j++) { z += b[j] == 1 ? 1 : -1; if (z == 0) best = Math.max(best, j - i + 1); } }
            eq(Day1.longestEqual01(b), best, "equal 01");
        }

        pattern("P07");
        eq(Day1.twoSlots(new long[]{2, -1, 3, -4, 5, 1}, 2, 1), 10L, "sample");
        for (int it = 0; it < 1500; it++) {
            int n = ri(1, 9); long[] a = la(n, -6, 6); int L = ri(1, 3), G = ri(0, 3);
            long best = Day1.NONE;
            for (int s1 = 0; s1 < n; s1++) for (int e1 = s1 + L - 1; e1 < n; e1++)
                for (int s2 = e1 + G + 1; s2 < n; s2++) for (int e2 = s2 + L - 1; e2 < n; e2++) {
                    long v = 0; for (int i = s1; i <= e1; i++) v += a[i]; for (int i = s2; i <= e2; i++) v += a[i];
                    best = Math.max(best, v);
                }
            eq(Day1.twoSlots(a, L, G), best, "random");
        }
        for (int it = 0; it < 1500; it++) {
            int n = ri(3, 9); long[] a = la(n, -1_000_000_000L, 1_000_000_000L); long best = Long.MIN_VALUE;
            for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) for (int k = j + 1; k < n; k++) best = Math.max(best, (a[i] - a[j]) * a[k]);
            eq(Day1.maxTriplet(a), best, "triplet");
        }

        pattern("P08");
        for (int it = 0; it < 2000; it++) {
            int n = ri(1, 9); long[] a = la(n, -9, 9); long best = Long.MIN_VALUE;
            for (int f = -1; f < n; f++) for (int i = 0; i < n; i++) for (int j = i; j < n; j++) {
                long s = 0; for (int t = i; t <= j; t++) s += t == f ? -a[t] : a[t]; best = Math.max(best, s);
            }
            eq(Day1.maxSumOneFlip(a), best, "random");
        }

        pattern("P09");
        for (int it = 0; it < 2000; it++) {
            int n = ri(0, 12); int[] c = ia(n, 0, 3); long K = ri(0, 5); int best = 0;
            for (int i = 0; i < n; i++) { long s = 0; for (int j = i; j < n; j++) { s += c[j]; if (s <= K) best = Math.max(best, j - i + 1); } }
            eq(Day1.longestAtMostK(c, K), best, "at most K");
            int[] a = ia(n, 1, 4); int k = ri(1, 4); long cnt = 0;
            for (int i = 0; i < n; i++) { HashSet<Integer> st = new HashSet<>(); for (int j = i; j < n; j++) { st.add(a[j]); if (st.size() == k) cnt++; } }
            eq(Day1.exactlyKDistinct(a, k), cnt, "exactly K");
        }

        pattern("P10");
        eq(Day1.plantSeeds(new long[]{2, 3, 4}, new long[]{3, 5, 8}), 3, "sample");
        for (int it = 0; it < 2000; it++) {
            long[] s = la(ri(0, 7), 1, 10), p = la(ri(0, 7), 1, 20);
            boolean[][] ok = new boolean[s.length][p.length];
            for (int i = 0; i < s.length; i++) for (int j = 0; j < p.length; j++) ok[i][j] = s[i] <= p[j] && p[j] <= 2 * s[i];
            eq(Day1.plantSeeds(s, p), matching(ok), "random");
        }

        pattern("P11");
        eq(Day1.minMaxDistance(new long[]{0, 5, 10}, new int[]{1, 1, 1}, 3), 0L, "sample 1");
        eq(Day1.minMaxDistance(new long[]{0, 5, 10}, new int[]{1, 1, 1}, 2), 5L, "sample 2");
        eq(Day1.minMaxDistance(new long[]{0, 5, 10}, new int[]{1, 0, 1}, 1), 10L, "sample 3");
        for (int it = 0; it < 2000; it++) {
            int n = ri(1, 8); long[] pos = la(n, 0, 30); int[] ok = ia(n, 0, 1); int K = ri(0, 4);
            long best = -1;
            for (int m = 1; m < 1 << n; m++) {
                if (Integer.bitCount(m) > K) continue; boolean valid = true;
                for (int i = 0; i < n; i++) if ((m >> i & 1) == 1 && ok[i] == 0) valid = false;
                if (!valid) continue; long worst = 0;
                for (int h = 0; h < n; h++) { long d = Long.MAX_VALUE; for (int i = 0; i < n; i++) if ((m >> i & 1) == 1) d = Math.min(d, Math.abs(pos[h] - pos[i])); worst = Math.max(worst, d); }
                if (best < 0 || worst < best) best = worst;
            }
            eq(Day1.minMaxDistance(pos, ok, K), best, "random");
        }

        pattern("P12");
        for (int it = 0; it < 2000; it++) {
            int n = ri(0, 7); long target = ri(1, 40), fuel = ri(1, 15);
            long[] posn = la(n, 1, 39); Arrays.sort(posn); long[][] st = new long[n][2];
            for (int i = 0; i < n; i++) { st[i][0] = posn[i]; st[i][1] = ri(1, 12); }
            long[] dp = new long[n + 1]; dp[0] = fuel;                    // LC 871 DP: best reach with t stops
            for (int i = 0; i < n; i++) for (int t = i; t >= 0; t--) if (dp[t] >= st[i][0]) dp[t + 1] = Math.max(dp[t + 1], dp[t] + st[i][1]);
            int want = -1; for (int t = 0; t <= n; t++) if (dp[t] >= target) { want = t; break; }
            eq(Day1.minRefuelStops(target, fuel, st), want, "random");
        }

        pattern("P13");
        eq(Day1.maxSignals(new long[]{5, 5, 5}, new long[]{5, 5, 5}, 1), 1, "sample");
        for (int it = 0; it < 1500; it++) {
            int n = ri(1, 6), K = ri(1, 3); long[] A = new long[n], Bv = new long[n];
            for (int i = 0; i < n; i++) { A[i] = ri(0, 4); Bv[i] = A[i] + ri(0, 3); }
            eq(Day1.maxSignals(A, Bv, K), signalsBrute(A, Bv, K, 0, new int[10]), "random");
        }

        pattern("P14");
        for (int it = 0; it < 1500; it++) {
            int n = ri(1, 7); int[][] iv = new int[n][2];
            for (int i = 0; i < n; i++) { iv[i][0] = ri(0, 10); iv[i][1] = iv[i][0] + ri(0, 4); }
            boolean[] cov = new boolean[40];
            for (int[] x : iv) for (int t = 2 * x[0]; t <= 2 * x[1]; t++) cov[t] = true;
            ArrayList<int[]> want = new ArrayList<>();
            for (int t = 0; t < 40; t++) if (cov[t] && (t == 0 || !cov[t - 1])) { int e = t; while (cov[e + 1]) e++; want.add(new int[]{t / 2, e / 2}); }
            eq(Arrays.deepToString(Day1.merge(iv)), Arrays.deepToString(want.toArray(new int[0][])), "merge");
            int best = 0;
            for (int m = 0; m < 1 << n; m++) {
                boolean ok = true;
                for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++)
                    if ((m >> i & 1) == 1 && (m >> j & 1) == 1 && !(iv[i][1] <= iv[j][0] || iv[j][1] <= iv[i][0])) ok = false;
                if (ok) best = Math.max(best, Integer.bitCount(m));
            }
            eq(Day1.maxNonOverlapping(iv), best, "non-overlap");
            int[] ar = new int[n], de = new int[n]; for (int i = 0; i < n; i++) { ar[i] = iv[i][0]; de[i] = iv[i][1]; }
            int over = 0; for (int t = 0; t <= 20; t++) { int c = 0; for (int i = 0; i < n; i++) if (ar[i] <= t && t <= de[i]) c++; over = Math.max(over, c); }
            eq(Day1.minPlatforms(ar, de), over, "platforms");
        }

        pattern("P15");
        eq(Day1.clearStretches(new int[]{1, 2}), 1L, "sample 1");
        eq(Day1.clearStretches(new int[]{2, 2}), 0L, "sample 2");
        eq(Day1.clearStretches(new int[]{3, 1, 3}), 2L, "sample 3");
        for (int it = 0; it < 2000; it++) {
            int n = ri(1, 10); int[] h = ia(n, 1, 4); long c = 0; long[] a = new long[n]; for (int i = 0; i < n; i++) a[i] = h[i];
            long sum = 0;
            for (int i = 0; i < n; i++) { int mx = 0, cnt = 0; long mn = Long.MAX_VALUE;
                for (int j = i; j < n; j++) { if (h[j] > mx) { mx = h[j]; cnt = 1; } else if (h[j] == mx) cnt++;
                    mn = Math.min(mn, h[j]); if (j > i && cnt == 1) c++; sum += mx - mn; } }
            eq(Day1.clearStretches(h), c, "stretches");
            eq(Day1.sumMaxMinusMin(a), sum, "max-min");
        }

        pattern("P16");
        for (int it = 0; it < 2000; it++) {
            int n = ri(1, 12), k = ri(1, n); long[] a = la(n, -9, 9);
            long[] want = new long[n - k + 1];
            for (int i = 0; i + k <= n; i++) { long m = Long.MIN_VALUE; for (int j = i; j < i + k; j++) m = Math.max(m, a[j]); want[i] = m; }
            eq(Arrays.toString(Day1.windowMax(a, k)), Arrays.toString(want), "window");
            long[] dp = new long[n]; dp[0] = a[0];
            for (int i = 1; i < n; i++) { long m = Long.MIN_VALUE; for (int j = Math.max(0, i - k); j < i; j++) m = Math.max(m, dp[j]); dp[i] = a[i] + m; }
            eq(Day1.jumpGameVI(a, k), dp[n - 1], "jump VI");
        }

        pattern("P17");
        for (int it = 0; it < 1500; it++) {
            int n = ri(1, 4), k = ri(1, 4); long[] a = la(n, 0, 40);
            eq(Day1.maxOrAfterDoubling(a, k), orBrute(a, k), "max OR");
            int[] b = ia(ri(1, 10), 0, 1000); long s = 0;
            for (int i = 0; i < b.length; i++) for (int j = i + 1; j < b.length; j++) s += b[i] ^ b[j];
            eq(Day1.sumPairXor(b), s, "pair xor");
        }

        pattern("P18");
        for (int it = 0; it < 2000; it++) {
            long a = rl(-1_000_000_000_000L, 1_000_000_000_000L), b = rl(1, 1_000_000_000L);
            eq(Day1.gcd(a, b), BigInteger.valueOf(a).gcd(BigInteger.valueOf(b)).longValue(), "gcd");
            long x = rl(1, 1000000), y = rl(1, 1000000);
            eq(Day1.lcm(x, y), BigInteger.valueOf(x).multiply(BigInteger.valueOf(y)).divide(BigInteger.valueOf(x).gcd(BigInteger.valueOf(y))).longValue(), "lcm");
            long base = rl(-1_000_000_000_000L, 1_000_000_000_000L), e = rl(0, 1_000_000_000_000L), m = rl(1, 2_000_000_000L);
            eq(Day1.power(base, e, m), BigInteger.valueOf(base).mod(BigInteger.valueOf(m)).modPow(BigInteger.valueOf(e), BigInteger.valueOf(m)).longValue(), "power");
        }
        int[] spf = Day1.smallestPrimeFactor(5000);
        for (int v = 2; v <= 5000; v++) { int d = 2; while (v % d != 0) d++; eq(spf[v], d, "spf " + v); }
        Day1.buildFactorials(300);
        long[][] pas = new long[301][301];
        for (int n = 0; n <= 300; n++) { pas[n][0] = 1; for (int r = 1; r <= n; r++) pas[n][r] = (pas[n - 1][r - 1] + (r <= n - 1 ? pas[n - 1][r] : 0)) % Day1.MOD; }
        for (int n = 0; n <= 300; n += 7) for (int r = -1; r <= n + 1; r++) eq(Day1.nCr(n, r), r < 0 || r > n ? 0L : pas[n][r], "nCr");
        eq(Day1.inverse(3) * 3 % Day1.MOD, 1L, "inverse");

        pattern("P19");
        eq(Day1.bestSubsetBrute(new long[]{5, 9, 3}, 12), 12L, "subset");
        for (int it = 0; it < 300; it++) {
            int n = ri(1, 6); int[] p = ia(n, 1, 3); Arrays.sort(p);
            HashSet<String> all = new HashSet<>(); String prev = null; int count = 0;
            do { String s = Arrays.toString(p); if (prev != null && compareArr(prev, s) >= 0) eq("order", "increasing", "lexicographic"); prev = s; all.add(s); count++; }
            while (Day1.nextPermutation(p));
            eq(count, all.size(), "no repeats");
            eq(count, distinctPerms(n, p), "count");
        }

        pattern("P01x");
        eq(Day1.liftTravel(new int[][]{{3, 1}, {7, 1}, {2, 1}}, 1), 11L, "lift sample 1");
        eq(Day1.liftTravel(new int[][]{{3, 1}, {7, 0}, {2, 1}}, 1), 3L, "lift sample 2");
        eq(Day1.liftTravel(new int[][]{{3, 0}, {7, 0}, {2, 0}}, 1), 0L, "lift sample 3");
        eq(Day1.coachesUsed(new int[]{4, 5, 2}, 6), 2, "coach sample 1");
        eq(Day1.coachesUsed(new int[]{4, 4, 4}, 6), 3, "coach sample 2");
        eq(Day1.coachesUsed(new int[]{4, 4, 4, 4}, 6), 4, "coach sample 3");
        for (int it = 0; it < 2000; it++) {
            int C = ri(1, 9); int[] q = ia(ri(0, 10), 1, C);
            ArrayList<long[]> coaches = new ArrayList<>(); int used = 0;        // {load, arrival}
            for (int g : q) {
                long[] fit = null; for (long[] c : coaches) if (c[0] + g <= C && (fit == null || c[1] < fit[1])) fit = c;
                if (fit != null) { fit[0] += g; continue; }
                if (coaches.size() == 2) { long[] a = coaches.get(0), b = coaches.get(1);
                    long[] leave = a[0] != b[0] ? (a[0] > b[0] ? a : b) : (a[1] < b[1] ? a : b); coaches.remove(leave); }
                coaches.add(new long[]{g, used++});
            }
            eq(Day1.coachesUsed(q, C), used, "coach random");
        }
        pattern("P02x");
        eq(Day1.minRounds(new int[]{2, 2, 3, 3, 2, 4, 4, 4, 4, 4}), 4, "LC 2244 sample 1");
        eq(Day1.minRounds(new int[]{2, 3, 3}), -1, "LC 2244 sample 2");
        eq(Day1.anagramRepair("aba", "bab"), 1L, "anagram sample 1");
        eq(Day1.anagramRepair("aaa", "eee"), 6L, "anagram sample 2");
        for (int it = 0; it < 1500; it++) {
            int n = ri(1, 6); String s = rsFrom(n, "aebc"), u = rsFrom(n, "aebc");
            eq(Day1.anagramRepair(s, u), anagramBrute(s, u), "anagram random");
        }
        pattern("P03x");
        eq(Day1.maxClothes(new long[]{2, 3, 1, 1}, 6, 4), 3, "clothes sample 1");
        eq(Day1.maxClothes(new long[]{2, 3, 1, 4, 2}, 7, 3), 2, "clothes sample 2");
        for (int it = 0; it < 1500; it++) {
            int n = ri(0, 8); long[] w = la(n, 1, 6); long L = ri(0, 15), K = ri(0, 9); int best = 0;
            for (int m = 0; m < 1 << n; m++) { long s = 0; for (int i = 0; i < n; i++) if ((m >> i & 1) == 1) s += w[i];
                int c = Integer.bitCount(m); if (s <= L && (c == 0 || c + 1 <= K)) best = Math.max(best, c); }
            eq(Day1.maxClothes(w, L, K), best, "clothes random");
        }
        eq(Day1.maxMonsters(123, new long[]{78, 130, 10, 42}, new long[]{10, 0, 4, 2}), 4, "rpg sample");
        for (int it = 0; it < 800; it++) {
            int n = ri(1, 6); long[] p = la(n, 0, 20), b = la(n, 0, 6); long e = ri(0, 15);
            int[] perm = new int[n]; for (int i = 0; i < n; i++) perm[i] = i; int best = 0;
            do { long x = e; int c = 0; for (int i : perm) { if (x < p[i]) break; x += b[i]; c++; } best = Math.max(best, c); } while (Day1.nextPermutation(perm));
            eq(Day1.maxMonsters(e, p, b), best, "rpg random");
        }
        pattern("P05x");
        eq(Day1.maxSandwichProfit(6, 4, 3, 5), 10L, "sandwich sample 1");
        eq(Day1.maxSandwichProfit(2, 1, 3, 6), 3L, "sandwich sample 2");
        eq(Day1.minTables(3, 2, 4), 2L, "tables 1"); eq(Day1.minTables(1, 0, 1), -1L, "tables 2"); eq(Day1.minTables(0, 0, 5), 0L, "tables 3");
        for (int it = 0; it < 3000; it++) {
            long B = ri(0, 30), F = ri(0, 20), X = ri(0, 9), Y = ri(0, 9), best = 0;
            for (long p = 0; p <= 15; p++) for (long c = 0; c <= 10; c++) if (2 * p + 3 * c <= B && p + 2 * c <= F) best = Math.max(best, p * X + c * Y);
            eq(Day1.maxSandwichProfit(B, F, X, Y), best, "sandwich random");
            long C = ri(0, 6), S = ri(0, 8), D = ri(1, 6);
            eq(Day1.minTables(C, S, D), tablesBrute(C, S, D), "tables random");
        }
        pattern("P06x");
        eq(Day1.wineWork(new long[]{5, -4, 1, -3, 1}), 9L, "wine sample");
        for (int it = 0; it < 1000; it++) {
            int n = ri(1, 7); long[] a = la(n, -5, 5); long s = 0; for (long x : a) s += x; a[n - 1] -= s;
            long[] cur = a.clone(); long work = 0;                       // simulate: push surplus rightwards
            for (int i = 0; i + 1 < n; i++) { work += Math.abs(cur[i]); cur[i + 1] += cur[i]; cur[i] = 0; }
            eq(Day1.wineWork(a), work, "wine random");
        }
        pattern("P07x");
        for (int it = 0; it < 3000; it++) {
            int n = ri(1, 6); long[] h = la(n, 0, 5); int[] f = ia(n, 0, 1); long S = ri(0, 2);
            eq(Day1.minTrim(h, f, S), trimBrute(h, f, S, 0, new long[n]), "hedge random");
        }
        pattern("P09x");
        eq(Day1.vacation(10, new int[]{6, 9, 3, 2, 7}, 2), 5, "vacation sample 1");
        eq(Day1.vacation(7, new int[]{3, 4}, 0), 3, "vacation sample 2");
        pattern("P10x");
        eq(Day1.maxTandems(new long[]{50, 60, 65, 70, 80}, new int[]{0, 1, 0, 1, 1}, 10), 2, "tandem sample");
        for (int it = 0; it < 3000; it++) {
            int n = ri(1, 8); long[] w = la(n, 1, 10); int[] l = ia(n, 0, 1); long D = ri(0, 3);
            eq(Day1.maxTandems(w, l, D), tandemBrute(w, l, D, 0, 0), "tandem random");
        }
        pattern("P12x");
        eq(Day1.minStabilizers(new long[]{3, 2, 4}, new long[]{3, 1, 1}, 5), 2, "reactor sample (post says 1)");
        for (int it = 0; it < 2000; it++) {
            int n = ri(1, 7); long[] a = la(n, 0, 6), b = la(n, 0, 6); long T = ri(0, 10);
            eq(Day1.minStabilizers(a, b, T), reactorBrute(a, b, T), "reactor random");
        }

        pattern("P08x");
        eq(Day1.kadane(new long[]{-2, 1, -3, 4, -1, 2, 1, -5, 4}), 6L, "LC 53 sample");
        for (int it = 0; it < 1000; it++) { long[] a = la(ri(1, 9), -9, 9); long b = Long.MIN_VALUE;
            for (int i = 0; i < a.length; i++) { long s = 0; for (int j = i; j < a.length; j++) { s += a[j]; b = Math.max(b, s); } }
            eq(Day1.kadane(a), b, "kadane random"); }
        pattern("P11x");
        eq(Day1.shipWithinDays(new long[]{1, 2, 3, 4, 5, 6, 7, 8, 9, 10}, 5), 15L, "LC 1011 sample");
        for (int it = 0; it < 1000; it++) { long[] w = la(ri(1, 8), 1, 9); int d = ri(1, w.length); long cap = 1;
            while (true) { int need = 1; long load = 0; boolean ok = true; for (long x : w) { if (x > cap) ok = false; if (load + x > cap) { need++; load = 0; } load += x; }
                if (ok && need <= d) break; cap++; }
            eq(Day1.shipWithinDays(w, d), cap, "ship random"); }
        pattern("P18x");
        for (int it = 0; it < 1000; it++) { int[] a = ia(ri(0, 10), 0, 60); int K = ri(0, 64); long c = 0;
            for (int i = 0; i < a.length; i++) for (int j = i + 1; j < a.length; j++) { int s = a[i] + a[j]; boolean pr = s >= 2; for (int d = 2; d * d <= s; d++) if (s % d == 0) pr = false; if ((a[i] ^ a[j]) < K && pr) c++; }
            eq(Day1.primeSumPairs(a, K), c, "prime pairs random"); }
        eq(Day1.primeSumPairs(new int[]{1, 2, 3, 4}, 8), 4L, "prime pairs sample");
    }


    static long anagramBrute(String s, String t) {           // min-cost assignment of letters, tiny n
        int n = s.length(); char[] a = s.toCharArray(); int[] perm = new int[n]; for (int i = 0; i < n; i++) perm[i] = i;
        long best = Long.MAX_VALUE;
        do { long c = 0; for (int i = 0; i < n; i++) { char x = a[i], y = t.charAt(perm[i]);
                if (x != y) { boolean vx = "aeiou".indexOf(x) >= 0, vy = "aeiou".indexOf(y) >= 0; c += vx != vy ? 1 : 2; } }
             best = Math.min(best, c); } while (Day1.nextPermutation(perm));
        return best;
    }
    static long tablesBrute(long C, long S, long D) {
        if (C == 0 && S == 0) return 0;
        for (long t = 1; t <= 30; t++) {                       // t tables: couples fit if C <= t*(D/2); then all seats
            if (C <= t * (D / 2) && 2 * C + S <= t * D) return t;
        }
        return -1;
    }
    static long trimBrute(long[] h, int[] f, long S, int i, long[] g) {
        if (i == h.length) { for (int j = 0; j + 1 < h.length; j++) if (Math.abs(g[j] - g[j + 1]) > S) return -1;
            long c = 0; for (int j = 0; j < h.length; j++) c += h[j] - g[j]; return c; }
        long best = -1;
        for (long v = f[i] == 1 ? h[i] : 0; v <= h[i]; v++) { g[i] = v; long r = trimBrute(h, f, S, i + 1, g); if (r >= 0 && (best < 0 || r < best)) best = r; }
        return best;
    }
    static int tandemBrute(long[] w, int[] l, long D, int i, int used) {
        int n = w.length; if (i == n) return 0;
        if ((used >> i & 1) == 1) return tandemBrute(w, l, D, i + 1, used);
        int best = tandemBrute(w, l, D, i + 1, used | 1 << i);
        for (int j = i + 1; j < n; j++) if ((used >> j & 1) == 0) {
            boolean ok = (l[i] == 1 && w[i] >= w[j] && w[i] - w[j] <= D) || (l[j] == 1 && w[j] >= w[i] && w[j] - w[i] <= D);
            if (ok) best = Math.max(best, 1 + tandemBrute(w, l, D, i + 1, used | 1 << i | 1 << j));
        }
        return best;
    }
    static int reactorBrute(long[] a, long[] b, long T) {     // fewest stabilisers over all choices of when to use which
        int n = a.length, best = -1;
        for (int m = 0; m < 1 << n; m++) {                     // which stabilisers get used at all
            // use each chosen stabiliser as early as possible; feasibility check
            long strain = 0; boolean ok = true; java.util.ArrayList<Long> pool = new java.util.ArrayList<>();
            for (int i = 0; i < n && ok; i++) {
                strain += a[i]; if ((m >> i & 1) == 1) pool.add(b[i]);
                while (strain > T && !pool.isEmpty()) { strain -= pool.remove(pool.size() - 1); }
                if (strain > T) ok = false;
            }
            if (ok && (best < 0 || Integer.bitCount(m) < best)) best = Integer.bitCount(m);
        }
        return best;
    }
    static long endsBrute(long[] a, int l, int r, int k, int rightLeft) {
        if (k == 0) return 0;
        long best = a[l] + endsBrute(a, l + 1, r, k - 1, rightLeft);
        if (rightLeft > 0) best = Math.max(best, a[r] + endsBrute(a, l, r - 1, k - 1, rightLeft - 1));
        return best;
    }
    static int matching(boolean[][] ok) {
        int m = ok.length == 0 ? 0 : ok[0].length; int[] owner = new int[m]; Arrays.fill(owner, -1); int res = 0;
        for (int i = 0; i < ok.length; i++) if (augment(i, ok, owner, new boolean[m])) res++;
        return res;
    }
    static boolean augment(int i, boolean[][] ok, int[] owner, boolean[] seen) {
        for (int j = 0; j < owner.length; j++) if (ok[i][j] && !seen[j]) {
            seen[j] = true; if (owner[j] < 0 || augment(owner[j], ok, owner, seen)) { owner[j] = i; return true; }
        }
        return false;
    }
    static int signalsBrute(long[] A, long[] B, int K, int i, int[] used) {
        if (i == A.length) return 0;
        int best = signalsBrute(A, B, K, i + 1, used);
        for (long f = A[i]; f <= B[i]; f++) if (used[(int) f] < K) {
            used[(int) f]++; best = Math.max(best, 1 + signalsBrute(A, B, K, i + 1, used)); used[(int) f]--;
        }
        return best;
    }
    static long orBrute(long[] a, int k) {
        if (k == 0) { long o = 0; for (long x : a) o |= x; return o; }
        long best = 0;
        for (int i = 0; i < a.length; i++) { a[i] <<= 1; best = Math.max(best, orBrute(a, k - 1)); a[i] >>= 1; }
        return best;
    }
    static int compareArr(String a, String b) {
        String[] x = a.replaceAll("[\\[\\] ]", "").split(","), y = b.replaceAll("[\\[\\] ]", "").split(",");
        for (int i = 0; i < x.length; i++) { int c = Integer.compare(Integer.parseInt(x[i]), Integer.parseInt(y[i])); if (c != 0) return c; }
        return 0;
    }
    static int distinctPerms(int n, int[] p) {
        long r = 1; for (int i = 2; i <= n; i++) r *= i;
        int[] c = new int[5]; for (int x : p) c[x]++;
        for (int x : c) for (int i = 2; i <= x; i++) r /= i;
        return (int) r;
    }

    // ------------------------------------------------------------------ Day 2
    static void day2() {
        pattern("P20");
        eq(Day2.bestShows(new long[]{10, 20, 30, 40, 50}, 2, 2), 70L, "sample");
        for (int it = 0; it < 2000; it++) {
            int n = ri(1, 10), K = ri(0, 4), D = ri(0, 3); long[] v = la(n, 0, 20); long best = 0;
            for (int m = 0; m < 1 << n; m++) {
                if (Integer.bitCount(m) > K) continue; int last = -100; boolean ok = true; long s = 0;
                for (int i = 0; i < n; i++) if ((m >> i & 1) == 1) { if (i < last + D + 1) ok = false; last = i; s += v[i]; }
                if (ok) best = Math.max(best, s);
            }
            eq(Day2.bestShows(v, K, D), best, "random");
        }

        pattern("P21");
        for (int L = 0; L <= 22; L++) eq(Day2.hallway(L), hallwayBrute(L, new ArrayList<Integer>()), "L=" + L);

        pattern("P22");
        eq(Day2.looseStones("010", 1, 3), 5L, "sample");
        for (int it = 0; it < 2000; it++) {
            int n = ri(0, 9); StringBuilder sb = new StringBuilder(); for (int i = 0; i < n; i++) sb.append(R.nextInt(3) == 0 ? '1' : '0');
            long A = ri(1, 6), B = ri(1, 6);
            long w = stonesBrute(sb.toString(), A, B, 0);
            eq(Day2.looseStones(sb.toString(), A, B), w >= Long.MAX_VALUE / 8 ? -1L : w, "random");
        }

        pattern("P23");
        for (int it = 0; it < 2000; it++) {
            int n = ri(0, 9), W = ri(0, 20); int[] w = ia(n, 0, 8); long[] v = la(n, 0, 20);
            long best = 0; long cnt = 0; int S = ri(0, 20);
            for (int m = 0; m < 1 << n; m++) {
                long ww = 0, vv = 0; for (int i = 0; i < n; i++) if ((m >> i & 1) == 1) { ww += w[i]; vv += v[i]; }
                if (ww <= W) best = Math.max(best, vv); if (ww == S) cnt++;
            }
            eq(Day2.knapsack01(w, v, W), best, "knapsack");
            eq(Day2.countSubsets(w, S, 1_000_000_007L), cnt, "count");
        }

        pattern("P24");
        for (int it = 0; it < 1500; it++) {
            int[] c = ia(ri(1, 4), 1, 9); int V = ri(0, 40);
            int[] best = new int[V + 1]; Arrays.fill(best, -1); best[0] = 0;
            ArrayDeque<Integer> q = new ArrayDeque<>(); q.add(0);
            while (!q.isEmpty()) { int x = q.poll(); for (int y : c) if (x + y <= V && best[x + y] < 0) { best[x + y] = best[x] + 1; q.add(x + y); } }
            eq(Day2.minCoins(c, V), best[V], "min coins");
            int[] uniq = Arrays.stream(c).distinct().toArray();
            eq(Day2.countWays(uniq, V, 1_000_000_007L), waysBrute(uniq, 0, V), "ways");
        }

        pattern("P25");
        for (int it = 0; it < 1500; it++) {
            int n = ri(0, 10), T = ri(0, 25); int[] a = ia(n, 1, 9); int best = -1;
            for (int m = 0; m < 1 << n; m++) {
                int s = 0, banUntil = -1; boolean ok = true;
                for (int i = 0; i < n; i++) if ((m >> i & 1) == 1) { if (i <= banUntil) ok = false; s += a[i]; banUntil = i + a[i] % 4; }
                if (ok && s == T) best = Math.max(best, Integer.bitCount(m));
            }
            eq(Day2.longestWithSum(a, T), best, "random");
        }

        pattern("P26");
        eq(Day2.maxWithViolations(new int[]{0, 1, 0, 0, 1}, new long[]{10, 20, 30, 40, 50}, 1), 150L, "sample K=1");
        eq(Day2.maxWithViolations(new int[]{0, 0, 1, 1}, new long[]{5, 6, 1, 7}, 0), 13L, "trophy sample K=0");
        for (int it = 0; it < 2000; it++) {
            int n = ri(0, 10), K = ri(0, 3); int[] c = ia(n, 0, 1); long[] v = la(n, -5, 20); long best = 0;
            for (int m = 0; m < 1 << n; m++) {
                int prev = -1, viol = 0; long s = 0;
                for (int i = 0; i < n; i++) if ((m >> i & 1) == 1) { if (prev == c[i]) viol++; prev = c[i]; s += v[i]; }
                if (viol <= K) best = Math.max(best, s);
            }
            eq(Day2.maxWithViolations(c, v, K), best, "random");
        }

        pattern("P26x");
        eq(Day2.maxWithRunLimit(new int[]{1, 0, 1, 1, 0}, new long[]{9, 8, 8, 5, 3}, 1), 28L, "good stack sample 2");
        for (int it = 0; it < 2000; it++) {
            int n = ri(0, 10), K = ri(0, 3); int[] c = ia(n, 0, 1); long[] v = la(n, -5, 20); long best = 0;
            for (int m = 0; m < 1 << n; m++) { int prev = -1, run = 0; boolean ok = true; long s = 0;
                for (int i = 0; i < n; i++) if ((m >> i & 1) == 1) { run = c[i] == prev ? run + 1 : 1; prev = c[i]; if (run > K) ok = false; s += v[i]; }
                if (ok) best = Math.max(best, s); }
            eq(Day2.maxWithRunLimit(c, v, K), best, "run limit random");
        }
        pattern("P27");
        eq(Day2.countStrings(1), 1L, "N=1"); eq(Day2.countStrings(2), 4L, "N=2");
        eq(Day2.countStrings(3), 11L, "N=3");
        eq(Day2.countStrings(4), 30L, "N=4 (the stated rules give 30; the post's 4th sample says 29)");
        for (int N = 1; N <= 8; N++) eq(Day2.countStrings(N), stringsBrute(N, -1, 0, 0), "brute N=" + N);

        pattern("P27x");
        eq(Day2.countPulses(3, 1), 2L, "pulses sample N=3 P=1");
        eq(Day2.countPulses(2, 1), 1L, "double dose N=2"); eq(Day2.countPulses(5, 1), 8L, "double dose N=5");
        for (int N = 0; N <= 12; N++) for (int P = 0; P <= 5; P++) {
            long c = 0; for (int m = 0; m < 1 << N; m++) { String s = N == 0 ? "" : String.format("%" + N + "s", Integer.toBinaryString(m)).replace(' ', '0');
                int pairs = 0; for (int i = 0; i + 1 < N; i++) if (s.charAt(i) == '1' && s.charAt(i + 1) == '1') pairs++;
                if (!s.contains("000") && pairs == P) c++; }
            eq(Day2.countPulses(N, P), c, "pulses N=" + N + " P=" + P);
        }
        pattern("P28");
        for (int N = 1; N <= 80; N++) eq(Day2.countStringsHuge(N), Day2.countStrings(N), "N=" + N);

        pattern("P21x");
        eq(Day2.tilingWays(5, new int[]{1, 2}), 8L, "stairs 5");
        for (int L = 0; L <= 15; L++) eq(Day2.tilingWays(L, new int[]{1, 3}), waysOrdered(L, new int[]{1, 3}), "ordered L=" + L);
        pattern("P25x");
        for (int it = 0; it < 1500; it++) { int n = ri(1, 9); long[] pg = la(n, 1, 9), jy = la(n, 0, 9); long T = ri(1, 9); long best = -1;
            for (int m = 0; m < 1 << n; m++) { if (Integer.bitCount(m) < n / 2) continue; boolean ok = true; long s = 0;
                for (int i = 0; i < n; i++) if ((m >> i & 1) == 1) { s += jy[i]; if (pg[i] > T && i + 1 < n && (m >> (i + 1) & 1) == 1) ok = false; }
                if (ok) best = Math.max(best, s); }
            eq(Day2.bestBooks(pg, jy, T), best, "books random"); }
        pattern("P28x");
        long[] small = {1, 2, 4, 8, 17};
        for (int N = 0; N <= 4; N++) eq(Day2.countMod4(N), small[N], "mod4 N=" + N);
        for (int N = 0; N <= 10; N++) eq(Day2.countMod4(N), mod4Brute(N, 0, 0), "mod4 brute N=" + N);
        pattern("P29");
        for (int it = 0; it < 2000; it++) {
            int Rr = ri(1, 4), C = ri(1, 4); long[][] snow = new long[Rr][C]; boolean[][] icy = new boolean[Rr][C]; long T = ri(0, 6);
            for (int r = 0; r < Rr; r++) for (int c = 0; c < C; c++) { snow[r][c] = ri(0, 9); icy[r][c] = R.nextInt(3) == 0; }
            long w = plowBrute(snow, icy, T, 0, 0, -1);
            eq(Day2.snowplow(snow, icy, T), w >= Long.MAX_VALUE / 8 ? -1L : w, "random");
        }

        pattern("P30");
        for (int it = 0; it < 1500; it++) {
            long[] p = la(ri(0, 8), 1, 12); int k = ri(0, 3);
            eq(Day2.stockCooldown(p), stockBrute(p, 0, false, false, 99), "cooldown");
            eq(Day2.stockK(p, k), stockKBrute(p, 0, false, k), "k transactions");
        }

        pattern("P31");
        for (int it = 0; it < 2000; it++) {
            int n = ri(0, 12); long[] a = la(n, 0, 6);
            int[] d1 = new int[n], d2 = new int[n]; int b1 = 0, b2 = 0;
            for (int i = 0; i < n; i++) { d1[i] = 1; d2[i] = 1; for (int j = 0; j < i; j++) { if (a[j] < a[i]) d1[i] = Math.max(d1[i], d1[j] + 1); if (a[j] <= a[i]) d2[i] = Math.max(d2[i], d2[j] + 1); } b1 = Math.max(b1, d1[i]); b2 = Math.max(b2, d2[i]); }
            eq(Day2.lis(a, true), b1, "strict"); eq(Day2.lis(a, false), b2, "non-decreasing");
        }
        eq(Day2.lisWithRule(new long[]{15, 6, 5, 12, 1}), 2, "rule sample 1");
        eq(Day2.lisWithRule(new long[]{9, 17, 2, 15, 5, 2}), 2, "rule sample 2");
        eq(Day2.lisWithRule(new long[]{17, 16, 12, 2, 8, 17, 17}), 3, "rule sample 3");

        pattern("P32");
        for (int it = 0; it < 1500; it++) {
            String a = rs(ri(0, 7), 3), b = rs(ri(0, 7), 3);
            eq(Day2.lcs(a, b), lcsBrute(a, b), "lcs"); eq(Day2.editDistance(a, b), editBrute(a, b), "edit");
            String s = rs(ri(0, 10), 3); int al = ri(0, 2);
            eq(Day2.lpsMismatch(s, al), lpsBrute(s, al), "lps mismatch");
        }

        pattern("P33");
        eq(Day2.minWeeks(new long[]{2, 2, 2, 2}, new int[]{0, 1, 0, 0}, 4), 3, "sample");
        for (int it = 0; it < 2000; it++) {
            int n = ri(1, 10); long[] h = la(n, 1, 5); int[] f = ia(n, 0, 1); long W = ri(1, 10);
            int w = weeksBrute(h, f, W, 0);
            eq(Day2.minWeeks(h, f, W), w >= 1000 ? -1 : w, "random");
            long[] a = la(ri(1, 8), -9, 9); int K = ri(1, 9);
            long sb = splitBrute(a, 0, K);
            eq(Day2.splitK(a, K), sb >= Long.MAX_VALUE / 8 ? -1L : sb, "split K");
        }

        pattern("P34");
        eq(Day2.countCuts("abba"), 2L, "abba"); eq(Day2.countCuts("aa"), 1L, "aa");
        for (int it = 0; it < 1500; it++) { String s = rsFrom(ri(1, 11), "aeb"); eq(Day2.countCuts(s), cutsBrute(s, 0, false), "random " + s); }
        for (int it = 0; it < 2000; it++) {
            int[] a = ia(ri(0, 12), 1, 4);
            eq(Day2.bellSplits(a), bellsBrute(a, 0), "bells random");
        }

        pattern("P35");
        for (int it = 0; it < 600; it++) {
            int len = ri(2, 15); TreeSet<Integer> set = new TreeSet<>(); int c = ri(0, Math.min(5, len - 1));
            while (set.size() < c) set.add(ri(1, len - 1));
            int[] cuts = new int[c]; int t = 0; for (int x : set) cuts[t++] = x;
            eq(Day2.minCutCost(len, cuts), cutBrute(0, len, new ArrayList<>(set)), "random");
        }

        pattern("P36");
        for (int it = 0; it < 1500; it++) {
            int n = ri(1, 11), M = ri(1, 4), G = ri(1, 4); long c = 0;
            for (int m = 0; m < 1 << n; m++) if (Integer.bitCount(m) == M) {
                int last = -1; boolean ok = true; for (int i = 0; i < n; i++) if ((m >> i & 1) == 1) { if (last >= 0 && i - last > G) ok = false; last = i; }
                if (ok) c++;
            }
            eq(Day2.countGappedPicks(n, M, G), c, "random");
        }

        pattern("P22x");
        eq(Day2.minCostClimbing(new long[]{10, 15, 20}), 15L, "LC 746 sample");
        for (int it = 0; it < 1000; it++) { long[] c = la(ri(2, 10), 0, 9); eq(Day2.minCostClimbing(c), climbBrute(c, 0) < climbBrute(c, 1) ? climbBrute(c, 0) : climbBrute(c, 1), "climb random"); }
        pattern("P35x");
        eq(Day2.matrixChain(new int[]{40, 20, 30, 10, 30}), 26000L, "mcm sample");
        for (int it = 0; it < 500; it++) { int[] d = ia(ri(2, 7), 1, 9); eq(Day2.matrixChain(d), mcmBrute(d, 0, d.length - 2), "mcm random"); }
        pattern("P36x");
        eq(Day2.diceWays(2, 6, 7), 6L, "dice sample");
        for (int it = 0; it < 500; it++) { int n = ri(1, 5), k = ri(1, 6), tg = ri(1, 25); eq(Day2.diceWays(n, k, tg), diceBrute(n, k, tg), "dice random"); }
        pattern("P37");
        for (int it = 0; it < 1500; it++) {
            int n = ri(1, 10); long[] a = la(n, 0, 20); long best = 0;
            for (int m = 0; m < 1 << n; m++) { boolean ok = true; long s = 0;
                for (int i = 0; i < n; i++) if ((m >> i & 1) == 1) { s += a[i]; if (n > 1 && (m >> ((i + 1) % n) & 1) == 1 && (i + 1) % n != i) ok = false; }
                if (ok) best = Math.max(best, s); }
            eq(Day2.robCircle(a), best, "rob circle");
        }
        eq(Day2.guardCircle(new long[]{1, 1, 1, 1, 1}, new int[]{0, 0, 0, 0, 0}), 2L, "towers sample 1");
        eq(Day2.guardCircle(new long[]{1, 1, 1, 1, 1}, new int[]{1, 0, 0, 0, 0}), 1L, "towers sample 2");
        eq(Day2.guardCircle(new long[]{3, 4, 4, 4, 4}, new int[]{1, 0, 0, 0, 0}), 3L, "towers sample 3");
        for (int it = 0; it < 3000; it++) {
            int n = ri(1, 12); long[] c = la(n, 1, 9); int[] lk = ia(n, 0, 1); long best = Long.MAX_VALUE;
            for (int m = 1; m < 1 << n; m++) {
                boolean[] g = new boolean[n]; long s = 0;
                for (int i = 0; i < n; i++) if ((m >> i & 1) == 1) { s += c[i]; int r = lk[i] == 1 ? 2 : 1; for (int d = -r; d <= r; d++) g[((i + d) % n + n) % n] = true; }
                boolean all = true; for (boolean x : g) all &= x; if (all) best = Math.min(best, s);
            }
            eq(Day2.guardCircle(c, lk), best, "towers random n=" + n);
        }

        pattern("P38");
        for (int it = 0; it < 300; it++) {
            int n = ri(1, 7); long[][] d = new long[n][n]; for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) d[i][j] = i == j ? 0 : ri(1, 20);
            int[] perm = new int[n - 1]; for (int i = 0; i < n - 1; i++) perm[i] = i + 1; long best = Long.MAX_VALUE;
            do { long s = 0; int last = 0; for (int x : perm) { s += d[last][x]; last = x; } best = Math.min(best, s); } while (Day1.nextPermutation(perm));
            eq(Day2.tspPath(d), best, "tsp");
        }
        for (int it = 0; it < 400; it++) {
            long N = rl(0, 30000); int K = ri(1, 12); long c = 0;
            for (long x = 0; x <= N; x++) { long s = 0, y = x; while (y > 0) { s += y % 10; y /= 10; } if (s % K == 0) c++; }
            eq(Day2.countDigitSum(N, K), c, "digit sum N=" + N);
        }

        pattern("P39");
        eq(Day2.countDivisorArrays(2, 1, 10000), 2L, "sample (2,1)");
        eq(Day2.countDivisorArrays(2, 2, 10000), 3L, "sample (2,2)");
        eq(Day2.countDivisorArrays(3, 2, 10000), 5L, "sample (3,2)");
        for (int N = 1; N <= 6; N++) for (int K = 1; K <= 4; K++) eq(Day2.countDivisorArrays(N, K, 10000), divBrute(N, K, 0, 1), "brute " + N + "," + K);
        for (int it = 0; it < 500; it++) {
            int n = ri(0, 9); int[] a = ia(n, 0, 31); int[] dp = Day2.fewestForXor(a, 5);
            int[] want = new int[32]; Arrays.fill(want, Integer.MAX_VALUE / 2);
            for (int m = 0; m < 1 << n; m++) { int x = 0; for (int i = 0; i < n; i++) if ((m >> i & 1) == 1) x ^= a[i]; want[x] = Math.min(want[x], Integer.bitCount(m)); }
            eq(Arrays.toString(dp), Arrays.toString(want), "xor knapsack");
        }
        int[] xs1 = Day2.fewestForXor(new int[]{1, 2}, 3); int ans1 = 0; for (int x = 0; x < 8; x++) if (xs1[x] <= 1) ans1 = x;
        eq(ans1, 2, "max xor sample [1,2]");
        int[] xs2 = Day2.fewestForXor(new int[]{1, 2, 4, 7}, 3); int ans2 = 0; for (int x = 0; x < 8; x++) if (xs2[x] <= 2) ans2 = x;
        eq(ans2, 7, "max xor sample [1,2,4,7]");
    }

    static long hallwayBrute(int left, ArrayList<Integer> seq) {
        if (left == 0) {
            for (int i = 0; i < seq.size(); i++) if (seq.get(i) == 3) {
                boolean ok = (i > 0 && seq.get(i - 1) == 1) || (i + 1 < seq.size() && seq.get(i + 1) == 1); if (!ok) return 0;
            }
            return 1;
        }
        long c = 0;
        for (int t : new int[]{1, 3}) if (t <= left) { seq.add(t); c += hallwayBrute(left - t, seq); seq.remove(seq.size() - 1); }
        return c;
    }
    static long stonesBrute(String s, long A, long B, int p) {
        int goal = s.length() + 1;
        if (p >= goal) return 0;
        long best = Long.MAX_VALUE / 4;
        for (int step = 1; step <= 2; step++) {
            int q = p + step; long c = step == 1 ? A : B;
            if (q < goal && s.charAt(q - 1) == '1') q = q - 1;   // slide back one place
            if (q <= p) continue;                               // no progress
            best = Math.min(best, c + stonesBrute(s, A, B, q));
        }
        return best;
    }
    static long waysBrute(int[] c, int i, int left) {
        if (left == 0) return 1;
        if (i == c.length) return 0;
        long r = 0; for (int use = 0; use * c[i] <= left; use++) r += waysBrute(c, i + 1, left - use * c[i]);
        return r;
    }
    static long stringsBrute(int N, int last, int len, int as) {
        if (len == N) return as % 2 == 1 ? 1 : 0;
        long c = 0; for (int x = 0; x < 4; x++) if (last < 0 || Math.abs(x - last) != 1) c += stringsBrute(N, x, len + 1, as + (x == 0 ? 1 : 0));
        return c;
    }
    static long plowBrute(long[][] snow, boolean[][] icy, long T, int r, int c, int dir) {
        int Rr = snow.length, C = snow[0].length;
        if (r >= Rr || c >= C) return Long.MAX_VALUE / 4;
        if (r == Rr - 1 && c == C - 1) return snow[r][c];
        long best = Long.MAX_VALUE / 4;
        for (int nd = 0; nd < 2; nd++) {
            if (dir >= 0 && icy[r][c] && nd != dir) continue;
            long rest = plowBrute(snow, icy, T, r + nd, c + 1 - nd, nd);
            if (rest >= Long.MAX_VALUE / 8) continue;
            best = Math.min(best, snow[r][c] + rest + (dir >= 0 && nd != dir ? T : 0));
        }
        return best;
    }
    static long stockBrute(long[] p, int i, boolean holding, boolean cooling, long dummy) {
        if (i == p.length) return 0;
        long best = stockBrute(p, i + 1, holding, false, dummy);
        if (!holding && !cooling) best = Math.max(best, -p[i] + stockBrute(p, i + 1, true, false, dummy));
        if (holding) best = Math.max(best, p[i] + stockBrute(p, i + 1, false, true, dummy));
        return best;
    }
    static long stockKBrute(long[] p, int i, boolean holding, int k) {
        if (i == p.length) return 0;
        long best = stockKBrute(p, i + 1, holding, k);
        if (!holding && k > 0) best = Math.max(best, -p[i] + stockKBrute(p, i + 1, true, k - 1));
        if (holding) best = Math.max(best, p[i] + stockKBrute(p, i + 1, false, k));
        return best;
    }
    static String rs(int n, int alpha) { return rsFrom(n, "abcdefgh".substring(0, alpha)); }
    static String rsFrom(int n, String al) { StringBuilder sb = new StringBuilder(); for (int i = 0; i < n; i++) sb.append(al.charAt(R.nextInt(al.length()))); return sb.toString(); }
    static int lcsBrute(String a, String b) {
        if (a.isEmpty() || b.isEmpty()) return 0;
        if (a.charAt(0) == b.charAt(0)) return 1 + lcsBrute(a.substring(1), b.substring(1));
        return Math.max(lcsBrute(a.substring(1), b), lcsBrute(a, b.substring(1)));
    }
    static int editBrute(String a, String b) {
        if (a.isEmpty()) return b.length();
        if (b.isEmpty()) return a.length();
        if (a.charAt(0) == b.charAt(0)) return editBrute(a.substring(1), b.substring(1));
        return 1 + Math.min(editBrute(a.substring(1), b.substring(1)), Math.min(editBrute(a.substring(1), b), editBrute(a, b.substring(1))));
    }
    static int lpsBrute(String s, int allowed) {
        int n = s.length(), best = 0;
        for (int m = 0; m < 1 << n; m++) {
            StringBuilder sb = new StringBuilder(); for (int i = 0; i < n; i++) if ((m >> i & 1) == 1) sb.append(s.charAt(i));
            int mis = 0; for (int i = 0, j = sb.length() - 1; i < j; i++, j--) if (sb.charAt(i) != sb.charAt(j)) mis++;
            if (mis <= allowed) best = Math.max(best, sb.length());
        }
        return best;
    }
    static int weeksBrute(long[] h, int[] f, long W, int i) {
        if (i == h.length) return 0;
        int best = 1000; long s = 0;
        for (int j = i; j < h.length; j++) { s += h[j]; if (s > W) break; if (f[j] == 0) best = Math.min(best, 1 + weeksBrute(h, f, W, j + 1)); }
        return best;
    }
    static long splitBrute(long[] a, int i, int k) {
        if (i == a.length) return k == 0 ? 0 : Long.MAX_VALUE / 4;
        if (k == 0) return Long.MAX_VALUE / 4;
        long best = Long.MAX_VALUE / 4;
        for (int j = i; j < a.length; j++) {
            long mx = Long.MIN_VALUE, mn = Long.MAX_VALUE; for (int t = i; t <= j; t++) { mx = Math.max(mx, a[t]); mn = Math.min(mn, a[t]); }
            long rest = splitBrute(a, j + 1, k - 1); if (rest >= Long.MAX_VALUE / 8) continue;
            best = Math.min(best, mx - mn + Math.abs(a[i] - a[j]) + rest);
        }
        return best;
    }
    static long cutsBrute(String s, int i, boolean lastHelm) {
        if (i == s.length()) return 1;
        long c = 0;
        if (!lastHelm && "aeiou".indexOf(s.charAt(i)) >= 0) c += cutsBrute(s, i + 1, true);
        for (int j = i + 2; j <= s.length(); j++) { String t = s.substring(i, j); if (new StringBuilder(t).reverse().toString().equals(t)) c += cutsBrute(s, j, false); }
        return c;
    }
    static long waysOrdered(int L, int[] s) { if (L == 0) return 1; long c = 0; for (int x : s) if (x <= L) c += waysOrdered(L - x, s); return c; }
    static long mod4Brute(int N, int len, int cost) {
        if (len == N) return cost % 4 == 0 ? 1 : 0;
        long c = mod4Brute(N, len + 1, cost + 1) + mod4Brute(N, len + 1, cost);
        if (cost % 4 != 3) c += mod4Brute(N, len + 1, cost);
        return c;
    }
    static long climbBrute(long[] c, int i) { if (i >= c.length) return 0; return c[i] + Math.min(climbBrute(c, i + 1), climbBrute(c, i + 2)); }
    static long mcmBrute(int[] d, int l, int r) { if (l == r) return 0; long b = Long.MAX_VALUE;
        for (int k = l; k < r; k++) b = Math.min(b, mcmBrute(d, l, k) + mcmBrute(d, k + 1, r) + (long) d[l] * d[k + 1] * d[r + 1]); return b; }
    static long diceBrute(int n, int k, int t) { if (n == 0) return t == 0 ? 1 : 0; long c = 0; for (int f = 1; f <= k; f++) if (f <= t) c += diceBrute(n - 1, k, t - f); return c; }
    static int treeDist(int n, int[][] e, int a, int b) {
        int[] d = new int[n]; Arrays.fill(d, -1); d[a] = 0; ArrayDeque<Integer> q = new ArrayDeque<>(); q.add(a);
        while (!q.isEmpty()) { int x = q.poll(); for (int[] y : e) for (int s = 0; s < 2; s++) if (y[s] == x && d[y[1 - s]] < 0) { d[y[1 - s]] = d[x] + 1; q.add(y[1 - s]); } }
        return d[b];
    }
    static long bellsBrute(int[] a, int i) {
        if (i == a.length) return 1;
        long c = 0;
        for (int j = i + 2; j <= a.length; j++) {
            HashSet<Integer> s = new HashSet<>(); boolean ok = true;
            for (int t = i; t < j; t++) ok &= s.add(a[t]);
            if (ok) c += bellsBrute(a, j);
        }
        return c;
    }
    static long cutBrute(int l, int r, ArrayList<Integer> cuts) {
        ArrayList<Integer> inside = new ArrayList<>(); for (int c : cuts) if (c > l && c < r) inside.add(c);
        if (inside.isEmpty()) return 0;
        long best = Long.MAX_VALUE; for (int c : inside) best = Math.min(best, (r - l) + cutBrute(l, c, inside) + cutBrute(c, r, inside));
        return best;
    }
    static long divBrute(int N, int K, int len, int last) {
        if (len == K) return 1;
        long c = 0; for (int v = 1; v <= N; v++) if (len == 0 || v % last == 0) c += divBrute(N, K, len + 1, v);
        return c;
    }

    // ------------------------------------------------------------------ Day 3
    static void day3() {
        pattern("P40");
        eq(Day3.orangesRotting(new int[][]{{2, 1, 1}, {1, 1, 0}, {0, 1, 1}}), 4, "LC sample 1");
        eq(Day3.orangesRotting(new int[][]{{2, 1, 1}, {0, 1, 1}, {1, 0, 1}}), -1, "LC sample 2");
        for (int it = 0; it < 1500; it++) {
            int Rr = ri(1, 5), C = ri(1, 5); int[][] g = new int[Rr][C]; for (int[] row : g) for (int c = 0; c < C; c++) row[c] = ri(0, 2);
            int[][] cur = new int[Rr][]; for (int r = 0; r < Rr; r++) cur[r] = g[r].clone(); int minutes = 0;
            while (true) {
                boolean anyFresh = false; for (int[] row : cur) for (int x : row) if (x == 1) anyFresh = true;
                if (!anyFresh) break;
                int[][] nx = new int[Rr][]; for (int r = 0; r < Rr; r++) nx[r] = cur[r].clone(); boolean changed = false;
                for (int r = 0; r < Rr; r++) for (int c = 0; c < C; c++) if (cur[r][c] == 1)
                    for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) { int a = r + d[0], b = c + d[1];
                        if (a >= 0 && b >= 0 && a < Rr && b < C && cur[a][b] == 2) { nx[r][c] = 2; changed = true; } }
                if (!changed) { minutes = -1; break; }
                cur = nx; minutes++;
            }
            eq(Day3.orangesRotting(g), minutes, "random");
        }
        for (int it = 0; it < 400; it++) {
            long num = rl(0, 5000); int s = ri(0, 14); HashSet<Long> set = new HashSet<>();
            reachBrute(num, s, set);
            eq(Day3.distinctWithin(num, s), set.size(), "states num=" + num + " s=" + s);
        }

        pattern("P41");
        for (int it = 0; it < 600; it++) {
            int n = ri(1, 5); ArrayList<int[]> es = new ArrayList<>();
            for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) if (R.nextInt(2) == 0) es.add(new int[]{i, j});
            long[] cost = la(n, 0, 9); int s = ri(0, n - 1), t = ri(0, n - 1);
            int[][] e = es.toArray(new int[0][]);
            List<Integer>[] adj = new ArrayList[n]; for (int i = 0; i < n; i++) adj[i] = new ArrayList<>();
            for (int[] x : e) { adj[x[0]].add(x[1]); adj[x[1]].add(x[0]); }
            long[] best = {Long.MAX_VALUE}; ArrayList<Integer> walk = new ArrayList<>(); walk.add(s);
            walkBrute(adj, cost, t, walk, 2 * n + 1, best);
            eq(Day3.vipPass(n, e, cost, s, t), best[0] == Long.MAX_VALUE ? -1L : best[0], "random");
        }

        pattern("P42");
        for (int it = 0; it < 1500; it++) {
            int n = ri(1, 7); ArrayList<int[]> es = new ArrayList<>();
            for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) if (i != j && R.nextInt(4) == 0) es.add(new int[]{i, j});
            long[] w = la(n, -5, 9); int[][] e = es.toArray(new int[0][]);
            boolean cyc = false; for (int i = 0; i < n && !cyc; i++) cyc = reaches(e, n, i, i, new boolean[n], true);
            long want = Long.MIN_VALUE;
            if (cyc) want = -1; else for (int i = 0; i < n; i++) want = Math.max(want, pathBrute(e, w, i));
            eq(Day3.heaviestPathDag(n, e, w), want, "random");
        }
        eq(Day3.longestIncreasingPath(new int[][]{{9, 9, 4}, {6, 6, 8}, {2, 1, 1}}), 4, "LC 329 sample");
        for (int it = 0; it < 800; it++) {
            int Rr = ri(1, 4), C = ri(1, 4); int[][] g = new int[Rr][C]; for (int[] row : g) for (int c = 0; c < C; c++) row[c] = ri(0, 6);
            int best = 0; for (int r = 0; r < Rr; r++) for (int c = 0; c < C; c++) best = Math.max(best, lipBrute(g, r, c));
            eq(Day3.longestIncreasingPath(g), best, "random");
        }

        pattern("P43");
        for (int it = 0; it < 1500; it++) {
            int n = ri(1, 7); ArrayList<int[]> es = new ArrayList<>();
            for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) if (R.nextInt(3) > 0) es.add(new int[]{i, j, ri(1, 20)});
            int[][] e = es.toArray(new int[0][]); long want = primBrute(n, e);
            eq(Day3.kruskal(n, e), want, "random");
        }

        pattern("P44");
        for (int it = 0; it < 1500; it++) {
            int n = ri(1, 11); int[][] e = randomTree(n); long[] w = la(n, -3, 10); long best = 0;
            for (int m = 0; m < 1 << n; m++) { boolean ok = true; long s = 0;
                for (int[] x : e) if ((m >> x[0] & 1) == 1 && (m >> x[1] & 1) == 1) ok = false;
                for (int i = 0; i < n; i++) if ((m >> i & 1) == 1) s += w[i]; if (ok) best = Math.max(best, s); }
            eq(Day3.maxIndependentSet(n, e, w), best, "random");
        }

        pattern("P45");
        for (int it = 0; it < 1500; it++) {
            int n = ri(1, 10); int[][] e = randomTree(n); long[] A = la(n, -5, 9); long best = Long.MAX_VALUE;
            for (int r = 0; r < n; r++) best = Math.min(best, rootBrute(n, e, A, r));
            eq(Day3.minRootCost(n, e, A), best, "random n=" + n);
        }

        pattern("P46");
        for (int it = 0; it < 300; it++) {
            int n = ri(1, 30); int[][] e = randomTree(n); Day3.buildLca(n, e);
            for (int q = 0; q < 20; q++) {
                int r = ri(0, n - 1), u = ri(0, n - 1), v = ri(0, n - 1);
                eq(Day3.lcaWithRoot(r, u, v), lcaBrute(n, e, r, u, v), "random");
            }
        }

        pattern("P45x");
        for (int it = 0; it < 800; it++) {
            int n = ri(1, 10); int[][] e = randomTree(n); long[] got = Day3.sumOfDistances(n, e);
            for (int v = 0; v < n; v++) { long s = 0; for (int u = 0; u < n; u++) s += treeDist(n, e, v, u); eq(got[v], s, "sum of distances"); }
        }
        pattern("P46x");
        for (int it = 0; it < 300; it++) {
            int n = ri(1, 30); int[][] e = randomTree(n); Day3.buildLca(n, e);
            for (int q = 0; q < 20; q++) { int v = ri(0, n - 1), k = ri(0, 12); int want = v;
                for (int s = 0; s < k && want >= 0; s++) want = Day3.par[want] >= 0 ? Day3.par[want] : -1;
                eq(Day3.kthAncestor(v, k), want, "kth ancestor"); }
        }
        pattern("P47");
        for (int it = 0; it < 1500; it++) {
            int n = ri(1, 12); int[] a = ia(n, 1, 12); int D = ri(0, 4);
            int[] dp = new int[n]; int best = 0;
            for (int i = 0; i < n; i++) { dp[i] = 1; for (int j = 0; j < i; j++) if (a[j] < a[i] && a[i] - a[j] <= D) dp[i] = Math.max(dp[i], dp[j] + 1); best = Math.max(best, dp[i]); }
            eq(Day3.lisDiffAtMostD(a, D), best, "LIS II");
            int[] b = ia(n, 0, 9); Day3.bitInit(10); long inv = 0, want = 0;
            for (int i = 0; i < n; i++) { inv += i - Day3.bitSum(b[i]); Day3.bitAdd(b[i], 1); }
            for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) if (b[i] > b[j]) want++;
            eq(inv, want, "inversions");
        }

        pattern("P48");
        for (int it = 0; it < 800; it++) {
            int n = ri(1, 25); int[] a = ia(n, 0, 1 << 20); int K = ri(0, 1 << 20);
            Day3.trieInit(n); long pairs = 0, want = 0; int best = 0, wantBest = 0;
            for (int i = 0; i < n; i++) { if (i > 0) { pairs += Day3.trieCountLess(a[i], K); best = Math.max(best, Day3.trieMaxXor(a[i])); } Day3.trieAdd(a[i]); }
            for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) { if ((a[i] ^ a[j]) < K) want++; wantBest = Math.max(wantBest, a[i] ^ a[j]); }
            eq(pairs, want, "count < K"); eq(best, wantBest, "max xor");
        }

        pattern("P41x");
        eq(Day3.networkDelay(4, new int[][]{{2, 1, 1}, {2, 3, 1}, {3, 4, 1}}, 2), 2L, "LC 743 sample 1");
        eq(Day3.networkDelay(2, new int[][]{{1, 2, 1}}, 2), -1L, "LC 743 sample 3");
        for (int it = 0; it < 800; it++) { int n = ri(1, 6); ArrayList<int[]> es = new ArrayList<>();
            for (int u = 1; u <= n; u++) for (int v = 1; v <= n; v++) if (u != v && R.nextInt(3) == 0) es.add(new int[]{u, v, ri(0, 9)});
            int k = ri(1, n); long[] d = new long[n + 1]; Arrays.fill(d, Long.MAX_VALUE / 4); d[k] = 0;
            for (int r = 0; r < n; r++) for (int[] e : es) if (d[e[0]] + e[2] < d[e[1]]) d[e[1]] = d[e[0]] + e[2];
            long w = 0; for (int v = 1; v <= n; v++) w = Math.max(w, d[v]);
            eq(Day3.networkDelay(n, es.toArray(new int[0][]), k), w >= Long.MAX_VALUE / 8 ? -1L : w, "delay random"); }
        pattern("P47x");
        for (int it = 0; it < 1000; it++) { int[] a = ia(ri(0, 10), -5, 5); long c = 0;
            for (int i = 0; i < a.length; i++) for (int j = i + 1; j < a.length; j++) if (a[i] > a[j]) c++;
            eq(Day3.countInversions(a), c, "inversions"); }
        pattern("P48x");
        eq(Day3.maxXorPair(new int[]{3, 10, 5, 25, 2, 8}), 28, "LC 421 sample");
        eq(Day3.pairsXorBelow(new int[]{1, 4, 2, 7}, 5), 2L, "xor below sample");
        pattern("P49");
        for (int it = 0; it < 1500; it++) {
            long[] a = la(ri(0, 9), -5, 9); int K = ri(1, 3);
            eq(Day3.frontGame(a, K), gameBrute(a, 0, K), "front game");
        }
        int[] moves = {1, 3, 4}; int[] g = Day3.grundySubtraction(40, moves);
        for (int x = 0; x <= 12; x++) for (int y = 0; y <= 12; y++) {
            boolean xorWin = (g[x] ^ g[y]) != 0;
            eq(xorWin, winBrute(x, y, moves, new HashMap<Long, Boolean>()), "two heaps " + x + "," + y);
        }

        pattern("P50");
        for (int it = 0; it < 1500; it++) {
            int n = ri(1, 9), K = ri(1, 4); long[] a = la(n, -20, 20); Arrays.sort(a); long[] b = la(n, 0, 30);
            eq(Day3.minJumpCost(a, b, K), jumpBrute(a, b, K), "random");
        }
        for (int it = 0; it < 200; it++) {
            int n = ri(2, 60), K = ri(1, 6); long[] a = la(n, -1_000_000_000L, 1_000_000_000L); Arrays.sort(a); long[] b = la(n, 0, 1_000_000_000L);
            eq(Day3.minJumpCost(a, b, K), jumpBrute(a, b, K), "large values");
        }
    }

    static void reachBrute(long x, int s, HashSet<Long> set) {
        set.add(x); if (s == 0) return;
        if (x % 2 == 0) reachBrute(x / 2, s - 1, set);
        if (x > 0) reachBrute(x - 1, s - 1, set);
    }
    static void walkBrute(List<Integer>[] adj, long[] cost, int t, ArrayList<Integer> walk, int maxLen, long[] best) {
        int last = walk.get(walk.size() - 1);
        if (last == t) {
            long none = 0; for (int v : walk) none += cost[v];
            long b = none;
            for (int p = 0; p < walk.size(); p++) {
                long c = none - cost[walk.get(p)];
                if (p + 1 < walk.size()) c += cost[walk.get(p + 1)];          // next city doubled
                b = Math.min(b, c);
            }
            best[0] = Math.min(best[0], b);
        }
        if (walk.size() == maxLen) return;
        for (int w : adj[last]) { walk.add(w); walkBrute(adj, cost, t, walk, maxLen, best); walk.remove(walk.size() - 1); }
    }
    static boolean reaches(int[][] e, int n, int from, int target, boolean[] seen, boolean first) {
        if (!first && from == target) return true;
        if (!first) { if (seen[from]) return false; seen[from] = true; }
        for (int[] x : e) if (x[0] == from && reaches(e, n, x[1], target, seen, false)) return true;
        return false;
    }
    static long pathBrute(int[][] e, long[] w, int v) {
        long best = w[v]; for (int[] x : e) if (x[0] == v) best = Math.max(best, w[v] + pathBrute(e, w, x[1])); return best;
    }
    static int lipBrute(int[][] g, int r, int c) {
        int best = 1;
        for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) { int a = r + d[0], b = c + d[1];
            if (a >= 0 && b >= 0 && a < g.length && b < g[0].length && g[a][b] > g[r][c]) best = Math.max(best, 1 + lipBrute(g, a, b)); }
        return best;
    }
    static long primBrute(int n, int[][] e) {
        long[][] w = new long[n][n]; for (long[] row : w) Arrays.fill(row, Long.MAX_VALUE);
        for (int[] x : e) { w[x[0]][x[1]] = Math.min(w[x[0]][x[1]], x[2]); w[x[1]][x[0]] = w[x[0]][x[1]]; }
        boolean[] in = new boolean[n]; long[] d = new long[n]; Arrays.fill(d, Long.MAX_VALUE); d[0] = 0; long tot = 0;
        for (int k = 0; k < n; k++) {
            int v = -1; for (int i = 0; i < n; i++) if (!in[i] && (v < 0 || d[i] < d[v])) v = i;
            if (d[v] == Long.MAX_VALUE) return -1;
            in[v] = true; tot += d[v]; for (int u = 0; u < n; u++) if (!in[u] && w[v][u] < d[u]) d[u] = w[v][u];
        }
        return tot;
    }
    static int[][] randomTree(int n) {
        int[][] e = new int[Math.max(0, n - 1)][2]; int[] perm = new int[n];
        for (int i = 0; i < n; i++) perm[i] = i;
        for (int i = n - 1; i > 0; i--) { int j = R.nextInt(i + 1); int t = perm[i]; perm[i] = perm[j]; perm[j] = t; }
        for (int i = 1; i < n; i++) { int p = R.nextInt(3) == 0 ? i - 1 : R.nextInt(i); e[i - 1] = new int[]{perm[i], perm[p]}; }
        return e;
    }
    static long rootBrute(int n, int[][] e, long[] A, int r) {
        List<Integer>[] adj = new ArrayList[n]; for (int i = 0; i < n; i++) adj[i] = new ArrayList<>();
        for (int[] x : e) { adj[x[0]].add(x[1]); adj[x[1]].add(x[0]); }
        return pathsBrute(adj, A, r, -1, 0, true);
    }
    static long pathsBrute(List<Integer>[] adj, long[] A, int v, int p, long sum, boolean isRoot) {
        long here = isRoot ? 0 : sum + A[v]; boolean leaf = true; long tot = 0;
        for (int u : adj[v]) if (u != p) { leaf = false; tot += pathsBrute(adj, A, u, v, here, false); }
        return leaf ? (isRoot ? 0 : here) : tot;
    }
    static int lcaBrute(int n, int[][] e, int r, int u, int v) {
        List<Integer>[] adj = new ArrayList[n]; for (int i = 0; i < n; i++) adj[i] = new ArrayList<>();
        for (int[] x : e) { adj[x[0]].add(x[1]); adj[x[1]].add(x[0]); }
        int[] par = new int[n], dep = new int[n]; Arrays.fill(par, -2); par[r] = -1; ArrayDeque<Integer> q = new ArrayDeque<>(); q.add(r);
        while (!q.isEmpty()) { int x = q.poll(); for (int y : adj[x]) if (par[y] == -2) { par[y] = x; dep[y] = dep[x] + 1; q.add(y); } }
        while (u != v) { if (dep[u] >= dep[v]) u = par[u]; else v = par[v]; }
        return u;
    }
    static long gameBrute(long[] a, int i, int K) {
        if (i == a.length) return 0; long best = Long.MIN_VALUE, s = 0;
        for (int t = 1; t <= K && i + t <= a.length; t++) { s += a[i + t - 1]; best = Math.max(best, s - gameBrute(a, i + t, K)); }
        return best;
    }
    static boolean winBrute(int x, int y, int[] moves, HashMap<Long, Boolean> memo) {
        long key = x * 1000L + y; Boolean m = memo.get(key); if (m != null) return m;
        boolean win = false;
        for (int mv : moves) { if (mv <= x && !winBrute(x - mv, y, moves, memo)) win = true; if (mv <= y && !winBrute(x, y - mv, moves, memo)) win = true; }
        memo.put(key, win); return win;
    }
    static long jumpBrute(long[] a, long[] b, int K) {
        int n = a.length; if (n == 1) return 0; long INF = Long.MAX_VALUE / 4;
        long[] prev = new long[n]; Arrays.fill(prev, INF); prev[0] = 0; long best = INF;
        for (int k = 1; k <= K; k++) {
            long[] cur = new long[n]; Arrays.fill(cur, INF);
            for (int j = 1; j < n; j++) for (int i = 0; i < j; i++) if (prev[i] < INF) cur[j] = Math.min(cur[j], prev[i] + (a[i] - a[j]) * (a[i] - a[j]) + b[j]);
            best = Math.min(best, cur[n - 1]); prev = cur;
        }
        return best;
    }

    // ------------------------------------------------------------------ timing on exam-size inputs
    static void performance() {
        pattern("perf");
        long t = System.nanoTime();
        int n = 100000; long[] a = la(n, 0, 1_000_000_000L); Arrays.sort(a); long[] b = la(n, 0, 1_000_000_000L);
        long v = Day3.minJumpCost(a, b, 100);
        double ms = (System.nanoTime() - t) / 1e6;
        System.out.printf("P50 Li Chao, N=1e5, K=100: %.0f ms (answer %d)%n", ms, v);
        eq(ms < 6000, true, "P50 speed");
        t = System.nanoTime();
        int cnt = Day3.distinctWithin(1_000_000_000L, 60);
        System.out.printf("P40 states, num=1e9, s=60: %d distinct numbers, %.0f ms%n", cnt, (System.nanoTime() - t) / 1e6);
        t = System.nanoTime();
        long[] c = la(5000, 1, 1000); int[] lk = ia(5000, 0, 1);
        long gv = Day2.guardCircle(c, lk);
        System.out.printf("P37 towers, N=5000: %.0f ms (answer %d)%n", (System.nanoTime() - t) / 1e6, gv);
        t = System.nanoTime();
        long[] A = la(200000, 0, 1_000_000_000L), Bv = new long[200000];
        for (int i = 0; i < A.length; i++) Bv[i] = A[i] + rl(0, 1000);
        int sv = Day1.maxSignals(A, Bv, 2);
        System.out.printf("P13 signals, N=2e5: %.0f ms (answer %d)%n", (System.nanoTime() - t) / 1e6, sv);
        t = System.nanoTime();
        int m = 100000; int[][] e = new int[m - 1][2]; for (int i = 1; i < m; i++) e[i - 1] = new int[]{i - 1, i};   // a path: deep tree
        long[] w = la(m, -5, 9);
        long r1 = Day3.minRootCost(m, e, w); Day3.buildLca(m, e); int r2 = Day3.lcaWithRoot(0, m - 1, m / 2);
        System.out.printf("P45/P46 on a 1e5 path (no recursion): %.0f ms (%d, %d)%n", (System.nanoTime() - t) / 1e6, r1, r2);
        eq(r2, m / 2, "lca on path");
    }
}
