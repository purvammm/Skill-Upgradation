import java.util.*;

/** Checks for TheoryDsa.java: samples plus random inputs against brute force. */
public class TheoryTests {
    static long checks = 0;
    static final Random R = new Random(20261209L);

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

    static TheoryDsa.TreeNode bst(int... vals) {
        TheoryDsa.TreeNode t = null;
        for (int v : vals) t = TheoryDsa.insert(t, v);
        return t;
    }

    static List<Integer> inorder(TheoryDsa.TreeNode t) {
        List<Integer> out = new ArrayList<>();
        inorderRec(t, out);
        return out;
    }

    static void inorderRec(TheoryDsa.TreeNode t, List<Integer> out) {
        if (t == null) return;
        inorderRec(t.left, out); out.add(t.val); inorderRec(t.right, out);
    }

    public static void main(String[] args) {
        searching();
        windows();
        bits();
        sorting();
        linear();
        trees();
        graphs();
        dp();
        System.out.println("OK " + checks + " checks");
    }

    static void searching() {
        for (int t = 0; t < 3000; t++) {
            int[] a = rnd(R.nextInt(12), 0, 10);
            Arrays.sort(a);
            int x = R.nextInt(12) - 1;
            int bs = TheoryDsa.binarySearch(a, x);
            eq(Arrays.binarySearch(a, x) >= 0, bs >= 0, "T01 found");
            if (bs >= 0) eq(x, a[bs], "T01 index");
            int lb = 0; while (lb < a.length && a[lb] < x) lb++;
            int ub = 0; while (ub < a.length && a[ub] <= x) ub++;
            eq(lb, TheoryDsa.lowerBound(a, x), "T01 lower");
            eq(ub, TheoryDsa.upperBound(a, x), "T01 upper");
        }
        eq(15, TheoryDsa.shipWithinDays(new int[]{1, 2, 3, 4, 5, 6, 7, 8, 9, 10}, 5), "T02 LC1011 a");
        eq(6, TheoryDsa.shipWithinDays(new int[]{3, 2, 2, 4, 1, 4}, 3), "T02 LC1011 b");
        for (int t = 0; t < 1500; t++) {
            int[] w = rnd(1 + R.nextInt(7), 1, 9);
            int days = 1 + R.nextInt(w.length);
            int cap = 1;
            while (TheoryDsa.daysNeeded(w, cap) > days || cap < Arrays.stream(w).max().getAsInt()) cap++;
            eq(cap, TheoryDsa.shipWithinDays(w, days), "T02 brute");
        }
        for (int t = 0; t < 2000; t++) {
            int[] a = rnd(R.nextInt(9), -5, 5);
            Arrays.sort(a);
            int target = R.nextInt(11) - 5;
            boolean exists = false;
            for (int i = 0; i < a.length; i++) for (int j = i + 1; j < a.length; j++) if (a[i] + a[j] == target) exists = true;
            int[] got = TheoryDsa.pairWithSum(a, target);
            eq(exists, got != null, "T03 exists");
            if (got != null) eq(target, a[got[0]] + a[got[1]], "T03 sum");
            int[] b = a.clone();
            int len = TheoryDsa.removeDuplicates(b);
            int[] want = Arrays.stream(a).distinct().toArray();
            eq(Arrays.toString(want), Arrays.toString(Arrays.copyOf(b, len)), "T03 dedupe");
        }
    }

