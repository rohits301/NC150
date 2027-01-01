/*
 * N-Queens: place n queens on an n x n board so that no two attack each other. Return every
 * such board; 'Q' is a queen and '.' is empty.
 * Example: n = 4 -> [["..Q.","Q...","...Q",".Q.."], [".Q..","...Q","Q...","..Q."]]
 * `board` = the board being filled; `ans` = solved boards; S = number of solutions.
 * There are 3 conditions: every row has 1 queen, every column has 1 queen, and no two queens
 * attack each other.
 */
// refer STRIVER
class Solution {
    /*
     * BRUTE - backtracking column by column, scanning the board to check safety
     * Intuition: each column needs exactly one queen, so decide them one column at a time and
     *   drop a partial board as soon as two queens attack each other.
     * Approach:
     *   1. At every level of recursion, we try placing a queen in one column (`col`).
     *   2. For an n x n board, a column has `n` positions (rows), so we try them all.
     *   3. After placing 1 queen, try placing the rest in the following columns.
     *   4. `isSafe()` checks whether it is safe to place a queen.
     *   5. Since we start placing queens from `col=0`, queens exist only on the left. While
     *      checking a queen at `col=1`, we only have to keep it safe from previous columns,
     *      so `col=0` here.
     *   6. Hence, we check the left row, left upper diagonal and left lower diagonal.
     *   7. Base case: getting past the last column => all queens are safely placed.
     *   8. Since we need to retrace the path to explore further options, we have to restore the
     *      board to its previous state. Hence, remove the queen while backtracking.
     * Dry run: n = 4   (boards are written row by row, "/" between rows)
     *   For each column the rows 0..3 are tried; x = not safe, with the first check that fails.
     *
     *   col0 row0                                    Q... / .... / .... / ....
     *   | col1: row0 x row, row1 x upper diagonal
     *   | col1 row2                                  Q... / .... / .Q.. / ....
     *   | | col2: row0 x row, row1 x lower, row2 x row, row3 x upper   -> dead end
     *   | col1 row3                                  Q... / .... / .... / .Q..
     *   | | col2: row0 x row
     *   | | col2 row1                                Q... / ..Q. / .... / .Q..
     *   | | | col3: row0 x row, row1 x row, row2 x upper, row3 x row   -> dead end
     *   | | col2: row2 x upper, row3 x row
     *   col0 row1                                    .... / Q... / .... / ....
     *   | col1: row0 x lower, row1 x row, row2 x upper
     *   | col1 row3                                  .... / Q... / .... / .Q..
     *   | | col2 row0                                ..Q. / Q... / .... / .Q..
     *   | | | col3: row0 x row, row1 x row
     *   | | | col3 row2                              ..Q. / Q... / ...Q / .Q..   ADD
     *   | | | col3: row3 x row
     *   | | col2: row1 x row, row2 x lower, row3 x row
     *   col0 row2                                    .... / .... / Q... / ....
     *   | col1 row0                                  .Q.. / .... / Q... / ....
     *   | | col2: row0 x row, row1 x upper, row2 x row
     *   | | col2 row3                                .Q.. / .... / Q... / ..Q.
     *   | | | col3: row0 x row
     *   | | | col3 row1                              .Q.. / ...Q / Q... / ..Q.   ADD
     *   | | | col3: row2 x row, row3 x row
     *   | col1: row1 x lower, row2 x row, row3 x upper
     *   col0 row3                                    .... / .... / .... / Q...
     *   | col1 row0                                  .Q.. / .... / .... / Q...
     *   | | col2: row0 x row, row1 x upper
     *   | | col2 row2                                .Q.. / .... / ..Q. / Q...
     *   | | | col3: row0 x row, row1 x lower, row2 x row, row3 x row   -> dead end
     *   | | col2: row3 x row
     *   | col1 row1                                  .... / .Q.. / .... / Q...
     *   | | col2: row0 x lower, row1 x row, row2 x upper, row3 x row   -> dead end
     *   | col1: row2 x lower, row3 x row
     *
     * TC: O(n! * n^2)
     *     One queen per column and no repeated row, so col 0 has n choices, col 1 at most n-1,
     *     ... e.g. n = 4: at most 4 * 3 * 2 * 1 = 24 full placements (diagonals prune most of
     *     them). At each step n rows are tried and isSafe takes O(n); copying a solution is
     *     O(n^2). 4^n is not a valid bound: solutions alone grow like (0.143n)^n, which passes
     *     4^n for large n.
     * SC: O(n^2) for the board (the recursion stack is O(n)); O(S * n^2) for the answer
     */
    public List<List<String>> solveNQueens(int n) {
        List<List<String>> ans = new ArrayList<>();
        char[][] board = new char[n][n];

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                board[i][j] = '.';
            }
        }

        dfs(0, board, ans);
        return ans;
    }

    private void dfs(int col, char[][] board, List<List<String>> ans) {
        if (col == board.length) {
            // convert the board into List<String> and store in ans.
            List<String> list = new ArrayList<>();
            for (char[] row : board) {
                String str = new String(row);
                list.add(str);
            }
            ans.add(list);
            // no return needed: every row already has a queen, so nothing below is safe
        }

        for (int row = 0; row < board.length; row++) {
            if (isSafe(row, col, board)) {
                board[row][col] = 'Q';
                dfs(col + 1, board, ans);
                board[row][col] = '.';
            }
        }
    }

    private boolean isSafe(int row, int col, char[][] board) {
        //left row
        for (int j = col - 1; j >= 0; j--) {
            if (board[row][j] == 'Q') {
                return false;
            }
        }

        //left upper diagonal
        for (int i = row - 1, j = col - 1; j >= 0 && i >= 0; i--, j--) {
            if (board[i][j] == 'Q') {
                return false;
            }
        }

        //left lower diagonal
        for (int i = row + 1, j = col - 1; j >= 0 && i < board.length; i++, j--) {
            if (board[i][j] == 'Q') {
                return false;
            }
        }

        return true;
    }
}

