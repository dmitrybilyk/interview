package com.conduct.interview._25_coding._7_two_pointers.palindrome_impl;

public class PalindromeCheck {
    public static void main(String[] args) {
        System.out.println(palindromeCheck("douod"));
    }

    private static boolean palindromeCheck(String s) {
        int left = 0, right = s.length() - 1;
        while (left < right) {
            if (s.charAt(left++) != s.charAt(right--)) {
                return false;
            }
        }
        return true;
    }
}
