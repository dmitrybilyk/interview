package com.conduct.interview._1_bases.java_versions.java21._2_switch_pattern_matching;

public class SwitchPatternDemo {

    sealed interface Shape permits Circle, Square, Rectangle {}
    record Circle(double radius) implements Shape {}
    record Square(double side) implements Shape {}
    record Rectangle(double width, double height) implements Shape {}

    static String describe(Object o) {
        return switch (o) {
            case null -> "null!";
            case Integer i when i > 100 -> "big int " + i;   // specific first
            case Integer i -> "int " + i;
            case String s when s.isBlank() -> "blank string";
            case String s -> "string of length " + s.length();
            case int[] arr -> "int array of " + arr.length;
            default -> "other: " + o.getClass().getSimpleName();
        };
    }

    // sealed type: exhaustive without default
    static double area(Shape shape) {
        return switch (shape) {
            case Circle c -> Math.PI * c.radius() * c.radius();
            case Square s -> s.side() * s.side();
            case Rectangle r -> r.width() * r.height();
        };
    }

    public static void main(String[] args) {
        System.out.println(describe(null));          // null!
        System.out.println(describe(500));           // big int 500
        System.out.println(describe(5));             // int 5
        System.out.println(describe("  "));          // blank string
        System.out.println(describe("hello"));       // string of length 5
        System.out.println(describe(new int[3]));    // int array of 3
        System.out.println(describe(2.5));           // other: Double

        System.out.printf("%.2f%n", area(new Circle(1)));        // 3.14
        System.out.println(area(new Square(3)));                 // 9.0
        System.out.println(area(new Rectangle(2, 5)));           // 10.0
    }
}
