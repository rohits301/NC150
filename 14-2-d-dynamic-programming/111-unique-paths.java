/*
 * Unique Paths: a robot starts at the top-left of an m x n grid and moves only down or right.
 * In how many ways can it reach the bottom-right cell?
 * Example: m = 3, n = 3 -> 6
 * m = rows, n = columns. (i, j) is a cell, and "paths from (i, j)" means the number of ways to get
 * from (i, j) to the destination (m-1, n-1).
 * Every approach uses: paths(i, j) = paths(i+1, j) + paths(i, j+1), that is down + right.
 */
// refer NEETCODE for all solutions
class Solution {
    /*
     * BRUTE - recursion, try down and right from every cell (TLE)
     * Intuition: from a cell there are only two moves, so count the paths behind each move and add.
     * Approach:
     *   1. Reaching the destination counts as 1 path.
     *   2. A position outside the grid counts as 0.
     *   3. Otherwise return down + right.
     *   No backtracking or visited[][] is needed: we only move down or right, so one path never
     *   visits the same cell twice.
     * Dry run: m = 2, n = 3   (cells (0,0)..(1,2), destination (1,2))
     *   (0,0) = 1 + 2 = 3
     *   |-- down  (1,0) = 0 + 1 = 1
     *   |           |-- down  (2,0) = 0          outside
     *   |           |-- right (1,1) = 0 + 1 = 1
     *   |                       |-- down  (2,1) = 0   outside
     *   |                       |-- right (1,2) = 1   destination
     *   |-- right (0,1) = 1 + 1 = 2
     *               |-- down  (1,1) = 1          computed again
     *               |-- right (0,2) = 1 + 0 = 1
     *                           |-- down  (1,2) = 1   destination
     *                           |-- right (0,3) = 0   outside
     * TC: O(2^(m+n)), each call makes at most 2 calls and a path is at most about m + n moves long
     * SC: O(m + n), the recursion stack
     */
    public int uniquePaths(int m, int n) {
        return dfs(0, 0, m, n);
    }

    private int dfs(int i, int j, int m, int n) {
        // base case, we've reached the destination
        if (i == (m - 1) && j == (n - 1)) {
            return 1;
        }

        // invalid position check
        if (i >= m || j >= n) {
            return 0;
        }

        int res = 0;
        res += dfs(i + 1, j, m, n); // down
        res += dfs(i, j + 1, m, n); // right

        return res; // total ways
    }

}

class Solution {
    /*
     * BETTER - top-down (memoization)
     * Intuition: the brute force solves the same cell many times, e.g. (1,1) above. Store it once.
     * Approach:
     *   1. Same recursion as above.
     *   2. dp[i][j] = paths from (i, j), and -1 means not computed yet.
     *   3. Return the stored value if there is one, else compute it and store it before returning.
     * Dry run: m = 3, n = 3
     *   (0,0) goes down first: (1,0) -> (2,0) -> (2,1) -> (2,2) is the destination, 1.
     *   Cells get filled as the calls return:
     *     (2,1)=1, (2,0)=1, (1,2)=1, (1,1)=2, (1,0)=3, (0,2)=1, (0,1)=3, (0,0)=6
     *   When (0,1) asks for (1,1), dp already has 2, so it is not computed again.
     *   final dp   (the destination returns before dp is touched, so it stays -1)
     *            j=0  j=1  j=2
     *      i=0    6    3    1
     *      i=1    3    2    1
     *      i=2    1    1   -1
     * TC: O(m*n), each cell is computed once
     * SC: O(m*n) + O(m+n), the dp table and the recursion stack
     */
    public int uniquePaths(int m, int n) {
        int[][] dp = new int[m][n];
        for (int[] ar : dp) {
            Arrays.fill(ar, -1);
        }
        return dfs(0, 0, m, n, dp);
    }

    private int dfs(int i, int j, int m, int n, int[][] dp) {
        // base case, we've reached the destination
        if (i == (m - 1) && j == (n - 1)) {
            return 1;
        }

        // invalid position check
        if (i >= m || j >= n) {
            return 0;
        }
        if (dp[i][j] != -1) {
            return dp[i][j];
        }

        int res = 0;
        res += dfs(i + 1, j, m, n, dp); // down
        res += dfs(i, j + 1, m, n, dp); // right

        return dp[i][j] = res;
    }

}

