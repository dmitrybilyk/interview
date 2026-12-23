package com.conduct.interview._1_bases.java_versions.java8._3_optional;

import java.util.Optional;

public class OptionalsCheck {
    public static void main(String[] args) {
        String s = "value";
//        Optional.of(s);

        Optional<String> r = Optional.ofNullable(s);
        System.out.println(r);

        System.out.println(r.orElse(getString()));
        System.out.println(r.orElseGet(OptionalsCheck::getString));
    }

    static String getString() {
        System.out.println("something");
        return "Abdul";
    }
}
