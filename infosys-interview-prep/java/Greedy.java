import java.util.*;

/**
 * Greedy templates for the Infosys SP/DSE interview (Wingspan round and paper questions).
 * The guide prints the code between "//@tpl ID" and "//@end". Java 8 compatible.
 * Every method is checked in Tests.java against a brute force or the published samples.
 */
public class Greedy {

    //@tpl G01
    // Most intervals you can keep with no overlap (activity selection).
    // [s,e] and [e,f] may touch. LC 435 asks for removals = n - this.
    static int maxNonOverlapping(int[][] iv) {
        int[][] a = iv.clone();
        Arrays.sort(a, (x, y) -> x[1] != y[1] ? Integer.compare(x[1], y[1])  // earliest end first
                                              : Integer.compare(x[0], y[0])); // ties: earlier start
        int count = 0;
        long lastEnd = Long.MIN_VALUE;
        for (int[] cur : a) {
            if (cur[0] >= lastEnd) {          // starts after the last kept one ends
                count++;
                lastEnd = cur[1];
            }
        }
        return count;
    }
    //@end

    //@tpl G02
    // Fewest arrows (points) that hit every closed interval [s,e]. LC 452.
    static int minArrows(int[][] iv) {
        if (iv.length == 0) return 0;
        int[][] a = iv.clone();
        Arrays.sort(a, (x, y) -> Integer.compare(x[1], y[1]));
        int arrows = 1;
        int pos = a[0][1];                    // shoot at the first end
        for (int[] cur : a) {
            if (cur[0] > pos) {               // not hit by the current arrow
                arrows++;
                pos = cur[1];
            }
        }
        return arrows;
    }
    //@end

    //@tpl G03
    // Merge overlapping closed intervals. [1,4] and [4,5] merge. LC 56.
    static int[][] merge(int[][] iv) {
        int[][] a = iv.clone();
        Arrays.sort(a, (x, y) -> Integer.compare(x[0], y[0])); // by start
        List<int[]> out = new ArrayList<>();
        for (int[] cur : a) {
            if (out.isEmpty() || out.get(out.size() - 1)[1] < cur[0]) {
                out.add(new int[]{cur[0], cur[1]});
            } else {
                int[] last = out.get(out.size() - 1);
                last[1] = Math.max(last[1], cur[1]);
            }
        }
        return out.toArray(new int[0][]);
    }
    //@end

    //@tpl G04
    // Rooms / platforms needed: meeting [s,e) frees its room at e. LC 253.
    // Railway version (a train leaving at t still blocks one arriving at t):
    // free a platform only when e[j] < s[i].
    static int minRooms(int[] start, int[] end) {
        int[] s = start.clone(), e = end.clone();
        Arrays.sort(s);
        Arrays.sort(e);
        int rooms = 0, best = 0, j = 0;
        for (int i = 0; i < s.length; i++) {
            while (j < e.length && e[j] <= s[i]) { j++; rooms--; } // free ended rooms
            rooms++;
            best = Math.max(best, rooms);
        }
        return best;
    }
    //@end

    //@tpl G05
    // Fractional knapsack: you may take part of an item. Best value per kg first.
    static double fractionalKnapsack(int[] value, int[] weight, int cap) {
        Integer[] idx = new Integer[value.length];
        for (int i = 0; i < idx.length; i++) idx[i] = i;
        // compare v1/w1 with v2/w2 without division: v1*w2 vs v2*w1
        Arrays.sort(idx, (a, b) -> Long.compare((long) value[b] * weight[a],
                                                (long) value[a] * weight[b]));
        double total = 0;
        int left = cap;
        for (int i : idx) {
            if (left == 0) break;
            int take = Math.min(left, weight[i]);
            total += (double) value[i] * take / weight[i];
            left -= take;
        }
        return total;
    }
    //@end

