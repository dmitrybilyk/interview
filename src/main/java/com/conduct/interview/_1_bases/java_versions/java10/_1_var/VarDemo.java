package com.conduct.interview._1_bases.java_versions.java10._1_var;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class VarDemo {

    public static void main(String[] args) {
        var names = new ArrayList<String>();     // ArrayList<String>
        names.add("Anna");
        // names.add(42);                        // compile error: still statically typed

        var scores = new HashMap<String, List<Integer>>();
        scores.put("Anna", List.of(90, 85));
        for (var entry : scores.entrySet()) {    // Map.Entry<String, List<Integer>>
            System.out.println(entry.getKey() + " -> " + entry.getValue());
        }

        for (var i = 0; i < 3; i++) {
            System.out.print(i + " ");
        }
        System.out.println();

        var oops = new ArrayList<>();            // ArrayList<Object>: diamond + var = Object
        oops.add(1);
        oops.add("mixed");
        System.out.println("diamond + var: " + oops);

        int var = 5;                             // still legal: var is not a keyword
        System.out.println("var as a name: " + var);

        // var x;                 // no initializer
        // var y = null;          // can't infer
        // var f = () -> 1;       // lambda needs a target type
    }
}
