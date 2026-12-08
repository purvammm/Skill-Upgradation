import java.util.*;

/**
 * Pen-and-paper DSA questions that interviewers asked in the 2026 SP/DSE interviews.
 * Short enough to write on a sheet. Java 8 compatible.
 */
public class Paper {

    static class ListNode {
        int val; ListNode next;
        ListNode(int v) { val = v; }
    }

    static class TreeNode {
        int val; TreeNode left, right;
        TreeNode(int v) { val = v; }
    }

    //@tpl D01
    // Queue using two stacks (asked twice, KIET). Amortised O(1) per operation.
    static class MyQueue {
        private final Deque<Integer> in = new ArrayDeque<>(), out = new ArrayDeque<>();
        void push(int x) { in.push(x); }
        int pop()  { move(); return out.pop(); }
        int peek() { move(); return out.peek(); }
        boolean empty() { return in.isEmpty() && out.isEmpty(); }
        private void move() {                 // refill only when out is empty
            if (out.isEmpty()) while (!in.isEmpty()) out.push(in.pop());
        }
    }
    //@end

    //@tpl D02
    // Stack using a linked list (asked in Kolkata). push/pop at the head.
    static class LinkedStack {
        private ListNode head;
        private int size;
        void push(int x) { ListNode n = new ListNode(x); n.next = head; head = n; size++; }
        int pop() {
            if (head == null) throw new RuntimeException("stack is empty");
            int v = head.val; head = head.next; size--; return v;
        }
        int peek() { if (head == null) throw new RuntimeException("stack is empty"); return head.val; }
        boolean isEmpty() { return head == null; }
    }
    //@end

