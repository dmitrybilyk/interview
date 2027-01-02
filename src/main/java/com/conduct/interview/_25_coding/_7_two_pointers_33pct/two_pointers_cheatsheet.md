# Two Pointers — шпаргалка

---

### LC 125 — Valid Palindrome · Easy
**Ідея:** `left` і `right` сходяться до центру, порівнюємо символи попарно. O(n) / O(1)

```java
static boolean isPalindrome(String s) {
    int left = 0, right = s.length() - 1;
    while (left < right)
        if (s.charAt(left++) != s.charAt(right--)) return false;
    return true;
}
// "poop" → true
```

---

### LC 11 — Container With Most Water · Medium
**Ідея:** Рухаємо той вказівник, де стінка нижча — вона обмежує об'єм, і є шанс знайти вищу. O(n) / O(1)

```java
static int maxArea(int[] height) {
    int left = 0, right = height.length - 1, maxArea = 0;
    while (left < right) {
        int minH = Math.min(height[left], height[right]);
        maxArea = Math.max(maxArea, (right - left) * minH);
        if (height[left] < height[right]) left++;
        else                              right--;
    }
    return maxArea;
}
// [1,8,6,2,5,4,8,3,7] → 49
```
