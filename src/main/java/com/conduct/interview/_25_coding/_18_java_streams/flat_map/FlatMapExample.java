package com.conduct.interview._25_coding._18_java_streams.flat_map;

import java.util.*;

// map проти flatMap
// map:     один елемент -> один елемент (список списків лишається списком списків)
// flatMap: один елемент -> стрім елементів, усі стріми "сплющуються" в один
public class FlatMapExample {
    record Order(String customer, List<String> items) {}

    static List<String> uniqueItems(List<Order> orders) {
        return orders.stream()
                .flatMap(o -> o.items().stream())
                .distinct()
                .sorted()
                .toList();
    }

    public static void main(String[] args) {
        List<Order> orders = List.of(
                new Order("Anna", List.of("pen", "book")),
                new Order("Bob", List.of("book", "lamp")));

        System.out.println(orders.stream().map(Order::items).toList()); // [[pen, book], [book, lamp]]
        System.out.println(uniqueItems(orders));                        // [book, lamp, pen]
    }
}