    static void windows() {
        eq(3, TheoryDsa.longestUniqueSubstring("abcabcbb"), "T04 a");
        eq(1, TheoryDsa.longestUniqueSubstring("bbbbb"), "T04 b");
        eq(3, TheoryDsa.longestUniqueSubstring("pwwkew"), "T04 c");
        eq(0, TheoryDsa.longestUniqueSubstring(""), "T04 empty");
        for (int t = 0; t < 2000; t++) {
            StringBuilder sb = new StringBuilder();
            for (int i = R.nextInt(10); i > 0; i--) sb.append((char) ('a' + R.nextInt(4)));
            String s = sb.toString();
            int best = 0;
            for (int i = 0; i < s.length(); i++) for (int j = i; j < s.length(); j++) {
                Set<Character> set = new HashSet<>();
                boolean ok = true;
                for (int k = i; k <= j; k++) if (!set.add(s.charAt(k))) ok = false;
                if (ok) best = Math.max(best, j - i + 1);
            }
            eq(best, TheoryDsa.longestUniqueSubstring(s), "T04 brute");
            int[] a = rnd(1 + R.nextInt(9), -9, 9);
            int k = 1 + R.nextInt(a.length);
            long bw = Long.MIN_VALUE;
            for (int i = 0; i + k <= a.length; i++) { long sum = 0; for (int j = i; j < i + k; j++) sum += a[j]; bw = Math.max(bw, sum); }
            eq(bw, TheoryDsa.maxWindowSum(a, k), "T04 window");
            long[] p = TheoryDsa.prefixSums(a);
            int l = R.nextInt(a.length), r = l + R.nextInt(a.length - l);
            long direct = 0; for (int i = l; i <= r; i++) direct += a[i];
            eq(direct, p[r + 1] - p[l], "T05 range");
            int target = R.nextInt(7) - 3, cnt = 0;
            for (int i = 0; i < a.length; i++) { long s2 = 0; for (int j = i; j < a.length; j++) { s2 += a[j]; if (s2 == target) cnt++; } }
            eq(cnt, TheoryDsa.subarraySumEqualsK(a, target), "T05 sum k");
            long kad = Long.MIN_VALUE;
            for (int i = 0; i < a.length; i++) { long s2 = 0; for (int j = i; j < a.length; j++) { s2 += a[j]; kad = Math.max(kad, s2); } }
            eq(kad, TheoryDsa.maxSubarraySum(a), "T06 kadane");
        }
        eq(2, TheoryDsa.subarraySumEqualsK(new int[]{1, 1, 1}, 2), "T05 LC560");
        eq(6L, TheoryDsa.maxSubarraySum(new int[]{-2, 1, -3, 4, -1, 2, 1, -5, 4}), "T06 LC53");
    }

    static void bits() {
        for (int t = 0; t < 5000; t++) {
            int x = R.nextInt();
            eq(Integer.bitCount(x), TheoryDsa.countSetBits(x), "T07 bits");
            int y = R.nextInt(1 << 20);
            eq(y > 0 && Integer.bitCount(y) == 1, TheoryDsa.isPowerOfTwo(y), "T07 pow2");
        }
        eq(false, TheoryDsa.isPowerOfTwo(0), "T07 zero");
        eq(8, TheoryDsa.subsetsByMask(new int[]{1, 2, 3}).size(), "T07 subsets");
        eq("[[], [1], [2], [1, 2]]", TheoryDsa.subsetsByMask(new int[]{1, 2}).toString(), "T07 subsets order");
        eq(6, TheoryDsa.permutations(new int[]{1, 2, 3}).size(), "T08 perms");
        eq("[[1, 2], [2, 1]]", TheoryDsa.permutations(new int[]{1, 2}).toString(), "T08 perms order");
        int[] queens = {1, 1, 0, 0, 2, 10, 4, 40, 92};
        for (int n = 1; n <= 8; n++) eq(queens[n], TheoryDsa.nQueens(n), "T08 queens " + n);
    }

    static void sorting() {
        for (int t = 0; t < 3000; t++) {
            int[] a = rnd(R.nextInt(15), 0, 20);
            int[] want = a.clone();
            Arrays.sort(want);
            String w = Arrays.toString(want);
            int[] b = a.clone(); TheoryDsa.bubbleSort(b); eq(w, Arrays.toString(b), "T09 bubble");
            b = a.clone(); TheoryDsa.selectionSort(b); eq(w, Arrays.toString(b), "T09 selection");
            b = a.clone(); TheoryDsa.insertionSort(b); eq(w, Arrays.toString(b), "T09 insertion");
            b = a.clone(); TheoryDsa.heapSort(b); eq(w, Arrays.toString(b), "T10 heap");
            eq(w, Arrays.toString(TheoryDsa.countingSort(a, 20)), "T10 counting");
        }
    }

