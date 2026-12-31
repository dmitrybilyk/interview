package com.conduct.interview._25_coding._19_basics.prime_number_impl;

// Перевірити, чи число просте
// Ідея: якщо n = a * b, то менший із множників не більший за sqrt(n), тож далі шукати немає сенсу
// Time O(sqrt(n)), Space O(1)
public class PrimeNumber {

    static boolean isPrime(int n) {
        if (n < 2) return false; // 0, 1 та від'ємні — не прості
        for (int i = 2; (long) i * i <= n; i++) {
            // (long) захищає від переповнення int для n біля Integer.MAX_VALUE
            if (n % i == 0) return false;
        }
        return true;
    }

    public static void main(String[] args) {
        System.out.println(isPrime(1));                 // false
        System.out.println(isPrime(2));                 // true
        System.out.println(isPrime(49));                // false
        System.out.println(isPrime(Integer.MAX_VALUE)); // true
    }
}
