package com.conduct.interview._1_bases.java_versions.java16._2_pattern_matching_instanceof;

import java.util.List;

public class InstanceofPatternDemo {

    static String describe(Object obj) {
        if (obj instanceof String s && !s.isEmpty()) {
            return "String of length " + s.length();
        } else if (obj instanceof Integer i) {
            return "Integer, doubled = " + (i * 2);
        } else if (obj instanceof List<?> list) {
            return "List with " + list.size() + " elements";
        }
        return "something else: " + obj;
    }

    static int length(Object obj) {
        if (!(obj instanceof String s)) {
            return -1;
        }
        return s.length(); // s is in scope here: the check above guarantees it
    }

    static final class Money {
        final long cents;
        Money(long cents) { this.cents = cents; }

        @Override
        public boolean equals(Object o) {
            return o instanceof Money m && cents == m.cents; // one line equals
        }

        @Override
        public int hashCode() { return Long.hashCode(cents); }
    }

    public static void main(String[] args) {
        System.out.println(describe("hello"));        // String of length 5
        System.out.println(describe(21));             // Integer, doubled = 42
        System.out.println(describe(List.of(1, 2)));  // List with 2 elements
        System.out.println(describe(3.14));           // something else: 3.14
        System.out.println(length("abc") + " " + length(5)); // 3 -1
        System.out.println(new Money(100).equals(new Money(100))); // true
    }
}
