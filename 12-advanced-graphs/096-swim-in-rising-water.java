/*
 * Swim in Rising Water: grid[r][c] is the height of a cell. At time t you can move between
 * 4-neighbouring cells whose heights are both <= t. Return the smallest t at which you can get
 * from (0,0) to (n-1,n-1).
 * Example: grid = [[0,2],[1,3]] -> 3
 * The grid is n x n and holds each value 0..n^2-1 once.
 * So we want the path whose highest cell is as low as possible.
 */
class Solution {
    // refer NEETCODE
    /*
     * OPTIMAL - Dijkstra on the highest height along the path
     * Intuition: the cost of a path is its highest cell, not a sum. Always expanding the cell with
     *   the lowest such cost means the first time we pop the target, t is the smallest possible.
     * Approach:
     *   1. `pq` = min-heap of (cost, r, c), cost = highest height on the path to (r,c).
     *   2. Pop the cheapest cell. If it is the target, return its cost.
     *   3. Push each unvisited neighbour with max(t, its height).
     *   4. Marking a cell `visited` when it is pushed is enough: pops come in non-decreasing cost
     *      order, so the first push of a cell already has its lowest cost.
     * Dry run: grid =
     *        0  1  2
     *        7  8  3
     *        6  5  4
     *   pq entries are (cost, r, c)
     *   pop       pushed                   pq after
     *   start                              {(0,0,0)}
     *   (0,0,0)   (1,0,1), (7,1,0)         {(1,0,1), (7,1,0)}
     *   (1,0,1)   (2,0,2), (8,1,1)         {(2,0,2), (7,1,0), (8,1,1)}
     *   (2,0,2)   (3,1,2)                  {(3,1,2), (7,1,0), (8,1,1)}
     *   (3,1,2)   (4,2,2)                  {(4,2,2), (7,1,0), (8,1,1)}
     *   (4,2,2)   target -> return 4       (path 0 -> 1 -> 2 -> 3 -> 4)
     * TC: O(n^2 log n), n^2 cells are each pushed and popped at most once, O(log(n^2)) = O(log n)
     * SC: O(n^2), `visited` and `pq`
     */
    public static final int[][] directions = {
            { 0, 1 }, { 0, -1 }, { 1, 0 }, { -1, 0 }
    };

    public int swimInWater(int[][] grid) {
        int n = grid.length;
        boolean[][] visited = new boolean[n][n];
        PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> a[0] - b[0]);

        pq.offer(new int[] { grid[0][0], 0, 0 }); // cost, i, j
        visited[0][0] = true;

        while (!pq.isEmpty()) {
            int[] current = pq.poll();
            int t = current[0];
            int r = current[1];
            int c = current[2];

            if (r == n - 1 && c == n - 1) {
                return t;
            }

            for (int[] direction : directions) {
                int nr = r + direction[0];
                int nc = c + direction[1];

                if (nr >= 0 && nr < n &&
                        nc >= 0 && nc < n &&
                        !visited[nr][nc]) {
                    int maxTimeInPath = Math.max(t, grid[nr][nc]);
                    pq.offer(new int[] { maxTimeInPath, nr, nc });
                    visited[nr][nc] = true;
                }
            }
        }
        return n * n;
    }
}
