# Graphs — шпаргалка

---

### LC 200 — Number of Islands · Medium
**Ідея:** DFS flood-fill. Знайшли `'1'` — новий острів, лічильник++. DFS "топить" весь острів (`'1'→'0'`), щоб не порахувати вдруге. O(m×n) / O(m×n)

```java
static int numIslands(char[][] grid) {
    int count = 0;
    for (int r = 0; r < grid.length; r++)
        for (int c = 0; c < grid[0].length; c++)
            if (grid[r][c] == '1') { dfs(grid, r, c); count++; }
    return count;
}

private static void dfs(char[][] grid, int r, int c) {
    if (r < 0 || r >= grid.length || c < 0 || c >= grid[0].length || grid[r][c] != '1') return;
    grid[r][c] = '0';
    dfs(grid, r+1,c); dfs(grid, r-1,c); dfs(grid, r,c+1); dfs(grid, r,c-1);
}
// [["1","1","0"],["1","1","0"],["0","0","1"]] → 2
```

---

### LC 994 — Rotting Oranges · Medium
**Ідея:** BFS з КІЛЬКОХ стартів одразу (всі гнилі). Один рівень черги = одна хвилина. O(m×n) / O(m×n)

```java
static int orangesRotting(int[][] grid) {
    int rows = grid.length, cols = grid[0].length, fresh = 0, minutes = 0;
    Deque<int[]> queue = new ArrayDeque<>();
    for (int r = 0; r < rows; r++)
        for (int c = 0; c < cols; c++) {
            if (grid[r][c] == 2) queue.offer(new int[]{r, c});
            if (grid[r][c] == 1) fresh++;
        }

    int[][] dirs = {{1,0},{-1,0},{0,1},{0,-1}};
    while (!queue.isEmpty() && fresh > 0) {
        minutes++;
        int size = queue.size();
        for (int i = 0; i < size; i++) {
            int[] cell = queue.poll();
            for (int[] d : dirs) {
                int r = cell[0]+d[0], c = cell[1]+d[1];
                if (r>=0 && r<rows && c>=0 && c<cols && grid[r][c]==1) {
                    grid[r][c] = 2; fresh--; queue.offer(new int[]{r,c});
                }
            }
        }
    }
    return fresh == 0 ? minutes : -1;
}
// [[2,1,1],[1,1,0],[0,1,1]] → 4
```
