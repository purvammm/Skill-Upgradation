import java.util.*;
import java.util.function.*;
import java.util.stream.*;

/** Java 8 streams and the Singleton, as interviewers ask them. Java 8 compatible. */
public class Java8 {

    static class Emp {
        final String name, dept;
        final int salary;
        Emp(String name, String dept, int salary) { this.name = name; this.dept = dept; this.salary = salary; }
        String getName() { return name; }
        String getDept() { return dept; }
        int getSalary() { return salary; }
    }

    //@tpl J8A
    // Asked as "Java 8 Stream API coding" (Pune L2, 4 Dec 2026).
    static Map<String, Long> countByDept(List<Emp> emps) {
        return emps.stream()
                   .collect(Collectors.groupingBy(Emp::getDept, TreeMap::new, Collectors.counting()));
    }

    static Optional<Integer> secondHighestSalary(List<Emp> emps) {
        return emps.stream()
                   .map(Emp::getSalary)
                   .distinct()
                   .sorted(Comparator.reverseOrder())
                   .skip(1)
                   .findFirst();                // Optional.empty() if there is none
    }

    static Map<String, Optional<Emp>> topEarnerByDept(List<Emp> emps) {
        return emps.stream().collect(Collectors.groupingBy(Emp::getDept, TreeMap::new,
                Collectors.maxBy(Comparator.comparingInt(Emp::getSalary))));
    }

    static List<String> namesBySalaryThenName(List<Emp> emps) {
        return emps.stream()
                   .sorted(Comparator.comparingInt(Emp::getSalary).reversed()
                                     .thenComparing(Emp::getName))
                   .map(Emp::getName)
                   .collect(Collectors.toList());
    }

    static Map<Character, Long> charFrequency(String s) {
        return s.chars().mapToObj(c -> (char) c)
                .collect(Collectors.groupingBy(Function.identity(), LinkedHashMap::new, Collectors.counting()));
    }

    static int sumOfSquaresOfEvens(List<Integer> nums) {
        return nums.stream().filter(n -> n % 2 == 0).mapToInt(n -> n * n).sum();
    }

    static List<Integer> flatten(List<List<Integer>> lists) {   // flatMap: one stream per list -> one stream
        return lists.stream().flatMap(List::stream).collect(Collectors.toList());
    }
    //@end

    //@tpl J8B
    // Thread-safe Singleton, three ways. Say which you'd use and why.
    // 1. Holder idiom: lazy, thread-safe, no locking (the JVM initialises the nested class once).
    static final class Config {
        private Config() { }
        private static class Holder { static final Config INSTANCE = new Config(); }
        static Config getInstance() { return Holder.INSTANCE; }
    }

    // 2. Double-checked locking: volatile is required, or another thread may see a
    //    half-constructed object.
    static final class Registry {
        private static volatile Registry instance;
        private Registry() { }
        static Registry getInstance() {
            Registry r = instance;
            if (r == null) {
                synchronized (Registry.class) {
                    r = instance;
                    if (r == null) instance = r = new Registry();
                }
            }
            return r;
        }
    }

    // 3. Enum: also safe against reflection and serialization (Effective Java's choice).
    enum Logger {
        INSTANCE;
        private int lines;
        synchronized void log(String msg) { lines++; }
        synchronized int lines() { return lines; }
    }
    //@end
}
