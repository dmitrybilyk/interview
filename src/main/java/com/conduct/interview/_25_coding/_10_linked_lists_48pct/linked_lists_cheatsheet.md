# Linked Lists — шпаргалка

---

### LC 206 — Reverse Linked List · Easy
**Ідея:** Три вказівники `prev / curr / next`. Зберігаємо `next` до перезапису, розвертаємо стрілку, зсуваємось. O(n) / O(1)

```java
static Node reverse(Node head) {
    Node prev = null, curr = head;
    while (curr != null) {
        Node next = curr.next; // зберегти перед перезаписом
        curr.next = prev;      // розвернути стрілку
        prev = curr;
        curr = next;
    }
    return prev;               // нова голова
}
// 1->2->3->4 → 4->3->2->1
```

---

### LC 141 — Linked List Cycle · Easy
**Ідея:** Floyd: `slow` (+1), `fast` (+2). Циклу немає — fast дійде до `null`. Є — зустрінуться всередині. O(n) / O(1)

```java
static boolean hasCycle(Node head) {
    Node slow = head, fast = head;
    while (fast != null && fast.next != null) {
        slow = slow.next;
        fast = fast.next.next;
        if (slow == fast) return true;
    }
    return false;
}
```

---

### LC 21 — Merge Two Sorted Lists · Easy
**Ідея:** Dummy-вузол як стартова точка. Завжди приєднуємо вузол з меншим значенням. Залишок чіпляємо цілком. O(n+m) / O(1)

```java
static ListNode mergeTwoLists(ListNode l1, ListNode l2) {
    ListNode dummy = new ListNode(0), curr = dummy;
    while (l1 != null && l2 != null) {
        if (l1.val <= l2.val) { curr.next = l1; l1 = l1.next; }
        else                  { curr.next = l2; l2 = l2.next; }
        curr = curr.next;
    }
    curr.next = (l1 == null) ? l2 : l1;
    return dummy.next;
}
// 1->2->4 + 1->3->4 → 1->1->2->3->4->4
```

---

### Find Middle of Linked List · Easy
**Ідея:** Той самий Floyd: slow (+1), fast (+2). Коли fast дійде до кінця — slow стоїть на середині. O(n) / O(1)

```java
static Node findMiddle(Node head) {
    Node slow = head, fast = head;
    while (fast != null && fast.next != null) {
        slow = slow.next;
        fast = fast.next.next;
    }
    return slow;
}
// 1->2->3->4->5 → 3
```
