/*
 * Valid Sudoku: the filled cells must not repeat a digit in any row, column or 3x3 box.
 * '.' marks an empty cell. The board need not be solvable.
 * Example: '8' at (0,0) and (2,2) share the top-left box -> false
 * n = board.length = 9, so the running time and space are constant in practice.
 */
// refer NEETCODE
class Solution {
    /*
     * BETTER - one HashSet per row, column and box
     * Intuition: a set tells us at once whether a digit was already used in the group.
     * Approach:
     *   1. Check all rows, then all columns, then all boxes, with a fresh `set` for each group.
     *   2. Return false on the first repeated digit.
     *   3. Boxes are numbered 0..8, left to right, top to bottom. The top-left cell of a box is
     *      startRow = (square / 3) * 3, startCol = (square % 3) * 3.
     * Dry run with the example:
     *   rows 0 and 2 each have one '8' -> fine
     *   columns 0 and 2 each have one '8' -> fine
     *   box 0: (0,0) adds '8', (2,2) finds '8' again -> false
     * TC: O(n^2), each cell is read three times
     * SC: O(n)
     */
    public boolean isValidSudoku(char[][] board) {
        int n = board.length;
        Set<Character> set;

        // rows
        for (int i = 0; i < n; i++) {
            set = new HashSet<>();
            for (int j = 0; j < n; j++) {
                if (board[i][j] == '.') {
                    continue;
                }
                if (set.contains(board[i][j])) {
                    return false;
                } else {
                    set.add(board[i][j]);
                }
            }
        }

        // columns
        for (int j = 0; j < n; j++) {
            set = new HashSet<>();
            for (int i = 0; i < n; i++) {
                if (board[i][j] == '.') {
                    continue;
                }
                if (set.contains(board[i][j])) {
                    return false;
                } else {
                    set.add(board[i][j]);
                }
            }
        }

        // 3x3 boxes
        for (int square = 0; square < n; square++) {
            int startRow = (square / 3) * 3;
            int startCol = (square % 3) * 3;

            set = new HashSet<>();
            for (int i = 0; i < 3; i++) {
                for (int j = 0; j < 3; j++) {
                    int r = startRow + i;
                    int c = startCol + j;

                    if (board[r][c] == '.') {
                        continue;
                    }
                    if (set.contains(board[r][c])) {
                        return false;
                    } else {
                        set.add(board[r][c]);
                    }
                }
            }
        }
        return true;
    }
}

class Solution {
    /*
     * OPTIMAL - bitmasks, one pass
     * Intuition: only 9 digits exist, so one int can record which of them a group has used.
     * Approach:
     *   1. `rows[i]`, `cols[j]`, `squares[k]` each hold the used digits of that group as bits.
     *   2. Digit d uses bit (d - 1): `bit = 1 << val`.
     *   3. The box of cell (i,j) is (i / 3) * 3 + j / 3.
     *   4. If the bit is already set in the row, column or box, return false; else set it in all three.
     * Dry run with the example:
     *   (0,0) '8': val=7, set bit 7 in rows[0], cols[0], squares[0]
     *   (2,2) '8': rows[2] and cols[2] are clear, squares[0] has bit 7 -> false
     * TC: O(n^2), each cell is read once
     * SC: O(n), 27 ints
     */
    public boolean isValidSudoku(char[][] board) {
        int[] rows = new int[9];
        int[] cols = new int[9];
        int[] squares = new int[9];

        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                if (board[i][j] == '.') {
                    continue;
                }

                int val = board[i][j] - '1';
                int bit = (1 << val);
                int squareIdx = (i / 3) * 3 + j / 3;

                if ((rows[i] & bit) > 0 ||
                    (cols[j] & bit) > 0 ||
                    (squares[squareIdx] & bit) > 0) {

                    return false;
                }

                rows[i] |= bit;
                cols[j] |= bit;
                squares[squareIdx] |= bit;
            }
        }
        return true;
    }
}
