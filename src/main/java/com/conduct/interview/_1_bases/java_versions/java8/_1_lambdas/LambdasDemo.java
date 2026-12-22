package com.conduct.interview._1_bases.java_versions.java8._1_lambdas;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.BinaryOperator;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

public class LambdasDemo {

    // our own functional interface
    @FunctionalInterface
    interface Calculator {
        int calc(int a, int b);

        default Calculator twice() { // default methods are allowed
            return (a, b) -> calc(a, b) * 2;
        }
    }

    public static void main(String[] args) {
        // --- own functional interface
        Calculator plus = (a, b) -> a + b;
        System.out.println("plus: " + plus.calc(2, 3));               // 5
        System.out.println("plus twice: " + plus.twice().calc(2, 3)); // 10

        // --- the standard ones
        Function<String, Integer> length = s -> s.length();
        BiFunction<Integer, Integer, Integer> multiply = (a, b) -> a * b;
        UnaryOperator<String> upper = s -> s.toUpperCase();
        BinaryOperator<Integer> sum = Integer::sum;
        Predicate<String> isEmpty = s -> s.isEmpty();
        Consumer<String> print = System.out::println;
        Supplier<List<String>> newList = ArrayList::new;

        System.out.println(length.apply("java"));     // 4
        System.out.println(multiply.apply(3, 4));     // 12
        System.out.println(upper.apply("hi"));        // HI
        System.out.println(sum.apply(1, 2));          // 3
        System.out.println(isEmpty.test(""));         // true
        print.accept("printed by Consumer");
        System.out.println(newList.get());            // []

        // --- composition
        Function<Integer, Integer> plus1 = x -> x + 1;
        Function<Integer, Integer> times2 = x -> x * 2;
        System.out.println("andThen: " + plus1.andThen(times2).apply(5)); // (5+1)*2 = 12
        System.out.println("compose: " + plus1.compose(times2).apply(5)); // 5*2+1 = 11

        Predicate<String> notEmpty = isEmpty.negate();
        Predicate<String> startsWithJ = s -> s.startsWith("J");
        System.out.println(notEmpty.and(startsWithJ).test("Java"));      // true

        // --- method references: 4 kinds
        Function<String, Integer> parse = Integer::parseInt;              // static
        Consumer<Object> out = System.out::println;                       // method of an object
        Function<String, String> trim = String::trim;                     // method of the argument
        Supplier<StringBuilder> sb = StringBuilder::new;                  // constructor
        out.accept(parse.apply("42") + 1);                                // 43
        out.accept("[" + trim.apply("  x  ") + "]");                      // [x]
        out.accept(sb.get().append("built").toString());

        // --- sorting is where lambdas are used every day
        List<String> names = new ArrayList<>(Arrays.asList("Bob", "alice", "Christopher", "Dan"));
        names.sort(Comparator.comparing(String::length).thenComparing(String.CASE_INSENSITIVE_ORDER));
        System.out.println(names); // [Bob, Dan, alice, Christopher]
        names.sort(Comparator.comparing(String::length).reversed());
        System.out.println(names); // [Christopher, alice, Bob, Dan]

        // --- effectively final
        String prefix = "> ";   // never changed, so the lambda may use it
        names.forEach(n -> System.out.println(prefix + n));
        // prefix = "x";        // uncomment: the lambda above stops compiling
    }
}
