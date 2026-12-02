import java.util.*;

/** Day 2 templates: dynamic programming, P20-P39. */
public class Day2 {

//@tpl P20
// TV shows (Infosys 22 Nov 2026): watch at most K shows; after show i the next show must
// have index >= i + D + 1. dp[c][i] = best total from shows i.. with c shows still allowed.
static long bestShows(long[] v, int K, int D) {
    int n = v.length;
    long[][] dp = new long[K + 1][n + D + 2];          // indices past the end are worth 0
    for (int c = 1; c <= K; c++)
        for (int i = n - 1; i >= 0; i--)
            dp[c][i] = Math.max(dp[c][i + 1], v[i] + dp[c - 1][i + D + 1]);
    return dp[K][0];
}
//@end

//@tpl P21
// Hallway tiling (Infosys 29 Nov 2026, as reported): tiles of length 1 and 3, and every
// 3-tile must touch a 1-tile at its start or its end. Count tilings of length L.
// State after the last tile: 0 = a 1-tile, 1 = a 3-tile that touches a 1, 2 = a 3-tile
// still waiting for a 1-tile on its right (so the next tile must be a 1).
static long hallway(int L) {
    final long M = 1_000_000_007L;
    if (L == 0) return 1;
    long[][] f = new long[L + 4][3];
    f[1][0] = 1;                                       // first tile is a 1
    if (L >= 3) f[3][2] = 1;                           // first tile is a 3: nothing on its left
    for (int x = 1; x < L; x++) {
        long all = (f[x][0] + f[x][1] + f[x][2]) % M;
        f[x + 1][0] = (f[x + 1][0] + all) % M;         // add a 1 (also rescues a waiting 3)
        f[x + 3][1] = (f[x + 3][1] + f[x][0]) % M;     // 3 right after a 1
        f[x + 3][2] = (f[x + 3][2] + f[x][1]) % M;     // 3 after a 3 that is already happy
    }
    return (f[L][0] + f[L][1]) % M;
}
// Ordered ways to fill length L with pieces of the given sizes (Climbing Stairs is {1, 2}).
static long tilingWays(int L, int[] sizes) {
    final long M = 1_000_000_007L;
    long[] f = new long[L + 1];
    f[0] = 1;
    for (int x = 1; x <= L; x++) for (int s : sizes) if (s <= x) f[x] = (f[x] + f[x - s]) % M;
    return f[L];
}
//@end

//@tpl P22
// Loose stones (Infosys 29 Nov 2026, as reported): banks at 0 and N+1, stones 1..N, and
// s.charAt(i-1) == '1' means stone i is loose. Jump +1 (cost A) or +2 (cost B); landing on
// a loose stone slides you back one place. Reach or pass the far bank, or return -1.
// Every move ends further right than it started, so one left-to-right pass is enough.
static long looseStones(String s, long A, long B) {
    int n = s.length(), goal = n + 1;
    long INF = Long.MAX_VALUE / 4;
    long[] dp = new long[goal + 1];
    Arrays.fill(dp, INF);
    dp[0] = 0;
    for (int i = 0; i < goal; i++) {
        if (dp[i] >= INF) continue;
        int j = i + 1;                                  // +1 onto a loose stone: back to i, useless
        if (j == goal || s.charAt(j - 1) == '0') dp[j] = Math.min(dp[j], dp[i] + A);
        j = i + 2;
        int land = j >= goal ? goal : (s.charAt(j - 1) == '0' ? j : j - 1);
        dp[land] = Math.min(dp[land], dp[i] + B);
    }
    return dp[goal] >= INF ? -1 : dp[goal];
}
// Min cost climbing stairs (LC 746): pay cost[i] when you step on stair i, then climb 1 or 2;
// start on stair 0 or 1, finish past the top.
static long minCostClimbing(long[] cost) {
    long a = 0, b = 0;                                 // cheapest way to stand at i-2, i-1
    for (int i = 2; i <= cost.length; i++) { long c = Math.min(b + cost[i - 1], a + cost[i - 2]); a = b; b = c; }
    return b;
}
//@end

//@tpl P23
// 0/1 knapsack: best value with weight <= W. Capacity loop goes DOWN, so each item is used once.
static long knapsack01(int[] w, long[] v, int W) {
    long[] dp = new long[W + 1];
    for (int i = 0; i < w.length; i++)
        for (int c = W; c >= w[i]; c--) dp[c] = Math.max(dp[c], dp[c - w[i]] + v[i]);
    return dp[W];
}
// Count subsets with sum exactly S (Subset Sum; Target Sum LC 494 reduces to this).
static long countSubsets(int[] a, int S, long mod) {
    long[] ways = new long[S + 1];
    ways[0] = 1;
    for (int x : a) for (int s = S; s >= x; s--) ways[s] = (ways[s] + ways[s - x]) % mod;
    return ways[S];
}
//@end

//@tpl P24
// Coin change (Infosys repeat, LC 322 / 518). Capacity loop goes UP, so a coin can be reused.
static int minCoins(int[] coins, int V) {
    int INF = Integer.MAX_VALUE / 2;
    int[] dp = new int[V + 1];
    Arrays.fill(dp, INF);
    dp[0] = 0;
    for (int c : coins) for (int s = c; s <= V; s++) dp[s] = Math.min(dp[s], dp[s - c] + 1);
    return dp[V] >= INF ? -1 : dp[V];
}
// Number of combinations (order does not matter): coins in the OUTER loop.
static long countWays(int[] coins, int V, long mod) {
    long[] ways = new long[V + 1];
    ways[0] = 1;
    for (int c : coins) for (int s = c; s <= V; s++) ways[s] = (ways[s] + ways[s - c]) % mod;
    return ways[V];
}
//@end

//@tpl P25
// Longest subsequence with sum exactly T, where taking a[i] bans the next a[i] % 4 elements
// (Infosys 2 Aug 2026). dp[i][s] = most elements picked from a[i..] with sum s, or NEG.
static int longestWithSum(int[] a, int T) {           // a[i] >= 1
    int n = a.length, NEG = Integer.MIN_VALUE / 2;
    int[][] dp = new int[n + 1][T + 1];
    for (int[] row : dp) Arrays.fill(row, NEG);
    dp[n][0] = 0;
    for (int i = n - 1; i >= 0; i--)
        for (int s = 0; s <= T; s++) {
            dp[i][s] = dp[i + 1][s];                                  // skip a[i]
            if (a[i] <= s) {
                int next = Math.min(n, i + 1 + a[i] % 4);              // the extra state: where to resume
                if (dp[next][s - a[i]] > NEG) dp[i][s] = Math.max(dp[i][s], 1 + dp[next][s - a[i]]);
            }
        }
    return dp[0][T] > NEG ? dp[0][T] : -1;
}
// Books (HackWithInfy 2026, as reported): read at least n/2 of the n books (in order, any subset);
// reading a book with pages > T forces you to skip the next book. Max enjoyment, or -1.
// dp[i][c] = best enjoyment from books i.. when c more books must still be read.
static long bestBooks(long[] pages, long[] joy, long T) {
    int n = pages.length, need = n / 2;
    long NEG = Long.MIN_VALUE / 4;
    long[][] dp = new long[n + 2][need + 1];
    for (long[] r : dp) Arrays.fill(r, NEG);
    dp[n][0] = 0;
    dp[n + 1][0] = 0;
    for (int i = n - 1; i >= 0; i--)
        for (int c = 0; c <= need; c++) {
            long best = dp[i + 1][c];                                   // skip book i
            int next = pages[i] > T ? i + 2 : i + 1;                    // read it
            long r = dp[Math.min(next, n + 1)][Math.max(0, c - 1)];
            if (r > NEG) best = Math.max(best, joy[i] + r);
            dp[i][c] = best;
        }
    return dp[0][need] > NEG ? dp[0][need] : -1;
}
//@end

//@tpl P26
// Trophy stack / conveyor cakes (Infosys 29 Nov 2026): pick a subsequence of (colour, value);
// at most K neighbouring picks may share a colour. best[c][j] = best total of a pick that
// ends with colour c and has used j same-colour pairs. O(N * K).
static long maxWithViolations(int[] colour, long[] val, int K) {
    long NEG = Long.MIN_VALUE / 4;
    long[][] best = new long[2][K + 1];
    for (long[] r : best) Arrays.fill(r, NEG);
    long answer = 0;                                   // picking nothing scores 0
    for (int i = 0; i < colour.length; i++) {
        int c = colour[i], o = 1 - c;
        for (int j = K; j >= 0; j--) {                 // downward: best[c][j-1] is still the old value
            long from = j == 0 ? 0 : NEG;              // start a new stack with this item
            from = Math.max(from, best[o][j]);         // colour changes: free
            if (j > 0) from = Math.max(from, best[c][j - 1]);   // same colour: one more pair
            if (from > NEG) {
                best[c][j] = Math.max(best[c][j], from + val[i]);
                answer = Math.max(answer, best[c][j]);
            }
        }
    }
    return answer;
}
// Good stack (Infosys 29 Nov 2026, second slot): the same picking, but no more than K
// selected cups IN A ROW may share a type. State = (last type, length of the current run).
static long maxWithRunLimit(int[] type, long[] val, int K) {
    long NEG = Long.MIN_VALUE / 4, answer = 0;
    if (K == 0) return 0;
    long[][] best = new long[2][K + 1];               // best[c][r], r = run length 1..K
    for (long[] r : best) Arrays.fill(r, NEG);
    for (int i = 0; i < type.length; i++) {
        int c = type[i], o = 1 - c;
        long other = 0;                               // start a new stack, or follow the other type
        for (int r = 1; r <= K; r++) other = Math.max(other, best[o][r]);
        for (int r = K; r >= 2; r--)                  // extend a run of c (old values first)
            if (best[c][r - 1] > NEG) best[c][r] = Math.max(best[c][r], best[c][r - 1] + val[i]);
        best[c][1] = Math.max(best[c][1], other + val[i]);
        for (int r = 1; r <= K; r++) answer = Math.max(answer, best[c][r]);
    }
    return answer;
}
//@end

//@tpl P27
// Strings over {a,b,c,d} of length N with no alphabet neighbours side by side (ab, bc, cd and
// their reverses are banned) and an odd number of 'a' (Infosys Aug 2026).
// State = (last letter, parity of the a's): 8 states, O(N * 8 * 4).
static long countStrings(int N) {
    final long M = 1_000_000_007L;
    long[][] f = new long[4][2];
    f[0][1] = 1; f[1][0] = 1; f[2][0] = 1; f[3][0] = 1;     // length 1
    for (int len = 2; len <= N; len++) {
        long[][] g = new long[4][2];
        for (int last = 0; last < 4; last++)
            for (int p = 0; p < 2; p++) {
                if (f[last][p] == 0) continue;
                for (int nx = 0; nx < 4; nx++) {
                    if (Math.abs(nx - last) == 1) continue;
                    int np = nx == 0 ? p ^ 1 : p;
                    g[nx][np] = (g[nx][np] + f[last][p]) % M;
                }
            }
        f = g;
    }
    return (f[0][1] + f[1][1] + f[2][1] + f[3][1]) % M;
}
// Pulses / double doses (Infosys 29 Nov 2026): count bit strings of length N with exactly P
// pairs "11" (111 has two) and no "000" anywhere. State = (trailing zeros 0..2, pairs so far).
static long countPulses(int N, int P) {
    final long M = 1_000_000_007L;
    long[][] f = new long[3][P + 1];                  // f[z][c]; z = 0 means the last bit is 1
    if (N == 0) return P == 0 ? 1 : 0;
    f[1][0] = 1;                                       // "0"
    f[0][0] = 1;                                       // "1"
    for (int len = 2; len <= N; len++) {
        long[][] g = new long[3][P + 1];
        for (int z = 0; z < 3; z++)
            for (int c = 0; c <= P; c++) {
                long w = f[z][c];
                if (w == 0) continue;
                int nc = c + (z == 0 ? 1 : 0);         // a 1 after a 1 makes one more pair
                if (nc <= P) g[0][nc] = (g[0][nc] + w) % M;
                if (z < 2) g[z + 1][c] = (g[z + 1][c] + w) % M;   // a third zero is banned
            }
        f = g;
    }
    return (f[0][P] + f[1][P] + f[2][P]) % M;
}
//@end

//@tpl P28
// When N is huge (1e9..1e18), write P27's step as a matrix T (T[to][from] = ways) and use
// T^(N-1) * start: O(S^3 log N) for S states. Nurse schedules, "cost mod 4" strings, etc.
static long[][] mul(long[][] A, long[][] B, long M) {
    int n = A.length, k = B.length, m = B[0].length;
    long[][] C = new long[n][m];
    for (int i = 0; i < n; i++)
        for (int t = 0; t < k; t++) {
            if (A[i][t] == 0) continue;
            for (int j = 0; j < m; j++) C[i][j] = (C[i][j] + A[i][t] * B[t][j]) % M;
        }
    return C;
}
static long[][] matPow(long[][] T, long e, long M) {
    int n = T.length;
    long[][] R = new long[n][n];
    for (int i = 0; i < n; i++) R[i][i] = 1;
    for (; e > 0; e >>= 1, T = mul(T, T, M)) if ((e & 1) == 1) R = mul(R, T, M);
    return R;
}
static long countStringsHuge(long N) {                // same answer as countStrings, any N >= 1
    final long M = 1_000_000_007L;
    long[][] T = new long[8][8];                       // state = last * 2 + parity
    for (int last = 0; last < 4; last++)
        for (int p = 0; p < 2; p++)
            for (int nx = 0; nx < 4; nx++) {
                if (Math.abs(nx - last) == 1) continue;
                int np = nx == 0 ? p ^ 1 : p;
                T[nx * 2 + np][last * 2 + p]++;
            }
    long[][] start = new long[8][1];
    start[1][0] = 1; start[2][0] = 1; start[4][0] = 1; start[6][0] = 1;   // "a" odd, b, c, d even
    long[][] end = mul(matPow(T, N - 1, M), start, M);
    long ans = 0;
    for (int last = 0; last < 4; last++) ans = (ans + end[last * 2 + 1][0]) % M;
    return ans;
}
// Sequences of A, B, C (Infosys 2 Aug 2026, as reported): A adds 1 to the cost, B and C add 0,
// and C may not be placed while cost % 4 == 3. Count length-N sequences with cost % 4 == 0.
static long countMod4(long N) {
    final long M = 1_000_000_007L;
    long[][] T = new long[4][4];                       // T[to][from]
    for (int r = 0; r < 4; r++) {
        T[(r + 1) % 4][r] += 1;                        // A
        T[r][r] += r == 3 ? 1 : 2;                     // B, and C unless r == 3
    }
    long[][] start = {{1}, {0}, {0}, {0}};
    return mul(matPow(T, N, M), start, M)[0][0];
}
//@end

//@tpl P29
// Snowplow (Infosys 29 Nov 2026, as reported): go right/down from (0,0) to (R-1,C-1), pay the
// snow of every cell you enter (start included) and T for every change of direction; on an
// icy cell you cannot change direction. State = (cell, direction you arrived in).
static long snowplow(long[][] snow, boolean[][] icy, long T) {
    int R = snow.length, C = snow[0].length;
    if (R == 1 && C == 1) return snow[0][0];
    long INF = Long.MAX_VALUE / 4;
    long[][][] dp = new long[R][C][2];                 // 0 = arrived moving right, 1 = moving down
    for (long[][] a : dp) for (long[] b : a) Arrays.fill(b, INF);
    if (C > 1) dp[0][1][0] = snow[0][0] + snow[0][1];  // first move is free to choose
    if (R > 1) dp[1][0][1] = snow[0][0] + snow[1][0];
    for (int r = 0; r < R; r++)
        for (int c = 0; c < C; c++)
            for (int d = 0; d < 2; d++) {
                long cur = dp[r][c][d];
                if (cur >= INF) continue;
                for (int nd = 0; nd < 2; nd++) {
                    if (icy[r][c] && nd != d) continue;
                    int nr = r + nd, nc = c + 1 - nd;
                    if (nr >= R || nc >= C) continue;
                    long cost = cur + snow[nr][nc] + (nd != d ? T : 0);
                    dp[nr][nc][nd] = Math.min(dp[nr][nc][nd], cost);
                }
            }
    long best = Math.min(dp[R - 1][C - 1][0], dp[R - 1][C - 1][1]);
    return best >= INF ? -1 : best;
}
//@end

//@tpl P30
// Stock with cooldown (LC 309): hold / sold today / resting.
static long stockCooldown(long[] p) {
    long hold = Long.MIN_VALUE / 4, sold = 0, rest = 0;
    for (long x : p) {
        long h = Math.max(hold, rest - x), s = hold + x, r = Math.max(rest, sold);
        hold = h; sold = s; rest = r;
    }
    return Math.max(sold, rest);
}
// At most k transactions (LC 188): buy[j] / sell[j] = best cash after the j-th buy / sell.
static long stockK(long[] p, int k) {
    long[] buy = new long[k + 1], sell = new long[k + 1];
    Arrays.fill(buy, Long.MIN_VALUE / 4);
    for (long x : p)
        for (int j = 1; j <= k; j++) {
            buy[j] = Math.max(buy[j], sell[j - 1] - x);
            sell[j] = Math.max(sell[j], buy[j] + x);
        }
    return sell[k];
}
//@end

//@tpl P31
// LIS in O(n log n): tails[len-1] = smallest last value of an increasing run of length len.
// strict = true: strictly increasing (lower bound). false: non-decreasing (upper bound).
static int lis(long[] a, boolean strict) {
    long[] tails = new long[a.length];
    int len = 0;
    for (long x : a) {
        int lo = 0, hi = len;
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            if (strict ? tails[mid] < x : tails[mid] <= x) lo = mid + 1; else hi = mid;
        }
        tails[lo] = x;
        if (lo == len) len++;
    }
    return len;
}
// O(n^2) LIS with a custom pair rule: the shape of most "LIS with a twist" questions.
// Rule here (Infosys repeat): neighbours must satisfy (x & y) * 2 < (x | y).
static int lisWithRule(long[] a) {
    int n = a.length, best = 0;
    int[] dp = new int[n];
    for (int i = 0; i < n; i++) {
        dp[i] = 1;
        for (int j = 0; j < i; j++)
            if (a[j] < a[i] && (a[j] & a[i]) * 2 < (a[j] | a[i])) dp[i] = Math.max(dp[i], dp[j] + 1);
        best = Math.max(best, dp[i]);
    }
    return best;
}
//@end

