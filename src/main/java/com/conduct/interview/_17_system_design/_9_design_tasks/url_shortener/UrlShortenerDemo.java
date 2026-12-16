package com.conduct.interview._17_system_design._9_design_tasks.url_shortener;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * The core of a URL shortener: take a unique number and write it in base 62 (0-9, a-z, A-Z).
 * The number is unique, so the short code is unique too, with no collisions.
 */
public class UrlShortenerDemo {

    private static final String ALPHABET = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";

    private static final AtomicLong nextId = new AtomicLong(125_000_000); // in real life: an ID generator
    private static final Map<String, String> db = new ConcurrentHashMap<>(); // code -> long URL

    public static void main(String[] args) {
        String code = shorten("https://example.com/a/very/long/url?with=params");

        System.out.println("Short:    https://sho.rt/" + code);
        System.out.println("Redirect: " + db.get(code));
    }

    private static String shorten(String longUrl) {
        String code = toBase62(nextId.getAndIncrement());
        db.put(code, longUrl);
        return code;
    }

    private static String toBase62(long number) {
        StringBuilder result = new StringBuilder();
        while (number > 0) {
            result.append(ALPHABET.charAt((int) (number % 62)));
            number /= 62;
        }
        return result.reverse().toString();
    }
}
