# Design — шпаргалка

---

### LC 146 — LRU Cache · Medium
**Ідея:** HashMap для O(1) доступу за ключем + двозв'язний список для O(1) переміщення/видалення. Dummy `head`/`tail` спрощують операції на краях. O(1) get/put

```java
class LruCache {
    class Node { int key, value; Node prev, next; Node(int k, int v){key=k;value=v;} }

    private Node head = new Node(0,0), tail = new Node(0,0);
    private Map<Integer, Node> cache = new HashMap<>();
    private int capacity;

    LruCache(int capacity) {
        this.capacity = capacity;
        head.next = tail; tail.prev = head;
    }

    int get(int key) {
        Node n = cache.get(key);
        if (n == null) return -1;
        moveToFront(n);
        return n.value;
    }

    void put(int key, int value) {
        Node n = cache.get(key);
        if (n != null) { n.value = value; moveToFront(n); }
        else {
            n = new Node(key, value);
            cache.put(key, n);
            addToFront(n);
            if (cache.size() > capacity) { cache.remove(tail.prev.key); remove(tail.prev); }
        }
    }

    private void moveToFront(Node n) { remove(n); addToFront(n); }
    private void addToFront(Node n)  { n.next=head.next; n.prev=head; head.next.prev=n; head.next=n; }
    private void remove(Node n)      { n.prev.next=n.next; n.next.prev=n.prev; }
}
```