    //@tpl D03
    // Minimum in a rotated sorted array, distinct values (asked in Pune, LC 153).
    static int findMinRotated(int[] a) {
        int lo = 0, hi = a.length - 1;
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            if (a[mid] > a[hi]) lo = mid + 1; // the drop is to the right of mid
            else hi = mid;                    // mid could be the minimum
        }
        return a[lo];
    }
    //@end

    //@tpl D04
    // k-th node from the end, one pass: move `fast` k steps ahead, then move both.
    static ListNode kthFromEnd(ListNode head, int k) {
        ListNode fast = head, slow = head;
        for (int i = 0; i < k; i++) {
            if (fast == null) return null;    // list shorter than k
            fast = fast.next;
        }
        while (fast != null) { fast = fast.next; slow = slow.next; }
        return slow;
    }

    // Reverse a linked list iteratively.
    static ListNode reverse(ListNode head) {
        ListNode prev = null, cur = head;
        while (cur != null) {
            ListNode next = cur.next;
            cur.next = prev;
            prev = cur;
            cur = next;
        }
        return prev;
    }
    //@end

    //@tpl D05
    // Cycle start (Floyd). After slow and fast meet, a pointer from head and one from the
    // meeting point, both moving 1 step, meet at the start of the cycle.
    static ListNode cycleStart(ListNode head) {
        ListNode slow = head, fast = head;
        while (fast != null && fast.next != null) {
            slow = slow.next;
            fast = fast.next.next;
            if (slow == fast) {
                ListNode p = head;
                while (p != slow) { p = p.next; slow = slow.next; }
                return p;
            }
        }
        return null;                          // no cycle
    }
    //@end

    //@tpl D06
    // Merge two BSTs into one balanced BST (asked 3 times at KIET).
    // In-order gives each tree sorted; merge two sorted lists; build from the middle.
    // O(n + m) time and space.
    static TreeNode mergeBsts(TreeNode a, TreeNode b) {
        List<Integer> x = new ArrayList<>(), y = new ArrayList<>();
        inorder(a, x);
        inorder(b, y);
        List<Integer> all = new ArrayList<>();
        int i = 0, j = 0;
        while (i < x.size() || j < y.size()) {
            if (j == y.size() || (i < x.size() && x.get(i) <= y.get(j))) all.add(x.get(i++));
            else all.add(y.get(j++));
        }
        return build(all, 0, all.size() - 1);
    }

    static void inorder(TreeNode t, List<Integer> out) {
        if (t == null) return;
        inorder(t.left, out); out.add(t.val); inorder(t.right, out);
    }

    static TreeNode build(List<Integer> s, int lo, int hi) {
        if (lo > hi) return null;
        int mid = (lo + hi) / 2;
        TreeNode root = new TreeNode(s.get(mid));
        root.left = build(s, lo, mid - 1);
        root.right = build(s, mid + 1, hi);
        return root;
    }
    //@end

    //@tpl D07
    // Number of subarrays with product < k, positive numbers (asked twice, KIET; LC 713).
    // Sliding window: for each right end, every start in [left, right] works.
    static long countProductLessThanK(int[] a, long k) {
        if (k <= 1) return 0;
        long prod = 1, count = 0;
        int left = 0;
        for (int right = 0; right < a.length; right++) {
            prod *= a[right];
            while (prod >= k) prod /= a[left++];
            count += right - left + 1;
        }
        return count;
    }
    //@end

    //@tpl D08
    // Dijkstra from node 0 (asked 5 times). Non-negative weights. O((V + E) log V).
    // edges[i] = {u, v, w} for an undirected graph.
    static long[] dijkstra(int n, int[][] edges, int src) {
        List<List<int[]>> g = new ArrayList<>();
        for (int i = 0; i < n; i++) g.add(new ArrayList<>());
        for (int[] e : edges) {
            g.get(e[0]).add(new int[]{e[1], e[2]});
            g.get(e[1]).add(new int[]{e[0], e[2]});
        }
        long[] dist = new long[n];
        Arrays.fill(dist, Long.MAX_VALUE);
        dist[src] = 0;
        PriorityQueue<long[]> pq = new PriorityQueue<>((p, q) -> Long.compare(p[1], q[1]));
        pq.add(new long[]{src, 0});
        while (!pq.isEmpty()) {
            long[] top = pq.poll();
            int u = (int) top[0];
            if (top[1] > dist[u]) continue;   // stale entry
            for (int[] e : g.get(u)) {
                long nd = dist[u] + e[1];
                if (nd < dist[e[0]]) { dist[e[0]] = nd; pq.add(new long[]{e[0], nd}); }
            }
        }
        return dist;                          // Long.MAX_VALUE = unreachable
    }
    //@end

    //@tpl D09
    // LRU cache (asked once). LinkedHashMap in access order evicts the eldest entry.
    // If they forbid it: HashMap<key, node> + doubly linked list, move node to front on get.
    static class LRUCache extends LinkedHashMap<Integer, Integer> {
        private final int capacity;
        LRUCache(int capacity) { super(16, 0.75f, true); this.capacity = capacity; }
        int getValue(int key) { return getOrDefault(key, -1); }
        void putValue(int key, int value) { put(key, value); }
        @Override protected boolean removeEldestEntry(Map.Entry<Integer, Integer> e) {
            return size() > capacity;
        }
    }
    //@end

    //@tpl D10
    // Second largest distinct value in one pass (asked at Galgotias). -1 if none.
    static int secondLargest(int[] a) {
        long first = Long.MIN_VALUE, second = Long.MIN_VALUE;
        for (int x : a) {
            if (x > first) { second = first; first = x; }
            else if (x < first && x > second) second = x;
        }
        return second == Long.MIN_VALUE ? -1 : (int) second;
    }

    // First non-repeating character (asked in Chennai). '_' if none.
    static char firstUnique(String s) {
        int[] freq = new int[256];
        for (char c : s.toCharArray()) freq[c & 0xFF]++;
        for (char c : s.toCharArray()) if (freq[c & 0xFF] == 1) return c;
        return '_';
    }

    // Single number (every value twice except one), O(1) space: XOR everything.
    static int singleNumber(int[] a) {
        int x = 0;
        for (int v : a) x ^= v;
        return x;
    }
    //@end

    //@tpl D11
    // Quick sort (asked 5 times). Lomuto partition, pivot = last element.
    // Average O(n log n), worst O(n^2) on sorted input; not stable; in place.
    static void quickSort(int[] a, int lo, int hi) {
        if (lo >= hi) return;
        int pivot = a[hi], i = lo;
        for (int j = lo; j < hi; j++) {
            if (a[j] < pivot) { int t = a[i]; a[i] = a[j]; a[j] = t; i++; }
        }
        int t = a[i]; a[i] = a[hi]; a[hi] = t;   // pivot to its final place
        quickSort(a, lo, i - 1);
        quickSort(a, i + 1, hi);
    }

    // Merge sort: always O(n log n), stable, O(n) extra space.
    static void mergeSort(int[] a, int lo, int hi, int[] tmp) {
        if (lo >= hi) return;
        int mid = (lo + hi) / 2;
        mergeSort(a, lo, mid, tmp);
        mergeSort(a, mid + 1, hi, tmp);
        int i = lo, j = mid + 1, k = lo;
        while (i <= mid && j <= hi) tmp[k++] = (a[i] <= a[j]) ? a[i++] : a[j++]; // <= keeps it stable
        while (i <= mid) tmp[k++] = a[i++];
        while (j <= hi) tmp[k++] = a[j++];
        for (k = lo; k <= hi; k++) a[k] = tmp[k];
    }
    //@end

    //@tpl D12
    // Min-heap insertion (asked once: "how does insertion happen in a heap?").
    // Add at the end, then swap with the parent while smaller. O(log n).
    static class MinHeap {
        private int[] h = new int[16];
        private int size;
        void add(int x) {
            if (size == h.length) h = Arrays.copyOf(h, size * 2);
            int i = size++;
            h[i] = x;
            while (i > 0 && h[(i - 1) / 2] > h[i]) {   // parent of i is (i-1)/2
                int p = (i - 1) / 2, t = h[p]; h[p] = h[i]; h[i] = t;
                i = p;
            }
        }
        int poll() {                          // move last to root, sift down
            int top = h[0];
            h[0] = h[--size];
            int i = 0;
            while (true) {
                int l = 2 * i + 1, r = l + 1, m = i;
                if (l < size && h[l] < h[m]) m = l;
                if (r < size && h[r] < h[m]) m = r;
                if (m == i) break;
                int t = h[m]; h[m] = h[i]; h[i] = t;
                i = m;
            }
            return top;
        }
        int size() { return size; }
    }
    //@end

    //@tpl D13
    // Maximum product subarray (asked in Chennai, LC 152). Track max and min ending here,
    // because a negative number swaps them.
    static long maxProduct(int[] a) {
        long best = a[0], hi = a[0], lo = a[0];
        for (int i = 1; i < a.length; i++) {
            long x = a[i];
            if (x < 0) { long t = hi; hi = lo; lo = t; }
            hi = Math.max(x, hi * x);
            lo = Math.min(x, lo * x);
            best = Math.max(best, hi);
        }
        return best;
    }
    //@end

    //@tpl D14
    // Roman to integer (asked as a full Java method, LC 13). A smaller value before a
    // larger one is subtracted (IV = 4, CM = 900).
    static int romanToInt(String s) {
        Map<Character, Integer> v = new HashMap<>();
        v.put('I', 1); v.put('V', 5); v.put('X', 10); v.put('L', 50);
        v.put('C', 100); v.put('D', 500); v.put('M', 1000);
        int total = 0;
        for (int i = 0; i < s.length(); i++) {
            int cur = v.get(s.charAt(i));
            if (i + 1 < s.length() && cur < v.get(s.charAt(i + 1))) total -= cur;
            else total += cur;
        }
        return total;
    }
    //@end

    //@tpl D15
    // Cycle in an undirected graph (asked twice). Union-Find: an edge whose ends are
    // already connected closes a cycle.
    static boolean hasCycleUndirected(int n, int[][] edges) {
        int[] parent = new int[n];
        for (int i = 0; i < n; i++) parent[i] = i;
        for (int[] e : edges) {
            int a = find(parent, e[0]), b = find(parent, e[1]);
            if (a == b) return true;
            parent[a] = b;
        }
        return false;
    }

    static int find(int[] p, int x) {
        while (p[x] != x) { p[x] = p[p[x]]; x = p[x]; } // path halving
        return x;
    }
    //@end

    //@tpl D16
    // BFS shortest path in an unweighted grid ('.' open, '#' wall), 4 directions.
    // Returns steps from (0,0) to (R-1,C-1) or -1. BFS = shortest when all edges cost 1.
    static int gridBfs(char[][] g) {
        int r = g.length, c = g[0].length;
        if (g[0][0] == '#' || g[r - 1][c - 1] == '#') return -1;
        int[][] dist = new int[r][c];
        for (int[] row : dist) Arrays.fill(row, -1);
        Deque<int[]> q = new ArrayDeque<>();
        q.add(new int[]{0, 0});
        dist[0][0] = 0;
        int[] dr = {1, -1, 0, 0}, dc = {0, 0, 1, -1};
        while (!q.isEmpty()) {
            int[] cur = q.poll();
            for (int d = 0; d < 4; d++) {
                int nr = cur[0] + dr[d], nc = cur[1] + dc[d];
                if (nr < 0 || nc < 0 || nr >= r || nc >= c) continue;
                if (g[nr][nc] == '#' || dist[nr][nc] != -1) continue;
                dist[nr][nc] = dist[cur[0]][cur[1]] + 1;
                q.add(new int[]{nr, nc});
            }
        }
        return dist[r - 1][c - 1];
    }
    //@end
}