//@tpl P32
static int lcs(String a, String b) {
    int n = a.length(), m = b.length();
    int[][] dp = new int[n + 1][m + 1];
    for (int i = 1; i <= n; i++)
        for (int j = 1; j <= m; j++)
            dp[i][j] = a.charAt(i - 1) == b.charAt(j - 1) ? dp[i - 1][j - 1] + 1
                     : Math.max(dp[i - 1][j], dp[i][j - 1]);
    return dp[n][m];
}
static int editDistance(String a, String b) {
    int n = a.length(), m = b.length();
    int[][] dp = new int[n + 1][m + 1];
    for (int i = 0; i <= n; i++) dp[i][0] = i;
    for (int j = 0; j <= m; j++) dp[0][j] = j;
    for (int i = 1; i <= n; i++)
        for (int j = 1; j <= m; j++)
            dp[i][j] = a.charAt(i - 1) == b.charAt(j - 1) ? dp[i - 1][j - 1]
                     : 1 + Math.min(dp[i - 1][j - 1], Math.min(dp[i - 1][j], dp[i][j - 1]));
    return dp[n][m];
}
// Longest palindromic subsequence with at most `allowed` mismatched mirror pairs (Infosys
// 25 Oct 2026). allowed = 0 is plain LPS; min insertions to make a palindrome = n - LPS.
static int lpsMismatch(String s, int allowed) {
    int n = s.length();
    if (n == 0) return 0;
    int[][][] dp = new int[allowed + 1][n][n];
    for (int k = 0; k <= allowed; k++)
        for (int i = n - 1; i >= 0; i--) {
            dp[k][i][i] = 1;
            for (int j = i + 1; j < n; j++) {
                int v = Math.max(dp[k][i + 1][j], dp[k][i][j - 1]);
                if (s.charAt(i) == s.charAt(j)) v = Math.max(v, 2 + (i + 1 <= j - 1 ? dp[k][i + 1][j - 1] : 0));
                else if (k > 0) v = Math.max(v, 2 + (i + 1 <= j - 1 ? dp[k - 1][i + 1][j - 1] : 0));
                dp[k][i][j] = v;
            }
        }
    return dp[allowed][0][n - 1];
}
//@end

