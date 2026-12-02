import java.util.*;

/** Day 3 templates: graphs, trees and the Q4 toolbox, P40-P50. */
public class Day3 {

//@tpl P40
// Multi-source BFS (Rotting Oranges, LC 994): queue every source first, then expand one
// level per minute. Returns the minutes until nothing fresh is left, or -1.
static int orangesRotting(int[][] g) {
    int R = g.length, C = g[0].length, fresh = 0, minutes = 0;
    int[][] grid = new int[R][];
    ArrayDeque<int[]> q = new ArrayDeque<>();
    for (int r = 0; r < R; r++) {
        grid[r] = g[r].clone();
        for (int c = 0; c < C; c++) {
            if (grid[r][c] == 2) q.add(new int[]{r, c});
            else if (grid[r][c] == 1) fresh++;
        }
    }
    int[] dr = {1, -1, 0, 0}, dc = {0, 0, 1, -1};
    while (!q.isEmpty() && fresh > 0) {
        for (int sz = q.size(); sz > 0; sz--) {
            int[] cur = q.poll();
            for (int k = 0; k < 4; k++) {
                int nr = cur[0] + dr[k], nc = cur[1] + dc[k];
                if (nr < 0 || nc < 0 || nr >= R || nc >= C || grid[nr][nc] != 1) continue;
                grid[nr][nc] = 2;
                fresh--;
                q.add(new int[]{nr, nc});
            }
        }
        minutes++;
    }
    return fresh == 0 ? minutes : -1;
}
// BFS over numbers with a HashSet (Infosys Sep 2026, as reported): from x you may halve it
// (if even) or subtract 1 (if > 0). Count the distinct numbers seen within s operations.
static int distinctWithin(long num, int s) {
    HashSet<Long> seen = new HashSet<>();
    ArrayDeque<Long> q = new ArrayDeque<>();
    seen.add(num);
    q.add(num);
    for (int step = 0; step < s && !q.isEmpty(); step++)
        for (int sz = q.size(); sz > 0; sz--) {
            long x = q.poll();
            if (x % 2 == 0 && seen.add(x / 2)) q.add(x / 2);
            if (x > 0 && seen.add(x - 1)) q.add(x - 1);
        }
    return seen.size();
}
//@end

//@tpl P41
// Dijkstra over (node, state). VIP pass (Infosys Aug 2026): you pay cost[v] for every city
// you enter, start and end included. Once, at one city, the pass makes that city free and
// the NEXT city cost double. state 0 = unused, 1 = used here (next doubles), 2 = used before.
static long vipPass(int n, int[][] edges, long[] cost, int src, int dst) {
    ArrayList<Integer>[] adj = new ArrayList[n];
    for (int i = 0; i < n; i++) adj[i] = new ArrayList<>();
    for (int[] e : edges) { adj[e[0]].add(e[1]); adj[e[1]].add(e[0]); }
    long INF = Long.MAX_VALUE / 4;
    long[][] dist = new long[n][3];
    for (long[] d : dist) Arrays.fill(d, INF);
    PriorityQueue<long[]> pq = new PriorityQueue<>((x, y) -> Long.compare(x[0], y[0]));
    relax(dist, pq, src, 0, cost[src]);
    relax(dist, pq, src, 1, 0);                         // use the pass at the start city
    while (!pq.isEmpty()) {
        long[] cur = pq.poll();
        long d = cur[0];
        int v = (int) cur[1], st = (int) cur[2];
        if (d > dist[v][st]) continue;                  // stale entry
        for (int w : adj[v]) {
            if (st == 0) { relax(dist, pq, w, 0, d + cost[w]); relax(dist, pq, w, 1, d); }
            else if (st == 1) relax(dist, pq, w, 2, d + 2 * cost[w]);
            else relax(dist, pq, w, 2, d + cost[w]);
        }
    }
    long best = Math.min(dist[dst][0], Math.min(dist[dst][1], dist[dst][2]));
    return best >= INF ? -1 : best;
}
static void relax(long[][] dist, PriorityQueue<long[]> pq, int v, int st, long nd) {
    if (nd < dist[v][st]) { dist[v][st] = nd; pq.add(new long[]{nd, v, st}); }
}
// Plain Dijkstra (LC 743): edges {u, v, w} with nodes 1..n; time for a signal from k to reach
// every node, or -1.
static long networkDelay(int n, int[][] times, int k) {
    ArrayList<long[]>[] g = new ArrayList[n + 1];
    for (int i = 0; i <= n; i++) g[i] = new ArrayList<>();
    for (int[] t : times) g[t[0]].add(new long[]{t[1], t[2]});
    long INF = Long.MAX_VALUE / 4;
    long[] dist = new long[n + 1];
    Arrays.fill(dist, INF);
    dist[k] = 0;
    PriorityQueue<long[]> pq = new PriorityQueue<>((x, y) -> Long.compare(x[0], y[0]));
    pq.add(new long[]{0, k});
    while (!pq.isEmpty()) {
        long[] cur = pq.poll();
        int v = (int) cur[1];
        if (cur[0] > dist[v]) continue;
        for (long[] e : g[v]) {
            int w = (int) e[0];
            if (dist[v] + e[1] < dist[w]) { dist[w] = dist[v] + e[1]; pq.add(new long[]{dist[w], w}); }
        }
    }
    long worst = 0;
    for (int v = 1; v <= n; v++) worst = Math.max(worst, dist[v]);
    return worst >= INF ? -1 : worst;
}
//@end

//@tpl P42
// Kahn's algorithm gives a topological order (or finds a cycle); run the DP along it.
// Example: heaviest path in a DAG with node weights; -1 if the graph has a cycle.
static long heaviestPathDag(int n, int[][] edges, long[] w) {
    ArrayList<Integer>[] adj = new ArrayList[n];
    int[] indeg = new int[n];
    for (int i = 0; i < n; i++) adj[i] = new ArrayList<>();
    for (int[] e : edges) { adj[e[0]].add(e[1]); indeg[e[1]]++; }
    ArrayDeque<Integer> q = new ArrayDeque<>();
    long[] best = new long[n];
    for (int i = 0; i < n; i++) { best[i] = w[i]; if (indeg[i] == 0) q.add(i); }
    int done = 0;
    long ans = Long.MIN_VALUE;
    while (!q.isEmpty()) {
        int v = q.poll();
        done++;
        ans = Math.max(ans, best[v]);
        for (int u : adj[v]) {
            best[u] = Math.max(best[u], best[v] + w[u]);
            if (--indeg[u] == 0) q.add(u);
        }
    }
    return done == n ? ans : -1;
}
// Longest increasing path in a matrix (LC 329; asked on paper in an Oct 2026 interview).
// Smaller -> bigger neighbour is a DAG edge; peel it layer by layer, no recursion needed.
static int longestIncreasingPath(int[][] g) {
    int R = g.length, C = g[0].length, layers = 0;
    int[][] indeg = new int[R][C];
    int[] dr = {1, -1, 0, 0}, dc = {0, 0, 1, -1};
    for (int r = 0; r < R; r++)
        for (int c = 0; c < C; c++)
            for (int k = 0; k < 4; k++) {
                int nr = r + dr[k], nc = c + dc[k];
                if (nr >= 0 && nc >= 0 && nr < R && nc < C && g[nr][nc] < g[r][c]) indeg[r][c]++;
            }
    ArrayDeque<int[]> q = new ArrayDeque<>();
    for (int r = 0; r < R; r++) for (int c = 0; c < C; c++) if (indeg[r][c] == 0) q.add(new int[]{r, c});
    while (!q.isEmpty()) {
        layers++;
        for (int sz = q.size(); sz > 0; sz--) {
            int[] cur = q.poll();
            for (int k = 0; k < 4; k++) {
                int nr = cur[0] + dr[k], nc = cur[1] + dc[k];
                if (nr >= 0 && nc >= 0 && nr < R && nc < C && g[nr][nc] > g[cur[0]][cur[1]]
                        && --indeg[nr][nc] == 0) q.add(new int[]{nr, nc});
            }
        }
    }
    return layers;
}
//@end

//@tpl P43
static int[] parent, compSize;
static void dsuInit(int n) {
    parent = new int[n];
    compSize = new int[n];
    for (int i = 0; i < n; i++) { parent[i] = i; compSize[i] = 1; }
}
static int find(int x) {                               // iterative, with path halving
    while (parent[x] != x) { parent[x] = parent[parent[x]]; x = parent[x]; }
    return x;
}
static boolean union(int a, int b) {
    a = find(a);
    b = find(b);
    if (a == b) return false;
    if (compSize[a] < compSize[b]) { int t = a; a = b; b = t; }
    parent[b] = a;
    compSize[a] += compSize[b];
    return true;
}
// Kruskal MST: connect all cities at minimum cost (Infosys repeat). -1 if impossible.
static long kruskal(int n, int[][] edges) {            // edge = {u, v, w}
    int[][] e = edges.clone();
    Arrays.sort(e, (x, y) -> Integer.compare(x[2], y[2]));
    dsuInit(n);
    long total = 0;
    int used = 0;
    for (int[] x : e) if (union(x[0], x[1])) { total += x[2]; used++; }
    return used == n - 1 ? total : -1;
}
//@end

//@tpl P44
// Trees come as edge lists or parent arrays with up to 1e5 nodes. A recursive DFS on a long
// path overflows Java's stack, so build a BFS order once and run the DP in reverse order.
static int[] par, order;
static ArrayList<Integer>[] adj;
static void rootTree(int n, int[][] edges, int root) {
    adj = new ArrayList[n];
    for (int i = 0; i < n; i++) adj[i] = new ArrayList<>();
    for (int[] e : edges) { adj[e[0]].add(e[1]); adj[e[1]].add(e[0]); }
    par = new int[n];
    order = new int[n];
    Arrays.fill(par, -2);
    par[root] = -1;
    int head = 0, tail = 0;
    order[tail++] = root;
    while (head < tail) {
        int v = order[head++];
        for (int u : adj[v]) if (par[u] == -2) { par[u] = v; order[tail++] = u; }
    }
}
// Example tree DP: heaviest set of nodes with no two adjacent (House Robber III on any tree).
static long maxIndependentSet(int n, int[][] edges, long[] w) {
    rootTree(n, edges, 0);
    long[] take = new long[n], skip = new long[n];
    for (int k = n - 1; k >= 0; k--) {                  // children are finished before parents
        int v = order[k];
        take[v] += w[v];
        if (par[v] >= 0) {
            take[par[v]] += skip[v];
            skip[par[v]] += Math.max(take[v], skip[v]);
        }
    }
    return Math.max(take[0], skip[0]);
}
//@end

//@tpl P45
// Rerooting (Infosys Nov 2026, as reported): for root r, F(r) = total over root-to-leaf paths
// of the path sum without r. A node v != r is counted once per leaf below it, so
// F(r) = sum of A[v] * leavesBelow(v). Moving the root from p to its child c changes only
// two terms: F(c) = F(p) - A[c] * down[c] + A[p] * (totalLeaves - down[c]),
// where leaves = degree-1 nodes and down[c] = leaves in c's subtree (rooted at 0).
static long minRootCost(int n, int[][] edges, long[] A) {
    if (n == 1) return 0;
    rootTree(n, edges, 0);                              // from P44
    int total = 0;
    long[] down = new long[n];
    for (int v = 0; v < n; v++) if (adj[v].size() == 1) { total++; if (v != 0) down[v] = 1; }
    for (int k = n - 1; k > 0; k--) down[par[order[k]]] += down[order[k]];
    long[] F = new long[n];
    for (int v = 1; v < n; v++) F[0] += A[v] * down[v];
    long best = F[0];
    for (int k = 1; k < n; k++) {
        int c = order[k], p = par[c];
        F[c] = F[p] - A[c] * down[c] + A[p] * (total - down[c]);
        best = Math.min(best, F[c]);
    }
    return best;
}
// The classic rerooting question (LC 834): for every node, the sum of distances to all others.
// Root 0 first; moving the root to child c brings sz[c] nodes 1 closer and n - sz[c] 1 farther.
static long[] sumOfDistances(int n, int[][] edges) {
    rootTree(n, edges, 0);
    long[] sz = new long[n], ans = new long[n];
    long[] down = new long[n];                          // sum of distances inside the subtree
    for (int k = n - 1; k >= 0; k--) {
        int v = order[k];
        sz[v] += 1;
        if (par[v] >= 0) { sz[par[v]] += sz[v]; down[par[v]] += down[v] + sz[v]; }
    }
    ans[0] = down[0];
    for (int k = 1; k < n; k++) { int c = order[k]; ans[c] = ans[par[c]] - sz[c] + (n - sz[c]); }
    return ans;
}
//@end

//@tpl P46
// LCA by binary lifting: up[j][v] = 2^j-th ancestor. O(n log n) to build, O(log n) a query.
// Rooted at r instead (Infosys Nov 2026, as reported): the answer is the deepest of
// lca(u, v), lca(r, u) and lca(r, v), all computed with root 0.
static int LOG;
static int[][] up;
static int[] depth;
static void buildLca(int n, int[][] edges) {
    rootTree(n, edges, 0);                              // from P44
    LOG = 1;
    while ((1 << LOG) < n) LOG++;
    up = new int[LOG][n];
    depth = new int[n];
    for (int k = 0; k < n; k++) {                       // BFS order: parent before child
        int v = order[k];
        up[0][v] = par[v] < 0 ? v : par[v];
        depth[v] = par[v] < 0 ? 0 : depth[par[v]] + 1;
    }
    for (int j = 1; j < LOG; j++)
        for (int v = 0; v < n; v++) up[j][v] = up[j - 1][up[j - 1][v]];
}
static int lca(int a, int b) {
    if (depth[a] < depth[b]) { int t = a; a = b; b = t; }
    for (int j = LOG - 1; j >= 0; j--) if (depth[a] - (1 << j) >= depth[b]) a = up[j][a];
    if (a == b) return a;
    for (int j = LOG - 1; j >= 0; j--) if (up[j][a] != up[j][b]) { a = up[j][a]; b = up[j][b]; }
    return up[0][a];
}
static int lcaWithRoot(int r, int u, int v) {
    int best = lca(u, v), y = lca(r, u), z = lca(r, v);
    if (depth[y] > depth[best]) best = y;
    if (depth[z] > depth[best]) best = z;
    return best;
}
// k-th ancestor (LC 1483) from the same table: lift by the set bits of k. -1 if it does not exist.
static int kthAncestor(int v, int k) {
    if (k > depth[v]) return -1;
    for (int j = 0; j < LOG; j++) if ((k >> j & 1) == 1) v = up[j][v];
    return v;
}
//@end

//@tpl P47
// Iterative segment tree for max (point update, range query); change max to +, min or gcd.
static long[] seg;
static int SZ;
static void segInit(int n) { SZ = 1; while (SZ < n) SZ <<= 1; seg = new long[2 * SZ]; }
static void segRaise(int i, long v) {                  // seg[i] = max(seg[i], v)
    i += SZ;
    seg[i] = Math.max(seg[i], v);
    for (i >>= 1; i > 0; i >>= 1) seg[i] = Math.max(seg[2 * i], seg[2 * i + 1]);
}
static long segMax(int l, int r) {                     // max on [l, r]; 0 when empty
    long res = 0;
    for (l += SZ, r += SZ + 1; l < r; l >>= 1, r >>= 1) {
        if ((l & 1) == 1) res = Math.max(res, seg[l++]);
        if ((r & 1) == 1) res = Math.max(res, seg[--r]);
    }
    return res;
}
// DP speed-up: LIS where neighbours differ by at most D (LC 2407). The tree is indexed by
// VALUE: best[x] = 1 + max(best[x-D .. x-1]).
static int lisDiffAtMostD(int[] a, int D) {            // values >= 1
    int maxV = 0;
    for (int x : a) maxV = Math.max(maxV, x);
    segInit(maxV + 1);
    long best = 0;
    for (int x : a) {
        long cur = 1 + segMax(Math.max(0, x - D), x - 1);
        segRaise(x, cur);
        best = Math.max(best, cur);
    }
    return (int) best;
}
// Fenwick tree for prefix sums (inversions, count smaller to the right). Indices 0..n-1.
static long[] bit;
static void bitInit(int n) { bit = new long[n + 1]; }
static void bitAdd(int i, long v) { for (i++; i < bit.length; i += i & -i) bit[i] += v; }
static long bitSum(int i) { long s = 0; for (i++; i > 0; i -= i & -i) s += bit[i]; return s; }  // a[0..i]
// Inversions (pairs i < j with a[i] > a[j]) with a Fenwick tree over compressed values.
static long countInversions(int[] a) {
    int[] sorted = a.clone();
    Arrays.sort(sorted);
    bitInit(a.length);
    long inv = 0;
    for (int i = 0; i < a.length; i++) {
        int r = Arrays.binarySearch(sorted, a[i]);
        while (r > 0 && sorted[r - 1] == a[i]) r--;   // first copy of a[i]
        inv += i - bitSum(r);                           // earlier values that are bigger than a[i]
        bitAdd(r, 1);
    }
    return inv;
}
//@end

//@tpl P48
// Binary trie over B bits stored in arrays. Max XOR with an inserted number (LC 421) and
// how many inserted y have (x ^ y) < K (pairs with XOR below a limit, LC 1803).
static final int B = 30;
static int[][] child;
static int[] cnt;
static int nodes;
static void trieInit(int maxInserts) {
    child = new int[maxInserts * B + 1][2];
    cnt = new int[child.length];
    nodes = 1;                                          // node 0 = root; child 0 means "none"
}
static void trieAdd(int x) {
    int v = 0;
    for (int b = B - 1; b >= 0; b--) {
        int bit = x >> b & 1;
        if (child[v][bit] == 0) child[v][bit] = nodes++;
        v = child[v][bit];
        cnt[v]++;
    }
}
static int trieMaxXor(int x) {                         // trie must not be empty
    int v = 0, res = 0;
    for (int b = B - 1; b >= 0; b--) {
        int want = (x >> b & 1) ^ 1;
        if (child[v][want] != 0) { res |= 1 << b; v = child[v][want]; } else v = child[v][want ^ 1];
    }
    return res;
}
static long trieCountLess(int x, int K) {
    int v = 0;
    long res = 0;
    for (int b = B - 1; b >= 0; b--) {
        int xb = x >> b & 1, kb = K >> b & 1;
        if (kb == 1) {                                  // XOR bit 0 here: everything below is smaller
            if (child[v][xb] != 0) res += cnt[child[v][xb]];
            v = child[v][xb ^ 1];
        } else v = child[v][xb];
        if (v == 0) return res;
    }
    return res;                                         // x ^ y == K is not counted
}
static int maxXorPair(int[] a) {                       // LC 421, a.length >= 1
    trieInit(a.length);
    int best = 0;
    for (int i = 0; i < a.length; i++) { if (i > 0) best = Math.max(best, trieMaxXor(a[i])); trieAdd(a[i]); }
    return best;
}
static long pairsXorBelow(int[] a, int K) {            // pairs i < j with (a[i] ^ a[j]) < K
    trieInit(a.length);
    long pairs = 0;
    for (int x : a) { pairs += trieCountLess(x, K); trieAdd(x); }
    return pairs;
}
//@end

//@tpl P49
// Two-player games as a score difference: f = (my total - opponent's total) from here, with
// both playing their best. Take 1..K coins from the front (Stone Game III has K = 3):
// f[i] = max over t of (a[i] + ... + a[i+t-1]) - f[i+t].
static long frontGame(long[] a, int K) {
    int n = a.length;
    long[] f = new long[n + 1];
    for (int i = n - 1; i >= 0; i--) {
        long take = 0;
        f[i] = Long.MIN_VALUE;
        for (int t = 1; t <= K && i + t <= n; t++) { take += a[i + t - 1]; f[i] = Math.max(f[i], take - f[i + t]); }
    }
    return f[0];
}
// Sprague-Grundy: grundy(x) = mex of grundy values you can move to. Several independent
// games: XOR their grundy values; the player to move loses exactly when the XOR is 0.
static int[] grundySubtraction(int maxN, int[] moves) {
    int[] g = new int[maxN + 1];
    for (int x = 1; x <= maxN; x++) {
        boolean[] seen = new boolean[moves.length + 1];
        for (int m : moves) if (m <= x && g[x - m] < seen.length) seen[g[x - m]] = true;
        int mex = 0;
        while (seen[mex]) mex++;
        g[x] = mex;
    }
    return g;
}
//@end

//@tpl P50
// Jumps from index 0 to n-1, at most K jumps, cost of i -> j is (a[i]-a[j])^2 + b[j], a sorted,
// N 1e5, K 100 (Infosys offline rounds, Sep and Nov 2026). Expand the square:
// dp_k[j] = a[j]^2 + b[j] + min over i < j of (-2 a[i]) * a[j] + (dp_{k-1}[i] + a[i]^2).
// Each i is a line m*x + c, queried at x = a[j]. A Li Chao tree over the sorted x's answers
// "lowest line at x" in O(log N) and never divides, so long arithmetic is safe.
static long[] lcM, lcC, xs;
static boolean[] lcHas;
static long line(long m, long c, long x) { return m * x + c; }
static void lcAdd(int node, int l, int r, long m, long c) {
    while (true) {
        if (!lcHas[node]) { lcHas[node] = true; lcM[node] = m; lcC[node] = c; return; }
        int mid = (l + r) >> 1;
        boolean leftBetter = line(m, c, xs[l]) < line(lcM[node], lcC[node], xs[l]);
        boolean midBetter = line(m, c, xs[mid]) < line(lcM[node], lcC[node], xs[mid]);
        if (midBetter) {                                // keep the winner at mid in this node
            long t = lcM[node]; lcM[node] = m; m = t;
            t = lcC[node]; lcC[node] = c; c = t;
        }
        if (l == r) return;
        if (leftBetter != midBetter) { node = 2 * node; r = mid; } else { node = 2 * node + 1; l = mid + 1; }
    }
}
static long lcQuery(int node, int l, int r, int i) {
    long res = Long.MAX_VALUE;
    while (true) {
        if (lcHas[node]) res = Math.min(res, line(lcM[node], lcC[node], xs[i]));
        if (l == r) return res;
        int mid = (l + r) >> 1;
        if (i <= mid) { node = 2 * node; r = mid; } else { node = 2 * node + 1; l = mid + 1; }
    }
}
static long minJumpCost(long[] a, long[] b, int K) {
    int n = a.length;
    if (n == 1) return 0;
    xs = a;
    lcM = new long[4 * n];
    lcC = new long[4 * n];
    lcHas = new boolean[4 * n];
    long INF = Long.MAX_VALUE / 4, best = INF;
    long[] prev = new long[n];
    Arrays.fill(prev, INF);
    prev[0] = 0;                                        // 0 jumps: you are at index 0
    for (int k = 1; k <= K; k++) {
        Arrays.fill(lcHas, false);
        long[] cur = new long[n];
        Arrays.fill(cur, INF);
        for (int j = 0; j < n; j++) {
            if (j > 0) {
                long q = lcQuery(1, 0, n - 1, j);
                if (q != Long.MAX_VALUE) cur[j] = q + a[j] * a[j] + b[j];
            }
            if (prev[j] < INF) lcAdd(1, 0, n - 1, -2 * a[j], prev[j] + a[j] * a[j]);
        }
        best = Math.min(best, cur[n - 1]);
        prev = cur;
    }
    return best;
}
//@end
}
