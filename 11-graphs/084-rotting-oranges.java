/*
 * Rotting Oranges: 0 is empty, 1 is a fresh orange, 2 is a rotten orange. Every minute a rotten
 * orange rots its fresh neighbours (up, down, left, right). Return the minutes until no fresh
 * orange is left, or -1 if that never happens.
 * Example: grid = [[2,1,1],[1,1,0],[0,1,1]] -> 4
 * m = number of rows, n = number of columns.
 * `queue` holds the oranges that rotted and have not spread yet.
 * `freshCount` is the number of fresh oranges left; `time` is the number of minutes passed.
 */
class Solution {
    // refer STRIVER
    /*
     * OPTIMAL - multi-source BFS, marking rot on the grid itself
     * Intuition: at every minute oranges rot next to the rotten ones. Think level order
     *   traversal in the graph, starting from all rotten oranges at once.
     * Approach:
     *   1. Maintain a count of the initial fresh oranges.
     *   2. Add all the rotten oranges `(i,j)` to the queue.
     *   3. Edge case: if there are no fresh oranges initially, return 0, as nothing can rot.
     *   4. Initialize time = -1, to adjust for the initial state of the queue, where we have
     *      some rotten oranges but haven't processed them yet.
     *   5. Traverse the queue level by level, and `poll()` each orange.
     *   6. Check the four directions; each fresh neighbor is added to the queue.
     *   7. While adding it, reduce the fresh count and mark it (`grid[i][j] = 2`), so it is
     *      not added twice. For BFS we need a visited array; here the grid itself is used.
     *   8. At the end of each level, increment time.
     *   9. If no fresh oranges remain, return the time taken, else -1.
     * Dry run: grid =  row 0:  2 1 1
     *                  row 1:  1 1 0
     *                  row 2:  0 1 1
     *   start: queue [(0,0)], freshCount = 6, time = -1
     *
     *   level              newly rotten     grid after       freshCount  time
     *   poll (0,0)         (0,1), (1,0)     2 2 1 / 2 1 0 / 0 1 1    4    0
     *   poll (0,1), (1,0)  (0,2), (1,1)     2 2 2 / 2 2 0 / 0 1 1    2    1
     *   poll (0,2), (1,1)  (2,1)            2 2 2 / 2 2 0 / 0 2 1    1    2
     *   poll (2,1)         (2,2)            2 2 2 / 2 2 0 / 0 2 2    0    3
     *   poll (2,2)         none             unchanged                0    4
     *   queue empty, freshCount = 0 -> return 4
     * TC: O(m*n); grid iteration m*n + at most m*n polls, each checking 4 directions
     *     -> m*n + m*n*4
     * SC: O(m*n); the queue can hold all m*n oranges in the case when all are rotten
     */
    // Directions for 4-way adjacent cells (up, left, right, down)
    private static final int[][] directions = { { -1, 0 }, { 0, -1 }, { 0, 1 }, { 1, 0 } };

    public int orangesRotting(int[][] grid) {
        int m = grid.length, n = grid[0].length;
        Queue<int[]> queue = new LinkedList<>();
        int freshCount = 0; // Count of fresh oranges
        
        // Initialize queue with initially rotten oranges and count fresh ones
        for (int i = 0; i < m; i++) {
            for (int j = 0; j < n; j++) {
                if (grid[i][j] == 2) {
                    queue.offer(new int[] { i, j });
                } else if (grid[i][j] == 1) {
                    freshCount++;
                }
            }
        }

        // If there are no fresh oranges, no time is needed
        if (freshCount == 0) {
            return 0;
        }
        int time = -1; // Time counter, starts at -1 to adjust for the initial queue state

        // Perform BFS level-wise
        while (!queue.isEmpty()) {
            int size = queue.size();
            while (size-- > 0) {
                int[] pair = queue.poll();
                int r = pair[0];
                int c = pair[1];

                // Try all 4 adjacent directions
                for (int[] dir : directions) {
                    int nr = r + dir[0];
                    int nc = c + dir[1];

                    // If within bounds and fresh, make it rotten
                    if (nr >= 0 && nr < m && nc >= 0 && nc < n && grid[nr][nc] == 1) {
                        queue.offer(new int[] { nr, nc });
                        grid[nr][nc] = 2; // Mark as rotten
                        freshCount--;
                    }
                }
            }
            time++; // One level (minute) completed
        }

        // If there are still fresh oranges, return -1 (impossible to rot all)
        return (freshCount == 0) ? time : -1;
    }
}

