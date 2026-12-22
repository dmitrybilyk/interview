package com.conduct.interview._1_bases.java_versions.java8._3_optional;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class OptionalDemo {

    static class Address {
        private final String city;
        Address(String city) { this.city = city; }
        String getCity() { return city; }
    }

    static class User {
        private final String name;
        private final Address address; // may be null
        User(String name, Address address) { this.name = name; this.address = address; }
        String getName() { return name; }
        Address getAddress() { return address; }
        // returns Optional so callers can chain it with flatMap
        Optional<Address> address() { return Optional.ofNullable(address); }
    }

    private static final Map<Long, User> users = new HashMap<>();

    static {
        users.put(1L, new User("Anna", new Address("Kyiv")));
        users.put(2L, new User("Bob", null));
    }

    static Optional<User> findById(long id) {
        return Optional.ofNullable(users.get(id));
    }

    static String expensiveDefault() {
        System.out.print("(expensiveDefault called) ");
        return "default";
    }

    public static void main(String[] args) {
        // map: chain through getters that may return null
        for (long id = 1; id <= 3; id++) {
            String city = findById(id)
                    .map(User::getAddress)
                    .map(Address::getCity)
                    .orElse("unknown");
            System.out.println("user " + id + " city: " + city); // Kyiv, unknown, unknown
        }

        // flatMap: the function already returns an Optional
        Optional<String> city = findById(1).flatMap(User::address).map(Address::getCity);
        System.out.println("flatMap: " + city.orElse("?"));    // Kyiv

        // filter
        System.out.println(findById(1).filter(u -> u.getName().startsWith("A")).isPresent()); // true

        // orElse vs orElseGet: orElse ALWAYS evaluates its argument
        Optional<String> present = Optional.of("value");
        System.out.println(present.orElse(expensiveDefault()));        // prints "(expensiveDefault called) value"
        System.out.println(present.orElseGet(OptionalDemo::expensiveDefault)); // value, no call

        // ifPresent
        findById(2).ifPresent(u -> System.out.println("found " + u.getName()));

        // orElseThrow
        try {
            findById(99).orElseThrow(() -> new IllegalArgumentException("user 99 not found"));
        } catch (IllegalArgumentException e) {
            System.out.println("exception: " + e.getMessage());
        }

        // of(null) throws NPE, use ofNullable when null is possible
        try {
            Optional.of(null);
        } catch (NullPointerException e) {
            System.out.println("Optional.of(null) -> NPE");
        }
    }
}