    //@tpl G06
    // Job sequencing: each job takes 1 slot, slot t = 1,2,3..., job i must run in a
    // slot <= deadline[i]. Maximise profit. Keep a min-heap of chosen profits.
    static long jobSequencing(int[] deadline, int[] profit) {
        Integer[] idx = new Integer[deadline.length];
        for (int i = 0; i < idx.length; i++) idx[i] = i;
        Arrays.sort(idx, (a, b) -> Integer.compare(deadline[a], deadline[b]));
        PriorityQueue<Integer> chosen = new PriorityQueue<>(); // smallest profit on top
        long sum = 0;
        for (int i : idx) {
            chosen.add(profit[i]);
            sum += profit[i];
            if (chosen.size() > deadline[i]) sum -= chosen.poll(); // too many: drop the worst
        }
        return sum;
    }
    //@end

    //@tpl G07
    // Interview (3-4 Dec 2026, as reported): tasks take 1 minute each, work starts at
    // minute 1, and after every k tasks you must rest 1 minute. Task i must finish by
    // deadline[i]. Maximise tasks done. The j-th task you do (1-based) ends at
    // j + (j-1)/k, so: earliest deadline first, take it if it still fits.
    static int tasksWithBreaks(int[] deadline, int k) {
        int[] d = deadline.clone();
        Arrays.sort(d);
        int done = 0;
        for (int dl : d) {
            long j = done + 1;
            long finish = j + (j - 1) / k;
            if (finish <= dl) done++;
        }
        return done;
    }
    //@end

    //@tpl G08
    // Assign cookies (LC 455): child i is happy with a cookie of size >= greed[i].
    static int assignCookies(int[] greed, int[] size) {
        int[] g = greed.clone(), s = size.clone();
        Arrays.sort(g);
        Arrays.sort(s);
        int child = 0;
        for (int c = 0; c < s.length && child < g.length; c++) {
            if (s[c] >= g[child]) child++;    // smallest cookie that satisfies the least greedy child
        }
        return child;
    }

    // Interview variant (Kolkata, 25 Nov 2026): the cookie must also have the same parity.
    // Split both lists by parity and solve each half on its own.
    static int assignCookiesSameParity(int[] greed, int[] size) {
        int total = 0;
        for (int p = 0; p < 2; p++) {
            total += assignCookies(filterParity(greed, p), filterParity(size, p));
        }
        return total;
    }

    static int[] filterParity(int[] a, int p) {
        int n = 0;
        for (int x : a) if (Math.abs(x % 2) == p) n++;
        int[] out = new int[n];
        int k = 0;
        for (int x : a) if (Math.abs(x % 2) == p) out[k++] = x;
        return out;
    }
    //@end

    //@tpl G09
    // Jump Game (LC 55): nums[i] = longest jump from i. Can you reach the end?
    static boolean canJump(int[] nums) {
        int far = 0;
        for (int i = 0; i < nums.length; i++) {
            if (i > far) return false;        // this index cannot be reached
            far = Math.max(far, i + nums[i]);
        }
        return true;
    }

    // Jump Game II (LC 45): fewest jumps to reach the end (assume reachable).
    // BFS by levels: [start, end] is the range reachable with `jumps` jumps.
    static int minJumps(int[] nums) {
        int jumps = 0, end = 0, far = 0;
        for (int i = 0; i < nums.length - 1; i++) {
            far = Math.max(far, i + nums[i]);
            if (i == end) { jumps++; end = far; }
        }
        return jumps;
    }
    //@end

    //@tpl G10
    // Gas station (LC 134): start index for a full circle, or -1.
    static int canCompleteCircuit(int[] gas, int[] cost) {
        long total = 0, tank = 0;
        int start = 0;
        for (int i = 0; i < gas.length; i++) {
            int diff = gas[i] - cost[i];
            total += diff;
            tank += diff;
            if (tank < 0) {                   // cannot start anywhere in [start, i]
                start = i + 1;
                tank = 0;
            }
        }
        return total < 0 ? -1 : start;
    }
    //@end

    //@tpl G11
    // Candy (LC 135): everyone gets >= 1, a higher rating than a neighbour gets more.
    static int candy(int[] r) {
        int n = r.length;
        int[] c = new int[n];
        Arrays.fill(c, 1);
        for (int i = 1; i < n; i++) if (r[i] > r[i - 1]) c[i] = c[i - 1] + 1;          // left rule
        for (int i = n - 2; i >= 0; i--) if (r[i] > r[i + 1]) c[i] = Math.max(c[i], c[i + 1] + 1); // right rule
        int sum = 0;
        for (int x : c) sum += x;
        return sum;
    }
    //@end

