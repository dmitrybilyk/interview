package com.conduct.interview._25_coding._14_graphs.rotting_oranges_impl;

import java.util.*;

// LC 994 — Rotting Oranges
// 0 — порожньо, 1 — свіжий, 2 — гнилий. Щохвилини гнилий псує 4 сусідів.
// Задача: за скільки хвилин зіпсуються всі (або -1)
// Pattern: BFS з КІЛЬКОХ стартів одразу; один рівень черги = одна хвилина
// Time O(m * n), Space O(m * n)
public class RottingOranges {

    static int orangesRotting(int[][] grid) {
        int rows = grid.length, cols = grid[0].length, fresh = 0, minutes = 0;
        Deque<int[]> queue = new ArrayDeque<>();
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (grid[r][c] == 2) queue.offer(new int[]{r, c});
                if (grid[r][c] == 1) fresh++;
            }
        }

        int[][] directions = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        while (!queue.isEmpty() && fresh > 0) {
            // fresh > 0 — щоб не порахувати зайву хвилину після останнього апельсина
            minutes++;
            int size = queue.size(); // фіксуємо розмір рівня ДО додавання нових
            for (int i = 0; i < size; i++) {
                int[] cell = queue.poll();
                for (int[] d : directions) {
                    int r = cell[0] + d[0], c = cell[1] + d[1];
                    if (r >= 0 && r < rows && c >= 0 && c < cols && grid[r][c] == 1) {
                        grid[r][c] = 2; // позначаємо одразу, щоб не додати в чергу двічі
                        fresh--;
                        queue.offer(new int[]{r, c});
                    }
                }
            }
        }
        return fresh == 0 ? minutes : -1;
    }

    public static void main(String[] args) {
        System.out.println(orangesRotting(new int[][]{{2, 1, 1}, {1, 1, 0}, {0, 1, 1}})); // 4
        System.out.println(orangesRotting(new int[][]{{2, 1, 1}, {0, 1, 1}, {1, 0, 1}})); // -1
        System.out.println(orangesRotting(new int[][]{{0, 2}}));                          // 0
    }
}