    static void linear() {
        eq(true, TheoryDsa.isBalanced("{[()()]}"), "T11 a");
        eq(false, TheoryDsa.isBalanced("([)]"), "T11 b");
        eq(false, TheoryDsa.isBalanced("(("), "T11 c");
        eq(false, TheoryDsa.isBalanced(")"), "T11 d");
        eq("[5, 25, 25, -1]", Arrays.toString(TheoryDsa.nextGreater(new int[]{4, 5, 2, 25})), "T11 nge");
        for (int t = 0; t < 2000; t++) {
            int[] a = rnd(R.nextInt(10), 0, 9);
            int[] want = new int[a.length];
            for (int i = 0; i < a.length; i++) { want[i] = -1; for (int j = i + 1; j < a.length; j++) if (a[j] > a[i]) { want[i] = a[j]; break; } }
            eq(Arrays.toString(want), Arrays.toString(TheoryDsa.nextGreater(a)), "T11 nge brute");
        }
        TheoryDsa.CircularQueue cq = new TheoryDsa.CircularQueue(3);
        Deque<Integer> ref = new ArrayDeque<>();
        for (int t = 0; t < 20000; t++) {
            if (R.nextBoolean()) {
                int x = R.nextInt(100);
                boolean ok = cq.offer(x);
                eq(ref.size() < 3, ok, "T12 offer");
                if (ok) ref.addLast(x);
            } else if (!ref.isEmpty()) eq(ref.pollFirst(), cq.poll(), "T12 poll");
            eq(ref.size(), cq.size(), "T12 size");
        }
        for (int t = 0; t < 1000; t++) {
            int[] a = rnd(R.nextInt(6), 0, 9), b = rnd(R.nextInt(6), 0, 9);
            Arrays.sort(a); Arrays.sort(b);
            TheoryDsa.ListNode m = TheoryDsa.mergeSorted(list(a), list(b));
            int[] all = new int[a.length + b.length];
            System.arraycopy(a, 0, all, 0, a.length); System.arraycopy(b, 0, all, a.length, b.length);
            Arrays.sort(all);
            eq(Arrays.toString(all), str(m), "T13 merge");
            int[] c = rnd(1 + R.nextInt(8), 0, 9);
            eq(c[c.length / 2], TheoryDsa.middle(list(c)).val, "T13 middle");
        }
        TheoryDsa.ChainedMap<String, Integer> cm = new TheoryDsa.ChainedMap<>();
        Map<String, Integer> hm = new HashMap<>();
        for (int t = 0; t < 20000; t++) {
            String k = R.nextInt(5) == 0 ? null : "k" + R.nextInt(400);
            if (R.nextBoolean()) { int v = R.nextInt(1000); eq(hm.put(k, v), cm.put(k, v), "T14 put"); }
            else eq(hm.get(k), cm.get(k), "T14 get");
        }
        eq(hm.size(), cm.size(), "T14 size");
    }

    static TheoryDsa.ListNode list(int[] v) {
        TheoryDsa.ListNode d = new TheoryDsa.ListNode(0), c = d;
        for (int x : v) { c.next = new TheoryDsa.ListNode(x); c = c.next; }
        return d.next;
    }

    static String str(TheoryDsa.ListNode h) {
        List<Integer> l = new ArrayList<>();
        while (h != null) { l.add(h.val); h = h.next; }
        return l.toString();
    }

