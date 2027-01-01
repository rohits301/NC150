/*
 * Set Matrix Zeroes: if an element of an m x n matrix is 0, set its whole row and column
 * to 0, in place. Only the zeroes of the original matrix count.
 * Example: [[1,1,1],[1,0,1],[1,1,1]] -> [[1,0,1],[0,0,0],[1,0,1]]
 * m = number of rows, n = number of columns.
 * A "marker" records that a whole row or column has to become 0.
 */
class Solution {
    /*
     * BETTER - two marker arrays
     * Intuition and Approach:
     *   1. If an element is 0, its entire row and column should be 0.
     *   2. We can use two additional 1D arrays to keep track of which rows and columns need to
     *      be zeroed. Zeroing right away would create new zeroes that look like original ones.
     *   3. Finally, we can iterate through the matrix and set the appropriate elements to 0.
     * Dry run: matrix = 1 1 0 1
     *                   1 1 1 1
     *                   0 1 1 1
     *   first pass, zeroes found:
     *     (0,2) -> rowMarker[0] = true, colMarker[2] = true
     *     (2,0) -> rowMarker[2] = true, colMarker[0] = true
     *     rowMarker = [T, F, T]
     *     colMarker = [T, F, T, F]
     *   second pass, cell = 0 if its row or its column is marked:
     *     row 0 marked     -> 0 0 0 0
     *     row 1 not marked -> 0 1 0 1     (columns 0 and 2 are marked)
     *     row 2 marked     -> 0 0 0 0
     * TC: O(m * n), two passes over the matrix
     * SC: O(m + n), one boolean per row and one per column
     */
    public void setZeroes(int[][] matrix) {
        int m = matrix.length;
        int n = matrix[0].length;
        boolean[] rowMarker = new boolean[m];
        boolean[] colMarker = new boolean[n];

        for (int i = 0; i < m; i++) {
            for (int j = 0; j < n; j++) {
                if (matrix[i][j] == 0) {
                    rowMarker[i] = true;
                    colMarker[j] = true;
                }
            }
        }

        for (int i = 0; i < m; i++) {
            for (int j = 0; j < n; j++) {
                if (rowMarker[i] || colMarker[j]) {
                    matrix[i][j] = 0;
                }
            }
        }
    }
}

class Solution {
    /*
     * OPTIMAL - in place, use the first row and first column as the markers
     * Intuition (improving on BETTER):
     *   Since time will not be less than m*n, we try for space optimization, so in-place.
     *   One major problem - if we treat the 0th row and 0th column as markers,
     *   then what would matrix[0][0] imply, as it is common to both 0th row and 0th column?
     *   Solution - keep a separate variable `col0` to track the 0th column.
     *     rowMarker[m] -> matrix[...][0]
     *     colMarker[n] -> matrix[0][...]
     *     matrix[0][0] marks the 0th row, `col0` marks the 0th column.
     * Approach:
     *   Step 1. Scan the matrix. For a zero at (i, j), set matrix[i][0] = 0 (row i), and set
     *           matrix[0][j] = 0 (column j), or col0 = 0 when j == 0.
     *   Step 2. Fill the cells from (1,1) using the markers. The markers are not changed here.
     *   Step 3. Zero the 0th row if matrix[0][0] == 0.
     *   Step 4. Zero the 0th column if col0 == 0.
     *   The order matters: step 2 reads the 0th row and column, so they are written last.
     * Dry run: matrix = 1 1 0 1        col0 = matrix[0][0] = 1
     *                   1 1 1 1
     *                   0 1 1 1
     *   step 1:
     *     (0,2) is 0: matrix[0][0] = 0, j != 0 -> matrix[0][2] = 0 (already 0)
     *     (2,0) is 0: matrix[2][0] = 0 (already 0), j == 0 -> col0 = 0
     *                     0 1 0 1      col0 = 0
     *                     1 1 1 1
     *                     0 1 1 1
     *   step 2, cells (1,1) to (2,3):
     *     (1,1): matrix[0][1]=1, matrix[1][0]=1 -> keep
     *     (1,2): matrix[0][2]=0                 -> 0
     *     (1,3): matrix[0][3]=1, matrix[1][0]=1 -> keep
     *     (2,1), (2,2), (2,3): matrix[2][0]=0   -> 0
     *                     0 1 0 1
     *                     1 1 0 1
     *                     0 0 0 0
     *   step 3: matrix[0][0] == 0 -> zero the 0th row
     *                     0 0 0 0
     *                     1 1 0 1
     *                     0 0 0 0
     *   step 4: col0 == 0 -> zero the 0th column
     *                     0 0 0 0
     *                     0 1 0 1
     *                     0 0 0 0
     * TC: O(m * n), one scan, one pass over the inner cells, then O(n) + O(m) for the first
     *     row and column
     * SC: O(1), only `col0` besides the indices
     */
    public void setZeroes(int[][] matrix) {
        int m = matrix.length;
        int n = matrix[0].length;
        int col0 = matrix[0][0]; // to keep track of 0th coln; only "zero or not" matters

        for (int i = 0; i < m; i++) {
            for (int j = 0; j < n; j++) {
                if (matrix[i][j] == 0) {
                    matrix[i][0] = 0; // marking 0th column
                    
                    if (j != 0) {
                        matrix[0][j] = 0; // marking 0th row
                    } else {
                        col0 = 0;
                    }
                }
            }
        }

        // start from 1,1 to m,n to start marking rows and cols
        for (int i = 1; i < m; i++) {
            for (int j = 1; j < n; j++) {
                if (matrix[i][j] != 0) { // this check is IMP. - this makes sure we avoid redundant writes
                    if (matrix[0][j] == 0 || matrix[i][0] == 0) {
                        matrix[i][j] = 0;
                    }
                }
            }
        }

        // The 0th column values are tracked by `col0`
        // the 0th row is tracked by matrix[0][0]
        // Applying the result of `col0` first will change the entire 0th column, including matrix[0][0]
        // So, this will result in incorrect values
        // Hence, first apply the result of matrix[0][0]
        // then result of `col0`
        // e.g. [[1,1],[0,1]]: col0 = 0 and matrix[0][0] = 1. Applying `col0` first would set
        // matrix[0][0] = 0, and then the 0th row would be zeroed wrongly.
        if (matrix[0][0] == 0) {
            for (int j = 0; j < n; j++) {
                matrix[0][j] = 0;
            }
        }

        if (col0 == 0) {
            for (int i = 0; i < m; i++) {
                matrix[i][0] = 0;
            }
        }
    }
}
