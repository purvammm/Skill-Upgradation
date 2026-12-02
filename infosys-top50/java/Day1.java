import java.util.*;

/** Day 1 templates: P00 (input kit) and P01-P19. Code between //@tpl and //@end is printed in the guide. */
public class Day1 {

//@tpl P00
// Reads whitespace-separated tokens, so it works whether the input has one value per line
// or many values on a line (the Wingspan boilerplate sometimes assumes the wrong one).
static final class FastReader {
    private final java.io.DataInputStream in;
    private final byte[] buf = new byte[1 << 16];
    private int len = 0, ptr = 0;
    FastReader(java.io.InputStream is) { in = new java.io.DataInputStream(is); }
    private int read() throws java.io.IOException {
        if (ptr == len) { len = in.read(buf, 0, buf.length); ptr = 0; if (len <= 0) return -1; }
        return buf[ptr++];
    }
    long nextLong() throws java.io.IOException {
        int c = read();
        while (c != '-' && (c < '0' || c > '9')) c = read();
        boolean neg = c == '-';
        if (neg) c = read();
        long r = 0;
        while (c >= '0' && c <= '9') { r = r * 10 + (c - '0'); c = read(); }
        return neg ? -r : r;
    }
    int nextInt() throws java.io.IOException { return (int) nextLong(); }
    String next() throws java.io.IOException {                 // a word such as "abba"
        int c = read();
        while (c == ' ' || c == '\n' || c == '\r' || c == '\t') c = read();
        StringBuilder sb = new StringBuilder();
        while (c != -1 && c != ' ' && c != '\n' && c != '\r' && c != '\t') { sb.append((char) c); c = read(); }
        return sb.toString();
    }
}
//@end

//@tpl P00main
// If you must replace the given main: read exactly what the SAMPLE shows. Example input:
// N, then N rows of two numbers (a 2D array int[N][2]), then K. Print one answer.
public static void main(String[] args) throws Exception {
    FastReader in = new FastReader(System.in);
    int n = in.nextInt();
    int[][] g = new int[n][2];                       // the 2 is the column count: check it
    for (int i = 0; i < n; i++) { g[i][0] = in.nextInt(); g[i][1] = in.nextInt(); }
    long k = in.nextLong();
    System.err.println("read n=" + n + " k=" + k);   // debug to stderr, never to stdout
    System.out.println(Day1.fastestHike(g, k));      // call the function you wrote
}
// Deep recursion (DFS on a 1e5-node path) needs a bigger stack: run your code in a thread.
static void runWithBigStack(Runnable task) throws InterruptedException {
    Thread t = new Thread(null, task, "main", 1 << 27);   // 128 MB stack
    t.start();
    t.join();
}
//@end

//@tpl P01
// Lift jitter (Infosys 12 Nov 2026): count direction changes, ignoring moves of size <= F.
// Compare with the LAST STABLE position, not with the previous reading.
static int directionChanges(long[] pos, long F) {
    long stable = pos[0];
    int dir = 0, changes = 0;                 // dir: +1 up, -1 down, 0 not moved yet
    for (int i = 1; i < pos.length; i++) {
        long d = pos[i] - stable;
        if (Math.abs(d) <= F) continue;       // jitter: keep the old stable point
        int nd = d > 0 ? 1 : -1;
        if (dir != 0 && nd != dir) changes++;
        dir = nd;
        stable = pos[i];
    }
    return changes;
}
// Lift calls (Infosys 1 Nov 2026): the lift starts at floor S and serves calls in order; a
// call to a closed floor (open == 0) is ignored and the lift stays put. Total floors travelled.
static long liftTravel(int[][] calls, long S) {      // calls[i] = {floor, open}
    long cur = S, total = 0;
    for (int[] c : calls) if (c[1] == 1) { total += Math.abs(c[0] - cur); cur = c[0]; }
    return total;
}
// Two coaches (Infosys 12 Nov 2026): groups board in queue order and are never split; a group
// takes the older coach that has room. If neither has room and two are loading, the fuller one
// leaves (the older one on a tie) and a fresh coach pulls in. Count the coaches used.
static int coachesUsed(int[] q, long C) {            // q[i] <= C
    long[] load = new long[2];                       // load[0] = older coach, load[1] = newer
    int open = 0, used = 0;
    for (int g : q) {
        int at = -1;
        for (int c = 0; c < open && at < 0; c++) if (load[c] + g <= C) at = c;
        if (at >= 0) { load[at] += g; continue; }
        if (open == 2) {
            int leave = load[1] > load[0] ? 1 : 0;   // fuller leaves; tie: the older one
            if (leave == 0) load[0] = load[1];       // the survivor becomes the older coach
            open = 1;
        }
        load[open++] = g;
        used++;
    }
    return used;
}
//@end

//@tpl P02
// Day pass or single tickets (Infosys 29 Nov 2026): group trips by day, pay the cheaper
// option for each day.
static long minTravelCost(int[] tripDays, long fare, long pass) {
    HashMap<Integer, Integer> cnt = new HashMap<>();
    for (int d : tripDays) cnt.merge(d, 1, Integer::sum);
    long total = 0;
    for (int c : cnt.values()) total += Math.min(c * fare, pass);
    return total;
}
// Minimum rounds (LC 2244, Infosys offline Nov 2026): a round clears 2 or 3 tasks of the same
// difficulty. A difficulty that appears once is impossible; otherwise ceil(count / 3) rounds.
static int minRounds(int[] tasks) {
    HashMap<Integer, Integer> cnt = new HashMap<>();
    for (int t : tasks) cnt.merge(t, 1, Integer::sum);
    int rounds = 0;
    for (int c : cnt.values()) { if (c == 1) return -1; rounds += (c + 2) / 3; }
    return rounds;
}
// Anagram repair (Infosys Aug 2026): make s an anagram of t (same length). Letters the two
// already share cost nothing. Vowel <-> consonant costs 1; vowel -> other vowel or
// consonant -> other consonant costs 2. Pair as many surplus/missing letters across kinds as possible.
static long anagramRepair(String s, String t) {
    int[] cs = new int[26], ct = new int[26];
    for (char c : s.toCharArray()) cs[c - 'a']++;
    for (char c : t.toCharArray()) ct[c - 'a']++;
    long extraV = 0, extraC = 0, needV = 0, needC = 0;
    for (int i = 0; i < 26; i++) {
        boolean vowel = "aeiou".indexOf('a' + i) >= 0;
        int d = cs[i] - ct[i];
        if (d > 0) { if (vowel) extraV += d; else extraC += d; }
        if (d < 0) { if (vowel) needV -= d; else needC -= d; }
    }
    long cross = Math.min(extraV, needC) + Math.min(extraC, needV);
    return cross + 2 * (extraV + extraC - cross);
}
//@end

//@tpl P03
// Panel selection (Infosys 22 Nov 2026): choose exactly L speakers, at most K per topic,
// maximise total rating. Sort by rating, best first, and take while the topic has room.
static long bestPanel(int[] rating, int[] topic, int K, int L) {
    Integer[] idx = new Integer[rating.length];
    for (int i = 0; i < idx.length; i++) idx[i] = i;
    Arrays.sort(idx, (x, y) -> Integer.compare(rating[y], rating[x]));
    HashMap<Integer, Integer> used = new HashMap<>();
    long sum = 0;
    int taken = 0;
    for (int i : idx) {
        if (taken == L) break;
        int u = used.getOrDefault(topic[i], 0);
        if (u < K) { used.put(topic[i], u + 1); sum += rating[i]; taken++; }
    }
    return taken == L ? sum : -1;
}
// Hiking club (Infosys 22 Nov 2026): a group is one hiker (pace2 == 0) or two who stay
// together. Take whole groups, need at least M hikers, the hike moves at the slowest pace.
static long fastestHike(int[][] g, long M) {
    long[][] a = new long[g.length][];                 // {slowest pace in group, hikers}
    for (int i = 0; i < g.length; i++)
        a[i] = g[i][1] == 0 ? new long[]{g[i][0], 1} : new long[]{Math.min(g[i][0], g[i][1]), 2};
    Arrays.sort(a, (x, y) -> Long.compare(y[0], x[0]));
    long hikers = 0;
    for (long[] p : a) { hikers += p[1]; if (hikers >= M) return p[0]; }
    return -1;
}
// Clothes on a rope (Infosys 29 Nov 2026): rope length L and K clips; n clothes side by side
// need n + 1 clips. Hang as many as possible: the narrowest first.
static int maxClothes(long[] w, long L, long K) {
    long[] a = w.clone();
    Arrays.sort(a);
    long used = 0;
    int n = 0;
    for (long x : a) { if (used + x > L || n + 2 > K) break; used += x; n++; }
    return n;
}
// RPG (Infosys repeat, 11 reports): beat monster i if experience >= power[i], then gain bonus[i]
// (bonus >= 0); any order, the first loss ends the run. Fight in order of power.
static int maxMonsters(long e, long[] power, long[] bonus) {
    Integer[] id = new Integer[power.length];
    for (int i = 0; i < id.length; i++) id[i] = i;
    Arrays.sort(id, (x, y) -> Long.compare(power[x], power[y]));
    int beaten = 0;
    for (int i : id) { if (e < power[i]) break; e += bonus[i]; beaten++; }
    return beaten;
}
//@end

//@tpl P04
// Cards and suits (Infosys 29 Nov 2026): play every card once; a card scores
// points x (distinct suits seen so far). Open each suit with its cheapest card, openers in
// ascending order, then play everything else (multiplier = number of suits).
static long maxCardScore(int[] suit, long[] pts) {
    HashMap<Integer, Integer> cheapest = new HashMap<>();
    for (int i = 0; i < suit.length; i++) {
        Integer j = cheapest.get(suit[i]);
        if (j == null || pts[i] < pts[j]) cheapest.put(suit[i], i);
    }
    long[] opener = new long[cheapest.size()];
    int t = 0;
    for (int i : cheapest.values()) opener[t++] = pts[i];
    Arrays.sort(opener);
    long all = 0, score = 0;
    for (long p : pts) all += p;
    for (int k = 0; k < opener.length; k++) { score += (k + 1) * opener[k]; all -= opener[k]; }
    return score + opener.length * all;
}
// Largest number from the array (Infosys repeat, LC 179): order a before b if a+b > b+a.
static String largestNumber(int[] nums) {
    String[] s = new String[nums.length];
    for (int i = 0; i < nums.length; i++) s[i] = String.valueOf(nums[i]);
    Arrays.sort(s, (x, y) -> (y + x).compareTo(x + y));
    if (s[0].equals("0")) return "0";
    StringBuilder sb = new StringBuilder();
    for (String x : s) sb.append(x);
    return sb.toString();
}
//@end

//@tpl P05
// Buy K pastries (Infosys 22/29 Nov 2026): buy x of the cheapest at full price, then R
// customers take the next R cheapest, then buy the other K-x at half price.
// Try every x with prefix sums. Needs K + R <= N.
static long minPastryCost(long[] price, int K, int R) {
    long[] p = price.clone();
    Arrays.sort(p);
    long[] full = new long[p.length + 1], half = new long[p.length + 1];
    for (int i = 0; i < p.length; i++) { full[i + 1] = full[i] + p[i]; half[i + 1] = half[i] + p[i] / 2; }
    long best = Long.MAX_VALUE;
    for (int x = 0; x <= K; x++)                       // half-price items: x+R .. K+R-1
        best = Math.min(best, full[x] + half[K + R] - half[x + R]);
    return best;
}
// Exactly K cards from the two ends, at most R from the right (Infosys 22 Nov 2026).
// Slide the split: r from the right, K-r from the left. O(K), no nested loop.
static long maxEndsSum(long[] a, int K, int R) {
    int n = a.length;
    long left = 0, right = 0;
    for (int i = 0; i < K; i++) left += a[i];
    long best = left;
    for (int r = 1; r <= Math.min(R, K); r++) {
        left -= a[K - r];
        right += a[n - r];
        best = Math.max(best, left + right);
    }
    return best;
}
// Sandwiches (Infosys 29 Nov 2026): plain = 2 bread + 1 filling (profit X), club = 3 bread +
// 2 filling (profit Y). Try every club count; the leftovers make plain sandwiches.
static long maxSandwichProfit(long B, long F, long X, long Y) {
    long best = 0;
    for (long c = 0; 3 * c <= B && 2 * c <= F; c++)
        best = Math.max(best, c * Y + Math.min((B - 3 * c) / 2, F - 2 * c) * X);
    return best;
}
// Tables (Infosys 22 Nov 2026): C couples (never split), S singles, D seats per table.
// Enough seats overall, and every couple needs 2 seats at one table.
static long minTables(long C, long S, long D) {
    if (C == 0 && S == 0) return 0;
    if (C > 0 && D < 2) return -1;
    long t = (2 * C + S + D - 1) / D;
    if (C > 0) t = Math.max(t, (C + D / 2 - 1) / (D / 2));
    return t;
}
//@end

//@tpl P06
// Count subarrays with sum exactly k (LC 560). For "sum divisible by k" store pre % k.
static long countSubarraysSumK(int[] a, long k) {
    HashMap<Long, Integer> seen = new HashMap<>();
    seen.put(0L, 1);
    long pre = 0, count = 0;
    for (int x : a) {
        pre += x;
        count += seen.getOrDefault(pre - k, 0);
        seen.merge(pre, 1, Integer::sum);
    }
    return count;
}
// Longest subarray with as many 0s as 1s (LC 525): 0 counts -1, remember FIRST index of each prefix.
static int longestEqual01(int[] bits) {
    HashMap<Integer, Integer> first = new HashMap<>();
    first.put(0, -1);
    int pre = 0, best = 0;
    for (int i = 0; i < bits.length; i++) {
        pre += bits[i] == 1 ? 1 : -1;
        Integer j = first.putIfAbsent(pre, i);
        if (j != null) best = Math.max(best, i - j);
    }
    return best;
}
// Wine between houses (Infosys repeat): a[i] > 0 buys, a[i] < 0 sells, the total is 0, moving
// one bottle to the next house costs 1. Each gap carries exactly the imbalance on its left.
static long wineWork(long[] a) {
    long balance = 0, work = 0;
    for (int i = 0; i + 1 < a.length; i++) { balance += a[i]; work += Math.abs(balance); }
    return work;
}
//@end

//@tpl P07
static final long NONE = Long.MIN_VALUE;           // "impossible"; print -1 for it
// Two ad slots (Infosys 22/29 Nov 2026): two disjoint subarrays, each of length >= L, with
// at least G elements between them. left[i] = best slot ending at or before i,
// right[j] = best slot starting at or after j. Answer = max of left[i] + right[i + G + 1].
static long twoSlots(long[] a, int L, int G) {
    int n = a.length;
    long[] pre = new long[n + 1];
    for (int i = 0; i < n; i++) pre[i + 1] = pre[i] + a[i];
    long[] left = new long[n], right = new long[n + 1];
    long minPre = Long.MAX_VALUE;
    for (int i = 0; i < n; i++) {
        if (i - L + 1 >= 0) minPre = Math.min(minPre, pre[i - L + 1]);
        long endHere = minPre == Long.MAX_VALUE ? NONE : pre[i + 1] - minPre;
        left[i] = Math.max(i > 0 ? left[i - 1] : NONE, endHere);
    }
    long maxPre = Long.MIN_VALUE;
    right[n] = NONE;
    for (int j = n - 1; j >= 0; j--) {
        if (j + L <= n) maxPre = Math.max(maxPre, pre[j + L]);
        long startHere = maxPre == Long.MIN_VALUE ? NONE : maxPre - pre[j];
        right[j] = Math.max(right[j + 1], startHere);
    }
    long best = NONE;
    for (int i = 0; i + G + 1 < n; i++)
        if (left[i] != NONE && right[i + G + 1] != NONE) best = Math.max(best, left[i] + right[i + G + 1]);
    return best;
}
// Max (a[i] - a[j]) * a[k] with i < j < k; values can be negative (Infosys Aug 2026).
// Keep both the max and the min of (a[i] - a[j]) because a[k] may be negative.
static long maxTriplet(long[] a) {                 // needs a.length >= 3
    long maxL = a[0], minL = a[0];
    long maxD = Long.MIN_VALUE, minD = Long.MAX_VALUE, best = Long.MIN_VALUE;
    for (int k = 1; k < a.length; k++) {
        if (k >= 2) best = Math.max(best, Math.max(maxD * a[k], minD * a[k]));
        maxD = Math.max(maxD, maxL - a[k]);        // a[k] plays a[j] for later k
        minD = Math.min(minD, minL - a[k]);
        maxL = Math.max(maxL, a[k]);
        minL = Math.min(minL, a[k]);
    }
    return best;
}
// Hedges (Infosys 29 Nov 2026): fence[i] == 1 means hedge i cannot be cut. After trimming,
// neighbours may differ by at most S. The tallest allowed final height of hedge i is
// min over j of h[j] + S * |i - j|: one pass from the left, one from the right.
static long minTrim(long[] h, int[] fence, long S) {
    int n = h.length;
    long[] f = h.clone();
    for (int i = 1; i < n; i++) f[i] = Math.min(f[i], f[i - 1] + S);
    for (int i = n - 2; i >= 0; i--) f[i] = Math.min(f[i], f[i + 1] + S);
    long cut = 0;
    for (int i = 0; i < n; i++) {
        if (f[i] < h[i] && fence[i] == 1) return -1;   // a fenced hedge would have to shrink
        cut += h[i] - f[i];
    }
    return cut;
}
//@end

//@tpl P08
// Max subarray sum when you may flip the sign of at most one element (Infosys 1 Aug 2026).
// endAt[i] = best sum ending at i, startAt[i] = best sum starting at i (Kadane both ways).
static long maxSumOneFlip(long[] a) {
    int n = a.length;
    long[] endAt = new long[n], startAt = new long[n];
    for (int i = 0; i < n; i++) endAt[i] = a[i] + Math.max(0, i > 0 ? endAt[i - 1] : 0);
    for (int i = n - 1; i >= 0; i--) startAt[i] = a[i] + Math.max(0, i + 1 < n ? startAt[i + 1] : 0);
    long best = Long.MIN_VALUE;
    for (int i = 0; i < n; i++) {
        best = Math.max(best, endAt[i]);                                   // no flip
        long l = i > 0 ? Math.max(0, endAt[i - 1]) : 0;
        long r = i + 1 < n ? Math.max(0, startAt[i + 1]) : 0;
        best = Math.max(best, l - a[i] + r);                               // flip a[i]
    }
    return best;
}
// Plain Kadane (LC 53): best sum of a non-empty contiguous block.
static long kadane(long[] a) {
    long best = a[0], cur = a[0];
    for (int i = 1; i < a.length; i++) { cur = Math.max(a[i], cur + a[i]); best = Math.max(best, cur); }
    return best;
}
//@end

//@tpl P09
// Longest window whose total cost is <= K (LC 1004 with cost 0/1; Andy's vacation with
// cost = obligations on that day). Costs must be >= 0.
static int longestAtMostK(int[] cost, long K) {
    int best = 0, l = 0;
    long used = 0;
    for (int r = 0; r < cost.length; r++) {
        used += cost[r];
        while (used > K) used -= cost[l++];
        best = Math.max(best, r - l + 1);
    }
    return best;
}
// "Exactly K" = atMost(K) - atMost(K - 1). Subarrays with exactly K distinct values (LC 992).
static long atMostDistinct(int[] a, int K) {
    HashMap<Integer, Integer> c = new HashMap<>();
    long total = 0;
    int l = 0;
    for (int r = 0; r < a.length; r++) {
        c.merge(a[r], 1, Integer::sum);
        while (c.size() > K) { if (c.merge(a[l], -1, Integer::sum) == 0) c.remove(a[l]); l++; }
        total += r - l + 1;
    }
    return total;
}
static long exactlyKDistinct(int[] a, int K) { return atMostDistinct(a, K) - atMostDistinct(a, K - 1); }
// Andy's vacation (Infosys repeat): days 1..N, obligations on the given days (a day may repeat),
// cancel at most K obligations: the longest window whose obligation count is <= K.
static int vacation(int N, int[] days, long K) {
    int[] cost = new int[N];
    for (int d : days) cost[d - 1]++;
    return longestAtMostK(cost, K);
}
//@end

//@tpl P10
// Seeds and pots (Infosys 22 Nov 2026): seed s fits pot p when s <= p <= 2s. Max seeds planted.
// (The reported text says p < 2s, but its sample answer 3 needs p <= 2s: trust the sample.)
// Sort both. A pot smaller than the current seed is useless for every later (bigger) seed.
static int plantSeeds(long[] seeds, long[] pots) {
    long[] s = seeds.clone(), p = pots.clone();
    Arrays.sort(s);
    Arrays.sort(p);
    int j = 0, planted = 0;
    for (long x : s) {
        while (j < p.length && p[j] < x) j++;
        if (j < p.length && p[j] <= 2 * x) { planted++; j++; }
        // otherwise the smallest usable pot is already too big for x: skip x, keep the pot
    }
    return planted;
}
// Tandem vehicles (Infosys 29 Nov 2026): a licensed captain c and a supporter s with
// 0 <= w[c] - w[s] <= D. Max vehicles. Sweep by weight (unlicensed first on ties); people
// without a partner wait in a queue, lightest first; a licensed person takes the lightest
// waiting person still within D, otherwise waits too.
static int maxTandems(long[] w, int[] lic, long D) {
    Integer[] id = new Integer[w.length];
    for (int i = 0; i < id.length; i++) id[i] = i;
    Arrays.sort(id, (x, y) -> w[x] != w[y] ? Long.compare(w[x], w[y]) : Integer.compare(lic[x], lic[y]));
    ArrayDeque<Long> waiting = new ArrayDeque<>();
    int pairs = 0;
    for (int i : id) {
        while (!waiting.isEmpty() && waiting.peekFirst() < w[i] - D) waiting.pollFirst();
        if (lic[i] == 1 && !waiting.isEmpty()) { waiting.pollFirst(); pairs++; }
        else waiting.addLast(w[i]);
    }
    return pairs;
}
//@end

//@tpl P11
// Dustbins (Infosys 12 Nov 2026): houses at pos[i]; a bin may stand only at an approved
// house; with K bins, minimise the largest distance from a house to its nearest bin.
// Binary search D; check D greedily: the leftmost unserved house takes the rightmost bin
// within D of it.
static long minMaxDistance(long[] pos, int[] approved, int K) {
    int n = pos.length;
    long[] h = pos.clone();
    Arrays.sort(h);
    int m = 0;
    for (int ok : approved) m += ok;
    if (m == 0 || K == 0) return -1;
    long[] bins = new long[m];
    for (int i = 0, t = 0; i < n; i++) if (approved[i] == 1) bins[t++] = pos[i];
    Arrays.sort(bins);
    long lo = 0, hi = h[n - 1] - h[0];
    while (lo < hi) {
        long mid = (lo + hi) / 2;
        if (canServe(h, bins, K, mid)) hi = mid; else lo = mid + 1;
    }
    return lo;
}
static boolean canServe(long[] h, long[] bins, int K, long D) {
    int i = 0, used = 0;
    while (i < h.length) {
        int b = upperBound(bins, h[i] + D) - 1;          // rightmost bin <= h[i] + D
        if (b < 0 || bins[b] < h[i] - D || ++used > K) return false;
        long reach = bins[b] + D;
        while (i < h.length && h[i] <= reach) i++;
    }
    return true;
}
static int upperBound(long[] a, long x) {               // first index with a[idx] > x
    int lo = 0, hi = a.length;
    while (lo < hi) { int mid = (lo + hi) >>> 1; if (a[mid] <= x) lo = mid + 1; else hi = mid; }
    return lo;
}
// Ship within D days (LC 1011): smallest capacity that ships the packages in order in D days.
static long shipWithinDays(long[] w, int days) {
    long lo = 0, hi = 0;
    for (long x : w) { lo = Math.max(lo, x); hi += x; }
    while (lo < hi) {
        long cap = (lo + hi) / 2;
        int need = 1;
        long load = 0;
        for (long x : w) { if (load + x > cap) { need++; load = 0; } load += x; }
        if (need <= days) hi = cap; else lo = cap + 1;
    }
    return lo;
}
//@end

//@tpl P12
// Fewest refuelling stops (LC 871). Drive as far as you can; when stuck, take fuel from the
// biggest station you already passed. Same shape: reactor stabilisers (Infosys 22/29 Nov
// 2026), bricks and ladders (LC 1642), the battery stations (Infosys Sep 2026).
static int minRefuelStops(long target, long fuel, long[][] st) {   // st[i] = {position, fuel}, sorted
    PriorityQueue<Long> passed = new PriorityQueue<>(Collections.reverseOrder());
    int i = 0, stops = 0;
    long reach = fuel;
    while (reach < target) {
        while (i < st.length && st[i][0] <= reach) passed.add(st[i++][1]);
        if (passed.isEmpty()) return -1;
        reach += passed.poll();
        stops++;
    }
    return stops;
}
// Reactor (Infosys 22/29 Nov 2026, heap reading): add strain a[i]; module i's stabiliser b[i]
// becomes usable; while strain > T use the biggest unused stabiliser. Fewest uses, or -1.
static int minStabilizers(long[] a, long[] b, long T) {
    PriorityQueue<Long> ready = new PriorityQueue<>(Collections.reverseOrder());
    long strain = 0;
    int used = 0;
    for (int i = 0; i < a.length; i++) {
        strain += a[i];
        ready.add(b[i]);
        while (strain > T) { if (ready.isEmpty()) return -1; strain -= ready.poll(); used++; }
    }
    return used;
}
//@end

//@tpl P13
// Signals (Infosys 22/29 Nov 2026): signal i accepts any integer frequency in [A[i], B[i]];
// one frequency serves at most K signals. Maximise signals served. Sweep frequencies upward;
// at each one, serve the K open signals that close soonest (min-heap of end points).
static int maxSignals(long[] A, long[] B, int K) {
    int n = A.length;
    Integer[] id = new Integer[n];
    for (int i = 0; i < n; i++) id[i] = i;
    Arrays.sort(id, (x, y) -> Long.compare(A[x], A[y]));
    PriorityQueue<Long> ends = new PriorityQueue<>();
    int i = 0, served = 0;
    long f = Long.MIN_VALUE;
    while (i < n || !ends.isEmpty()) {
        if (ends.isEmpty()) f = Math.max(f, A[id[i]]);               // jump to the next start
        while (i < n && A[id[i]] <= f) ends.add(B[id[i++]]);
        while (!ends.isEmpty() && ends.peek() < f) ends.poll();      // already closed
        for (int t = 0; t < K && !ends.isEmpty(); t++) { ends.poll(); served++; }
        f++;
    }
    return served;
}
//@end

//@tpl P14
// Merge overlapping intervals (LC 56).
static int[][] merge(int[][] iv) {
    int[][] a = iv.clone();
    Arrays.sort(a, (x, y) -> Integer.compare(x[0], y[0]));
    ArrayList<int[]> out = new ArrayList<>();
    for (int[] x : a) {
        int[] last = out.isEmpty() ? null : out.get(out.size() - 1);
        if (last != null && x[0] <= last[1]) last[1] = Math.max(last[1], x[1]);
        else out.add(new int[]{x[0], x[1]});
    }
    return out.toArray(new int[0][]);
}
// Most intervals with no overlap (LC 435 / 646): sort by END, keep whatever starts after.
static int maxNonOverlapping(int[][] iv) {             // [1,2] and [2,3] may both be kept
    int[][] a = iv.clone();
    Arrays.sort(a, (x, y) -> x[1] != y[1] ? Integer.compare(x[1], y[1]) : Integer.compare(x[0], y[0]));
    int count = 0;
    long lastEnd = Long.MIN_VALUE;
    for (int[] x : a) if (x[0] >= lastEnd) { count++; lastEnd = x[1]; }
    return count;
}
// Minimum railway platforms (Infosys repeat): most trains present at the same moment.
// A train arriving at the minute another departs needs its own platform here (<=).
static int minPlatforms(int[] arr, int[] dep) {
    int[] a = arr.clone(), d = dep.clone();
    Arrays.sort(a);
    Arrays.sort(d);
    int i = 0, j = 0, cur = 0, best = 0;
    while (i < a.length) {
        if (a[i] <= d[j]) { cur++; i++; best = Math.max(best, cur); }
        else { cur--; j++; }
    }
    return best;
}
//@end

//@tpl P15
// Clear stretches (Infosys 29 Nov 2026): count subarrays of length >= 2 whose maximum is
// unique. For i as the unique max: L = previous index with h >= h[i], R = next index with
// h >= h[i]. That gives (i - L) * (R - i) subarrays; minus 1 for the single element [i].
static long clearStretches(int[] h) {
    int n = h.length;
    int[] L = new int[n], R = new int[n], st = new int[n];
    int top = 0;
    for (int i = 0; i < n; i++) {
        while (top > 0 && h[st[top - 1]] < h[i]) top--;
        L[i] = top == 0 ? -1 : st[top - 1];
        st[top++] = i;
    }
    top = 0;
    for (int i = n - 1; i >= 0; i--) {
        while (top > 0 && h[st[top - 1]] < h[i]) top--;
        R[i] = top == 0 ? n : st[top - 1];
        st[top++] = i;
    }
    long total = 0;
    for (int i = 0; i < n; i++) total += (long) (i - L[i]) * (R[i] - i) - 1;
    return total;
}
// Sum over all subarrays of (max - min) (Infosys 5 Sep 2026, LC 2104).
// Pop strictly smaller (or bigger) so equal values are counted exactly once.
static long sumMaxMinusMin(long[] a) { return contribution(a, true) - contribution(a, false); }
static long contribution(long[] a, boolean max) {
    int n = a.length, top = 0;
    int[] st = new int[n + 1];
    long total = 0;
    for (int i = 0; i <= n; i++) {
        while (top > 0 && (i == n || (max ? a[st[top - 1]] < a[i] : a[st[top - 1]] > a[i]))) {
            int m = st[--top];
            int left = top == 0 ? -1 : st[top - 1];
            total += a[m] * (m - left) * (i - m);
        }
        st[top++] = i;
    }
    return total;
}
//@end

//@tpl P16
// Sliding window maximum (LC 239): deque of indices whose values decrease.
static long[] windowMax(long[] a, int k) {
    int n = a.length, head = 0, tail = 0;
    long[] out = new long[n - k + 1];
    int[] dq = new int[n];
    for (int i = 0; i < n; i++) {
        while (tail > head && a[dq[tail - 1]] <= a[i]) tail--;
        dq[tail++] = i;
        if (dq[head] <= i - k) head++;
        if (i >= k - 1) out[i - k + 1] = a[dq[head]];
    }
    return out;
}
// The DP speed-up it gives (Jump Game VI, LC 1696): dp[i] = a[i] + max(dp[i-k .. i-1]).
static long jumpGameVI(long[] a, int k) {
    int n = a.length, head = 0, tail = 0;
    long[] dp = new long[n];
    int[] dq = new int[n];
    dp[0] = a[0];
    dq[tail++] = 0;
    for (int i = 1; i < n; i++) {
        if (dq[head] < i - k) head++;
        dp[i] = a[i] + dp[dq[head]];
        while (tail > head && dp[dq[tail - 1]] <= dp[i]) tail--;
        dq[tail++] = i;
    }
    return dp[n - 1];
}
//@end

//@tpl P17
// Max OR after k doublings in total (HackWithInfy 2026, LC 2680): spend all k on one
// element; try each element with prefix and suffix ORs of the others.
static long maxOrAfterDoubling(long[] a, int k) {
    int n = a.length;
    long[] pre = new long[n + 1], suf = new long[n + 1];
    for (int i = 0; i < n; i++) pre[i + 1] = pre[i] | a[i];
    for (int i = n - 1; i >= 0; i--) suf[i] = suf[i + 1] | a[i];
    long best = 0;
    for (int i = 0; i < n; i++) best = Math.max(best, pre[i] | (a[i] << k) | suf[i + 1]);
    return best;
}
// Sum of XOR over all pairs: bits are independent, so count the ones in each position.
static long sumPairXor(int[] a) {
    long total = 0;
    for (int b = 0; b < 31; b++) {
        long ones = 0;
        for (int x : a) ones += (x >> b) & 1;
        total += ones * (a.length - ones) << b;
    }
    return total;
}
//@end

//@tpl P18
static final long MOD = 1_000_000_007L;
static long gcd(long a, long b) { while (b != 0) { long t = a % b; a = b; b = t; } return Math.abs(a); }
static long lcm(long a, long b) { return a / gcd(a, b) * b; }
static long power(long b, long e, long m) {            // b^e mod m
    long r = 1 % m;
    b %= m;
    if (b < 0) b += m;
    for (; e > 0; e >>= 1, b = b * b % m) if ((e & 1) == 1) r = r * b % m;
    return r;
}
static long inverse(long a) { return power(a, MOD - 2, MOD); }   // only for a prime MOD
static int[] smallestPrimeFactor(int n) {               // spf[x] for x in 2..n; prime iff spf[x] == x
    int[] spf = new int[n + 1];
    for (int i = 2; i <= n; i++)
        if (spf[i] == 0) for (int j = i; j <= n; j += i) if (spf[j] == 0) spf[j] = i;
    return spf;
}
static long[] fact, invFact;
static void buildFactorials(int n) {
    fact = new long[n + 1];
    invFact = new long[n + 1];
    fact[0] = 1;
    for (int i = 1; i <= n; i++) fact[i] = fact[i - 1] * i % MOD;
    invFact[n] = inverse(fact[n]);
    for (int i = n; i > 0; i--) invFact[i - 1] = invFact[i] * i % MOD;
}
static long nCr(int n, int r) {
    if (r < 0 || r > n) return 0;
    return fact[n] * invFact[r] % MOD * invFact[n - r] % MOD;
}
// Pairs with XOR < K whose sum is prime (Infosys interview task, Oct 2026). One sieve up to
// 2 * max, then every primality test is an array lookup. O(max log log max + n^2).
static long primeSumPairs(int[] a, int K) {
    int mx = 2;
    for (int x : a) mx = Math.max(mx, 2 * x);
    int[] spf = smallestPrimeFactor(mx);
    long count = 0;
    for (int i = 0; i < a.length; i++)
        for (int j = i + 1; j < a.length; j++) {
            int s = a[i] + a[j];
            if ((a[i] ^ a[j]) < K && s >= 2 && spf[s] == s) count++;
        }
    return count;
}
//@end

//@tpl P19
// Brute force for partial marks. N <= 20: try every subset. N <= 10: try every order.
static long bestSubsetBrute(long[] a, long cap) {      // example rule: largest sum <= cap
    int n = a.length;
    long best = 0;
    for (int mask = 0; mask < (1 << n); mask++) {
        long s = 0;
        for (int i = 0; i < n; i++) if ((mask >> i & 1) == 1) s += a[i];
        if (s <= cap) best = Math.max(best, s);
    }
    return best;
}
// Next permutation (LC 31). Start from the sorted array and loop:
// do { check(p); } while (nextPermutation(p));
static boolean nextPermutation(int[] p) {
    int i = p.length - 2;
    while (i >= 0 && p[i] >= p[i + 1]) i--;
    if (i < 0) return false;
    int j = p.length - 1;
    while (p[j] <= p[i]) j--;
    int t = p[i]; p[i] = p[j]; p[j] = t;
    for (int l = i + 1, r = p.length - 1; l < r; l++, r--) { t = p[l]; p[l] = p[r]; p[r] = t; }
    return true;
}
//@end
}
