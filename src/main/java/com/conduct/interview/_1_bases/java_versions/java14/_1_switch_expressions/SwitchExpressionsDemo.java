package com.conduct.interview._1_bases.java_versions.java14._1_switch_expressions;

import java.time.DayOfWeek;

public class SwitchExpressionsDemo {

    enum Size { S, M, L, XL }

    static String oldStyle(DayOfWeek day) {
        String type;
        switch (day) {
            case SATURDAY:
            case SUNDAY:
                type = "weekend";
                break;            // forget this and it falls through
            default:
                type = "weekday";
        }
        return type;
    }

    static String newStyle(DayOfWeek day) {
        return switch (day) {
            case SATURDAY, SUNDAY -> "weekend";
            case FRIDAY -> {
                String mood = "almost";
                yield mood + " weekend";          // block: yield returns the value
            }
            default -> "weekday";
        };
    }

    // exhaustive: no default needed because every enum value is covered
    static int price(Size size) {
        return switch (size) {
            case S -> 10;
            case M -> 12;
            case L -> 14;
            case XL -> 16;
            // remove one case: compile error "does not cover all possible input values"
        };
    }

    public static void main(String[] args) {
        System.out.println(oldStyle(DayOfWeek.SUNDAY));     // weekend
        System.out.println(newStyle(DayOfWeek.SUNDAY));     // weekend
        System.out.println(newStyle(DayOfWeek.FRIDAY));     // almost weekend
        System.out.println(newStyle(DayOfWeek.TUESDAY));    // weekday
        System.out.println(price(Size.XL));                 // 16

        // works with strings and ints too
        int code = 404;
        String status = switch (code) {
            case 200, 201 -> "ok";
            case 404 -> "not found";
            default -> "other";
        };
        System.out.println(status);                         // not found
    }
}
