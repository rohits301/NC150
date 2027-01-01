/*
 * Surrounded Regions: board holds 'X' and 'O'. Turn every region of 'O' that is completely
 * surrounded by 'X' into 'X', in place. A region touching the border is not surrounded.
 * Example:  X X X X X        X X X X X
 *           X O O X X        X X X X X
 *           X X X O X   ->   X X X O X
 *           X X X O O        X X X O O
 *           X X X X X        X X X X X
 * m = number of rows, n = number of columns.
 * `visited` marks the 'O' cells that are connected to the border (the ones to keep).
 */
class Solution {
    // refer STRIVER
    // both DFS and BFS work
    /*
     * OPTIMAL - DFS from the border 'O's
     * Intuition: replace an 'O' with 'X' only if it is not connected to the boundary.
     * Approach:
     *   1. The connection to the boundary can be checked by running dfs from the boundary 'O's
     *      and marking the component they have as visited.
     *   2. This way, we can then visit all the unvisited 'O's in the matrix using a nested loop
     *      and convert them into 'X'.
     * Dry run: board =  row 0:  X X X X X
     *                   row 1:  X O O X X
     *                   row 2:  X X X O X
     *                   row 3:  X X X O O
     *                   row 4:  X X X X X
     *   top and bottom rows: no 'O'
     *   first and last columns: only (3,4) is 'O'
     *     dfs(3,4) -> left (3,3) -> up (2,3); no other 'O' touches them
     *   visited:  . . . . .
     *             . . . . .
     *             . . . V .
     *             . . . V V
     *             . . . . .
     *   unvisited 'O's are (1,1) and (1,2) -> set to 'X'
     *   result:   X X X X X
     *             X X X X X
     *             X X X O X
     *             X X X O O
     *             X X X X X
     * TC: O(m*n), each cell is visited at most once, then one pass over the board
     * SC: O(m*n), `visited` and the recursion stack
     */
    /*
     * OPTIMAL - BFS from the border 'O's (described, not coded)
     * Intuition: the same marking, with a queue instead of recursion.
     * Approach:
     *   1. Put every border 'O' in a queue and mark it visited.
     *   2. Poll a cell, and mark and queue each neighbouring 'O' that is not visited.
     *   3. Turn every unvisited 'O' into 'X'.
     * Dry run: the same board as above
     *   start:      queue [(3,4)], visited {(3,4)}
     *   poll (3,4): add (3,3)  -> queue [(3,3)]
     *   poll (3,3): add (2,3)  -> queue [(2,3)]
     *   poll (2,3): nothing    -> queue []
     *   (1,1) and (1,2) were never visited -> 'X'
     * TC: O(m*n), each cell is queued at most once
     * SC: O(m*n), `visited` and the queue
     */
    public static final int[][] directions = { { -1, 0 }, { 0, -1 }, { 0, 1 }, { 1, 0 } };

    public void solve(char[][] board) {
        int m = board.length;
        int n = board[0].length;
        boolean[][] visited = new boolean[m][n];

        for (int j = 0; j < n; j++) {
            // first row
            if (!visited[0][j] && board[0][j] == 'O') {
                dfs(0, j, m, n, board, visited);
            }
            // last row
            if (!visited[m - 1][j] && board[m - 1][j] == 'O') {
                dfs(m - 1, j, m, n, board, visited);
            }
        }

        for (int i = 0; i < m; i++) {
            // first col
            if (!visited[i][0] && board[i][0] == 'O') {
                dfs(i, 0, m, n, board, visited);
            }
            // last col
            if (!visited[i][n - 1] && board[i][n - 1] == 'O') {
                dfs(i, n - 1, m, n, board, visited);
            }
        }

        // convert unvisited O to X
        for (int i = 0; i < m; i++) {
            for (int j = 0; j < n; j++) {
                if (!visited[i][j] && board[i][j] == 'O') {
                    board[i][j] = 'X';
                }
            }
        }

    }

    private void dfs(int i, int j, int m, int n, char[][] board, boolean[][] visited) {

        if (i < 0 || i >= m || j < 0 || j >= n ||
            board[i][j] == 'X' || visited[i][j] == true) {
            return;
        }

        visited[i][j] = true;

        for (int[] d : directions) {
            int x = i + d[0];
            int y = j + d[1];
            dfs(x, y, m, n, board, visited);
        }
    }
}