    static void trees() {
        TheoryDsa.TreeNode t = bst(50, 30, 70, 20, 40, 60, 80);
        List<Integer> pre = new ArrayList<>(), post = new ArrayList<>();
        TheoryDsa.preorder(t, pre);
        TheoryDsa.postorder(t, post);
        eq("[50, 30, 20, 40, 70, 60, 80]", pre.toString(), "T15 pre");
        eq("[20, 40, 30, 60, 80, 70, 50]", post.toString(), "T15 post");
        eq("[20, 30, 40, 50, 60, 70, 80]", TheoryDsa.inorderIterative(t).toString(), "T15 in");
        eq("[[50], [30, 70], [20, 40, 60, 80]]", TheoryDsa.levelOrder(t).toString(), "T15 level");
        eq(3, TheoryDsa.height(t), "T17 height");
        eq(true, TheoryDsa.isHeightBalanced(t), "T17 balanced");
        eq(false, TheoryDsa.isHeightBalanced(bst(1, 2, 3)), "T17 chain");
        eq(30, TheoryDsa.lca(t, 20, 40).val, "T17 lca");
        eq(50, TheoryDsa.lcaBst(t, 20, 60).val, "T17 lca bst");
        eq(true, TheoryDsa.isValidBst(t), "T17 valid");
        TheoryDsa.TreeNode bad = bst(10, 5, 15);
        bad.left.right = new TheoryDsa.TreeNode(12);         // 12 in the left subtree of 10
        eq(false, TheoryDsa.isValidBst(bad), "T17 invalid");
        for (int k = 0; k < 2000; k++) {
            TreeSet<Integer> ref = new TreeSet<>();
            TheoryDsa.TreeNode root = null;
            for (int i = 0; i < 30; i++) {
                int v = R.nextInt(25);
                if (R.nextInt(3) == 0) { root = TheoryDsa.delete(root, v); ref.remove(v); }
                else { root = TheoryDsa.insert(root, v); ref.add(v); }
                int q = R.nextInt(25);
                eq(ref.contains(q), TheoryDsa.contains(root, q), "T16 contains");
            }
            eq(new ArrayList<>(ref).toString(), inorder(root).toString(), "T16 inorder after ops");
            eq(true, TheoryDsa.isValidBst(root), "T17 still valid");
            if (ref.size() >= 2) {
                List<Integer> vals = new ArrayList<>(ref);
                int p = vals.get(R.nextInt(vals.size())), q = vals.get(R.nextInt(vals.size()));
                eq(TheoryDsa.lca(root, p, q).val, TheoryDsa.lcaBst(root, p, q).val, "T17 lca agree");
            }
        }
        TheoryDsa.Trie trie = new TheoryDsa.Trie();
        trie.insert("apple");
        eq(true, trie.search("apple"), "T18 a");
        eq(false, trie.search("app"), "T18 b");
        eq(true, trie.startsWith("app"), "T18 c");
        trie.insert("app");
        eq(true, trie.search("app"), "T18 d");
        eq(false, trie.startsWith("b"), "T18 e");
    }

