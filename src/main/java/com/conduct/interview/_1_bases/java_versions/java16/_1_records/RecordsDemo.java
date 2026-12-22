package com.conduct.interview._1_bases.java_versions.java16._1_records;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class RecordsDemo {

    record Point(int x, int y) {
        static final Point ORIGIN = new Point(0, 0);     // static fields are fine

        double distanceToOrigin() {                      // extra methods are fine
            return Math.sqrt(x * x + y * y);
        }
    }

    record Range(int from, int to) {
        Range {                                          // compact constructor: validation
            if (from > to) throw new IllegalArgumentException("from > to: " + from + " > " + to);
        }

        static Range of(int a, int b) { return new Range(Math.min(a, b), Math.max(a, b)); }
    }

    record Team(String name, List<String> members) {
        Team {
            members = List.copyOf(members);              // defensive copy: deep immutability
        }
    }

    public static void main(String[] args) {
        Point p = new Point(3, 4);
        System.out.println(p);                           // Point[x=3, y=4]
        System.out.println(p.x() + ", " + p.y());        // 3, 4 (not getX)
        System.out.println(p.distanceToOrigin());        // 5.0
        System.out.println(p.equals(new Point(3, 4)));   // true: compared by value

        Set<Point> set = new HashSet<>(List.of(p, new Point(3, 4), Point.ORIGIN));
        System.out.println("set size: " + set.size());   // 2 (hashCode/equals work)

        System.out.println(Range.of(9, 2));              // Range[from=2, to=9]
        try {
            new Range(5, 1);
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());          // from > to: 5 > 1
        }

        List<String> members = new ArrayList<>(List.of("Anna"));
        Team team = new Team("core", members);
        members.add("Bob");                              // doesn't affect the record
        System.out.println(team);                        // Team[name=core, members=[Anna]]

        // local record: handy for intermediate results inside a method
        record NameLength(String name, int length) {}
        List.of("Anna", "Christopher").stream()
                .map(n -> new NameLength(n, n.length()))
                .forEach(System.out::println);           // NameLength[name=Anna, length=4] ...
    }
}
