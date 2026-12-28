package com.conduct.interview._25_coding._18_java_streams.to_map;

import java.util.*;
import java.util.stream.Collectors;

// Collectors.toMap і пастка з дублікатами ключів
// Без merge-функції однаковий ключ кидає IllegalStateException
public class ToMapExample {
    record User(int id, String name) {}

    static Map<Integer, String> strict(List<User> users) {
        return users.stream().collect(Collectors.toMap(User::id, User::name));
    }

    static Map<Integer, String> keepLast(List<User> users) {
        return users.stream().collect(Collectors.toMap(User::id, User::name, (oldName, newName) -> newName));
        // третій аргумент вирішує конфлікт: тут перемагає останнє значення
    }

    public static void main(String[] args) {
        List<User> users = List.of(new User(1, "Anna"), new User(2, "Bob"), new User(1, "Alice"));

        System.out.println(keepLast(users)); // {1=Alice, 2=Bob}
        try {
            strict(users);
        } catch (IllegalStateException e) {
            System.out.println(e.getMessage()); // Duplicate key 1 (attempted merging values Anna and Alice)
        }
    }
}
