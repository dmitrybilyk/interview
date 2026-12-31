package com.conduct.interview._25_coding._9_stack.queue_with_two_stacks_impl;

import java.util.*;

// LC 232 — Implement Queue using Stacks
// Ідея: in приймає нові елементи, out віддає старі.
// Перекладання з in в out розвертає порядок: LIFO + LIFO = FIFO
// Time: push O(1), pop/peek амортизовано O(1) — кожен елемент перекладається лише один раз
public class QueueWithTwoStacks {
    private final Deque<Integer> in = new ArrayDeque<>();
    private final Deque<Integer> out = new ArrayDeque<>();

    public void push(int value) {
        in.push(value);
    }

    public int pop() {
        shift();
        return out.pop();
    }

    public int peek() {
        shift();
        return out.element();
    }

    public boolean isEmpty() {
        return in.isEmpty() && out.isEmpty();
    }

    private void shift() {
        // лише коли out порожній, інакше порядок зламається
        if (out.isEmpty()) {
            while (!in.isEmpty()) {
                out.push(in.pop());
            }
        }
    }

    public static void main(String[] args) {
        QueueWithTwoStacks q = new QueueWithTwoStacks();
        q.push(1);
        q.push(2);
        System.out.println(q.pop());     // 1
        q.push(3);
        System.out.println(q.peek());    // 2
        System.out.println(q.pop());     // 2
        System.out.println(q.pop());     // 3
        System.out.println(q.isEmpty()); // true
    }
}