//@tpl P33
// Minimum weeks (Infosys 22 Nov 2026): tasks in order with hours h[i] and flag[i]; a week is
// a run of tasks with total <= W and must end on a task with flag 0. dp[i] = fewest weeks
// for the first i tasks. Valid starts form a sliding window, so keep a min-deque of dp.
static int minWeeks(long[] h, int[] flag, long W) {
    int n = h.length, INF = Integer.MAX_VALUE / 2;
    int[] dp = new int[n + 1], dq = new int[n + 1];
    Arrays.fill(dp, INF);
    dp[0] = 0;
    int head = 0, tail = 0, lo = 0;
    long sum = 0;                                       // sum = h[lo .. i-1]
    for (int i = 1; i <= n; i++) {
        int j = i - 1;                                  // a week may start at task j
        if (dp[j] < INF) { while (tail > head && dp[dq[tail - 1]] >= dp[j]) tail--; dq[tail++] = j; }
        sum += h[i - 1];
        while (sum > W) sum -= h[lo++];
        while (tail > head && dq[head] < lo) head++;
        if (flag[i - 1] == 0 && tail > head) dp[i] = dp[dq[head]] + 1;
    }
    return dp[n] >= INF ? -1 : dp[n];
}
// Split into exactly K contiguous parts, minimise the total cost (Infosys 1 Aug 2026:
// cost of a part = max - min + |first - last|, N <= 500). dp[k][i] = best for the first i.
static long splitK(long[] a, int K) {
    int n = a.length;
    long INF = Long.MAX_VALUE / 4;
    long[][] dp = new long[K + 1][n + 1];
    for (long[] r : dp) Arrays.fill(r, INF);
    dp[0][0] = 0;
    for (int k = 1; k <= K; k++)
        for (int i = 1; i <= n; i++) {
            long mx = Long.MIN_VALUE, mn = Long.MAX_VALUE;
            for (int j = i; j >= 1; j--) {              // last part = a[j-1 .. i-1]
                mx = Math.max(mx, a[j - 1]);
                mn = Math.min(mn, a[j - 1]);
                if (dp[k - 1][j - 1] >= INF) continue;
                long cost = mx - mn + Math.abs(a[j - 1] - a[i - 1]);
                dp[k][i] = Math.min(dp[k][i], dp[k - 1][j - 1] + cost);
            }
        }
    return dp[K][n] >= INF ? -1 : dp[K][n];
}
//@end

