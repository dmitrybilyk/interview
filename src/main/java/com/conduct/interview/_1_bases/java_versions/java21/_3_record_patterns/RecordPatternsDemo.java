package com.conduct.interview._1_bases.java_versions.java21._3_record_patterns;

public class RecordPatternsDemo {

    record Point(int x, int y) {}
    record Line(Point from, Point to) {}

    // a tiny expression tree: sealed + records + nested patterns
    sealed interface Expr permits Num, Add, Mul, Neg {}
    record Num(int value) implements Expr {}
    record Add(Expr left, Expr right) implements Expr {}
    record Mul(Expr left, Expr right) implements Expr {}
    record Neg(Expr expr) implements Expr {}

    static int eval(Expr e) {
        return switch (e) {
            case Num(int v) -> v;
            case Add(Expr l, Expr r) -> eval(l) + eval(r);
            case Mul(Num(int a), Num(int b)) -> a * b;      // nested: both sides are numbers
            case Mul(Expr l, Expr r) -> eval(l) * eval(r);
            case Neg(Neg(Expr inner)) -> eval(inner);       // --x = x
            case Neg(Expr inner) -> -eval(inner);
        };
    }

    static String show(Expr e) {
        return switch (e) {
            case Num(var v) -> String.valueOf(v);
            case Add(var l, var r) -> "(" + show(l) + " + " + show(r) + ")";
            case Mul(var l, var r) -> show(l) + " * " + show(r);
            case Neg(var inner) -> "-" + show(inner);
        };
    }

    public static void main(String[] args) {
        Object obj = new Point(3, 4);
        if (obj instanceof Point(int x, int y)) {
            System.out.println("x + y = " + (x + y));          // 7
        }

        Object line = new Line(new Point(0, 0), new Point(5, 5));
        if (line instanceof Line(Point(var x1, var y1), Point(var x2, var y2)) && x1 == y1 && x2 == y2) {
            System.out.println("diagonal line to " + x2);      // diagonal line to 5
        }

        Expr expr = new Add(new Num(2), new Mul(new Num(3), new Neg(new Neg(new Num(4)))));
        System.out.println(show(expr) + " = " + eval(expr));   // (2 + 3 * --4) = 14
    }
}