    static void graphs() {
        int[][] e = {{0, 1}, {0, 2}, {1, 3}, {2, 3}, {3, 4}};
        List<List<Integer>> g = TheoryDsa.adjacency(6, e, false);
        eq("[0, 1, 1, 2, 3, -1]", Arrays.toString(TheoryDsa.bfsDistances(g, 0)), "T19 bfs");
        List<Integer> order = new ArrayList<>();
        TheoryDsa.dfs(g, 0, new boolean[6], order);
        eq("[0, 1, 3, 2, 4]", order.toString(), "T19 dfs");
        eq("[0, 1, 2, 3]", String.valueOf(TheoryDsa.topoSort(4, new int[][]{{0, 1}, {0, 2}, {1, 3}, {2, 3}})), "T20 topo");
        eq(null, TheoryDsa.topoSort(3, new int[][]{{0, 1}, {1, 2}, {2, 0}}), "T20 cycle");
        for (int t = 0; t < 1500; t++) {
            int n = 1 + R.nextInt(6);
            int m = R.nextInt(10);
            int[][] ed = new int[m][];
            for (int i = 0; i < m; i++) ed[i] = new int[]{R.nextInt(n), R.nextInt(n)};
            List<Integer> topo = TheoryDsa.topoSort(n, ed);
            boolean cyc = hasDirectedCycle(n, ed);
            eq(cyc, topo == null, "T20 cycle brute");
            if (topo != null) {
                int[] pos = new int[n];
                for (int i = 0; i < n; i++) pos[topo.get(i)] = i;
                for (int[] x : ed) eq(true, pos[x[0]] < pos[x[1]], "T20 order");
            }
        }
        long INF = Long.MAX_VALUE / 4;
        for (int t = 0; t < 1500; t++) {
            int n = 1 + R.nextInt(6), m = R.nextInt(12);
            int[][] ed = new int[m][];
            long[][] w = new long[n][n];
            for (long[] row : w) Arrays.fill(row, INF);
            for (int i = 0; i < n; i++) w[i][i] = 0;
            for (int i = 0; i < m; i++) {
                ed[i] = new int[]{R.nextInt(n), R.nextInt(n), R.nextInt(10)};
                w[ed[i][0]][ed[i][1]] = Math.min(w[ed[i][0]][ed[i][1]], ed[i][2]);
            }
            long[][] fw = TheoryDsa.floydWarshall(w);
            long[] bf = TheoryDsa.bellmanFord(n, ed, 0);
            for (int i = 0; i < n; i++) eq(fw[0][i] >= INF ? INF : fw[0][i], bf[i] >= INF ? INF : bf[i], "T21 bf vs fw");
        }
        eq(null, TheoryDsa.bellmanFord(3, new int[][]{{0, 1, 1}, {1, 2, -3}, {2, 1, 1}}, 0), "T21 negative cycle");
        eq("[0, -2, 1]", Arrays.toString(TheoryDsa.bellmanFord(3, new int[][]{{0, 1, 4}, {0, 2, 1}, {2, 1, -3}}, 0)), "T21 negative edge");
        for (int t = 0; t < 1500; t++) {
            int n = 1 + R.nextInt(6), m = R.nextInt(10);
            int[][] ed = new int[m][];
            for (int i = 0; i < m; i++) ed[i] = new int[]{R.nextInt(n), R.nextInt(n), 1 + R.nextInt(9)};
            long k = TheoryDsa.kruskal(n, ed), p = TheoryDsa.prim(n, ed);
            eq(k, p, "T22 kruskal vs prim");
            eq(bruteMst(n, ed), k, "T22 brute");
        }
        eq(3, TheoryDsa.numIslands(grid("11000", "11000", "00100", "00011")), "T23 LC200");
        eq(1, TheoryDsa.numIslands(grid("11110", "11010", "11000", "00000")), "T23 one");
    }

    static char[][] grid(String... rows) {
        char[][] g = new char[rows.length][];
        for (int i = 0; i < rows.length; i++) g[i] = rows[i].toCharArray();
        return g;
    }