    //@tpl G12
    // Boats (LC 881): at most 2 people per boat, weight limit `limit`. Fewest boats.
    static int numBoats(int[] people, int limit) {
        int[] p = people.clone();
        Arrays.sort(p);
        int i = 0, j = p.length - 1, boats = 0;
        while (i <= j) {
            if (p[i] + p[j] <= limit) i++;    // lightest rides with the heaviest if possible
            j--;                              // heaviest always leaves
            boats++;
        }
        return boats;
    }
    //@end

    //@tpl G13
    // Two City Scheduling (LC 1029): 2n people, n to each city, minimise cost.
    static int twoCitySchedCost(int[][] costs) {
        int[][] c = costs.clone();
        // people who save the most by going to A (a - b most negative) go to A
        Arrays.sort(c, (x, y) -> Integer.compare(x[0] - x[1], y[0] - y[1]));
        int n = c.length / 2, sum = 0;
        for (int i = 0; i < c.length; i++) sum += (i < n) ? c[i][0] : c[i][1];
        return sum;
    }
    //@end

    //@tpl G14
    // Partition labels (LC 763): most parts so each letter is in one part.
    static List<Integer> partitionLabels(String s) {
        int[] last = new int[26];
        for (int i = 0; i < s.length(); i++) last[s.charAt(i) - 'a'] = i;
        List<Integer> sizes = new ArrayList<>();
        int start = 0, end = 0;
        for (int i = 0; i < s.length(); i++) {
            end = Math.max(end, last[s.charAt(i) - 'a']); // this part must reach here
            if (i == end) {
                sizes.add(end - start + 1);
                start = i + 1;
            }
        }
        return sizes;
    }
    //@end

    //@tpl G15
    // Stock I (LC 121): one buy, then one later sell.
    static int maxProfitOne(int[] p) {
        int minSoFar = Integer.MAX_VALUE, best = 0;
        for (int x : p) {
            minSoFar = Math.min(minSoFar, x);  // cheapest buy up to today
            best = Math.max(best, x - minSoFar); // sell today
        }
        return best;
    }

    // Stock II (LC 122): any number of trades -> take every rise.
    static int maxProfitMany(int[] p) {
        int sum = 0;
        for (int i = 1; i < p.length; i++) if (p[i] > p[i - 1]) sum += p[i] - p[i - 1];
        return sum;
    }

    // Interview (Hyderabad 2 Dec, Pune 3 Dec 2026, as reported): one buy then one later
    // sell, and the two prices must have different parity (odd buy -> even sell and
    // vice versa). Keep the cheapest odd and the cheapest even price seen so far.
    static long maxProfitParity(int[] p) {
        long INF = Long.MAX_VALUE / 4;
        long minOdd = INF, minEven = INF, best = 0;
        for (int x : p) {
            long cheapestOther = (x % 2 == 0) ? minOdd : minEven;
            if (cheapestOther != INF) best = Math.max(best, x - cheapestOther);
            if (x % 2 == 0) minEven = Math.min(minEven, x); else minOdd = Math.min(minOdd, x);
        }
        return best;                          // 0 if no profitable pair
    }
    //@end

    //@tpl G16
    // Lemonade change (LC 860): price 5, customers pay 5, 10 or 20.
    static boolean lemonadeChange(int[] bills) {
        int fives = 0, tens = 0;
        for (int b : bills) {
            if (b == 5) fives++;
            else if (b == 10) { if (fives == 0) return false; fives--; tens++; }
            else {                            // 20: prefer 10+5, it keeps more fives
                if (tens > 0 && fives > 0) { tens--; fives--; }
                else if (fives >= 3) fives -= 3;
                else return false;
            }
        }
        return true;
    }
    //@end

    //@tpl G17
    // Coins: greedy (largest coin first) is optimal for canonical systems such as
    // Indian notes {1,2,5,10,20,50,100,200,500,2000}. It FAILS for {1,3,4}, amount 6:
    // greedy 4+1+1 = 3 coins, best 3+3 = 2 coins. When in doubt, use the DP.
    static int coinsGreedy(int[] coinsDesc, int amount) {
        int count = 0;
        for (int c : coinsDesc) { count += amount / c; amount %= c; }
        return amount == 0 ? count : -1;
    }