class Solution {
    // refer STRIVER
    /*
     * OPTIMAL - the same BFS WITHOUT MODIFYING THE INPUT GRID
     * Intuition: keep the rot marks in a separate array `vis` and leave `grid` as it is.
     * Approach:
     *   1. Same steps as above.
     *   2. `vis[i][j] = 2` means the orange at (i,j) is rotten or already queued.
     *   3. A neighbor is added only if it is fresh in `grid` and not yet 2 in `vis`.
     * Dry run: grid =  row 0:  2 1 1
     *                  row 1:  1 1 0       (never changes)
     *                  row 2:  0 1 1
     *   start: queue [(0,0)], freshCount = 6, time = -1
     *
     *   level              newly rotten     vis after        freshCount  time
     *   poll (0,0)         (0,1), (1,0)     2 2 0 / 2 0 0 / 0 0 0    4    0
     *   poll (0,1), (1,0)  (0,2), (1,1)     2 2 2 / 2 2 0 / 0 0 0    2    1
     *   poll (0,2), (1,1)  (2,1)            2 2 2 / 2 2 0 / 0 2 0    1    2
     *   poll (2,1)         (2,2)            2 2 2 / 2 2 0 / 0 2 2    0    3
     *   poll (2,2)         none             unchanged                0    4
     *   queue empty, freshCount = 0 -> return 4
     * TC: O(m*n); grid iteration m*n + at most m*n polls, each checking 4 directions
     *     -> m*n + m*n*4
     * SC: O(m*n); the `vis` array plus a queue of at most m*n oranges
     */

    // Directions for 4-way adjacent cells (up, left, right, down)
    private static final int[][] directions = { { -1, 0 }, { 0, -1 }, { 0, 1 }, { 1, 0 } };

    public int orangesRotting(int[][] grid) {
        int m = grid.length, n = grid[0].length;
        Queue<int[]> queue = new LinkedList<>();
        int freshCount = 0; // Count of fresh oranges

        int[][] vis = new int[m][n];
        // Initialize queue with initially rotten oranges and count fresh ones
        for (int i = 0; i < m; i++) {
            for (int j = 0; j < n; j++) {
                if (grid[i][j] == 2) {
                    queue.offer(new int[] { i, j });
                    vis[i][j] = 2;
                } else if (grid[i][j] == 1) {
                    freshCount++;
                }
            }
        }

        // If there are no fresh oranges, no time is needed
        if (freshCount == 0) {
            return 0;
        }
        int time = -1; // Time counter, starts at -1 to adjust for the initial queue state

        // Perform BFS level-wise
        while (!queue.isEmpty()) {
            int size = queue.size();
            while (size-- > 0) {
                int[] pair = queue.poll();
                int r = pair[0];
                int c = pair[1];

                // Try all 4 adjacent directions
                for (int[] dir : directions) {
                    int nr = r + dir[0];
                    int nc = c + dir[1];

                    // If within bounds and fresh, make it rotten
                    if (nr >= 0 && nr < m && nc >= 0 && nc < n && grid[nr][nc] == 1 && vis[nr][nc] != 2) {
                        queue.offer(new int[] { nr, nc });
                        vis[nr][nc] = 2; // Mark as rotten
                        freshCount--;
                    }
                }
            }
            time++; // One level (minute) completed
        }

        // If there are still fresh oranges, return -1 (impossible to rot all)
        return (freshCount == 0) ? time : -1;
    }
}
