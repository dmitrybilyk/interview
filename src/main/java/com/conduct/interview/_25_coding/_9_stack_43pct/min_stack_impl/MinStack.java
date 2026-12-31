package com.conduct.interview._25_coding._9_stack.min_stack_impl;

import java.util.*;

// LC 155 — Min Stack
// Задача: стек, у якого getMin() працює за O(1)
// Ідея: другий стек зберігає мінімум для КОЖНОГО рівня основного стека
// Time O(1) на кожну операцію, Space O(n)
public class MinStack {
    private final Deque<Integer> stack = new ArrayDeque<>();
    private final Deque<Integer> mins = new ArrayDeque<>();

    public void push(int value) {
        stack.push(value);
        mins.push(mins.isEmpty() ? value : Math.min(value, mins.peek()));
    }

    public int pop() {
        mins.pop(); // стеки завжди однакової висоти, тому знімаємо з обох
        return stack.pop();
    }

    public int top() {
        return stack.element(); // element() кидає виняток на порожньому стеку, peek() повернув би null
    }

    public int getMin() {
        return mins.element();
    }

    public static void main(String[] args) {
        MinStack s = new MinStack();
        s.push(3);
        s.push(1);
        s.push(2);
        System.out.println(s.getMin()); // 1
        System.out.println(s.pop());    // 2
        System.out.println(s.pop());    // 1
        System.out.println(s.getMin()); // 3
        System.out.println(s.top());    // 3
    }
}