//@tpl P34
// Chorus and helm notes (Infosys 22/29 Nov 2026, as reported): cut s into pieces that are
// palindromes of length >= 2 (chorus) or one vowel (helm); two helms may not be neighbours.
// chorusEnd[i] / helmEnd[i] = ways to cut s[0..i) whose last piece is a chorus / a helm.
static long countCuts(String s) {
    final long M = 1_000_000_007L;
    int n = s.length();
    boolean[][] pal = new boolean[n][n];
    for (int i = n - 1; i >= 0; i--)
        for (int j = i; j < n; j++)
            pal[i][j] = s.charAt(i) == s.charAt(j) && (j - i < 2 || pal[i + 1][j - 1]);
    long[] chorusEnd = new long[n + 1], helmEnd = new long[n + 1];
    chorusEnd[0] = 1;                                   // the empty prefix acts like "after a chorus"
    for (int i = 1; i <= n; i++) {
        for (int j = 0; j + 2 <= i; j++)                // last piece s[j..i-1], length >= 2
            if (pal[j][i - 1]) chorusEnd[i] = (chorusEnd[i] + chorusEnd[j] + helmEnd[j]) % M;
        if ("aeiou".indexOf(s.charAt(i - 1)) >= 0) helmEnd[i] = chorusEnd[i - 1];
    }
    return (chorusEnd[n] + helmEnd[n]) % M;
}
// Bells (Infosys 22 Nov 2026): split the row into groups of at least 2 bells, no sound repeated
// inside a group; count the splits mod 1e9+7 (N 1e5, sounds up to 1e9). ways[i] = sum of
// ways[j] for j in [lo, i-2], where a[lo..i-1] is the longest repeat-free block ending at i-1.
static long bellSplits(int[] a) {
    final long M = 1_000_000_007L;
    int n = a.length, lo = 0;
    long[] ways = new long[n + 1], pre = new long[n + 2];   // pre[i] = ways[0] + ... + ways[i-1]
    ways[0] = 1;
    pre[1] = 1;
    HashMap<Integer, Integer> last = new HashMap<>();
    for (int i = 1; i <= n; i++) {
        Integer prev = last.put(a[i - 1], i - 1);
        if (prev != null) lo = Math.max(lo, prev + 1);
        ways[i] = i - 2 >= lo ? (pre[i - 1] - pre[lo] + M) % M : 0;
        pre[i + 1] = (pre[i] + ways[i]) % M;
    }
    return ways[n];
}
//@end

