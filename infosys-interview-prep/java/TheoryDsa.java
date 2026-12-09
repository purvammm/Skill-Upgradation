import java.util.*;

/**
 * Standard DSA templates for the theory companion. Java 8 compatible.
 * The book prints the code between "//@tpl ID" and "//@end"; TheoryTests.java checks it.
 */
public class TheoryDsa {

    static class ListNode {
        int val; ListNode next;
        ListNode(int v) { val = v; }
    }

    static class TreeNode {
        int val; TreeNode left, right;
        TreeNode(int v) { val = v; }
    }

    //@tpl T01
    // Binary search in a sorted array: index of target, or -1. O(log n).
    static int binarySearch(int[] a, int target) {
        int lo = 0, hi = a.length - 1;
        while (lo <= hi) {
            int mid = lo + (hi - lo) / 2;          // (lo + hi) / 2 can overflow
            if (a[mid] == target) return mid;
            if (a[mid] < target) lo = mid + 1; else hi = mid - 1;
        }
        return -1;
    }

    // Lower bound: first index with a[i] >= x (a.length if none).
    static int lowerBound(int[] a, int x) {
        int lo = 0, hi = a.length;                 // the answer is in [lo, hi]
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            if (a[mid] < x) lo = mid + 1; else hi = mid;
        }
        return lo;
    }

    // Upper bound: first index with a[i] > x. Count of x = upperBound - lowerBound.
    static int upperBound(int[] a, int x) {
        int lo = 0, hi = a.length;
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            if (a[mid] <= x) lo = mid + 1; else hi = mid;
        }
        return lo;
    }
    //@end

    //@tpl T02
    // Binary search on the answer (LC 1011): least ship capacity that ships all
    // packages, in order, within `days`. If capacity c works, every c' > c works too.
    static int shipWithinDays(int[] weights, int days) {
        int lo = 0, hi = 0;
        for (int w : weights) { lo = Math.max(lo, w); hi += w; }
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            if (daysNeeded(weights, mid) <= days) hi = mid; else lo = mid + 1;
        }
        return lo;
    }

    static int daysNeeded(int[] weights, int cap) {   // greedy check: fill each day
        int d = 1, load = 0;
        for (int w : weights) {
            if (load + w > cap) { d++; load = 0; }
            load += w;
        }
        return d;
    }
    //@end

    //@tpl T03
    // Two pointers on a sorted array: indices i < j with a[i] + a[j] == target, or null.
    static int[] pairWithSum(int[] a, int target) {
        int i = 0, j = a.length - 1;
        while (i < j) {
            long s = (long) a[i] + a[j];
            if (s == target) return new int[]{i, j};
            if (s < target) i++; else j--;          // too small: move left up; too big: right down
        }
        return null;
    }

    // Remove duplicates from a sorted array in place; returns the new length (LC 26).
    static int removeDuplicates(int[] a) {
        if (a.length == 0) return 0;
        int write = 1;
        for (int read = 1; read < a.length; read++)
            if (a[read] != a[write - 1]) a[write++] = a[read];
        return write;
    }
    //@end

    //@tpl T04
    // Variable window (LC 3): longest substring without repeating characters (ASCII).
    static int longestUniqueSubstring(String s) {
        int[] lastPlusOne = new int[128];        // index after the last copy of each char
        int best = 0, left = 0;
        for (int right = 0; right < s.length(); right++) {
            char c = s.charAt(right);
            left = Math.max(left, lastPlusOne[c]); // jump past the previous copy
            best = Math.max(best, right - left + 1);
            lastPlusOne[c] = right + 1;
        }
        return best;
    }

    // Fixed window: largest sum of any k consecutive elements.
    static long maxWindowSum(int[] a, int k) {
        long sum = 0;
        for (int i = 0; i < k; i++) sum += a[i];
        long best = sum;
        for (int i = k; i < a.length; i++) {
            sum += a[i] - a[i - k];                // slide: add the new one, drop the old one
            best = Math.max(best, sum);
        }
        return best;
    }
    //@end

    //@tpl T05
    // Prefix sums: after O(n) setup, the sum of a[l..r] is p[r + 1] - p[l].
    static long[] prefixSums(int[] a) {
        long[] p = new long[a.length + 1];
        for (int i = 0; i < a.length; i++) p[i + 1] = p[i] + a[i];
        return p;
    }

    // Subarrays with sum exactly k (LC 560), negatives allowed: count earlier
    // prefixes equal to prefix - k.
    static int subarraySumEqualsK(int[] a, int k) {
        Map<Long, Integer> seen = new HashMap<>();
        seen.put(0L, 1);                           // the empty prefix
        long prefix = 0;
        int count = 0;
        for (int x : a) {
            prefix += x;
            count += seen.getOrDefault(prefix - k, 0);
            seen.merge(prefix, 1, Integer::sum);
        }
        return count;
    }
    //@end

    //@tpl T06
    // Kadane: largest sum of a non-empty contiguous subarray. O(n).
    static long maxSubarraySum(int[] a) {
        long best = a[0], cur = a[0];
        for (int i = 1; i < a.length; i++) {
            cur = Math.max(a[i], cur + a[i]);      // extend the run or start again here
            best = Math.max(best, cur);
        }
        return best;
    }
    //@end

    //@tpl T07
    // Bit tricks. x & (x - 1) clears the lowest set bit; x & -x keeps only it.
    static int countSetBits(int x) {           // Kernighan: one loop per set bit
        int c = 0;
        while (x != 0) { x &= x - 1; c++; }
        return c;
    }

    static boolean isPowerOfTwo(int x) { return x > 0 && (x & (x - 1)) == 0; }

    // All subsets: bit i of mask says whether a[i] is in the subset. 2^n subsets.
    static List<List<Integer>> subsetsByMask(int[] a) {
        List<List<Integer>> out = new ArrayList<>();
        for (int mask = 0; mask < (1 << a.length); mask++) {
            List<Integer> s = new ArrayList<>();
            for (int i = 0; i < a.length; i++) if ((mask >> i & 1) == 1) s.add(a[i]);
            out.add(s);
        }
        return out;
    }
    //@end

    //@tpl T08
    // Backtracking: choose, explore, un-choose.
    static List<List<Integer>> permutations(int[] a) {
        List<List<Integer>> out = new ArrayList<>();
        permute(a, new boolean[a.length], new ArrayList<Integer>(), out);
        return out;
    }

    static void permute(int[] a, boolean[] used, List<Integer> cur, List<List<Integer>> out) {
        if (cur.size() == a.length) { out.add(new ArrayList<>(cur)); return; }
        for (int i = 0; i < a.length; i++) {
            if (used[i]) continue;
            used[i] = true; cur.add(a[i]);                    // choose
            permute(a, used, cur, out);                       // explore
            used[i] = false; cur.remove(cur.size() - 1);      // un-choose
        }
    }

    // N-Queens: number of ways to place n queens with no two attacking.
    static int nQueens(int n) {
        return placeRow(0, n, new boolean[n], new boolean[2 * n], new boolean[2 * n]);
    }

    static int placeRow(int r, int n, boolean[] col, boolean[] diag, boolean[] anti) {
        if (r == n) return 1;
        int ways = 0;
        for (int c = 0; c < n; c++) {
            if (col[c] || diag[r - c + n] || anti[r + c]) continue;
            col[c] = diag[r - c + n] = anti[r + c] = true;
            ways += placeRow(r + 1, n, col, diag, anti);
            col[c] = diag[r - c + n] = anti[r + c] = false;
        }
        return ways;
    }
    //@end

    //@tpl T09
    // Bubble sort: swap neighbours; stop early if a pass makes no swap. O(n^2), stable.
    static void bubbleSort(int[] a) {
        for (int i = 0; i < a.length - 1; i++) {
            boolean swapped = false;
            for (int j = 0; j < a.length - 1 - i; j++) {
                if (a[j] > a[j + 1]) { int t = a[j]; a[j] = a[j + 1]; a[j + 1] = t; swapped = true; }
            }
            if (!swapped) break;                   // already sorted: O(n) best case
        }
    }

    // Selection sort: put the minimum of the rest at position i. O(n^2), not stable,
    // at most n - 1 swaps.
    static void selectionSort(int[] a) {
        for (int i = 0; i < a.length - 1; i++) {
            int min = i;
            for (int j = i + 1; j < a.length; j++) if (a[j] < a[min]) min = j;
            int t = a[i]; a[i] = a[min]; a[min] = t;
        }
    }

    // Insertion sort: grow a sorted prefix, shifting bigger items right. O(n^2) worst,
    // O(n) on nearly sorted data, stable. Used inside TimSort for short runs.
    static void insertionSort(int[] a) {
        for (int i = 1; i < a.length; i++) {
            int key = a[i], j = i - 1;
            while (j >= 0 && a[j] > key) { a[j + 1] = a[j]; j--; }
            a[j + 1] = key;
        }
    }
    //@end

    //@tpl T10
    // Heap sort: build a max-heap in O(n), then move the max to the end n times.
    // O(n log n) always, in place, not stable.
    static void heapSort(int[] a) {
        int n = a.length;
        for (int i = n / 2 - 1; i >= 0; i--) siftDown(a, i, n);    // heapify
        for (int end = n - 1; end > 0; end--) {
            int t = a[0]; a[0] = a[end]; a[end] = t;               // max to its place
            siftDown(a, 0, end);
        }
    }

    static void siftDown(int[] a, int i, int n) {
        while (true) {
            int l = 2 * i + 1, r = l + 1, big = i;
            if (l < n && a[l] > a[big]) big = l;
            if (r < n && a[r] > a[big]) big = r;
            if (big == i) return;
            int t = a[i]; a[i] = a[big]; a[big] = t;
            i = big;
        }
    }

    // Counting sort for values in [0, maxValue]: O(n + k), not a comparison sort.
    static int[] countingSort(int[] a, int maxValue) {
        int[] count = new int[maxValue + 1];
        for (int x : a) count[x]++;
        int[] out = new int[a.length];
        int k = 0;
        for (int v = 0; v <= maxValue; v++) while (count[v]-- > 0) out[k++] = v;
        return out;
    }
    //@end

    //@tpl T11
    // Balanced brackets with a stack: every closer must match the latest opener.
    static boolean isBalanced(String s) {
        Deque<Character> st = new ArrayDeque<>();
        for (char c : s.toCharArray()) {
            if (c == '(' || c == '[' || c == '{') st.push(c);
            else if (c == ')' || c == ']' || c == '}') {
                if (st.isEmpty()) return false;
                char open = st.pop();
                if ((c == ')' && open != '(') || (c == ']' && open != '[') || (c == '}' && open != '{')) return false;
            }
        }
        return st.isEmpty();
    }

    // Next greater element to the right (-1 if none). Monotonic stack of indices
    // whose answer is still unknown; each index is pushed and popped once: O(n).
    static int[] nextGreater(int[] a) {
        int[] res = new int[a.length];
        Arrays.fill(res, -1);
        Deque<Integer> st = new ArrayDeque<>();
        for (int i = 0; i < a.length; i++) {
            while (!st.isEmpty() && a[st.peek()] < a[i]) res[st.pop()] = a[i];
            st.push(i);
        }
        return res;
    }
    //@end

    //@tpl T12
    // Circular queue on a fixed array: head and size, wrap with % capacity.
    static class CircularQueue {
        private final int[] data;
        private int head = 0, size = 0;
        CircularQueue(int capacity) { data = new int[capacity]; }
        boolean offer(int x) {
            if (size == data.length) return false;          // full
            data[(head + size) % data.length] = x;
            size++;
            return true;
        }
        int poll() {
            if (size == 0) throw new NoSuchElementException("queue is empty");
            int x = data[head];
            head = (head + 1) % data.length;
            size--;
            return x;
        }
        int size() { return size; }
    }
    //@end

    //@tpl T13
    // Merge two sorted linked lists (LC 21) with a dummy head.
    static ListNode mergeSorted(ListNode a, ListNode b) {
        ListNode dummy = new ListNode(0), tail = dummy;
        while (a != null && b != null) {
            if (a.val <= b.val) { tail.next = a; a = a.next; }
            else { tail.next = b; b = b.next; }
            tail = tail.next;
        }
        tail.next = (a != null) ? a : b;
        return dummy.next;
    }

    // Middle node: slow moves 1, fast moves 2. For even length returns the second middle.
    static ListNode middle(ListNode head) {
        ListNode slow = head, fast = head;
        while (fast != null && fast.next != null) { slow = slow.next; fast = fast.next.next; }
        return slow;
    }
    //@end

    //@tpl T14
    // A hash map with separate chaining, to explain how HashMap works.
    static class ChainedMap<K, V> {
        static class Entry<K, V> {
            final K key; V value; Entry<K, V> next;
            Entry(K k, V v, Entry<K, V> n) { key = k; value = v; next = n; }
        }
        private Entry<K, V>[] table = newTable(16);
        private int size;

        @SuppressWarnings("unchecked")
        private static <K, V> Entry<K, V>[] newTable(int n) { return (Entry<K, V>[]) new Entry[n]; }

        private int index(Object key, int len) {
            int h = (key == null) ? 0 : key.hashCode();
            h ^= (h >>> 16);                              // mix high bits, as HashMap does
            return h & (len - 1);                         // len is a power of two
        }

        V get(K key) {
            for (Entry<K, V> e = table[index(key, table.length)]; e != null; e = e.next)
                if (Objects.equals(e.key, key)) return e.value;
            return null;
        }

        V put(K key, V value) {
            int i = index(key, table.length);
            for (Entry<K, V> e = table[i]; e != null; e = e.next)
                if (Objects.equals(e.key, key)) { V old = e.value; e.value = value; return old; }
            table[i] = new Entry<>(key, value, table[i]);  // new key: add to the chain
            if (++size > table.length * 3 / 4) resize();   // load factor 0.75
            return null;
        }

        private void resize() {
            Entry<K, V>[] old = table;
            table = newTable(old.length * 2);
            for (Entry<K, V> head : old)
                for (Entry<K, V> e = head; e != null; e = e.next) {
                    int i = index(e.key, table.length);
                    table[i] = new Entry<>(e.key, e.value, table[i]);
                }
        }

        int size() { return size; }
    }
    //@end

    //@tpl T15
    // Tree traversals. Pre: root L R. In: L root R (sorted for a BST). Post: L R root.
    static void preorder(TreeNode t, List<Integer> out) {
        if (t == null) return;
        out.add(t.val); preorder(t.left, out); preorder(t.right, out);
    }

    static void postorder(TreeNode t, List<Integer> out) {
        if (t == null) return;
        postorder(t.left, out); postorder(t.right, out); out.add(t.val);
    }

    // Inorder without recursion: go left as far as possible, visit, then go right.
    static List<Integer> inorderIterative(TreeNode root) {
        List<Integer> out = new ArrayList<>();
        Deque<TreeNode> st = new ArrayDeque<>();
        TreeNode cur = root;
        while (cur != null || !st.isEmpty()) {
            while (cur != null) { st.push(cur); cur = cur.left; }
            cur = st.pop();
            out.add(cur.val);
            cur = cur.right;
        }
        return out;
    }

    // Level order (BFS) with a queue, one list per level.
    static List<List<Integer>> levelOrder(TreeNode root) {
        List<List<Integer>> out = new ArrayList<>();
        if (root == null) return out;
        Deque<TreeNode> q = new ArrayDeque<>();
        q.add(root);
        while (!q.isEmpty()) {
            List<Integer> level = new ArrayList<>();
            for (int k = q.size(); k > 0; k--) {
                TreeNode t = q.poll();
                level.add(t.val);
                if (t.left != null) q.add(t.left);
                if (t.right != null) q.add(t.right);
            }
            out.add(level);
        }
        return out;
    }
    //@end

    //@tpl T16
    // BST insert, search and delete. O(h): O(log n) if balanced, O(n) if it degenerates.
    static TreeNode insert(TreeNode t, int v) {
        if (t == null) return new TreeNode(v);
        if (v < t.val) t.left = insert(t.left, v);
        else if (v > t.val) t.right = insert(t.right, v);   // duplicates ignored
        return t;
    }

    static boolean contains(TreeNode t, int v) {
        while (t != null) {
            if (v == t.val) return true;
            t = (v < t.val) ? t.left : t.right;
        }
        return false;
    }

    // Delete: leaf -> remove; one child -> replace by the child; two children ->
    // copy the in-order successor (smallest in the right subtree), then delete it there.
    static TreeNode delete(TreeNode t, int v) {
        if (t == null) return null;
        if (v < t.val) t.left = delete(t.left, v);
        else if (v > t.val) t.right = delete(t.right, v);
        else {
            if (t.left == null) return t.right;
            if (t.right == null) return t.left;
            TreeNode s = t.right;
            while (s.left != null) s = s.left;
            t.val = s.val;
            t.right = delete(t.right, s.val);
        }
        return t;
    }
    //@end

    //@tpl T17
    // Height (edges counted as levels: empty tree = 0) and the balanced check in one pass.
    static int height(TreeNode t) {
        return t == null ? 0 : 1 + Math.max(height(t.left), height(t.right));
    }

    static boolean isHeightBalanced(TreeNode t) { return balancedHeight(t) != -1; }

    static int balancedHeight(TreeNode t) {     // -1 means "not balanced"
        if (t == null) return 0;
        int l = balancedHeight(t.left), r = balancedHeight(t.right);
        if (l == -1 || r == -1 || Math.abs(l - r) > 1) return -1;
        return 1 + Math.max(l, r);
    }

    // Lowest common ancestor in any binary tree (both values present).
    static TreeNode lca(TreeNode t, int p, int q) {
        if (t == null || t.val == p || t.val == q) return t;
        TreeNode l = lca(t.left, p, q), r = lca(t.right, p, q);
        if (l != null && r != null) return t;      // p and q on different sides
        return (l != null) ? l : r;
    }

    // In a BST the LCA is where p and q first fall on different sides.
    static TreeNode lcaBst(TreeNode t, int p, int q) {
        while (t != null) {
            if (p < t.val && q < t.val) t = t.left;
            else if (p > t.val && q > t.val) t = t.right;
            else return t;
        }
        return null;
    }

    // Valid BST: every node within (low, high) bounds passed down from its ancestors.
    static boolean isValidBst(TreeNode t) { return validBst(t, Long.MIN_VALUE, Long.MAX_VALUE); }

    static boolean validBst(TreeNode t, long low, long high) {
        if (t == null) return true;
        if (t.val <= low || t.val >= high) return false;
        return validBst(t.left, low, t.val) && validBst(t.right, t.val, high);
    }
    //@end

    //@tpl T18
    // Trie (prefix tree) for lowercase words: insert, search, startsWith in O(length).
    static class Trie {
        private final Trie[] next = new Trie[26];
        private boolean isWord;

        void insert(String w) {
            Trie node = this;
            for (char c : w.toCharArray()) {
                if (node.next[c - 'a'] == null) node.next[c - 'a'] = new Trie();
                node = node.next[c - 'a'];
            }
            node.isWord = true;
        }

        boolean search(String w) { Trie n = walk(w); return n != null && n.isWord; }

        boolean startsWith(String prefix) { return walk(prefix) != null; }

        private Trie walk(String s) {
            Trie node = this;
            for (char c : s.toCharArray()) {
                node = node.next[c - 'a'];
                if (node == null) return null;
            }
            return node;
        }
    }
    //@end

    //@tpl T19
    // Graph as an adjacency list; BFS (queue, by distance) and DFS (recursion, deep first).
    static List<List<Integer>> adjacency(int n, int[][] edges, boolean directed) {
        List<List<Integer>> g = new ArrayList<>();
        for (int i = 0; i < n; i++) g.add(new ArrayList<>());
        for (int[] e : edges) {
            g.get(e[0]).add(e[1]);
            if (!directed) g.get(e[1]).add(e[0]);
        }
        return g;
    }

    // BFS from src: fewest edges to every node (-1 = unreachable). O(V + E).
    static int[] bfsDistances(List<List<Integer>> g, int src) {
        int[] dist = new int[g.size()];
        Arrays.fill(dist, -1);
        Deque<Integer> q = new ArrayDeque<>();
        dist[src] = 0;
        q.add(src);
        while (!q.isEmpty()) {
            int u = q.poll();
            for (int v : g.get(u)) if (dist[v] == -1) { dist[v] = dist[u] + 1; q.add(v); }
        }
        return dist;
    }

    // DFS: visit order from src.
    static void dfs(List<List<Integer>> g, int u, boolean[] seen, List<Integer> order) {
        seen[u] = true;
        order.add(u);
        for (int v : g.get(u)) if (!seen[v]) dfs(g, v, seen, order);
    }
    //@end

    //@tpl T20
    // Topological sort (Kahn): repeatedly take a node with no incoming edges.
    // If some nodes are never taken, the directed graph has a cycle -> return null.
    static List<Integer> topoSort(int n, int[][] edges) {
        List<List<Integer>> g = adjacency(n, edges, true);
        int[] indeg = new int[n];
        for (int[] e : edges) indeg[e[1]]++;
        Deque<Integer> q = new ArrayDeque<>();
        for (int i = 0; i < n; i++) if (indeg[i] == 0) q.add(i);
        List<Integer> order = new ArrayList<>();
        while (!q.isEmpty()) {
            int u = q.poll();
            order.add(u);
            for (int v : g.get(u)) if (--indeg[v] == 0) q.add(v);
        }
        return order.size() == n ? order : null;
    }
    //@end

    //@tpl T21
    // Bellman-Ford: shortest paths with negative edges allowed. Relax every edge
    // V - 1 times; if a V-th pass still improves something, there is a negative cycle.
    // O(V * E). Directed edges {u, v, w}. Returns null on a negative cycle.
    static long[] bellmanFord(int n, int[][] edges, int src) {
        long INF = Long.MAX_VALUE / 4;
        long[] d = new long[n];
        Arrays.fill(d, INF);
        d[src] = 0;
        for (int pass = 0; pass < n - 1; pass++)
            for (int[] e : edges)
                if (d[e[0]] != INF && d[e[0]] + e[2] < d[e[1]]) d[e[1]] = d[e[0]] + e[2];
        for (int[] e : edges)
            if (d[e[0]] != INF && d[e[0]] + e[2] < d[e[1]]) return null;
        return d;                                   // INF = unreachable
    }

    // Floyd-Warshall: all pairs, O(V^3). dist[i][j] through intermediate nodes 0..k.
    static long[][] floydWarshall(long[][] w) {     // w[i][j] = INF when no edge
        int n = w.length;
        long[][] d = new long[n][];
        for (int i = 0; i < n; i++) d[i] = w[i].clone();
        for (int k = 0; k < n; k++)
            for (int i = 0; i < n; i++)
                for (int j = 0; j < n; j++)
                    if (d[i][k] + d[k][j] < d[i][j]) d[i][j] = d[i][k] + d[k][j];
        return d;
    }
    //@end

    //@tpl T22
    // Minimum spanning tree. Kruskal: sort edges by weight, add an edge if it joins two
    // different components (union-find). O(E log E). Edges {u, v, w}, undirected.
    static long kruskal(int n, int[][] edges) {
        int[][] e = edges.clone();
        Arrays.sort(e, (x, y) -> Integer.compare(x[2], y[2]));
        DSU dsu = new DSU(n);
        long total = 0;
        int used = 0;
        for (int[] ed : e) if (dsu.union(ed[0], ed[1])) { total += ed[2]; used++; }
        return used == n - 1 ? total : -1;            // -1: graph not connected
    }

    static class DSU {                                  // union by size + path compression
        final int[] parent, size;
        DSU(int n) { parent = new int[n]; size = new int[n]; for (int i = 0; i < n; i++) { parent[i] = i; size[i] = 1; } }
        int find(int x) { return parent[x] == x ? x : (parent[x] = find(parent[x])); }
        boolean union(int a, int b) {
            a = find(a); b = find(b);
            if (a == b) return false;
            if (size[a] < size[b]) { int t = a; a = b; b = t; }
            parent[b] = a; size[a] += size[b];
            return true;
        }
    }

    // Prim: grow one tree, always taking the cheapest edge leaving it. O(E log V).
    static long prim(int n, int[][] edges) {
        List<List<int[]>> g = new ArrayList<>();
        for (int i = 0; i < n; i++) g.add(new ArrayList<>());
        for (int[] ed : edges) { g.get(ed[0]).add(new int[]{ed[1], ed[2]}); g.get(ed[1]).add(new int[]{ed[0], ed[2]}); }
        boolean[] in = new boolean[n];
        PriorityQueue<int[]> pq = new PriorityQueue<>((x, y) -> Integer.compare(x[1], y[1]));
        pq.add(new int[]{0, 0});
        long total = 0;
        int taken = 0;
        while (!pq.isEmpty() && taken < n) {
            int[] top = pq.poll();
            if (in[top[0]]) continue;
            in[top[0]] = true; total += top[1]; taken++;
            for (int[] nb : g.get(top[0])) if (!in[nb[0]]) pq.add(nb);
        }
        return taken == n ? total : -1;
    }
    //@end

    //@tpl T23
    // Number of islands (LC 200): each DFS from unvisited land marks one island.
    static int numIslands(char[][] grid) {
        int count = 0;
        for (int r = 0; r < grid.length; r++)
            for (int c = 0; c < grid[0].length; c++)
                if (grid[r][c] == '1') { count++; sink(grid, r, c); }
        return count;
    }

    static void sink(char[][] g, int r, int c) {
        if (r < 0 || c < 0 || r >= g.length || c >= g[0].length || g[r][c] != '1') return;
        g[r][c] = '0';                                // mark visited
        sink(g, r + 1, c); sink(g, r - 1, c); sink(g, r, c + 1); sink(g, r, c - 1);
    }
    //@end

    //@tpl T24
    // Dynamic programming, two ways. Memoisation (top-down): recursion + cache.
    static long fibMemo(int n, long[] memo) {
        if (n <= 1) return n;
        if (memo[n] != 0) return memo[n];
        return memo[n] = fibMemo(n - 1, memo) + fibMemo(n - 2, memo);
    }

    // Tabulation (bottom-up), O(1) space: only the last two values matter.
    static long fibTab(int n) {
        long a = 0, b = 1;                            // fib(0), fib(1)
        for (int i = 0; i < n; i++) { long t = a + b; a = b; b = t; }
        return a;
    }

    // Climbing stairs (1 or 2 steps): ways(n) = ways(n-1) + ways(n-2) -> fib(n + 1).
    static long climbStairs(int n) { return fibTab(n + 1); }

    // House robber (LC 198): no two adjacent houses. best(i) = max(skip i, take i).
    static long rob(int[] a) {
        long take = 0, skip = 0;                      // best ending with / without house i
        for (int x : a) { long t = skip + x; skip = Math.max(skip, take); take = t; }
        return Math.max(take, skip);
    }
    //@end

    //@tpl T25
    // 0/1 knapsack: dp[c] = best value with capacity c. Loop c DOWN so each item
    // is used at most once (looping up gives the unbounded version). O(n * W).
    static int knapsack01(int[] value, int[] weight, int cap) {
        int[] dp = new int[cap + 1];
        for (int i = 0; i < value.length; i++)
            for (int c = cap; c >= weight[i]; c--)
                dp[c] = Math.max(dp[c], dp[c - weight[i]] + value[i]);
        return dp[cap];
    }

    // Coin change, number of ways (LC 518): coins in the outer loop -> combinations,
    // not permutations.
    static long coinWays(int[] coins, int amount) {
        long[] ways = new long[amount + 1];
        ways[0] = 1;
        for (int coin : coins)
            for (int a = coin; a <= amount; a++) ways[a] += ways[a - coin];
        return ways[amount];
    }
    //@end

    //@tpl T26
    // Longest common subsequence (LC 1143). dp[i][j] = LCS of a[0..i) and b[0..j).
    static int lcs(String a, String b) {
        int[][] dp = new int[a.length() + 1][b.length() + 1];
        for (int i = 1; i <= a.length(); i++)
            for (int j = 1; j <= b.length(); j++)
                dp[i][j] = (a.charAt(i - 1) == b.charAt(j - 1))
                        ? dp[i - 1][j - 1] + 1
                        : Math.max(dp[i - 1][j], dp[i][j - 1]);
        return dp[a.length()][b.length()];
    }

    // Edit distance (LC 72): insert, delete or replace one character at cost 1.
    static int editDistance(String a, String b) {
        int[][] dp = new int[a.length() + 1][b.length() + 1];
        for (int i = 0; i <= a.length(); i++) dp[i][0] = i;   // delete everything
        for (int j = 0; j <= b.length(); j++) dp[0][j] = j;   // insert everything
        for (int i = 1; i <= a.length(); i++)
            for (int j = 1; j <= b.length(); j++)
                dp[i][j] = (a.charAt(i - 1) == b.charAt(j - 1)) ? dp[i - 1][j - 1]
                        : 1 + Math.min(dp[i - 1][j - 1], Math.min(dp[i - 1][j], dp[i][j - 1]));
        return dp[a.length()][b.length()];
    }
    //@end

    //@tpl T27
    // Longest strictly increasing subsequence in O(n log n). tails[k] = smallest
    // possible last value of an increasing subsequence of length k + 1.
    static int lisLength(int[] a) {
        int[] tails = new int[a.length];
        int len = 0;
        for (int x : a) {
            int i = Arrays.binarySearch(tails, 0, len, x);
            if (i < 0) i = -(i + 1);                  // insertion point
            tails[i] = x;                             // replace, or extend when i == len
            if (i == len) len++;
        }
        return len;
    }

    // Unique paths in an r x c grid moving right/down, with '#' blocked (LC 63).
    static long uniquePaths(char[][] g) {
        int r = g.length, c = g[0].length;
        long[] dp = new long[c];
        dp[0] = g[0][0] == '#' ? 0 : 1;
        for (int i = 0; i < r; i++)
            for (int j = 0; j < c; j++) {
                if (g[i][j] == '#') dp[j] = 0;
                else if (j > 0) dp[j] += dp[j - 1];   // from above (old dp[j]) + from left
            }
        return dp[c - 1];
    }
    //@end
}