    static boolean hasDirectedCycle(int n, int[][] ed) {
        boolean[][] reach = new boolean[n][n];
        for (int[] e : ed) reach[e[0]][e[1]] = true;
        for (int k = 0; k < n; k++) for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) if (reach[i][k] && reach[k][j]) reach[i][j] = true;
        for (int i = 0; i < n; i++) if (reach[i][i]) return true;
        return false;
    }

    static long bruteMst(int n, int[][] ed) {
        long best = Long.MAX_VALUE;
        int m = ed.length;
        for (int mask = 0; mask < (1 << m); mask++) {
            if (Integer.bitCount(mask) != n - 1) continue;
            TheoryDsa.DSU d = new TheoryDsa.DSU(n);
            long w = 0;
            boolean ok = true;
            for (int i = 0; i < m && ok; i++) if ((mask >> i & 1) == 1) { if (!d.union(ed[i][0], ed[i][1])) ok = false; w += ed[i][2]; }
            if (ok) best = Math.min(best, w);
        }
        return best == Long.MAX_VALUE ? -1 : best;
    }

    static void dp() {
        long[] fib = new long[60];
        fib[1] = 1;
        for (int i = 2; i < 60; i++) fib[i] = fib[i - 1] + fib[i - 2];
        for (int n = 0; n < 60; n++) {
            eq(fib[n], TheoryDsa.fibTab(n), "T24 tab");
            eq(fib[n], TheoryDsa.fibMemo(n, new long[n + 1]), "T24 memo");
        }
        eq(3L, TheoryDsa.climbStairs(3), "T24 stairs");
        eq(12L, TheoryDsa.rob(new int[]{2, 7, 9, 3, 1}), "T24 rob");
        for (int t = 0; t < 2000; t++) {
            int[] a = rnd(R.nextInt(9), 0, 20);
            long best = 0;
            for (int mask = 0; mask < (1 << a.length); mask++) {
                if ((mask & (mask >> 1)) != 0) continue;
                long s = 0;
                for (int i = 0; i < a.length; i++) if ((mask >> i & 1) == 1) s += a[i];
                best = Math.max(best, s);
            }
            eq(best, TheoryDsa.rob(a), "T24 rob brute");
            int n = 1 + R.nextInt(7);
            int[] v = rnd(n, 1, 30), w = rnd(n, 1, 8);
            int cap = R.nextInt(20);
            int kb = 0;
            for (int mask = 0; mask < (1 << n); mask++) {
                int sw = 0, sv = 0;
                for (int i = 0; i < n; i++) if ((mask >> i & 1) == 1) { sw += w[i]; sv += v[i]; }
                if (sw <= cap) kb = Math.max(kb, sv);
            }
            eq(kb, TheoryDsa.knapsack01(v, w, cap), "T25 knapsack");
        }
        eq(220, TheoryDsa.knapsack01(new int[]{60, 100, 120}, new int[]{10, 20, 30}, 50), "T25 sample");
        eq(4L, TheoryDsa.coinWays(new int[]{1, 2, 5}, 5), "T25 LC518");
        eq(0L, TheoryDsa.coinWays(new int[]{2}, 3), "T25 none");
        for (int amt = 0; amt <= 40; amt++) {
            long brute = 0;
            for (int a = 0; a * 5 <= amt; a++) for (int b = 0; a * 5 + b * 2 <= amt; b++) brute++;  // the rest in 1s
            eq(brute, TheoryDsa.coinWays(new int[]{1, 2, 5}, amt), "T25 ways brute");
        }
        eq(3, TheoryDsa.lcs("abcde", "ace"), "T26 lcs");
        eq(0, TheoryDsa.lcs("abc", "def"), "T26 lcs none");
        eq(3, TheoryDsa.editDistance("horse", "ros"), "T26 edit a");
        eq(5, TheoryDsa.editDistance("intention", "execution"), "T26 edit b");
        for (int t = 0; t < 1500; t++) {
            String a = rs(R.nextInt(7)), b = rs(R.nextInt(7));
            eq(bruteLcs(a, b), TheoryDsa.lcs(a, b), "T26 lcs brute");
        }
        eq(4, TheoryDsa.lisLength(new int[]{10, 9, 2, 5, 3, 7, 101, 18}), "T27 LC300");
        eq(1, TheoryDsa.lisLength(new int[]{7, 7, 7}), "T27 equal");
        for (int t = 0; t < 2000; t++) {
            int[] a = rnd(R.nextInt(10), 0, 9);
            int[] dp = new int[a.length];
            int best = 0;
            for (int i = 0; i < a.length; i++) { dp[i] = 1; for (int j = 0; j < i; j++) if (a[j] < a[i]) dp[i] = Math.max(dp[i], dp[j] + 1); best = Math.max(best, dp[i]); }
            eq(best, TheoryDsa.lisLength(a), "T27 lis brute");
        }
        eq(2L, TheoryDsa.uniquePaths(grid("...", ".#.", "...")), "T27 LC63");
        eq(6L, TheoryDsa.uniquePaths(grid("...", "...", "...")), "T27 open 3x3");
        eq(0L, TheoryDsa.uniquePaths(grid("#.", "..")), "T27 blocked start");
    }

    static String rs(int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) sb.append((char) ('a' + R.nextInt(3)));
        return sb.toString();
    }

    static int bruteLcs(String a, String b) {
        int best = 0;
        for (int mask = 0; mask < (1 << a.length()); mask++) {
            StringBuilder sub = new StringBuilder();
            for (int i = 0; i < a.length(); i++) if ((mask >> i & 1) == 1) sub.append(a.charAt(i));
            int j = 0;
            for (int i = 0; i < b.length() && j < sub.length(); i++) if (b.charAt(i) == sub.charAt(j)) j++;
            if (j == sub.length()) best = Math.max(best, sub.length());
        }
        return best;
    }
}