class Solution {
    /*
     * BETTER - bottom-up (tabulation)
     * Intuition: a cell needs only the cell below and the cell to the right, so fill the table from
     *   the bottom-right corner and no recursion is needed.
     * Approach:
     *   1. Make dp of size (m+1) x (n+1). The extra row and column stay 0, so the last row and the
     *      last column need no separate out-of-bounds handling.
     *   2. The destination is 1.
     *   3. Every other cell is dp[i+1][j] + dp[i][j+1].
     * Dry run: m = 3, n = 3   (rows are filled from i=2 up to i=0, each from right to left)
     *            j=0  j=1  j=2  j=3
     *      i=0    6    3    1    0     <- filled third
     *      i=1    3    2    1    0     <- filled second
     *      i=2    1    1    1    0     <- filled first, (2,2) = 1 is the base case
     *      i=3    0    0    0    0
     *   answer = dp[0][0] = 6
     * TC: O(m*n), each cell is computed once
     * SC: O(m*n), the dp table
     */
    public int uniquePaths(int m, int n) {
        // in order to avoid managing the out-of-bounds
        // for last row and last column separately
        // we make dp[][] of row+1, col+1 size
        int[][] dp = new int[m + 1][n + 1];
        for (int i = m - 1; i >= 0; i--) {
            // Iterate j from n-1 (last col of actual grid) down to 0 (first col)
            for (int j = n - 1; j >= 0; j--) {
                if (i == m - 1 && j == n - 1) {
                    // Base Case: We are at the destination cell. There is 1 path.
                    dp[i][j] = 1;
                } else {
                    // Number of paths from (i,j) is sum of:
                    // paths from cell below (i+1, j) -> dp[i+1][j]
                    // paths from cell to the right (i, j+1) -> dp[i][j+1]
                    // If i+1 = m, dp[i+1][j] is dp[m][j] which is 0 (correct).
                    // If j+1 = n, dp[i][j+1] is dp[i][n] which is 0 (correct).
                    dp[i][j] = dp[i + 1][j] + dp[i][j + 1];
                }
            }
        }
        return dp[0][0];
    }

}

class Solution {
    /*
     * OPTIMAL - tabulation with two rows
     * Intuition: row i is built only from row i+1 and from itself, so two 1D arrays are enough.
     * Approach:
     *   1. We only need the previous row (dp[i+1]) to calculate dp[i].
     *      - `prev`: previously computed row (dp[i+1]).
     *      - `curr`: current row i (dp[i]).
     *      Size n+1 lets curr[n] act as the 0 boundary for curr[j+1] when j = n-1.
     *   2. Base case: dp[m-1][n-1] = 1 is handled when i = m-1 and j = n-1 by setting curr[j] = 1.
     *   3. Row update: after the inner loop the whole curr row is computed, so swap the two
     *      references. `curr` becomes `prev`, and the old `prev` array is reused as the next `curr`.
     *   4. Result: after the row i = 0 is computed and swapped, prev[0] holds dp[0][0].
     * Dry run: m = 3, n = 3
     *                       prev (row below)   row just computed
     *   i=2 (bottom row)    [0,0,0,0]          [1,1,1,0]
     *   i=1                 [1,1,1,0]          [3,2,1,0]
     *   i=0 (top row)       [3,2,1,0]          [6,3,1,0]
     *   In row i=1: curr[2] = prev[2] + curr[3] = 1 + 0 = 1
     *               curr[1] = prev[1] + curr[2] = 1 + 1 = 2
     *               curr[0] = prev[0] + curr[1] = 1 + 2 = 3
     *   answer = prev[0] = 6
     * TC: O(m*n), each cell is computed once
     * SC: O(n), two arrays of size n+1
     */
    public int uniquePaths(int m, int n) {
        // Size n+1 allows curr[n] to act as a 0-boundary for curr[j+1] when j=n-1
        int[] prev = new int[n + 1];
        int[] curr = new int[n + 1];
        
        for (int i = m - 1; i >= 0; i--) {
            for (int j = n - 1; j >= 0; j--) {
                if (i == m - 1 && j == n - 1) {
                    // Base Case: At the destination cell, there is 1 path.
                    curr[j] = 1;
                } else {
                    curr[j] = prev[j] + curr[j + 1];
                }
            }
            // After the current row 'i' is computed in 'curr',
            // 'curr' becomes 'prev' for the next iteration (row 'i-1').
            // The array that 'prev' was pointing to is now used for 'curr'.
            int[] temp = prev;
            prev = curr;
            curr = temp;
            // For the next iteration, 'curr' (which now points to the old 'prev' array)
            // will be entirely overwritten, so its old values don't interfere.
        }
        return prev[0];
    }
}
