import java.io.*;
import java.lang.annotation.*;
import java.lang.reflect.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.*;
import java.util.stream.*;

/**
 * "What does this print?" snippets for the theory companion. Java 8 compatible.
 * The book prints the code between "//@run ID" and "//@end" and, below it, the output
 * captured by main() when the build runs this class. Nothing in the printed output
 * is typed by hand.
 */
public class TheoryRun {

    //@run R01
    static void r01() {
        int big = Integer.MAX_VALUE;
        System.out.println(big + 1);                 // int overflow wraps around
        long ok = (long) big + 1;                    // widen first, then add
        System.out.println(ok);
        System.out.println((byte) 200);              // narrowing keeps the low 8 bits
        System.out.println((int) 3.99 + " " + (int) -3.99);  // truncates toward zero
        System.out.println(7 / 2 + " " + 7 % 3 + " " + -7 / 2 + " " + -7 % 3);
        System.out.println(7 / 2.0);                 // one double operand -> double division
        System.out.println(0.1 + 0.2);               // binary floating point is inexact
        char c = 'a';
        c += 1;                                      // compound assignment casts back to char
        System.out.println(c + " " + ('a' + 1) + " " + (char) ('a' + 1));
        System.out.println(1 + 2 + "3" + 4 + 5);     // left to right: 3, "33", "334", "3345"
    }
    //@end

    //@run R02
    static void r02() {
        Integer a = 127, b = 127, c = 128, d = 128;
        System.out.println(a == b);                  // true: -128..127 come from a cache
        System.out.println(c == d);                  // false: two different objects
        System.out.println(c.equals(d));             // true: compares values
        int prim = c;                                // auto-unboxing
        System.out.println(prim == d);               // true: d is unboxed, values compared
        Long big = 127L;
        System.out.println(big.equals(127));         // false: 127 is boxed to an Integer
        Integer none = null;
        try {
            int bad = none;                          // unboxing null
            System.out.println(bad);
        } catch (NullPointerException e) {
            System.out.println("NullPointerException on unboxing null");
        }
    }
    //@end

    //@run R03
    static void r03() {
        String s1 = "java";
        String s2 = "java";                          // same literal -> same pooled object
        String s3 = new String("java");              // always a new object on the heap
        String s4 = "ja" + "va";                     // compile-time constant -> pooled
        String part = "ja";
        String s5 = part + "va";                     // built at run time -> new object
        System.out.println(s1 == s2);
        System.out.println(s1 == s3);
        System.out.println(s1.equals(s3));
        System.out.println(s1 == s4);
        System.out.println(s1 == s5);
        System.out.println(s1 == s5.intern());       // intern() returns the pooled copy
    }
    //@end

    //@run R04
    static void r04() {
        String s = "Hello";
        s.concat(" World");                          // returns a new String; s is unchanged
        System.out.println(s);
        s = s.concat(" World");
        System.out.println(s + " " + s.length());
        System.out.println(s.charAt(4) + " " + s.indexOf('o') + " " + s.lastIndexOf('o'));
        System.out.println(s.substring(6) + "|" + s.substring(0, 5));   // end index excluded
        System.out.println(s.toUpperCase() + " " + s.replace('l', 'L'));
        System.out.println("  trim me ".trim() + "|");
        System.out.println(String.join("-", "a", "b", "c") + " " + Arrays.toString("a,b,,c".split(",")));
        System.out.println("apple".compareTo("banana") + " " + "b".compareTo("a") + " " + "abc".equalsIgnoreCase("ABC"));
        System.out.println(new StringBuilder("stressed").reverse() + " " + new StringBuilder("ab").append(1).insert(0, "x"));
        System.out.println((String.valueOf(42) + 1) + " " + (Integer.parseInt("42") + 1));
        char[] chars = "dcba".toCharArray();
        Arrays.sort(chars);
        System.out.println(new String(chars) + " " + "level".contains("eve") + " " + "a-b".matches("[a-z]-[a-z]"));
    }
    //@end

    //@run R05
    static void r05() {
        int i = 5;
        int j = i++ + ++i;                           // 5 (i becomes 6) + 7 (i becomes 7)
        System.out.println(i + " " + j);
        int x = 10;
        x = x++;                                     // x++ yields 10, then 10 is stored back
        System.out.println(x);
        int a = 10, b = 3;
        System.out.println(a++ * --b + " " + a + " " + b);
        boolean t = false;
        if (t = true) System.out.println("assignment inside if: " + t);
        System.out.println((5 & 3) + " " + (5 | 3) + " " + (5 ^ 3) + " " + (~5) + " " + (8 >> 1) + " " + (-8 >> 1) + " " + (-8 >>> 28));
        System.out.println(true || (1 / 0 == 0));    // short-circuit: 1 / 0 never runs
        System.out.println(10 + 20 * 3 / 4 - 2 + " " + (10 > 5 ? "yes" : "no"));
    }
    //@end

    //@run R06
    static class Parent {
        static { System.out.println("1 Parent static block"); }
        { System.out.println("3 Parent instance block"); }
        Parent() { System.out.println("4 Parent constructor"); }
    }

    static class Child extends Parent {
        static { System.out.println("2 Child static block"); }
        { System.out.println("5 Child instance block"); }
        Child() {
            super();                                 // implicit if you leave it out
            System.out.println("6 Child constructor");
        }
    }

    static void r06() {
        new Child();
        System.out.println("-- second object --");
        new Child();                                 // static blocks do not run again
    }
    //@end

    //@run R07
    static class Animal {
        String name = "animal";
        String sound() { return "..."; }
        static String kind() { return "Animal.kind"; }
    }

