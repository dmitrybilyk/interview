package com.conduct.interview._25_coding._17_design.lru_cache_impl;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class LruCacheWithTtl {
    static class Node {
        private int key;
        private int value;
        private Node prev;
        private Node next;
        private long expirationTime;
        public Node(int key, int value) {
            this.key = key;
            this.value = value;
        }
    }
    private final int capacity;
    private final long globalTtl;
    private final Map<Integer, Node> cache;
    private final Node head;
    private final Node tail;
    private final Lock lock = new ReentrantLock();

    public LruCacheWithTtl(int capacity, long globalTtl) {
        this.capacity = capacity;
        this.globalTtl = globalTtl;
        cache = new HashMap<>();
        head = new Node(0, 0);
        tail = new Node(0, 0);
        head.next = tail;
        tail.prev = head;
    }

    public int get(int key) {
        try {
            lock.lock();
            final Node node = cache.get(key);
            if (node != null && System.currentTimeMillis() > node.expirationTime) {
                removeNode(node); // expired -> same as a miss
                cache.remove(key);
                return -1;
            }
            if (node != null) {
                moveToFront(node);
                return node.value;
            } else {
                return -1;
            }
        } finally {
            lock.unlock();
        }
    }

    public void put(int key, int value) {
        if (capacity == 0) {
            return;
        }
        try {
            lock.lock();
            Node node = cache.get(key);
            if (node != null) {
                node.value = value;
                node.expirationTime = System.currentTimeMillis() + globalTtl;
                moveToFront(node);
            } else {
                Node newNode = new Node(key, value);
                newNode.expirationTime = System.currentTimeMillis() + globalTtl;
                addToFront(newNode);
                cache.put(key, newNode);
                if (cache.size() > capacity) {
                    Node lastNode = tail.prev;
                    removeNode(lastNode);
                    cache.remove(lastNode.key);
                }
            }
            evictExpiredElements();
        } finally {
            lock.unlock();
        }
    }

    private void evictExpiredElements() {
        Node current;
        while (tail.prev != head) {
            current = tail.prev;
            if (System.currentTimeMillis() > current.expirationTime) {
                removeNode(current);
                cache.remove(current.key);
            } else {
                break;
            }
        }
    }

    private void moveToFront(Node node) {
        removeNode(node);
        addToFront(node);
    }

    private void addToFront(Node node) {
        node.next = head.next;
        node.prev = head;
        head.next.prev = node;
        head.next = node;
    }

    private void removeNode(Node node) {
        node.next.prev = node.prev;
        node.prev.next = node.next;
    }
}