// refer STRIVER
class Solution {
    /*
     * OPTIMAL - same backtracking, O(1) safety check with three boolean arrays
     * Intuition: the three loops for left row, upper diagonal and lower diagonal can be replaced
     *   by a simple array check (hashing), because each row and diagonal has its own number.
     *   This is by observation.
     * Approach (same as brute force, only the safety check changes):
     *   1. Maintain leftRow[n], leftUpperDiagonal[2n-1] and leftLowerDiagonal[2n-1].
     *   2. Left row: if a queen is in the same row, it is not safe. leftRow[row] = true.
     *   3. Left upper diagonal: `(n-1) + col - row` has the same value for the entire
     *      diagonal, hence, if index [(n-1) + col - row] is true, the queen is unsafe there.
     *   4. Left lower diagonal: `row + col` has the same value for the entire diagonal, hence,
     *      if index [row + col] is true, the queen is not safe there.
     *   5. This reduces the 3 * O(n) checks to O(1).
     *
     *   The two index tables for n = 4 (rows down, columns across):
     *        (n-1)+col-row          row+col
     *         3  4  5  6            0  1  2  3
     *         2  3  4  5            1  2  3  4
     *         1  2  3  4            2  3  4  5
     *         0  1  2  3            3  4  5  6
     *
     * Dry run: n = 4. R = leftRow, U = leftUpperDiagonal, L = leftLowerDiagonal, each listing
     *   the indices that are true. For a queen at (row,col): u = 3+col-row, l = row+col.
     *   Same tree as the brute force; only the way a square is rejected differs.
     *
     *   Shown: col0 = row 0 (no solution), then col0 = row 1 (first solution).
     *   place (0,0): u=3 l=0         R{0}        U{3}        L{0}
     *   | col1: row0 R[0], row1 u=3 taken
     *   | place (2,1): u=2 l=3       R{0,2}      U{2,3}      L{0,3}
     *   | | col2: row0 R[0], row1 l=3, row2 R[2], row3 u=2  -> dead end, undo (2,1)
     *   | place (3,1): u=1 l=4       R{0,3}      U{1,3}      L{0,4}
     *   | | place (1,2): u=4 l=3     R{0,1,3}    U{1,3,4}    L{0,3,4}
     *   | | | col3: row0 R[0], row1 R[1], row2 u=4, row3 R[3]  -> dead end, undo (1,2)
     *   | | col2: row2 u=3, row3 R[3]
     *   undo (3,1), undo (0,0): all three arrays are empty again
     *   place (1,0): u=2 l=1         R{1}        U{2}        L{1}
     *   | col1: row0 l=1, row1 R[1], row2 u=2
     *   | place (3,1): u=1 l=4       R{1,3}      U{1,2}      L{1,4}
     *   | | place (0,2): u=5 l=2     R{0,1,3}    U{1,2,5}    L{1,2,4}
     *   | | | col3: row0 R[0], row1 R[1]
     *   | | | place (2,3): u=4 l=5   R{0,1,2,3}  U{1,2,4,5}  L{1,2,4,5}
     *   | | | | col=4 -> ADD  ..Q. / Q... / ...Q / .Q..
     *
     *   col0 = row 2 then gives .Q.. / ...Q / Q... / ..Q. and col0 = row 3 gives nothing.
     *
     * TC: O(n! * n + S * n^2)
     *     same n * (n-1) * ... * 1 placements as above (n = 4: at most 24 full ones).
     *     n rows are tried at each step, the safety check is now O(1), and each solution
     *     copy is O(n^2).
     * SC: O(n^2) for the board (the three arrays and the recursion stack are O(n));
     *     O(S * n^2) for the answer
     */
    public List<List<String>> solveNQueens(int n) {
        List<List<String>> ans = new ArrayList<>();
        char[][] board = new char[n][n];

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                board[i][j] = '.';
            }
        }

        boolean[] leftRow = new boolean[n];
        boolean[] leftUpperDiagonal = new boolean[2*n-1];
        boolean[] leftLowerDiagonal = new boolean[2*n-1];
        dfs(0, n, board, leftRow, leftUpperDiagonal, leftLowerDiagonal, ans);
        return ans;
    }

    private void dfs(int col, int n, char[][] board, boolean[] leftRow, boolean[] leftUpperDiagonal, boolean[] leftLowerDiagonal, List<List<String>> ans) {

        if (col == n) {
            // convert the board into List<String> and store in ans.
            List<String> list = new ArrayList<>();
            for (char[] row : board) {
                String str = new String(row);
                list.add(str);
            }
            ans.add(list);
            // no return needed: every row already has a queen, so nothing below is safe
        }

        for (int row = 0; row < n; row++) {
            if (leftRow[row] == false && 
                leftUpperDiagonal[(n - 1) + col - row] == false && 
                leftLowerDiagonal[row + col] == false) {

                board[row][col] = 'Q';
                leftRow[row] = true;
                leftUpperDiagonal[(n - 1) + col - row] = true;
                leftLowerDiagonal[row + col] = true;
                
                dfs(col + 1, n, board, leftRow, leftUpperDiagonal, leftLowerDiagonal, ans);
                
                board[row][col] = '.';
                leftRow[row] = false;
                leftUpperDiagonal[(n - 1) + col - row] = false;
                leftLowerDiagonal[row + col] = false;
            }
        }
    }
}
