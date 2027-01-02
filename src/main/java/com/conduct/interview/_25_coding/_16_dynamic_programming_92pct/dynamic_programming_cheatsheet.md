# Dynamic Programming — шпаргалка

---

### LC 70 — Climbing Stairs · Easy
**Ідея:** `ways(n) = ways(n-1) + ways(n-2)` — точнісінько Фібоначчі. O(n) / O(1)

```java
static int climbStairs(int n) {
    if (n <= 2) return n;
    int a = 1, b = 2;
    for (int i = 3; i <= n; i++) { int c = a + b; a = b; b = c; }
    return b;
}
// climbStairs(5) → 8
```

---

### LC 53 — Maximum Subarray (Kadane) · Medium
**Ідея:** `current = max(nums[i], current + nums[i])`. Якщо накопичений "хвіст" від'ємний — починаємо новий підмасив. O(n) / O(1)

```java
static int maxSubArray(int[] nums) {
    int max = nums[0], current = nums[0];
    for (int i = 1; i < nums.length; i++) {
        current = Math.max(nums[i], current + nums[i]);
        max = Math.max(max, current);
    }
    return max;
}
// [-2,1,-3,4,-1,2,1,-5,4] → 6  (підмасив [4,-1,2,1])
```

---

### LC 322 — Coin Change · Medium
**Ідея:** `dp[i]` = мінімальна кількість монет для суми `i`. `dp[0]=0`, решта = `amount+1` (умовна нескінченність). O(amount × |coins|) / O(amount)

```java
static int coinChange(int[] coins, int amount) {
    int[] dp = new int[amount + 1];
    Arrays.fill(dp, amount + 1);
    dp[0] = 0;
    for (int i = 1; i <= amount; i++)
        for (int coin : coins)
            if (coin <= i) dp[i] = Math.min(dp[i], dp[i - coin] + 1);
    return dp[amount] > amount ? -1 : dp[amount];
}
// coins=[1,5,6,9], amount=11 → 2  (5+6)
```