    static class Dog extends Animal {
        String name = "dog";                         // hides the field; fields are not overridden
        @Override String sound() { return "Woof"; }
        static String kind() { return "Dog.kind"; }  // hides the static method
        void fetch() { System.out.println("fetching"); }
    }

    @SuppressWarnings("static-access")
    static void r07() {
        Animal a = new Dog();                        // upcasting
        System.out.println(a.sound());               // runtime type decides: Woof
        System.out.println(a.name);                  // reference type decides: animal
        System.out.println(a.kind());                // static: reference type decides
        if (a instanceof Dog) ((Dog) a).fetch();     // downcast after a check
        Object o = "text";
        try {
            Integer bad = (Integer) o;
            System.out.println(bad);
        } catch (ClassCastException e) {
            System.out.println("ClassCastException");
        }
    }
    //@end

    //@run R08
    static void show(Object o) { System.out.println("show(Object)"); }
    static void show(String s) { System.out.println("show(String)"); }
    static void pick(long x) { System.out.println("pick(long)"); }
    static void pick(Integer x) { System.out.println("pick(Integer)"); }
    static void pick(int... x) { System.out.println("pick(int...)"); }

    static void r08() {
        show(null);                                  // most specific type wins: String
        show("hi");
        Object o = "hi";
        show(o);                                     // chosen at compile time from the declared type
        pick(5);                                     // widening beats boxing beats varargs
        pick(Integer.valueOf(5));
        pick();
    }
    //@end

    //@run R09
    static class Box { int value; Box(int v) { value = v; } }

    static void change(Box b) { b.value = 99; }       // changes the object both refer to
    static void replace(Box b) { b = new Box(-1); }   // changes only the local copy of the reference
    static void swap(int x, int y) { int t = x; x = y; y = t; }
    static void appendTo(String s) { s += "b"; }      // a new String, local only

    static void r09() {
        Box box = new Box(1);
        change(box);
        System.out.println(box.value);
        replace(box);
        System.out.println(box.value);
        int p = 1, q = 2;
        swap(p, q);
        System.out.println(p + " " + q);
        String s = "a";
        appendTo(s);
        System.out.println(s);
    }
    //@end

