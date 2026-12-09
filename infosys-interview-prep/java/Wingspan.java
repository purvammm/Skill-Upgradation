import java.util.*;

/**
 * Problems that candidates reported from the Wingspan coding part of the 2026 SP/DSE
 * interviews (not the 4-problem assessment). Statements are reconstructed from Reddit
 * posts, so the guide says "as reported". Java 8 compatible.
 */
public class Wingspan {

    //@tpl W00
    // Input kit, only if the problem reads from standard input instead of giving you a
    // method to fill in. Reads every integer whatever the line layout: one value per
    // line, space-separated, or a mix (the layout broke candidates' code on 22 and 29 Nov).
    static long[] readAllLongs(java.io.InputStream in) throws java.io.IOException {
        java.io.BufferedReader br = new java.io.BufferedReader(new java.io.InputStreamReader(in));
        List<Long> vals = new ArrayList<>();
        String line;
        while ((line = br.readLine()) != null) {
            StringTokenizer st = new StringTokenizer(line, " ,[]\t");
            while (st.hasMoreTokens()) vals.add(Long.parseLong(st.nextToken()));
        }
        long[] out = new long[vals.size()];
        for (int i = 0; i < out.length; i++) out[i] = vals.get(i);
        return out;                          // then: int n = (int) v[0]; a[i] = v[1 + i]; ...
    }
    //@end

    //@tpl W01
    // Reported 3 times (Chennai 27 Nov, KIET 3 Dec, Hyderabad 4 Dec 2026).
    // Walk left to right with divisor d. If x % d == 0: count++, d = digit sum of x.
    static int divisorDigitSumCount(int[] arr, int d) {
        int count = 0;
        for (int x : arr) {
            if (d != 0 && x % d == 0) {       // guard: digit sum of 0 is 0
                count++;
                d = digitSum(x);
            }
        }
        return count;
    }

    static int digitSum(int x) {
        x = Math.abs(x);
        int s = 0;
        while (x > 0) { s += x % 10; x /= 10; }
        return s;
    }
    //@end

    //@tpl W02
    // Reported twice (Pune Hinjewadi 27 Nov 2026): every element can be paired with
    // another element whose XOR with it equals K, except one. Find that one.
    // HashMap way, O(n): the partner of v is v ^ K.
    static int unpairedByXor(int[] a, int k) {
        Map<Integer, Integer> freq = new HashMap<>();
        for (int x : a) freq.merge(x, 1, Integer::sum);
        for (Map.Entry<Integer, Integer> e : freq.entrySet()) {
            int v = e.getKey(), partner = v ^ k;
            int cv = e.getValue(), cp = freq.getOrDefault(partner, 0);
            if (partner == v ? cv % 2 == 1 : cv > cp) return v; // the side with one extra
        }
        return -1;
    }

    // O(1) space: each pair contributes x ^ (x ^ K) = K to the XOR of everything.
    // With m = (n - 1) / 2 pairs, XOR(all) = (K if m is odd else 0) ^ answer.
    static int unpairedByXorConstantSpace(int[] a, int k) {
        int all = 0;
        for (int x : a) all ^= x;
        int pairs = (a.length - 1) / 2;
        return (pairs % 2 == 1) ? all ^ k : all;
    }
    //@end

    //@tpl W03
    // Reported (Hyderabad 2 Dec 2026): count pairs i < j with a[i] + a[j] == 0 and
    // i + j odd (so i and j have different parity). Brute force O(n^2) passed there;
    // the O(n) way counts values seen so far by index parity.
    static long zeroSumOddIndexPairs(int[] a) {
        Map<Integer, Integer>[] seen = new HashMap[2];
        seen[0] = new HashMap<>();
        seen[1] = new HashMap<>();
        long pairs = 0;
        for (int j = 0; j < a.length; j++) {
            int other = 1 - (j % 2);
            pairs += seen[other].getOrDefault(-a[j], 0);
            seen[j % 2].merge(a[j], 1, Integer::sum);
        }
        return pairs;
    }
    //@end

    //@tpl W04
    // Reported (29 Nov batch): the target order is smallest, largest, 2nd smallest,
    // 2nd largest, ... Count positions where the array differs from the target.
    static int misplacedCount(int[] a) {
        int[] s = a.clone();
        Arrays.sort(s);
        int lo = 0, hi = s.length - 1, diff = 0;
        for (int i = 0; i < a.length; i++) {
            int want = (i % 2 == 0) ? s[lo++] : s[hi--];
            if (a[i] != want) diff++;
        }
        return diff;
    }
    //@end

    //@tpl W05
    // Reported (Pune 27 Nov 2026, details vague: "use a HashMap, return the third
    // highest"). Closest standard task: LC 414, third DISTINCT maximum, else the maximum.
    static int thirdMax(int[] a) {
        TreeSet<Integer> top = new TreeSet<>();
        for (int x : a) {
            top.add(x);
            if (top.size() > 3) top.pollFirst(); // keep the 3 largest distinct values
        }
        return top.size() == 3 ? top.first() : top.last();
    }
    //@end

    //@tpl W06
    // Reported on-campus: largest even and largest odd value in one pass.
    // Returns {maxEven, maxOdd}; Integer.MIN_VALUE when a kind is missing.
    static int[] maxEvenOdd(int[] a) {
        int maxEven = Integer.MIN_VALUE, maxOdd = Integer.MIN_VALUE;
        for (int x : a) {
            if (x % 2 == 0) maxEven = Math.max(maxEven, x);
            else maxOdd = Math.max(maxOdd, x);   // x % 2 is -1 for negative odd numbers
        }
        return new int[]{maxEven, maxOdd};
    }
    //@end
}
