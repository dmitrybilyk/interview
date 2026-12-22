package com.conduct.interview._1_bases.java_versions.java11._1_string_methods;

import java.util.stream.Collectors;

public class StringMethodsDemo {

    public static void main(String[] args) {
        System.out.println("   ".isEmpty() + " " + "   ".isBlank());          // false true

        String unicodeSpaces = "\u2000 hi \u2000";
        System.out.println("[" + unicodeSpaces.trim() + "]");                 // [  hi  ] trim misses \u2000
        System.out.println("[" + unicodeSpaces.strip() + "]");                // [hi]
        System.out.println("[" + "  hi  ".stripLeading() + "]");              // [hi  ]
        System.out.println("[" + "  hi  ".stripTrailing() + "]");             // [  hi]

        String text = "line1\nline2\r\n\nline4";
        System.out.println(text.lines().count());                             // 4
        System.out.println(text.lines().filter(l -> !l.isBlank()).collect(Collectors.toList())); // [line1, line2, line4]

        System.out.println("ab".repeat(3));                                   // ababab
        System.out.println("-".repeat(20));
    }
}
