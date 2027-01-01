/*
 * Valid Sudoku: the filled cells must not repeat a digit in any row, column or 3x3 box.
 * '.' marks an empty cell. The board need not be solvable.
 * n = board.length = 9, so in practice the time and space are constant.
 */
// refer NEETCODE
class Solution {
    /*
     * BETTER - one HashSet per row, column and box
     * Intuition: a set tells us whether a digit was already used in the group we are checking.
     * Approach:
     *   1. Check all rows, then all columns, then all boxes, with a new `set` for each group.
     *   2. Return false on the first repeated digit.
     * Dry run: the board is empty except for two 8s in the top-left box
     *            col0 col1 col2
     *     row0    8    .    .
     *     row1    .    .    .
     *     row2    .    .    8
     *   rows:    row0 has one 8, row2 has one 8 -> fine
     *   columns: col0 has one 8, col2 has one 8 -> fine
     *   boxes:   box 0 starts at (0,0)
     *              (0,0) = 8 -> set = {8}
     *              (2,2) = 8 -> already in set -> false
     * TC: O(n^2). Every cell is read three times (row, column, box), 3 * 81 reads.
     * SC: O(n), only one set is in use at a time and it holds at most 9 digits
     */
    public boolean isValidSudoku(char[][] board) {
        int n = board.length; // n = 9
        Set<Character> set;

        // row-check
        for (int i = 0; i < n; i++) {
            set = new HashSet<>();
            for (int j = 0; j < n; j++) {
                if (board[i][j] == '.') {
                    continue;
                }
                // auto-boxing of char to Character
                if (set.contains(board[i][j])) {
                    return false;
                } else {
                    set.add(board[i][j]);
                }
            }
        }

        // col-check
        for (int j = 0; j < n; j++) {
            set = new HashSet<>();
            for (int i = 0; i < n; i++) {
                if (board[i][j] == '.') {
                    continue;
                }
                // auto-boxing of char to Character
                if (set.contains(board[i][j])) {
                    return false;
                } else {
                    set.add(board[i][j]);
                }
            }
        }

        // square check (3x3)
        /*
         * Number the boxes like this:
         *   0 1 2
         *   3 4 5
         *   6 7 8
         * square / 3 says which row of boxes it is in, square % 3 which column of boxes.
         * Each box is 3 cells wide, so multiply by 3 to get its top-left cell:
         *   startRow = (square / 3) * 3
         *   startCol = (square % 3) * 3
         * e.g. square 5 -> startRow = 3, startCol = 6
         * From there, loop over a 3x3 grid.
         */

        for (int square = 0; square < n; square++) {
            int startRow = (square / 3) * 3;
            int startCol = (square % 3) * 3;

            // check in 3x3 grid
            set = new HashSet<>();
            for (int i = 0; i < 3; i++) {
                for (int j = 0; j < 3; j++) {
                    int r = startRow + i;
                    int c = startCol + j;

                    if (board[r][c] == '.') {
                        continue;
                    }
                    // auto-boxing of char to Character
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
     * Intuition: for each row, column and box we only need a yes/no for each of the 9 digits:
     *   "have I seen it?". One int has 32 bits, so 9 of its bits can hold those answers.
     *   Pattern to spot: a small fixed range of values and only "seen or not" -> use bits.
     * Approach:
     *   1. `rows[i]`, `cols[j]`, `squares[k]` hold the digits used in that row, column or box.
     *   2. Digit d uses bit (d - 1): `bit = 1 << val`, where val = d - 1.
     *   3. The box of cell (i,j) is (i / 3) * 3 + j / 3.
     *   4. `&` checks whether the bit is already on. `|=` turns it on.
     *   5. If it is on in the row, column or box, return false. Else turn it on in all three.
     * Dry run: the board is empty except for these cells, read row by row
     *            col0 col1 col2
     *     row0    5    3    .
     *     row1    6    .    .
     *     row2    .    .    5
     *   (9 bits are shown, for digits 987654321: the rightmost is digit 1)
     *   (0,0)=5: bit = 000010000, not on anywhere
     *            rows[0] = cols[0] = squares[0] = 000010000
     *   (0,1)=3: bit = 000000100, not on anywhere
     *            rows[0] = 000010100, cols[1] = 000000100, squares[0] = 000010100
     *   (1,0)=6: bit = 000100000, not on anywhere
     *            rows[1] = 000100000, cols[0] = 000110000, squares[0] = 000110100
     *   (2,2)=5: bit = 000010000, check the three groups this cell belongs to
     *            rows[2]    = 000000000   row 2 has no earlier digit
     *            cols[2]    = 000000000   column 2 has no earlier digit (the first 5 is in column 0)
     *            squares[0] = 000110100   the box already has 3, 5 and 6
     *            squares[0] & bit = 000010000 -> on -> 5 is repeated in the box -> false
     * TC: O(n^2), each of the 81 cells is read once
     * SC: O(n), three arrays of 9 ints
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

                int val = board[i][j] - '1'; // '1'-'9' is mapped to 0-8
                int bit = (1 << val); // set the bit
                int squareIdx = (i / 3) * 3 + j / 3;

                // check whether it is already there (seen)
                if ((rows[i] & bit) > 0 ||
                    (cols[j] & bit) > 0 ||
                    (squares[squareIdx] & bit) > 0) {

                    return false;
                }

                // mark as seen
                // OR with bit at the particular location to mark
                rows[i] |= bit;
                cols[j] |= bit;
                squares[squareIdx] |= bit;
            }
        }
        return true;
    }
}