//@tpl P35
// Interval DP: dp[l][r] = best answer for the block l..r; try every split point k.
// Minimum cost to cut a stick (LC 1547): a cut costs the length of the piece it splits.
static long minCutCost(int len, int[] cuts) {
    int m = cuts.length + 2;
    int[] p = new int[m];
    for (int i = 0; i < cuts.length; i++) p[i + 1] = cuts[i];
    p[m - 1] = len;
    Arrays.sort(p);
    long[][] dp = new long[m][m];
    for (int gap = 2; gap < m; gap++)
        for (int l = 0; l + gap < m; l++) {
            int r = l + gap;
            long best = Long.MAX_VALUE;
            for (int k = l + 1; k < r; k++) best = Math.min(best, dp[l][k] + dp[k][r]);
            dp[l][r] = best + p[r] - p[l];
        }
    return dp[0][m - 1];
}
// Matrix chain multiplication (Infosys repeat): matrix i is dims[i] x dims[i+1]. Fewest scalar
// multiplications to multiply them all. dp[l][r] over matrices l..r, split at k.
static long matrixChain(int[] dims) {
    int m = dims.length - 1;
    long[][] dp = new long[m][m];
    for (int len = 2; len <= m; len++)
        for (int l = 0; l + len - 1 < m; l++) {
            int r = l + len - 1;
            dp[l][r] = Long.MAX_VALUE;
            for (int k = l; k < r; k++)
                dp[l][r] = Math.min(dp[l][r], dp[l][k] + dp[k + 1][r] + (long) dims[l] * dims[k + 1] * dims[r + 1]);
        }
    return dp[0][m - 1];
}
//@end

