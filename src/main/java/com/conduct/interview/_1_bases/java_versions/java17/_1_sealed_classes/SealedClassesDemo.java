package com.conduct.interview._1_bases.java_versions.java17._1_sealed_classes;

public class SealedClassesDemo {

    sealed interface Payment permits Card, Cash, Crypto {}

    record Card(String number, int amount) implements Payment {}   // records are final

    record Cash(int amount) implements Payment {}

    static non-sealed class Crypto implements Payment {            // open for extension
        final int amount;
        Crypto(int amount) { this.amount = amount; }
    }

    static class Bitcoin extends Crypto {                          // allowed: Crypto is non-sealed
        Bitcoin(int amount) { super(amount); }
    }

    // class Cheque implements Payment {}   // compile error: not in the permits list

    // exhaustive switch (switch patterns are Java 21): no default needed, the compiler knows all cases
    static String process(Payment p) {
        return switch (p) {
            case Card c -> "card ****" + c.number().substring(c.number().length() - 4) + ": " + c.amount();
            case Cash c -> "cash: " + c.amount();
            case Crypto c -> "crypto (" + c.getClass().getSimpleName() + "): " + c.amount;
        };
    }

    public static void main(String[] args) {
        System.out.println(process(new Card("1234567812345678", 100))); // card ****5678: 100
        System.out.println(process(new Cash(50)));                      // cash: 50
        System.out.println(process(new Bitcoin(7)));                    // crypto (Bitcoin): 7
        System.out.println(Payment.class.isSealed());                   // true
    }
}
