import java.io.*;
import java.lang.reflect.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.*;

/**
 * Java 9-21 features for the theory companion. Compiled with --release 21.
 * Same markers and runner format as TheoryRun.java.
 */
public class TheoryModern {

    //@run M01
    record Money(String currency, long paise) {
        Money {                                       // compact constructor: validation
            if (paise < 0) throw new IllegalArgumentException("negative amount");
            currency = currency.toUpperCase();
        }
        Money plus(Money o) { return new Money(currency, paise + o.paise); }
    }

    static void m01() {
        Money a = new Money("inr", 15000), b = new Money("INR", 15000);
        System.out.println(a);                        // generated toString
        System.out.println(a.equals(b) + " " + (a.hashCode() == b.hashCode()) + " " + a.paise());
        System.out.println(a.plus(b));
        try { new Money("INR", -1); } catch (IllegalArgumentException e) { System.out.println("rejected: " + e.getMessage()); }
    }
    //@end

    //@run M02
    sealed interface Shape permits Circle, Square, Rect {}
    record Circle(double r) implements Shape {}
    record Square(double side) implements Shape {}
    record Rect(double w, double h) implements Shape {}

    static double area(Shape s) {
        return switch (s) {                           // exhaustive: no default needed for a sealed type
            case Circle c -> Math.PI * c.r() * c.r();
            case Square sq -> sq.side() * sq.side();
            case Rect(double w, double h) -> w * h;   // record pattern (Java 21)
        };
    }

    static String classify(Object o) {
        return switch (o) {
            case null -> "null";
            case Integer i when i > 100 -> "big int " + i;   // guarded pattern
            case Integer i -> "int " + i;
            case String str -> "string of length " + str.length();
            default -> "something else";
        };
    }

    static void m02() {
        for (Shape s : List.of(new Circle(1), new Square(2), new Rect(2, 5)))
            System.out.printf(Locale.ROOT, "%s -> %.2f%n", s, area(s));
        for (Object o : Arrays.asList(5, 500, "hello", 2.5, null)) System.out.println(classify(o));
    }
    //@end

    //@run M03
    static void m03() {
        String day = "SAT";
        int hours = switch (day) {                    // switch expression, no fall-through
            case "SAT", "SUN" -> 0;
            case "FRI" -> { int h = 6; yield h; }    // yield returns a value from a block
            default -> 8;
        };
        System.out.println(hours);
        Object o = "Infosys";
        if (o instanceof String s && s.length() > 3)  // pattern matching for instanceof
            System.out.println(s.toLowerCase());
        String json = """
                {
                  "name": "Purvam",
                  "role": "SP"
                }""";                                 // text block
        System.out.println(json);
        var list = new ArrayList<String>();           // var: local type inference
        list.add("var works for locals");
        System.out.println(list.get(0));
    }
    //@end

    //@run M04
    static void m04() {
        List<Integer> nums = List.of(3, 1, 2);        // immutable factory (Java 9)
        try { nums.add(4); } catch (UnsupportedOperationException e) { System.out.println("List.of is immutable"); }
        try { List.of(1, null); } catch (NullPointerException e) { System.out.println("List.of rejects null"); }
        System.out.println(Map.of("a", 1).get("a") + " " + Set.of("x").contains("x"));
        System.out.println(nums.stream().sorted().toList());                     // Java 16
        System.out.println(Stream.iterate(1, x -> x <= 100, x -> x * 3).toList());
        System.out.println(Stream.of(1, 2, 3, 10, 4).takeWhile(x -> x < 5).toList()
                + " " + Stream.of(1, 2, 3, 10, 4).dropWhile(x -> x < 5).toList());
        System.out.println("  padded ".strip() + "|" + "ab".repeat(3) + "|" + "   ".isBlank() + "|" + "a\nb\nc".lines().count());
        List<String> seq = new ArrayList<>(List.of("first", "middle", "last"));
        System.out.println(seq.getFirst() + " " + seq.getLast() + " " + seq.reversed());   // Java 21
    }
    //@end

    //@run M05
    static void m05() throws Exception {
        long start = System.nanoTime();
        try (ExecutorService ex = Executors.newVirtualThreadPerTaskExecutor()) {   // Java 21
            List<Future<Integer>> fs = new ArrayList<>();
            for (int i = 0; i < 10_000; i++) {
                final int n = i;
                fs.add(ex.submit(() -> { Thread.sleep(100); return n % 2; }));   // blocking is cheap
            }
            int odd = 0;
            for (Future<Integer> f : fs) odd += f.get();
            System.out.println("10,000 tasks that each sleep 100 ms, odd = " + odd);
        }                                             // close() waits for all tasks
        long ms = (System.nanoTime() - start) / 1_000_000;
        System.out.println("finished in under 5 seconds: " + (ms < 5000));
        Thread vt = Thread.ofVirtual().unstarted(() -> {});
        System.out.println("isVirtual = " + vt.isVirtual());
    }
    //@end

    public static void main(String[] args) throws Exception {
        PrintStream real = System.out;
        List<Method> methods = new ArrayList<>();
        for (Method m : TheoryModern.class.getDeclaredMethods())
            if (m.getName().matches("m\\d\\d") && m.getParameterCount() == 0) methods.add(m);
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