//@tpl P36
// Count index sequences i1 < i2 < ... < iM (0..n-1) where every gap i(t+1) - i(t) <= G.
// ways[t][i] = sum of ways[t-1][j] for j in [i-G, i-1]: a range sum, so use prefix sums.
// O(M * n) instead of O(M * n * G).
static long countGappedPicks(int n, int M, int G) {
    final long MOD = 1_000_000_007L;
    long[] ways = new long[n];
    Arrays.fill(ways, 1);                               // length-1 sequences ending at i
    for (int t = 2; t <= M; t++) {
        long[] pre = new long[n + 1], next = new long[n];
        for (int i = 0; i < n; i++) pre[i + 1] = (pre[i] + ways[i]) % MOD;
        for (int i = 0; i < n; i++) next[i] = (pre[i] - pre[Math.max(0, i - G)] + MOD) % MOD;
        ways = next;
    }
    long total = 0;
    for (long w : ways) total = (total + w) % MOD;
    return total;
}
// Dice sums (LC 1155): n dice with faces 1..k, count rolls that total exactly target.
// ways[d][s] = ways[d-1][s-k .. s-1]: a range sum again.
static long diceWays(int n, int k, int target) {
    final long M = 1_000_000_007L;
    long[] ways = new long[target + 1];
    ways[0] = 1;
    for (int d = 1; d <= n; d++) {
        long[] pre = new long[target + 2], next = new long[target + 1];
        for (int s = 0; s <= target; s++) pre[s + 1] = (pre[s] + ways[s]) % M;
        for (int s = 1; s <= target; s++) next[s] = (pre[s] - pre[Math.max(0, s - k)] + M) % M;
        ways = next;
    }
    return ways[target];
}
//@end

