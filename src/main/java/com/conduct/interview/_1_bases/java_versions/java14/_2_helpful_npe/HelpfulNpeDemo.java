package com.conduct.interview._1_bases.java_versions.java14._2_helpful_npe;

public class HelpfulNpeDemo {

    static class Address {
        String city;
        String getCity() { return city; }
    }

    static class User {
        Address address; // null
        Address getAddress() { return address; }
    }

    public static void main(String[] args) {
        User user = new User();
        try {
            System.out.println(user.getAddress().getCity().length());
        } catch (NullPointerException e) {
            System.out.println(e.getMessage());
            // Cannot invoke "...Address.getCity()" because the return value of "...User.getAddress()" is null
        }

        int[] numbers = null;
        try {
            System.out.println(numbers[0]);
        } catch (NullPointerException e) {
            System.out.println(e.getMessage()); // Cannot load from int array because "numbers" is null ("<local2>" if compiled without -g)
        }
    }
}
