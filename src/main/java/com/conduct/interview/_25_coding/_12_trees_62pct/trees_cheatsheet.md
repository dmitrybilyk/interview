# Trees — шпаргалка

---

### DFS Traversals · Easy
**Preorder** Root→Left→Right | **Inorder** Left→Root→Right | **Postorder** Left→Right→Root

```java
void preorder(Node root)  { if (root==null) return; visit(root); preorder(root.left);  preorder(root.right); }
void inorder(Node root)   { if (root==null) return; inorder(root.left);  visit(root); inorder(root.right);  }
void postorder(Node root) { if (root==null) return; postorder(root.left); postorder(root.right); visit(root); }
// дерево 1(2(4,5),3(6,7)):
// preorder  → 1 2 4 5 3 6 7
// inorder   → 4 2 5 1 6 3 7
// postorder → 4 5 2 6 7 3 1
```

---

### LC 102 — Binary Tree Level Order Traversal (BFS) · Medium
**Ідея:** Черга. Перед кожним рівнем фіксуємо `queue.size()` — рівно стільки вузлів обробляємо. O(n) / O(n)

```java
static List<List<Integer>> levelOrder(TreeNode root) {
    List<List<Integer>> result = new ArrayList<>();
    if (root == null) return result;
    Deque<TreeNode> queue = new ArrayDeque<>();
    queue.offer(root);
    while (!queue.isEmpty()) {
        int size = queue.size();                // фіксуємо ДО додавання дітей
        List<Integer> level = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            TreeNode node = queue.poll();
            level.add(node.val);
            if (node.left  != null) queue.offer(node.left);
            if (node.right != null) queue.offer(node.right);
        }
        result.add(level);
    }
    return result;
}
// [3,9,20,null,null,15,7] → [[3],[9,20],[15,7]]
```

---

### LC 226 — Invert Binary Tree · Easy
**Ідея:** Рекурсивно інвертуємо ліве і праве піддерева, потім міняємо їх місцями. O(n) / O(h)

```java
static TreeNode invertTree(TreeNode root) {
    if (root == null) return null;
    TreeNode tmp  = root.left;
    root.left     = invertTree(root.right);
    root.right    = invertTree(tmp);
    return root;
}
```

---

### LC 104 — Maximum Depth of Binary Tree · Easy
**Ідея:** `1 + max(глибина_ліво, глибина_право)`. Базовий випадок — `null` → 0. O(n) / O(h)

```java
static int maxDepth(TreeNode root) {
    if (root == null) return 0;
    return 1 + Math.max(maxDepth(root.left), maxDepth(root.right));
}
// [3,9,20,null,null,15,7] → 3
```

---

### BST — Contains (пошук) · Easy
**Ідея:** Якщо `val < root` — йдемо вліво, `val > root` — вправо. O(log n) / O(1)

```java
static boolean contains(TreeNode root, int val) {
    while (root != null) {
        if (val == root.val) return true;
        root = (val < root.val) ? root.left : root.right;
    }
    return false;
}
```