//@tpl P37
// Circle: break it into a few straight lines. House Robber II (LC 213): skip the first
// house or skip the last one.
static long robCircle(long[] a) {
    int n = a.length;
    if (n == 1) return a[0];
    return Math.max(robLine(a, 0, n - 2), robLine(a, 1, n - 1));
}
static long robLine(long[] a, int l, int r) {
    long take = 0, skip = 0;
    for (int i = l; i <= r; i++) { long t = skip + a[i]; skip = Math.max(skip, take); take = t; }
    return Math.max(take, skip);
}
// Fort towers (Infosys 22/26 Nov 2026): towers on a circle; a soldier at i guards i-r..i+r
// (r = 2 with a lookout, else 1). Min total cost so that every tower is guarded.
// Some soldier g guards tower 0: try each (at most 5). Unroll the rest of the circle into a
// line of L towers. Node x means "towers [0, x) are covered"; a soldier covering [s, e]
// is an edge s -> e+1, and x -> x-1 is free. Answer = cost[g] + shortest path 0 -> L.
static long guardCircle(long[] cost, int[] lookout) {
    int n = cost.length;
    long best = Long.MAX_VALUE, INF = Long.MAX_VALUE / 4;
    for (int g = 0; g < n; g++) {
        int rg = lookout[g] == 1 ? 2 : 1;
        if (Math.min(g, n - g) > rg) continue;          // g cannot reach tower 0
        int L = n - (2 * rg + 1), start = (g + rg + 1) % n;
        if (L <= 0) { best = Math.min(best, cost[g]); continue; }
        ArrayList<long[]>[] out = new ArrayList[L + 1];
        for (int x = 0; x <= L; x++) out[x] = new ArrayList<>();
        for (int x = 1; x <= L; x++) out[x].add(new long[]{x - 1, 0});
        for (int p = 0; p < n; p++) {
            if (p == g) continue;
            int r = lookout[p] == 1 ? 2 : 1, u = ((p - start) % n + n) % n;
            boolean[] in = new boolean[L];
            for (int d = -r; d <= r; d++) { int o = ((u + d) % n + n) % n; if (o < L) in[o] = true; }
            for (int s = 0; s < L; s++) if (in[s] && (s == 0 || !in[s - 1])) {
                int e = s;
                while (e + 1 < L && in[e + 1]) e++;
                out[s].add(new long[]{e + 1, cost[p]});
            }
        }
        long[] dist = new long[L + 1];
        Arrays.fill(dist, INF);
        dist[0] = 0;
        PriorityQueue<long[]> pq = new PriorityQueue<>((x, y) -> Long.compare(x[0], y[0]));
        pq.add(new long[]{0, 0});
        while (!pq.isEmpty()) {
            long[] cur = pq.poll();
            int x = (int) cur[1];
            if (cur[0] > dist[x]) continue;
            for (long[] ed : out[x]) {
                int y = (int) ed[0];
                if (dist[x] + ed[1] < dist[y]) { dist[y] = dist[x] + ed[1]; pq.add(new long[]{dist[y], y}); }
            }
        }
        if (dist[L] < INF) best = Math.min(best, cost[g] + dist[L]);
    }
    return best;
}
//@end