    static int coinsDp(int[] coins, int amount) {   // LC 322
        int[] dp = new int[amount + 1];
        Arrays.fill(dp, Integer.MAX_VALUE);
        dp[0] = 0;
        for (int a = 1; a <= amount; a++)
            for (int c : coins)
                if (c <= a && dp[a - c] != Integer.MAX_VALUE) dp[a] = Math.min(dp[a], dp[a - c] + 1);
        return dp[amount] == Integer.MAX_VALUE ? -1 : dp[amount];
    }
    //@end

    //@tpl G18
    // Remove K digits (LC 402): smallest number after deleting k digits.
    // Monotonic stack: drop a bigger digit when a smaller one arrives.
    static String removeKdigits(String num, int k) {
        StringBuilder st = new StringBuilder();
        for (char ch : num.toCharArray()) {
            while (k > 0 && st.length() > 0 && st.charAt(st.length() - 1) > ch) {
                st.deleteCharAt(st.length() - 1);
                k--;
            }
            st.append(ch);
        }
        st.setLength(st.length() - k);        // still need deletions: cut from the end
        int i = 0;
        while (i < st.length() - 1 && st.charAt(i) == '0') i++; // strip leading zeros
        String r = st.substring(i);
        return r.isEmpty() ? "0" : r;
    }
    //@end

    //@tpl G19
    // Largest number (LC 179): order a before b if a+b > b+a.
    static String largestNumber(int[] nums) {
        String[] s = new String[nums.length];
        for (int i = 0; i < nums.length; i++) s[i] = String.valueOf(nums[i]);
        Arrays.sort(s, (a, b) -> (b + a).compareTo(a + b));
        if (s[0].equals("0")) return "0";     // all zeros
        StringBuilder sb = new StringBuilder();
        for (String x : s) sb.append(x);
        return sb.toString();
    }
    //@end

    //@tpl G20
    // Task scheduler (LC 621): same task needs n idle slots between runs.
    // Frame of the most frequent task: (maxF - 1) * (n + 1) + (#tasks with maxF).
    static int leastInterval(char[] tasks, int n) {
        int[] f = new int[26];
        for (char t : tasks) f[t - 'A']++;
        int maxF = 0, countMax = 0;
        for (int x : f) {
            if (x > maxF) { maxF = x; countMax = 1; }
            else if (x == maxF) countMax++;
        }
        int frame = (maxF - 1) * (n + 1) + countMax;
        return Math.max(frame, tasks.length); // never fewer slots than tasks
    }
    //@end

    //@tpl G21
    // Connect ropes / Huffman cost: joining a and b costs a+b. Always join the two smallest.
    static long connectRopes(int[] len) {
        PriorityQueue<Long> pq = new PriorityQueue<>();
        for (int x : len) pq.add((long) x);
        long cost = 0;
        while (pq.size() > 1) {
            long a = pq.poll(), b = pq.poll();
            cost += a + b;
            pq.add(a + b);
        }
        return cost;
    }
    //@end

    //@tpl G22
    // Interview (KIET, 20 Nov 2026): take numbers only from the left or right end;
    // each must be strictly greater than the last one taken. Longest length?
    static int longestFromEnds(int[] a) {
        int i = 0, j = a.length - 1, len = 0;
        long last = Long.MIN_VALUE;
        while (i <= j) {
            boolean l = a[i] > last, r = a[j] > last;
            if (l && r && a[i] != a[j]) {     // both usable: take the smaller one
                if (a[i] < a[j]) last = a[i++]; else last = a[j--];
                len++;
            } else if (l && r) {              // equal ends: after one pick only one side stays usable
                int runL = 1, runR = 1;
                while (i + runL <= j && a[i + runL] > a[i + runL - 1]) runL++;
                while (j - runR >= i && a[j - runR] > a[j - runR + 1]) runR++;
                return len + Math.max(runL, runR);
            } else if (l) { last = a[i++]; len++; }
            else if (r) { last = a[j--]; len++; }
            else break;
        }
        return len;
    }
    //@end