    //@run R10
    static class PointNoHash {
        final int x, y;
        PointNoHash(int x, int y) { this.x = x; this.y = y; }
        @Override public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof PointNoHash)) return false;
            PointNoHash p = (PointNoHash) o;
            return x == p.x && y == p.y;
        }
        // no hashCode(): breaks the equals/hashCode contract
    }

    static class Point {
        final int x, y;
        Point(int x, int y) { this.x = x; this.y = y; }
        @Override public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Point)) return false;
            Point p = (Point) o;
            return x == p.x && y == p.y;
        }
        @Override public int hashCode() { return Objects.hash(x, y); }
        @Override public String toString() { return "(" + x + "," + y + ")"; }
    }

    static void r10() {
        Set<PointNoHash> broken = new HashSet<>();
        broken.add(new PointNoHash(1, 2));
        broken.add(new PointNoHash(1, 2));
        System.out.println("without hashCode: size " + broken.size());
        Set<Point> good = new HashSet<>();
        good.add(new Point(1, 2));
        good.add(new Point(1, 2));
        System.out.println("with hashCode: size " + good.size() + ", contains " + good.contains(new Point(1, 2)));
        Point p = new Point(1, 2), q = new Point(1, 2);
        System.out.println((p == q) + " " + p.equals(q) + " " + (p.hashCode() == q.hashCode()) + " " + p);
    }
    //@end

    //@run R11
    static int tryReturn() {
        int x = 1;
        try { return x; }                            // the value 1 is saved here
        finally { x = 2; }                           // changes the variable, not the saved value
    }

    @SuppressWarnings("finally")
    static int finallyReturn() {
        try { return 1; }
        finally { return 2; }                        // overrides the try's return: never do this
    }

    static StringBuilder tryReturnObject() {
        StringBuilder sb = new StringBuilder("a");
        try { return sb; }
        finally { sb.append("b"); }                  // same object, so the change is visible
    }

    static void r11() {
        System.out.println(tryReturn());
        System.out.println(finallyReturn());
        System.out.println(tryReturnObject());
        try {
            System.out.println("try");
            int[] arr = new int[2];
            arr[5] = 1;
            System.out.println("not printed");
        } catch (ArrayIndexOutOfBoundsException e) {
            System.out.println("catch: " + e.getClass().getSimpleName());
        } finally {
            System.out.println("finally");
        }
        System.out.println("after");
    }
    //@end

    //@run R12
    static class Res implements AutoCloseable {
        private final String name;
        Res(String name) { this.name = name; System.out.println("open " + name); }
        @Override public void close() throws Exception {
            System.out.println("close " + name);
            if (name.equals("B")) throw new Exception("close failed for B");
        }
    }

    static void r12() {
        try (Res a = new Res("A"); Res b = new Res("B")) {    // closed in reverse order
            System.out.println("body");
            throw new IllegalStateException("body failed");
        } catch (Exception e) {
            System.out.println("caught: " + e.getMessage());
            for (Throwable s : e.getSuppressed()) System.out.println("suppressed: " + s.getMessage());
        }
        try {
            Object o = null;
            o.toString();
        } catch (IllegalArgumentException | NullPointerException e) {   // multi-catch
            System.out.println("multi-catch: " + e.getClass().getSimpleName());
        }
    }
    //@end

    //@run R13
    static class InsufficientFundsException extends Exception {      // checked
        InsufficientFundsException(String msg) { super(msg); }
    }

    static class Account {
        private long balance;
        Account(long b) { balance = b; }
        void withdraw(long amt) throws InsufficientFundsException {
            if (amt <= 0) throw new IllegalArgumentException("amount must be positive"); // unchecked
            if (amt > balance) throw new InsufficientFundsException("need " + amt + ", have " + balance);
            balance -= amt;
        }
        long balance() { return balance; }
    }

    static void r13() {
        Account acc = new Account(500);
        try {
            acc.withdraw(200);
            acc.withdraw(400);
        } catch (InsufficientFundsException e) {
            System.out.println("Failed: " + e.getMessage());
        }
        System.out.println("Balance " + acc.balance());
        try {
            acc.withdraw(-5);
        } catch (InsufficientFundsException | IllegalArgumentException e) {
            System.out.println(e.getClass().getSimpleName() + ": " + e.getMessage());
        }
        try {
            try { Integer.parseInt("abc"); }
            catch (NumberFormatException e) { throw new RuntimeException("bad config value", e); } // chaining
        } catch (RuntimeException e) {
            System.out.println(e.getMessage() + " <- caused by " + e.getCause().getClass().getSimpleName());
        }
    }
    //@end

    //@run R14
    static void r14() {
        List<Integer> list = new ArrayList<>(Arrays.asList(10, 20, 30, 40));
        list.remove(1);                              // remove(int index): removes 20
        System.out.println(list);
        list.remove(Integer.valueOf(40));            // remove(Object): removes the value 40
        System.out.println(list);
        list.add(1, 15);                             // insert at index 1, shifts the rest
        System.out.println(list + " size=" + list.size() + " indexOf(30)=" + list.indexOf(30) + " contains(99)=" + list.contains(99));
        List<Integer> fixed = Arrays.asList(1, 2, 3);
        fixed.set(0, 9);                             // allowed: the size stays the same
        System.out.println(fixed);
        try { fixed.add(4); } catch (UnsupportedOperationException e) { System.out.println("Arrays.asList is fixed-size"); }
        List<Integer> view = Collections.unmodifiableList(list);
        list.add(50);
        System.out.println(view);                    // a read-only VIEW: shows the change
        try { view.add(1); } catch (UnsupportedOperationException e) { System.out.println("the view itself is read-only"); }
    }
    //@end

    //@run R15
    static void r15() {
        List<String> names = new ArrayList<>(Arrays.asList("Asha", "Ravi", "Neha", "Rahul"));
        try {
            for (String n : names) if (n.startsWith("R")) names.remove(n);
        } catch (ConcurrentModificationException e) {
            System.out.println("ConcurrentModificationException");
        }
        names = new ArrayList<>(Arrays.asList("Asha", "Ravi", "Neha", "Rahul"));
        Iterator<String> it = names.iterator();
        while (it.hasNext()) if (it.next().startsWith("R")) it.remove();   // safe
        System.out.println(names);
        List<String> again = new ArrayList<>(Arrays.asList("Asha", "Ravi", "Neha", "Rahul"));
        again.removeIf(n -> n.startsWith("R"));                            // safe, shortest
        System.out.println(again);
        List<String> cow = new CopyOnWriteArrayList<>(Arrays.asList("Asha", "Ravi"));
        for (String n : cow) cow.add(n + "!");      // iterates over a snapshot: no exception
        System.out.println(cow);
    }
    //@end

    //@run R16
    static void r16() {
        Map<String, Integer> freq = new HashMap<>();
        for (String w : "to be or not to be".split(" ")) freq.merge(w, 1, Integer::sum);
        System.out.println(freq.get("to") + " " + freq.get("be") + " " + freq.getOrDefault("xyz", 0));
        System.out.println(freq.put("to", 10) + " -> " + freq.get("to"));  // put returns the old value
        freq.put(null, 0);                                                  // HashMap: one null key allowed
        System.out.println(freq.containsKey(null) + " " + freq.size());
        Map<String, Integer> linked = new LinkedHashMap<>();
        linked.put("banana", 2); linked.put("apple", 1); linked.put("cherry", 3);
        System.out.println(linked);                  // insertion order
        System.out.println(new TreeMap<>(linked));   // sorted by key
        TreeMap<Integer, String> grade = new TreeMap<>();
        grade.put(90, "A"); grade.put(75, "B"); grade.put(60, "C"); grade.put(40, "D");
        System.out.println(grade.floorEntry(82).getValue() + " " + grade.ceilingKey(61) + " " + grade.firstKey() + " " + grade.headMap(75));
        linked.computeIfAbsent("date", k -> k.length());
        linked.computeIfPresent("apple", (k, v) -> v + 100);
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Integer> e : linked.entrySet()) sb.append(e.getKey()).append('=').append(e.getValue()).append(' ');
        System.out.println(sb.toString().trim());
        try { new TreeMap<String, Integer>().put(null, 1); } catch (NullPointerException e) { System.out.println("TreeMap rejects a null key"); }
        try { new ConcurrentHashMap<String, Integer>().put("k", null); } catch (NullPointerException e) { System.out.println("ConcurrentHashMap rejects null values"); }
    }
    //@end

    //@run R17
    static class Student implements Comparable<Student> {
        final String name; final int marks;
        Student(String n, int m) { name = n; marks = m; }
        @Override public int compareTo(Student o) { return Integer.compare(o.marks, marks); } // high marks first
        @Override public String toString() { return name + ":" + marks; }
    }

    static void r17() {
        List<Student> s = new ArrayList<>(Arrays.asList(new Student("Ravi", 72), new Student("Asha", 91),
                new Student("Neha", 72), new Student("Dev", 55)));
        Collections.sort(s);                         // natural order (compareTo); stable
        System.out.println(s);
        s.sort(Comparator.comparing((Student x) -> x.name));
        System.out.println(s);
        s.sort(Comparator.comparingInt((Student x) -> x.marks).thenComparing(x -> x.name));
        System.out.println(s);
        s.sort(Comparator.comparingInt((Student x) -> x.marks).reversed().thenComparing(x -> x.name));
        System.out.println(s);
    }
    //@end

    //@run R18
    static void r18() {
        PriorityQueue<Integer> min = new PriorityQueue<>(Arrays.asList(5, 1, 8, 3));
        System.out.println("toString shows the heap array, not sorted: " + min);
        PriorityQueue<Integer> max = new PriorityQueue<>(Collections.reverseOrder());
        max.addAll(Arrays.asList(5, 1, 8, 3));
        StringBuilder sb = new StringBuilder();
        while (!min.isEmpty()) sb.append(min.poll()).append(' ');
        sb.append("| ");
        while (!max.isEmpty()) sb.append(max.poll()).append(' ');
        System.out.println(sb.toString().trim());
        Deque<Integer> stack = new ArrayDeque<>();
        stack.push(1); stack.push(2); stack.push(3);
        System.out.println("stack pop " + stack.pop() + ", peek " + stack.peek());
        Deque<Integer> queue = new ArrayDeque<>();
        queue.offer(1); queue.offer(2); queue.offer(3);
        System.out.println("queue poll " + queue.poll() + ", peek " + queue.peek());
        System.out.println("poll on empty -> " + new ArrayDeque<Integer>().poll());
        try { new ArrayDeque<Integer>().remove(); } catch (NoSuchElementException e) { System.out.println("remove() on empty throws"); }
        TreeSet<Integer> ts = new TreeSet<>(Arrays.asList(10, 5, 20, 15));
        System.out.println(ts + " floor(12)=" + ts.floor(12) + " higher(15)=" + ts.higher(15) + " first=" + ts.first());
    }
    //@end

    //@run R19
    static double sum(List<? extends Number> nums) {     // read from it: "producer extends"
        double s = 0;
        for (Number n : nums) s += n.doubleValue();
        return s;
    }

    static void addInts(List<? super Integer> out) {      // write to it: "consumer super"
        out.add(1);
        out.add(2);
    }

    static <T extends Comparable<T>> T maxOf(List<T> items) {   // bounded type parameter
        T best = items.get(0);
        for (T t : items) if (t.compareTo(best) > 0) best = t;
        return best;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    static void r19() {
        System.out.println(sum(Arrays.asList(1, 2, 3)) + " " + sum(Arrays.asList(1.5, 2.5)));
        List<Number> nums = new ArrayList<>();
        addInts(nums);
        System.out.println(nums);
        System.out.println(maxOf(Arrays.asList("pear", "apple", "zebra")) + " " + maxOf(Arrays.asList(3, 9, 4)));
        List<String> a = new ArrayList<>();
        List<Integer> b = new ArrayList<>();
        System.out.println(a.getClass() == b.getClass());     // true: type erasure
        List raw = a;
        raw.add(42);                                           // raw type: compiles, unsafe
        try {
            String s = a.get(0);
            System.out.println(s);
        } catch (ClassCastException e) {
            System.out.println("ClassCastException from heap pollution");
        }
    }
    //@end

    //@run R20
    static int unsafeCount = 0;
    static int syncCount = 0;

    static synchronized void syncIncrement() { syncCount++; }   // locks TheoryRun.class

    static void r20() throws InterruptedException {
        AtomicInteger atomic = new AtomicInteger();
        Runnable work = () -> {
            for (int i = 0; i < 100_000; i++) {
                unsafeCount++;                        // read-modify-write: a race
                syncIncrement();
                atomic.incrementAndGet();             // lock-free compare-and-swap
            }
        };
        Thread t1 = new Thread(work), t2 = new Thread(work);
        t1.start(); t2.start();                       // start(), not run()
        t1.join(); t2.join();                         // wait for both to finish
        System.out.println("synchronized: " + syncCount);
        System.out.println("atomic: " + atomic.get());
        System.out.println("plain int never above 200000: " + (unsafeCount <= 200_000)); // usually below
    }
    //@end

    //@run R21
    static void r21() throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(3);
        List<Callable<Integer>> tasks = new ArrayList<>();
        for (int i = 1; i <= 5; i++) { final int n = i; tasks.add(() -> n * n); }
        int total = 0;
        for (Future<Integer> f : pool.invokeAll(tasks)) total += f.get();   // get() blocks until done
        System.out.println("sum of squares = " + total);
        Future<String> slow = pool.submit(() -> { Thread.sleep(50); return "done"; });
        System.out.println("result " + slow.get(1, TimeUnit.SECONDS));
        pool.shutdown();                              // no new tasks; queued ones finish
        System.out.println("terminated: " + pool.awaitTermination(1, TimeUnit.SECONDS));
        CompletableFuture<Integer> price = CompletableFuture.supplyAsync(() -> 100);
        CompletableFuture<Integer> tax = CompletableFuture.supplyAsync(() -> 18);
        int bill = price.thenCombine(tax, (p, t) -> p + p * t / 100).thenApply(x -> x + 5).get();
        System.out.println("bill = " + bill);
        String recovered = CompletableFuture.<String>supplyAsync(() -> { throw new IllegalStateException("service down"); })
                .exceptionally(ex -> "fallback (" + ex.getCause().getMessage() + ")")
                .get();
        System.out.println(recovered);
    }
    //@end

    //@run R22
    static void r22() throws InterruptedException {
        BlockingQueue<Integer> q = new ArrayBlockingQueue<>(2);   // put() blocks when full
        Thread producer = new Thread(() -> {
            try {
                for (int i = 1; i <= 5; i++) q.put(i);
                q.put(-1);                                        // "poison pill": no more items
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        producer.start();
        StringBuilder got = new StringBuilder();
        while (true) {
            int x = q.take();                                     // take() blocks when empty
            if (x == -1) break;
            got.append(x).append(' ');
        }
        producer.join();
        System.out.println("consumed: " + got.toString().trim());
    }
    //@end

    //@run R23
    static class PingPong {
        private boolean pingTurn = true;
        synchronized void play(boolean isPing, int rounds) throws InterruptedException {
            for (int i = 0; i < rounds; i++) {
                while (pingTurn != isPing) wait();    // always wait() in a loop; releases the lock
                System.out.println(isPing ? "ping" : "pong");
                pingTurn = !pingTurn;
                notifyAll();                          // wake the other thread
            }
        }
    }

    static void r23() throws InterruptedException {
        PingPong game = new PingPong();
        Thread ping = new Thread(() -> { try { game.play(true, 3); } catch (InterruptedException e) { Thread.currentThread().interrupt(); } });
        Thread pong = new Thread(() -> { try { game.play(false, 3); } catch (InterruptedException e) { Thread.currentThread().interrupt(); } });
        pong.start(); ping.start();
        ping.join(); pong.join();
    }
    //@end

    //@run R24
    static void r24() {
        List<String> names = Arrays.asList("Asha", "Ravi", "Neha", "Karan", "Meera", "Arjun", "Ravi");
        System.out.println(names.stream().filter(n -> n.length() == 4).map(String::toUpperCase).collect(Collectors.toList()));
        System.out.println(names.stream().distinct().sorted().collect(Collectors.joining(", ", "[", "]")));
        System.out.println(names.stream()
                .sorted(Comparator.comparing(String::length).thenComparing(Comparator.reverseOrder()))
                .skip(1).limit(3).collect(Collectors.toList()));
        Map<Integer, List<String>> byLength = names.stream().collect(Collectors.groupingBy(String::length, TreeMap::new, Collectors.toList()));
        System.out.println(byLength);
        Map<Integer, Long> countByLength = names.stream().collect(Collectors.groupingBy(String::length, TreeMap::new, Collectors.counting()));
        System.out.println(countByLength);
        System.out.println(names.stream().collect(Collectors.partitioningBy(n -> n.startsWith("A"))));
        Map<String, Integer> lengths = names.stream().distinct().collect(Collectors.toMap(n -> n, String::length, (x, y) -> x, TreeMap::new));
        System.out.println(lengths);
        System.out.println(IntStream.rangeClosed(1, 5).map(x -> x * x).sum() + " " + IntStream.of(3, 1, 4).max().getAsInt()
                + " " + IntStream.range(0, 4).average().getAsDouble());
        System.out.println(Stream.of(1, 2, 3, 4).reduce(0, Integer::sum) + " " + Stream.of(1, 2, 3, 4).reduce(Integer::max).get());
        System.out.println(names.stream().anyMatch(n -> n.endsWith("a")) + " " + names.stream().allMatch(n -> n.length() > 3)
                + " " + names.stream().noneMatch(String::isEmpty) + " " + names.stream().filter(n -> n.startsWith("R")).count());
        System.out.println(Stream.of(Arrays.asList(1, 2), Arrays.asList(3), Arrays.asList(4, 5))
                .flatMap(List::stream).map(x -> x * 10).collect(Collectors.toList()));
        IntSummaryStatistics st = names.stream().mapToInt(String::length).summaryStatistics();
        System.out.println(st.getMin() + " " + st.getMax() + " " + st.getAverage() + " " + st.getCount());
    }
    //@end

    //@run R25
    static void r25() {
        Stream<Integer> pipeline = Stream.of(5, 2, 8, 1)
                .filter(x -> { System.out.println("filter " + x); return x > 1; })
                .map(x -> { System.out.println("map " + x); return x * 10; });
        System.out.println("nothing has run yet");
        System.out.println("first = " + pipeline.findFirst().get());   // one element at a time, stops early
        Stream<Integer> once = Arrays.asList(1, 2, 3).stream();
        System.out.println("count = " + once.count());
        try { once.count(); } catch (IllegalStateException e) { System.out.println("a stream can be used only once"); }
    }
    //@end

    //@run R26
    static void r26() {
        Map<Integer, String> users = new HashMap<>();
        users.put(1, "Asha");
        Optional<String> found = Optional.ofNullable(users.get(1));
        Optional<String> missing = Optional.ofNullable(users.get(2));
        System.out.println(found.isPresent() + " " + missing.isPresent());
        System.out.println(found.map(String::toUpperCase).orElse("unknown") + " " + missing.map(String::toUpperCase).orElse("unknown"));
        System.out.println(missing.orElseGet(() -> "computed default"));     // lazy, unlike orElse
        found.ifPresent(n -> System.out.println("hello " + n));
        System.out.println(found.filter(n -> n.startsWith("B")).isPresent());
        try { missing.get(); } catch (NoSuchElementException e) { System.out.println("get() on empty throws"); }
        try { missing.orElseThrow(() -> new IllegalArgumentException("user 2 not found")); }
        catch (IllegalArgumentException e) { System.out.println(e.getMessage()); }
        try { Optional.of(null); } catch (NullPointerException e) { System.out.println("Optional.of(null) throws; use ofNullable"); }
    }
    //@end

    //@run R27
    static void r27() {
        Predicate<Integer> even = x -> x % 2 == 0;
        Predicate<Integer> positive = x -> x > 0;
        System.out.println(even.and(positive).test(4) + " " + even.and(positive).test(-4) + " "
                + even.negate().test(3) + " " + even.or(positive).test(-3));
        Function<Integer, Integer> plus2 = x -> x + 2, times3 = x -> x * 3;
        System.out.println(plus2.andThen(times3).apply(1) + " " + plus2.compose(times3).apply(1)); // (1+2)*3 vs 1*3+2
        Supplier<List<String>> maker = ArrayList::new;        // constructor reference
        List<String> made = maker.get();
        made.add("x");
        Consumer<String> printer = System.out::println;       // method reference
        printer.accept("consumer got " + made);
        BiFunction<Integer, Integer, Integer> add = Integer::sum;
        UnaryOperator<String> shout = s -> s.toUpperCase() + "!";
        BinaryOperator<Integer> bigger = BinaryOperator.maxBy(Comparator.naturalOrder());
        System.out.println(add.apply(2, 3) + " " + shout.apply("hi") + " " + bigger.apply(4, 9));
        Runnable r = () -> System.out.println("Runnable is a functional interface too");
        r.run();
    }
    //@end

    //@run R28
    static void r28() {
        LocalDate interview = LocalDate.of(2026, 12, 11);
        System.out.println(interview.getDayOfWeek() + " " + interview.plusDays(38) + " leap year? " + interview.isLeapYear());
        LocalDate joining = LocalDate.of(2027, 1, 18);
        System.out.println(ChronoUnit.DAYS.between(interview, joining) + " days, " + Period.between(interview, joining));
        LocalDateTime start = LocalDateTime.of(2026, 12, 11, 9, 0);
        System.out.println(start.plusMinutes(75).format(DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", Locale.ENGLISH)));
        Duration d = Duration.ofMinutes(135);
        System.out.println(d.toHours() + "h " + d.toMinutes() % 60 + "m " + d);
        System.out.println(LocalDate.parse("2026-02-28").plusDays(1) + " " + LocalDate.parse("2028-02-28").plusDays(1));
        System.out.println(ZonedDateTime.of(start, ZoneId.of("Asia/Kolkata")).withZoneSameInstant(ZoneId.of("UTC")).toLocalTime() + " UTC");
    }
    //@end

    //@run R29
    static class Outer {
        private int secret = 7;
        static class StaticNested { int read(Outer o) { return o.secret; } }   // no Outer object needed
        class Inner { int read() { return secret; } }                          // belongs to an Outer object
        Runnable anonymous() {
            return new Runnable() {
                @Override public void run() { System.out.println("anonymous class: this is " + this.getClass().getName()); }
            };
        }
        Runnable lambda() {
            return () -> System.out.println("lambda: this is " + this.getClass().getSimpleName()); // the enclosing object
        }
    }

    static void r29() {
        Outer o = new Outer();
        System.out.println(new Outer.StaticNested().read(o));
        Outer.Inner in = o.new Inner();
        System.out.println(in.read());
        o.anonymous().run();
        o.lambda().run();
        int local = 10;                              // effectively final, so a lambda may capture it
        Runnable r = () -> System.out.println("captured " + local);
        r.run();
    }
    //@end

    //@run R30
    enum Level {
        LOW(1), MEDIUM(5), HIGH(10);
        private final int weight;
        Level(int w) { weight = w; }                 // enum constructors are implicitly private
        int weight() { return weight; }
        Level next() { return values()[(ordinal() + 1) % values().length]; }
    }

    static void r30() {
        StringBuilder sb = new StringBuilder();
        for (Level l : Level.values()) sb.append(l).append('(').append(l.ordinal()).append(',').append(l.weight()).append(") ");
        System.out.println(sb.toString().trim());
        Level l = Level.valueOf("MEDIUM");
        switch (l) {
            case LOW: System.out.println("relax"); break;
            case MEDIUM: System.out.println("medium, next is " + l.next()); break;
            default: System.out.println("alert");
        }
        System.out.println(Level.HIGH.compareTo(Level.LOW) + " " + (Level.valueOf("HIGH") == Level.HIGH));
        EnumMap<Level, String> action = new EnumMap<>(Level.class);
        action.put(Level.HIGH, "page on-call");
        action.put(Level.LOW, "log");
        System.out.println(action);                  // ordered by ordinal
        try { Level.valueOf("CRITICAL"); } catch (IllegalArgumentException e) { System.out.println("valueOf with an unknown name throws"); }
    }
    //@end

    //@run R31
    interface Greeter {
        default String hello() { return "Hello from Greeter"; }
        static String util() { return "static helper on the interface"; }
    }

    interface Welcomer {
        default String hello() { return "Hello from Welcomer"; }
    }

    static class Both implements Greeter, Welcomer {
        @Override public String hello() {            // required: two defaults clash
            return Greeter.super.hello() + " + " + Welcomer.super.hello();
        }
    }

    static class BaseGreeter { public String hello() { return "Hello from class BaseGreeter"; } }

    static class ClassWins extends BaseGreeter implements Greeter { }   // a class method beats a default

    static void r31() {
        System.out.println(new Both().hello());
        System.out.println(new ClassWins().hello());
        System.out.println(Greeter.util());
    }
    //@end

    //@run R32
    static abstract class Shape {
        private final String name;
        protected Shape(String name) {               // abstract classes can have constructors
            this.name = name;
            System.out.println("Shape constructor for " + name);
        }
        abstract double area();                      // no body: subclasses must implement
        String describe() { return name + " area " + String.format(Locale.ROOT, "%.2f", area()); }
    }

    static class Circle extends Shape {
        final double r;
        Circle(double r) { super("circle"); this.r = r; }
        @Override double area() { return Math.PI * r * r; }
    }

    static class Rect extends Shape {
        final double w, h;
        Rect(double w, double h) { super("rect"); this.w = w; this.h = h; }
        @Override double area() { return w * h; }
    }

    static void r32() {
        List<Shape> shapes = Arrays.asList(new Circle(1), new Rect(2, 3));
        for (Shape s : shapes) System.out.println(s.describe());   // describe() calls the right area()
    }
    //@end

    //@run R33
    static class Item implements Cloneable {
        String name;
        List<String> tags = new ArrayList<>();
        Item(String n) { name = n; }
        @Override public Item clone() {
            try { return (Item) super.clone(); }     // shallow: copies the reference to tags
            catch (CloneNotSupportedException e) { throw new AssertionError(e); }
        }
        Item deepCopy() { Item c = new Item(name); c.tags = new ArrayList<>(tags); return c; }
    }

    static void r33() {
        Item a = new Item("pen");
        a.tags.add("blue");
        Item shallow = a.clone(), deep = a.deepCopy();
        a.tags.add("cheap");
        shallow.name = "pencil";
        System.out.println(a.name + " " + a.tags);
        System.out.println(shallow.name + " " + shallow.tags + " same list? " + (shallow.tags == a.tags));
        System.out.println(deep.name + " " + deep.tags);
        int[][] grid = {{1, 2}, {3, 4}};
        int[][] copy = grid.clone();                 // copies the outer array only
        copy[0][0] = 99;
        System.out.println(grid[0][0]);
    }
    //@end

    //@run R34
    static class Counter {
        static int created = 0;                      // one copy shared by every object
        final int id;                                // assigned once per object
        Counter() { id = ++created; }
    }

    static void r34() {
        new Counter();
        new Counter();
        Counter c = new Counter();
        System.out.println("created " + Counter.created + ", last id " + c.id);
        final List<String> list = new ArrayList<>();
        list.add("allowed");                         // the object can still change
        // list = new ArrayList<>();                 // compile error: the reference is final
        System.out.println(list);
        final int[] arr = {1, 2};
        arr[0] = 5;
        System.out.println(Arrays.toString(arr));
    }
    //@end

    //@run R35
    static class User implements Serializable {
        private static final long serialVersionUID = 1L;
        String name;
        transient String password;                   // not written to the stream
        int age;
        User(String n, String p, int a) { name = n; password = p; age = a; }
    }

    static void r35() throws Exception {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(new User("asha", "s3cret", 24));
        }
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            User u = (User) in.readObject();
            System.out.println(u.name + " " + u.password + " " + u.age);
        }
    }
    //@end

    //@run R36
    @Retention(RetentionPolicy.RUNTIME)              // keep it in the class file, visible to reflection
    @Target(ElementType.METHOD)
    @interface Route {
        String value();
        String method() default "GET";
    }

    static class StudentController {
        @Route("/students") public String list() { return "all students"; }
        @Route(value = "/students", method = "POST") public String create() { return "created"; }
        public String helper() { return "not a route"; }
    }

    static void r36() throws Exception {
        List<String> routes = new ArrayList<>();
        for (Method m : StudentController.class.getDeclaredMethods()) {
            Route r = m.getAnnotation(Route.class);
            if (r != null) routes.add(r.method() + " " + r.value() + " -> " + m.getName() + "() = " + m.invoke(new StudentController()));
        }
        Collections.sort(routes);                    // getDeclaredMethods() has no fixed order
        for (String r : routes) System.out.println(r);
    }
    //@end

    //@run R37
    interface PaymentService { String pay(int amount); }

    static class RealPaymentService implements PaymentService {
        @Override public String pay(int amount) {
            System.out.println("  charging " + amount);
            return "paid " + amount;
        }
    }

    static void r37() {
        PaymentService target = new RealPaymentService();
        PaymentService proxy = (PaymentService) Proxy.newProxyInstance(
                PaymentService.class.getClassLoader(),
                new Class<?>[]{PaymentService.class},
                (p, method, args) -> {
                    System.out.println("begin transaction");          // like a "before" advice
                    try {
                        Object result = method.invoke(target, args);
                        System.out.println("commit");                  // "after returning"
                        return result;
                    } catch (InvocationTargetException e) {
                        System.out.println("rollback");                // "after throwing"
                        throw e.getCause();
                    }
                });
        System.out.println(proxy.pay(500));
        System.out.println("proxy class: " + proxy.getClass().getSimpleName().startsWith("$Proxy"));
    }
    //@end

    //@run P01
    static class Pizza {
        private final String size;
        private final boolean cheese;
        private final List<String> toppings;
        private Pizza(Builder b) { size = b.size; cheese = b.cheese; toppings = new ArrayList<>(b.toppings); }
        static Builder builder(String size) { return new Builder(size); }
        @Override public String toString() { return size + (cheese ? " + cheese " : " ") + toppings; }

        static class Builder {
            private final String size;               // required
            private boolean cheese;                  // optional
            private final List<String> toppings = new ArrayList<>();
            private Builder(String size) { this.size = size; }
            Builder cheese() { cheese = true; return this; }
            Builder topping(String t) { toppings.add(t); return this; }
            Pizza build() { return new Pizza(this); }   // validate here if needed
        }
    }

    static void p01() {
        Pizza p = Pizza.builder("large").cheese().topping("olive").topping("corn").build();
        System.out.println(p);
        System.out.println(Pizza.builder("small").build());
    }
    //@end

    //@run P02
    interface TemperatureSensor { double celsius(); }

    static class FahrenheitThermometer {             // an existing class we can't change
        double readF() { return 98.6; }
    }

    static class FahrenheitAdapter implements TemperatureSensor {
        private final FahrenheitThermometer t;
        FahrenheitAdapter(FahrenheitThermometer t) { this.t = t; }
        @Override public double celsius() { return (t.readF() - 32) * 5 / 9; }
    }

    static void p02() {
        TemperatureSensor s = new FahrenheitAdapter(new FahrenheitThermometer());
        System.out.println(String.format(Locale.ROOT, "%.1f C", s.celsius()));
    }
    //@end

    //@run P03
    interface Coffee { double cost(); String desc(); }

    static class Espresso implements Coffee {
        @Override public double cost() { return 100; }
        @Override public String desc() { return "espresso"; }
    }

    static abstract class CoffeeDecorator implements Coffee {
        protected final Coffee inner;                // wraps another Coffee
        CoffeeDecorator(Coffee c) { inner = c; }
    }

    static class Milk extends CoffeeDecorator {
        Milk(Coffee c) { super(c); }
        @Override public double cost() { return inner.cost() + 20; }
        @Override public String desc() { return inner.desc() + " + milk"; }
    }

    static class Caramel extends CoffeeDecorator {
        Caramel(Coffee c) { super(c); }
        @Override public double cost() { return inner.cost() + 35; }
        @Override public String desc() { return inner.desc() + " + caramel"; }
    }

    static void p03() {
        Coffee order = new Caramel(new Milk(new Espresso()));
        System.out.println(order.desc() + " = Rs " + order.cost());
    }
    //@end

    //@run P04
    interface OrderListener { void onOrderPlaced(String orderId); }

    static class OrderService {
        private final List<OrderListener> listeners = new ArrayList<>();
        void subscribe(OrderListener l) { listeners.add(l); }
        void placeOrder(String id) {
            System.out.println("order " + id + " saved");
            for (OrderListener l : listeners) l.onOrderPlaced(id);   // notify every subscriber
        }
    }

    static void p04() {
        OrderService service = new OrderService();
        service.subscribe(id -> System.out.println("  email: confirmation for " + id));
        service.subscribe(id -> System.out.println("  inventory: reserve stock for " + id));
        service.placeOrder("A101");
    }
    //@end

    //@run P05
    static abstract class ReportGenerator {
        final String generate() {                    // the fixed algorithm; final so steps stay in order
            return header() + " | " + body() + " | " + footer();
        }
        String header() { return "HEADER"; }         // default step
        abstract String body();                      // step every subclass must supply
        String footer() { return "FOOTER"; }         // hook a subclass may override
    }

    static class SalesReport extends ReportGenerator {
        @Override String body() { return "sales=7500"; }
    }

    static class HrReport extends ReportGenerator {
        @Override String body() { return "headcount=10"; }
        @Override String footer() { return "CONFIDENTIAL"; }
    }

    static void p05() {
        System.out.println(new SalesReport().generate());
        System.out.println(new HrReport().generate());
    }
    //@end

    //@run P06
    interface DiscountStrategy { double apply(double amount); }

    static final Map<String, DiscountStrategy> STRATEGIES = new LinkedHashMap<>();
    static {
        STRATEGIES.put("NONE", amt -> amt);
        STRATEGIES.put("FESTIVE_10", amt -> amt * 0.9);
        STRATEGIES.put("FLAT_200", amt -> Math.max(0, amt - 200));
    }

    static double checkout(double amount, String code) {    // no if/else chain to edit
        return STRATEGIES.getOrDefault(code, STRATEGIES.get("NONE")).apply(amount);
    }

    static void p06() {
        for (String code : Arrays.asList("NONE", "FESTIVE_10", "FLAT_200", "UNKNOWN"))
            System.out.println(code + " -> " + checkout(1000, code));
    }
    //@end

    //@run P07
    interface Filter { void doFilter(Map<String, String> request, FilterChain chain); }

    static class FilterChain {
        private final List<Filter> filters;
        private final Runnable controller;
        private int pos = 0;
        FilterChain(List<Filter> filters, Runnable controller) { this.filters = filters; this.controller = controller; }
        void proceed(Map<String, String> request) {
            if (pos < filters.size()) filters.get(pos++).doFilter(request, this);
            else controller.run();                   // end of the chain
        }
    }

    static void p07() {
        Filter logging = (req, chain) -> { System.out.println("log " + req.get("path")); chain.proceed(req); };
        Filter auth = (req, chain) -> {
            if (req.containsKey("token")) chain.proceed(req);
            else System.out.println("401 Unauthorized, chain stops");
        };
        List<Filter> filters = Arrays.asList(logging, auth);
        Map<String, String> ok = new HashMap<>();
        ok.put("path", "/orders");
        ok.put("token", "abc");
        new FilterChain(filters, () -> System.out.println("controller handles /orders")).proceed(ok);
        Map<String, String> noToken = new HashMap<>();
        noToken.put("path", "/orders");
        new FilterChain(filters, () -> System.out.println("controller handles /orders")).proceed(noToken);
    }
    //@end

    // ------------------------------------------------------------------ runner
    public static void main(String[] args) throws Exception {
        PrintStream real = System.out;
        List<Method> methods = new ArrayList<>();
        for (Method m : TheoryRun.class.getDeclaredMethods())
            if (m.getName().matches("[rp]\\d\\d") && m.getParameterCount() == 0) methods.add(m);
        methods.sort(Comparator.comparing(Method::getName));
        for (Method m : methods) {
            ByteArrayOutputStream buf = new ByteArrayOutputStream();
            System.setOut(new PrintStream(buf, true, "UTF-8"));
            try {
                m.invoke(null);
            } catch (InvocationTargetException e) {
                System.setOut(real);
                real.println("@@FAIL " + m.getName());
                e.getCause().printStackTrace(real);
                System.exit(1);
            }
            System.setOut(real);
            real.println("@@" + m.getName().toUpperCase());
            real.print(buf.toString("UTF-8"));
        }
        real.println("@@END");
    }
}
