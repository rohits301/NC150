/*
 * Word Search: can `word` be spelled by a path of horizontally or vertically adjacent cells,
 * using each cell at most once?
 * Example: board = [[A,B,C],[B,D,E]], word = "ABC" -> true
 * m x n = board size, L = word.length().
 */
// refer NEETCODE
class Solution {
    /*
     * OPTIMAL - DFS with backtracking from every cell
     * Intuition: any cell with the first letter can start the word. From there, try all four
     *   directions for the next letter, and undo when a path fails.
     * Approach:
     *   1. Start a DFS from every cell that matches word.charAt(0).
     *   2. `idx` is the letter of `word` we need now. idx == length means all were matched.
     *   3. Stop if the cell is outside the board or does not hold that letter.
     *   4. Mark the cell with '#' so the same path cannot use it twice (no visited array).
     *   5. Try up, left, down, right for idx + 1. `||` stops at the first success.
     *   6. Put the letter back, so other paths can use the cell.
     * Dry run: word = "ABC"
     *
     *   board       0 1 2
     *           0   A B C
     *           1   B D E
     *
     *   (0,0) 'A' == word[0] -> mark          # B C / B D E
     *     up (-1,0): outside,  left (0,-1): outside
     *     down (1,0) 'B' == word[1] -> mark   # B C / # D E
     *       up (0,0) '#', left outside, down outside, right (1,1) 'D' != 'C'
     *       all fail -> unmark (1,0)          # B C / B D E
     *     right (0,1) 'B' == word[1] -> mark  # # C / B D E
     *       up outside, left (0,0) '#', down (1,1) 'D' != 'C'
     *       right (0,2) 'C' == word[2] -> mark   # # # / B D E
     *         up: idx = 3 == length -> true (checked before the bounds)
     *   true goes back up, and every marked cell is restored   A B C / B D E
     *
     * TC: O(m * n * 3^L). There are m * n starting cells. After the first letter we cannot go
     *     back to the cell we came from, so each step has at most 3 real choices (4 for the
     *     first). L can be as large as m * n.
     * SC: O(L), recursion stack space. The board is used as the visited marker.
     */
    public boolean exist(char[][] board, String word) {
        for (int i = 0; i < board.length; i++) {
            for (int j = 0; j < board[0].length; j++) {
                if (board[i][j] == word.charAt(0) && 
                    dfs(board, i, j, word, 0)) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean dfs(char[][] board, int i, int j, String word, int idx) {
        if (idx == word.length()) {
            return true;
        }

        if (i < 0 || j < 0 || i >= board.length || j >= board[0].length 
            || board[i][j] != word.charAt(idx)) {
            return false;
        }

        boolean res = false;
        char temp = board[i][j];
        board[i][j] = '#'; // mark visited

        res = dfs(board, i - 1, j, word, idx + 1) ||
              dfs(board, i, j - 1, word, idx + 1) ||
              dfs(board, i + 1, j, word, idx + 1) ||
              dfs(board, i, j + 1, word, idx + 1);

        board[i][j] = temp; // unvisit
        return res;
    }
}