    //@tpl G23
    // 6 Dec 2026 slot 1 (as reported): unlimited Rs 5 notes, C one-rupee coins, one item
    // from each stall in any order. For price p (r = p % 5): pay exactly with r coins,
    // or pay one extra note and receive 5 - r coins. Minimise coins received.
    // Take all the change first, so with S = items paid with change we need
    // sum(r) - C <= 5 * |S|. Choose the needed number of items with the largest r.
    static long minChangeCoins(int[] price, long coins) {
        List<Integer> rem = new ArrayList<>();
        long sumR = 0;
        for (int p : price) {
            int r = p % 5;
            if (r > 0) { rem.add(r); sumR += r; }
        }
        long need = sumR - coins;
        if (need <= 0) return 0;
        long k = (need + 4) / 5;              // items that must give change
        Collections.sort(rem, Collections.reverseOrder());
        long received = 0;
        for (int t = 0; t < k; t++) received += 5 - rem.get(t);
        return received;
    }
    //@end

    //@tpl G24
    // 6 Dec 2026 slot 2 (as reported): resonance starts at 0; a pulse costs 1 and adds 1;
    // a crystal with threshold <= resonance activates for free and adds 1.
    // Fewest pulses to activate K crystals: take the K smallest thresholds in order;
    // before the i-th (0-based) one, resonance = pulses + i must reach A[i].
    static long minPulses(int[] threshold, int k) {
        int[] a = threshold.clone();
        Arrays.sort(a);
        long pulses = 0;
        for (int i = 0; i < k; i++) pulses = Math.max(pulses, (long) a[i] - i);
        return pulses;
    }
    //@end

    //@tpl G25
    // Interview (Chennai on-campus, 23 Oct 2026, as reported): prices, frozen[i] flags,
    // budget B; if you buy any frozen item you also pay a one-time bag cost.
    // Maximise the number of items: best of "normal items only" and "bag + anything".
    static int maxItems(int[] price, boolean[] frozen, long budget, long bag) {
        List<Integer> normal = new ArrayList<>(), all = new ArrayList<>();
        for (int i = 0; i < price.length; i++) {
            all.add(price[i]);
            if (!frozen[i]) normal.add(price[i]);
        }
        return Math.max(cheapestFirst(normal, budget), cheapestFirst(all, budget - bag));
    }

    static int cheapestFirst(List<Integer> prices, long budget) {
        if (budget < 0) return 0;
        Collections.sort(prices);
        int count = 0;
        for (int p : prices) {
            if (p > budget) break;
            budget -= p;
            count++;
        }
        return count;
    }
    //@end

    //@tpl G26
    // Interview (Hyderabad, 2 Dec 2026, as reported): three arrays of length n. Each step
    // takes one unused element from each array and adds max - min of the three.
    // Minimise the total: sort all three and match by rank.
    static long minTripleSpread(int[] a, int[] b, int[] c) {
        int[] x = a.clone(), y = b.clone(), z = c.clone();
        Arrays.sort(x); Arrays.sort(y); Arrays.sort(z);
        long total = 0;
        for (int i = 0; i < x.length; i++) {
            int hi = Math.max(x[i], Math.max(y[i], z[i]));
            int lo = Math.min(x[i], Math.min(y[i], z[i]));
            total += hi - lo;
        }
        return total;
    }
    //@end

    //@tpl G27
    // Fewest refuelling stops (LC 871). Drive as far as fuel allows; when stuck, "go back
    // in time" and take the biggest station passed so far (max-heap of regrets).
    static int minRefuelStops(int target, int startFuel, int[][] stations) {
        PriorityQueue<Integer> passed = new PriorityQueue<>(Collections.reverseOrder());
        long fuel = startFuel;
        int stops = 0, i = 0;
        while (fuel < target) {
            while (i < stations.length && stations[i][0] <= fuel) passed.add(stations[i++][1]);
            if (passed.isEmpty()) return -1;
            fuel += passed.poll();
            stops++;
        }
        return stops;
    }
    //@end
}
