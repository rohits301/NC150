/*
 * Longest Increasing Path in a Matrix: find the longest path of strictly increasing values, moving
 * up, down, left or right.
 * Example: matrix = [[9,9,4],     -> 4   (1 -> 2 -> 6 -> 9)
 *                    [6,6,8],
 *                    [2,1,1]]
 * m = rows, n = columns
 * The length from a cell = 1 + the largest length from a neighbour with a larger value.
 * `directions` holds the four moves. Because values must increase, a path can never come back to a
 * cell, so `visited` never actually blocks a move. It is the usual matrix DFS guard.
 */
// refer NEETCODE for all solutions
class Solution {
    /*
     * BRUTE - DFS from every cell (TLE)
     * Intuition: to find the longest increasing path we need to explore all paths, hence recursion.
     * Approach:
     *   1. Standard DFS in a matrix.
     *   2. Extra constraint: matrix[x][y] > matrix[i][j], for an increasing path.
     *   3. `res` starts at 1, because the path from every (i, j) has length at least 1.
     * Dry run:   values        9 9 4
     *                          6 6 8
     *                          2 1 1
     *   DFS from (2,1), value 1:
     *     1 at (2,1)
     *     |-- 2 at (2,0)
     *     |     |-- 6 at (1,0)
     *     |           |-- 9 at (0,0)          no larger neighbour, returns 1
     *     |-- 6 at (1,1)
     *           |-- 9 at (0,1)                returns 1
     *           |-- 8 at (1,2)                returns 1
     *     (2,2) has value 1, which is not larger than 1.
     *     9 -> 1, 6 at (1,0) -> 2, 2 -> 3, 6 at (1,1) -> 2, so (2,1) = 1 + max(3, 2) = 4
     *   Results for all starting cells:
     *      1 1 2
     *      2 2 1
     *      3 4 2        answer = 4
     * TC: O(m*n * 3^(m*n)), a loose exponential upper bound:
     *     - m*n starting cells
     *     - each step has at most 3 choices: 4 neighbours minus the smaller one we came from
     *       (the first step can have 4, a constant factor)
     *     - a path can't repeat a cell, so it is at most m*n long
     * SC: O(m*n), the visited array and the recursion stack
     */
    public static final int[][] directions = { { 0, -1 }, { -1, 0 }, { 0, 1 }, { 1, 0 } };

    public int longestIncreasingPath(int[][] matrix) {
        int m = matrix.length;
        int n = matrix[0].length;
        boolean[][] visited = new boolean[m][n];
        int max = -1;
        for (int i = 0; i < m; i++) {
            for (int j = 0; j < n; j++) {
                if (visited[i][j] == false) {
                    max = Math.max(max, dfs(i, j, matrix, visited));
                }
            }
        }
        return max;
    }

    private int dfs(int i, int j, int[][] matrix, boolean[][] visited) {

        int res = 1; // longest path from every i,j is atleast of length = 1.

        for (int d = 0; d < directions.length; d++) {
            int x = i + directions[d][0];
            int y = j + directions[d][1];

            if (x >= 0 && x < matrix.length &&
                y >= 0 && y < matrix[0].length &&
                visited[x][y] == false &&
                matrix[x][y] > matrix[i][j]) {

                visited[x][y] = true;
                res = Math.max(res, 1 + dfs(x, y, matrix, visited));
                visited[x][y] = false;
            }
        }
        return res;
    }
}

class Solution {
    /*
     * BETTER - DFS with memoization
     * Intuition: the longest path from a cell is the same no matter how we reached it, so store it.
     * Approach:
     *   1. Same DFS, but store the answer in dp[i][j] before returning. -1 means not computed.
     * Dry run:   values        9 9 4
     *                          6 6 8
     *                          2 1 1
     *   Start cells are processed row by row:
     *     (0,0)=1, (0,1)=1
     *     (0,2) value 4: larger neighbour 8 at (1,2) = 1, so 2
     *     (1,0) value 6: 1 + dp(0,0) = 2
     *     (1,1) value 6: 1 + max(dp(0,1), dp(1,2)) = 2
     *     (1,2) value 8: no larger neighbour, 1
     *     (2,0) value 2: 1 + dp(1,0) = 3              read from dp, no further DFS
     *     (2,1) value 1: 1 + max(dp(2,0), dp(1,1)) = 4
     *     (2,2) value 1: 1 + dp(1,2) = 2
     *   final dp
     *      1 1 2
     *      2 2 1
     *      3 4 2        answer = 4
     * TC: O(m*n), each cell is computed once and looks at 4 neighbours
     * SC: O(m*n), the dp and visited arrays and the recursion stack
     */
    public static final int[][] directions = { { 0, -1 }, { -1, 0 }, { 0, 1 }, { 1, 0 } };

    public int longestIncreasingPath(int[][] matrix) {
        int m = matrix.length;
        int n = matrix[0].length;
        boolean[][] visited = new boolean[m][n];
        int max = -1;

        int[][] dp = new int[m][n];
        for(int[] ar: dp){
            Arrays.fill(ar, -1);
        }

        for (int i = 0; i < m; i++) {
            for (int j = 0; j < n; j++) {
                if (visited[i][j] == false) {
                    max = Math.max(max, dfs(i, j, matrix, visited, dp));
                }
            }
        }
        return max;
    }

    private int dfs(int i, int j, int[][] matrix, boolean[][] visited, int[][] dp) {

        if(dp[i][j] != -1){
            return dp[i][j];
        }
        int res = 1; // longest path from every i,j is atleast of length = 1.

        for (int d = 0; d < directions.length; d++) {
            int x = i + directions[d][0];
            int y = j + directions[d][1];

            if (x >= 0 && x < matrix.length &&
                y >= 0 && y < matrix[0].length &&
                visited[x][y] == false &&
                matrix[x][y] > matrix[i][j]) {

                visited[x][y] = true;
                res = Math.max(res, 1 + dfs(x, y, matrix, visited, dp));
                visited[x][y] = false;
            }
        }
        return dp[i][j] = res;
    }
}