//@tpl P38
// Bitmask DP: cheapest route that starts at city 0 and visits every city once (n <= 16).
// dp[mask][last] = cheapest way to visit exactly the cities in mask, ending at last.
static long tspPath(long[][] d) {
    int n = d.length;
    long INF = Long.MAX_VALUE / 4;
    long[][] dp = new long[1 << n][n];
    for (long[] r : dp) Arrays.fill(r, INF);
    dp[1][0] = 0;
    for (int mask = 1; mask < (1 << n); mask++)
        for (int last = 0; last < n; last++) {
            if (dp[mask][last] >= INF) continue;
            for (int nx = 0; nx < n; nx++) if ((mask >> nx & 1) == 0) {
                int nm = mask | 1 << nx;
                dp[nm][nx] = Math.min(dp[nm][nx], dp[mask][last] + d[last][nx]);
            }
        }
    long best = INF;
    for (int last = 0; last < n; last++) best = Math.min(best, dp[(1 << n) - 1][last]);
    return best;
}
// Digit DP: how many x in [0, N] have a digit sum divisible by K? Walk N's digits from the
// left. "below[r]" counts prefixes already smaller than N's prefix with digit sum = r mod K.
static long countDigitSum(long N, int K) {
    char[] s = Long.toString(N).toCharArray();
    long[] below = new long[K];
    int tight = 0;                                      // digit sum of N's prefix, mod K
    for (char ch : s) {
        int dig = ch - '0';
        long[] nb = new long[K];
        for (int r = 0; r < K; r++) if (below[r] != 0)
            for (int d = 0; d <= 9; d++) nb[(r + d) % K] += below[r];
        for (int d = 0; d < dig; d++) nb[(tight + d) % K]++;   // first digit that drops below N
        below = nb;
        tight = (tight + dig) % K;
    }
    return below[0] + (tight == 0 ? 1 : 0);             // + N itself
}
//@end

//@tpl P39
// Count arrays of length K, values 1..N, where a[i] divides a[i+1] (Infosys repeat, mod 10000
// in the reports). Push dp[v] to every multiple of v: O(K * N log N).
static long countDivisorArrays(int N, int K, long mod) {
    long[] dp = new long[N + 1];
    Arrays.fill(dp, 1 % mod);
    dp[0] = 0;
    for (int step = 2; step <= K; step++) {
        long[] nd = new long[N + 1];
        for (int v = 1; v <= N; v++) if (dp[v] != 0)
            for (int m = v; m <= N; m += v) nd[m] = (nd[m] + dp[v]) % mod;
        dp = nd;
    }
    long total = 0;
    for (int v = 1; v <= N; v++) total = (total + dp[v]) % mod;
    return total;
}
// XOR knapsack: fewest elements whose XOR is x, for every x < 2^B. For "max XOR using at
// most N/2 elements" (Infosys repeat) answer = largest x with dp[x] <= N/2.
static int[] fewestForXor(int[] a, int B) {
    int S = 1 << B, INF = Integer.MAX_VALUE / 2;
    int[] dp = new int[S];
    Arrays.fill(dp, INF);
    dp[0] = 0;
    for (int x : a) {
        int[] nd = dp.clone();
        for (int v = 0; v < S; v++) if (dp[v] < INF) nd[v ^ x] = Math.min(nd[v ^ x], dp[v] + 1);
        dp = nd;
    }
    return dp;
}
//@end
}
