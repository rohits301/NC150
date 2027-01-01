/*
 * Rotate Image: rotate an n x n matrix by 90 degrees clockwise, in place.
 * Example: [[1,2,3],[4,5,6],[7,8,9]] -> [[7,4,1],[8,5,2],[9,6,3]]
 * n = number of rows = number of columns.
 */
// refer STRIVER
class Solution {
    /*
     * BRUTE - use an extra matrix (described here, not coded)
     * Intuition: every element has a fixed destination: (i, j) -> (j, n-i-1).
     *   Row i becomes column n-i-1, so the first row becomes the last column.
     * Approach:
     *   1. Create an n x n matrix `rotated`.
     *   2. For every (i, j), set rotated[j][n-i-1] = matrix[i][j].
     *   3. Copy `rotated` back into `matrix`, because the method returns nothing.
     * Dry run: matrix = 1 2 3
     *                   4 5 6
     *                   7 8 9     (n = 3, . = not filled yet)
     *
     *                           after i=0     after i=1     after i=2
     *   row goes to column:     0 -> 2        1 -> 1        2 -> 0
     *   rotated =               . . 1         . 4 1         7 4 1
     *                           . . 2         . 5 2         8 5 2
     *                           . . 3         . 6 3         9 6 3
     *
     *   copy back -> matrix = [[7,4,1],[8,5,2],[9,6,3]]
     * TC: O(n^2), each of the n^2 elements is written to `rotated` and copied back once
     * SC: O(n^2), the extra matrix
     */

    /*
     * OPTIMAL - in place: transpose the matrix, then reverse each row
     * Intuition: (i, j) -> (j, n-i-1) can be done in two easy steps:
     *   transpose:       (i, j) -> (j, i)
     *   reverse the row: (j, i) -> (j, n-i-1)
     * Approach:
     *   1. To transpose the matrix, we swap the elements at (i, j) with (j, i).
     *   2. Swapping is done for only the upper half of the matrix.
     *   3. After transposing, we reverse each row to get the final rotated matrix.
     *   Note: Why swap only the upper half? Each swap already fills both (i, j) and (j, i).
     *   Visiting the lower half too would swap every pair a second time and undo the transpose.
     *   The diagonal (i == j) stays where it is.
     * Dry run: matrix = 1 2 3
     *                   4 5 6
     *                   7 8 9
     *   transpose:
     *     i=0,j=1: swap 2 and 4     i=0,j=2: swap 3 and 7     i=1,j=2: swap 6 and 8
     *       1 4 3                     1 4 7                     1 4 7
     *       2 5 6                     2 5 6                     2 5 8
     *       7 8 9                     3 8 9                     3 6 9
     *   reverse each row (left and right swap while left < right):
     *     i=0: [1,4,7] -> [7,4,1]
     *     i=1: [2,5,8] -> [8,5,2]
     *     i=2: [3,6,9] -> [9,6,3]
     *   matrix = [[7,4,1],[8,5,2],[9,6,3]]
     * TC: O(n^2), the transpose makes n(n-1)/2 swaps and reversing n rows makes n * n/2 swaps
     * SC: O(1), only a temp variable and indices
     */
    public void rotate(int[][] matrix) {
        int n = matrix.length;
        // optimal app.
        // transpose
        // swap the a[i][j] with a[j][i] for the upper half matrix
        // i.e., everything after the main diagonal

        for (int i = 0; i < n - 1; i++) {
            for (int j = i + 1; j < n; j++) {
                // swap
                int temp = matrix[i][j];
                matrix[i][j] = matrix[j][i];
                matrix[j][i] = temp;
            }
        }

        // row reverse
        for (int i = 0; i < n; i++) {
            int left = 0;
            int right = n - 1;
            while (left < right) {
                int temp = matrix[i][left];
                matrix[i][left] = matrix[i][right];
                matrix[i][right] = temp;

                left++;
                right--;
            }
        }
    }
}
