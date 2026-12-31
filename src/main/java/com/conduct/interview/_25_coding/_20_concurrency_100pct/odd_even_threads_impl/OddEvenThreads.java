package com.conduct.interview._25_coding._20_concurrency.odd_even_threads_impl;

// Два потоки по черзі друкують числа 1..n: один непарні, другий парні
// Pattern: спільний монітор + wait/notifyAll
// Що тут перевіряють: wait() у циклі while, а не if (можливе хибне пробудження — spurious wakeup),
// і що wait/notifyAll викликаються лише всередині synchronized на тому самому об'єкті
public class OddEvenThreads {
    private final int max;
    private final StringBuilder output = new StringBuilder();
    private int current = 1;

    OddEvenThreads(int max) {
        this.max = max;
    }

    private synchronized void print(int remainder) {
        while (current <= max) {
            if (current % 2 != remainder) {
                try {
                    wait(); // не наша черга: відпускаємо монітор; після пробудження while перевірить усе знову
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            } else {
                output.append(current++).append(' ');
                notifyAll(); // будимо другий потік (він також прокинеться, щоб завершитись)
            }
        }
    }

    static String run(int max) throws InterruptedException {
        OddEvenThreads task = new OddEvenThreads(max);
        Thread odd = new Thread(() -> task.print(1), "odd");
        Thread even = new Thread(() -> task.print(0), "even");
        odd.start();
        even.start();
        odd.join();
        even.join(); // join гарантує, що main бачить усі зміни в output
        return task.output.toString().trim();
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println(run(10)); // 1 2 3 4 5 6 7 8 9 10
        System.out.println(run(1));  // 1
    }
}
